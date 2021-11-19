
package fr.lacaleche.core.events;

import fr.lacaleche.core.events.annotations.CoreEventHandler;
import fr.lacaleche.core.events.interfaces.CoreListener;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.events.interfaces.Unregisterable;
import fr.lacaleche.core.events.utils.ListenersUtils;
import fr.lacaleche.core.utils.redis.packet.events.PacketReadEvent;
import fr.lacaleche.core.utils.redis.reader.PacketReader;
import fr.lacaleche.core.utils.Logger;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

public class GlobalListenerManager implements IListenerManager {
    
    private static List<CoreListener>                                             listeners    = new ArrayList<>();
    private static Map<CoreListener, Map<Method, Class<? extends CoreEvent>>> cachedMethod = new HashMap<>();
    private static List<CoreListener>                                             toUnregister = new ArrayList<>();
    
    @Override
    public void registerListener(CoreListener listener) {
        listeners.add(listener);
        Map<Method, Class<? extends CoreEvent>> methods = new HashMap<>();
        for (Method method : listener.getClass().getMethods()) {
            if ((method.isAnnotationPresent(CoreEventHandler.class) || method.isAnnotationPresent(PacketReader.class))
                    && method.getParameters().length > 0) {
                Class<?> superClass = method.getParameterTypes()[0].getSuperclass();
                if (superClass != null && superClass.isAssignableFrom(CoreEvent.class)) {
                    Class<? extends CoreEvent> eventClass = (Class<? extends CoreEvent>) method.getParameterTypes()[0];
                    methods.put(method, eventClass);
                }
            }
        }
        cachedMethod.put(listener, methods);
    }
    
    @Override
    public void callEvent(CoreEvent event) {
        Map<Method, CoreListener> methods = loadMethods(event);
        boolean                       packets = event instanceof PacketReadEvent;
        
        Set<Method> set = methods.keySet();
        set = set.stream().sorted((o1, o2) -> {
            if (packets) {
                if (!o1.isAnnotationPresent(PacketReader.class) || !o2.isAnnotationPresent(PacketReader.class))
                    return 0;
            } else if (!o1.isAnnotationPresent(CoreEventHandler.class) || !o2.isAnnotationPresent(CoreEventHandler.class))
                return 0;
            
            return packets ?
                    Integer.compare(
                            o1.getAnnotation(PacketReader.class).priority().getSlot(),
                            o2.getAnnotation(PacketReader.class).priority().getSlot()
                    ) :
                    Integer.compare(
                            o1.getAnnotation(CoreEventHandler.class).priority().getSlot(),
                            o2.getAnnotation(CoreEventHandler.class).priority().getSlot()
                    );
        }).collect(Collectors.toSet());

        if (set == null) Logger.warn("AldostraEvent set is nil. Please check if everything OK on server.");
        set.forEach((method) -> {
            ListenersUtils.invokeListener(method, methods.get(method), event);
        });
    }
    
    private Map<Method, CoreListener> loadMethods(CoreEvent event) {
        Map<Method, CoreListener> methods = new HashMap<>();
        listeners.forEach(listener -> {
            cachedMethod.get(listener).forEach((method, aClass) -> {
                if (event.getClass().equals(aClass)) {
                    boolean puts = (
                            event instanceof PacketReadEvent packetReadEvent
                                    && method.isAnnotationPresent(PacketReader.class)
                                    && method.getAnnotation(PacketReader.class).packet() == packetReadEvent.getPacket().id()
                    ) || method.isAnnotationPresent(CoreEventHandler.class);
                    
                    if (puts) methods.put(method, listener);
                }
                
                if (listener instanceof Unregisterable && ((Unregisterable) listener).isUnregistered())
                    toUnregister.add(listener);
            });
        });
        
        toUnregister.forEach(aldostraListener -> {
            listeners.remove(aldostraListener);
            cachedMethod.remove(aldostraListener);
        });
        toUnregister.clear();
        return methods;
    }
}
