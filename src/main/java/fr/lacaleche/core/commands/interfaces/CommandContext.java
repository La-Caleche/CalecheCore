package fr.lacaleche.core.commands.interfaces;

import fr.lacaleche.core.commands.enums.CommandExecutor;
import fr.lacaleche.core.modules.interfaces.IModule;

import java.util.Optional;

public interface CommandContext<S, C, L> {

    L locale();

    C client();

    <T> Optional<C> searchClient(T target);

    S sender();

    C clientOrReject(C coreClient);

    CommandExecutor executor();

    void sendMessage(String message);

    void sendMessage(Object component);

}
