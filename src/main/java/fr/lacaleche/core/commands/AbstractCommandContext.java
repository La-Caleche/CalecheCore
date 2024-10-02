package fr.lacaleche.core.commands;

import fr.lacaleche.core.commands.enums.CommandExecutor;
import fr.lacaleche.core.commands.interfaces.CommandContext;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.utils.logger.Logger;

import java.lang.reflect.Method;

public abstract class AbstractCommandContext<S, C, L> implements CommandContext<S, C, L> {

    protected final S sender;
    protected final L locale;
    protected final C client;

    public AbstractCommandContext(final S sender, final L locale, final C client) {
        this.sender = sender;
        this.locale = locale;
        this.client = client;
    }

    @Override
    public CommandExecutor executor() {
        return CommandExecutor.COMMON;
    }

    @Override
    public void sendMessage(String message) {
        final Method method = getSendMessageMethod(String.class);
        if (method == null) {
            Logger.debug("Method sendMessage(String) not found for %s", sender.getClass().getName());
            return ;
        }

        this.safeInvoke(method, message);
    }

    @Override
    public void sendMessage(Object component) {
        final Method method = getSendMessageMethod(component.getClass());
        if (method == null) {
            Logger.debug("Method sendMessage(Component) not found for %s", sender.getClass().getName());
            return;
        }

        this.safeInvoke(method, component);
    }

    private Method getSendMessageMethod(Class<?>... params) {
        try {
            return this.sender.getClass().getMethod("sendMessage", params);
        } catch (NoSuchMethodException ignored) {
        }
        return null;
    }

    private void safeInvoke(Method method, Object... args) {
        try {
            method.invoke(sender, args);
        } catch (Exception e) {
            Logger.debug("Error invoking method %s for %s", method.getName(), sender.getClass().getName());
        }
    }

}
