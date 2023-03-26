
package fr.lacaleche.core.events;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.events.annotations.CoreEventHandler;
import fr.lacaleche.core.events.interfaces.CoreListener;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.events.interfaces.Unregisterable;
import fr.lacaleche.core.events.utils.ListenersUtils;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;
import fr.lacaleche.core.utils.redis.packet.events.PacketReadEvent;
import fr.lacaleche.core.utils.redis.reader.PacketReader;
import fr.lacaleche.core.utils.Logger;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

public class GlobalListenerManager implements IListenerManager {

    private static final Map<IModule, List<CoreListener>> customListeners = new HashMap<>();
    private static final Map<IModule, List<CoreListener>> customToUnregister = new HashMap<>();
    private static final Map<CoreListener, Map<Method, Class<? extends CoreEvent>>> cachedMethod = new HashMap<>();

    @Override
    public void registerCustomListener(IModule module, CoreListener listener) {
        List<CoreListener> listeners = customListeners.get(module);

        if (listeners == null)
            listeners = new ArrayList<>();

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

        customListeners.put(module, listeners);
        cachedMethod.put(listener, methods);
    }

    @Override
    public void unregisterCustomListener(CoreListener listener) {
        IModule module = this.getModuleFor(listener);
        if (module != null) {
            List<CoreListener> listeners = customListeners.get(module);
            if (listeners != null) {
                listeners.remove(listener);
            }
            customListeners.put(module, listeners);
            cachedMethod.remove(listener).clear();
        }
    }

    @Override
    public void unregisterCustomListeners(IModule module) {
        List<CoreListener> listeners = this.getCustomListeners(module);
        if (listeners.isEmpty()) return;

        listeners.forEach(listener -> {
            cachedMethod.remove(listener).clear();
        });
        customListeners.remove(module).clear();
    }

    @Override
    public void callEvent(CoreEvent event) {
        if (Core.get().debugEnabled())
            Logger.info("Event called %s (%s)".formatted(event.getClass().getSimpleName(), CalecheDebug.getFrom()));

        Map<Method, CoreListener> methods = loadMethods(event);
        boolean packet = event instanceof PacketReadEvent;

        Set<Method> set = methods.keySet();

        if (packet)
            set = set.stream().filter(method -> method.isAnnotationPresent(PacketReader.class)).collect(Collectors.toSet());

        set = set.stream().sorted((o1, o2) -> {
            if (packet && (!o1.isAnnotationPresent(PacketReader.class) || !o2.isAnnotationPresent(PacketReader.class)))
                return 0;
            else if (!o1.isAnnotationPresent(CoreEventHandler.class) || !o2.isAnnotationPresent(CoreEventHandler.class))
                return 0;

            return packet ?
                    Integer.compare(
                            o1.getAnnotation(PacketReader.class).priority().getSlot(),
                            o2.getAnnotation(PacketReader.class).priority().getSlot()
                    ) :
                    Integer.compare(
                            o1.getAnnotation(CoreEventHandler.class).priority().getSlot(),
                            o2.getAnnotation(CoreEventHandler.class).priority().getSlot()
                    );
        }).collect(Collectors.toCollection(LinkedHashSet::new));

        set.forEach((method) -> ListenersUtils.invokeListener(method, methods.get(method), event, packet));
    }

    private List<CoreListener> getCustomListeners(IModule module) {
        List<CoreListener> listeners = customListeners.get(module);
        if (listeners == null)
            listeners = new ArrayList<>();
        return listeners;
    }

    private IModule getModuleFor(CoreListener listener) {
        IModule module = null;
        for (IModule m : customListeners.keySet()) {
            if (customListeners.get(m).contains(listener)) {
                module = m;
                break;
            }
        }
        return module;
    }

    private Map<Method, CoreListener> loadMethods(CoreEvent event) {
        Map<Method, CoreListener> methods = new HashMap<>();
        customListeners.forEach((module, listeners) -> {
            listeners.forEach(listener -> {
                cachedMethod.get(listener).forEach((method, aClass) -> {
                    if (event.getClass().equals(aClass)) {
                        boolean puts = method.isAnnotationPresent(CoreEventHandler.class) || method.isAnnotationPresent(PacketReader.class);
                        if (!puts) return;

                        if (event instanceof PacketReadEvent packetReadEvent && method.isAnnotationPresent(PacketReader.class)) {
                            Class<? extends PacketImpl> packet = method.getAnnotation(PacketReader.class).packet();
                            if (packet.isAnnotationPresent(Packet.class)) {
                                if (!packet.getAnnotation(Packet.class).name().equals(packetReadEvent.getPacket().id()))
                                    puts = false;
                            }
                        }

                        if (puts) methods.put(method, listener);
                    }

                    if (listener instanceof Unregisterable && ((Unregisterable) listener).isUnregistered()) {
                        List<CoreListener> toUnregister = customListeners.get(module);
                        if (toUnregister == null)
                            toUnregister = new ArrayList<>();
                        toUnregister.add(listener);
                        customToUnregister.put(module, toUnregister);
                    }
                });
            });
        });

        customToUnregister.forEach((module, listenersToUnregister) -> {
            listenersToUnregister.forEach(listener -> {
                customListeners.remove(module).clear();
                cachedMethod.remove(module).clear();
            });
        });
        customToUnregister.clear();
        return methods;
    }
}
