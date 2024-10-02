package fr.lacaleche.core.commands.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.models.clients.AbstractCoreClient;
import fr.lacaleche.core.models.clients.CoreClient;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.caption.CaptionVariable;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import java.util.Collection;
import java.util.stream.Collectors;

public class CachedClientParser<C, T extends CoreClient> implements ArgumentParser<C, T>, BlockingSuggestionProvider.Strings<C> {

    protected static CloudParserException exception(
            final @NonNull String input,
            final @NonNull CommandContext<?> context,
            final @NonNull String caption
    ) {
        return CloudParserException.buildException(
                CachedClientParser.class,
                context, caption,
                CaptionVariable.of("input", input)
        );
    }

    public static <C> @NonNull ParserDescriptor<C, CoreClient> clientParser() {
        return ParserDescriptor.of(new CachedClientParser<>(), CoreClient.class);
    }

    @Override
    public @NonNull ArgumentParseResult<T> parse(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput commandInput
    ) {
        final String input = commandInput.readString();
        final Collection<AbstractCoreClient> cachedClients = Core.get().getModelManager().get(Core.matchClass(AbstractCoreClient.class));
        try {
            final CoreClient coreClient = cachedClients.stream()
                    .filter(cachedClient -> cachedClient.getUsername().equalsIgnoreCase(input))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Client not found"));
            return (ArgumentParseResult<T>) ArgumentParseResult.success(coreClient);
        } catch (final IllegalArgumentException exception) {
            return ArgumentParseResult.failure(exception(input, commandContext, "cachedclient.notfound"));
        }
    }

    @Override
    public @NonNull Iterable<@NonNull String> stringSuggestions(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput input
    ) {
        final Collection<AbstractCoreClient> cachedClients = Core.get().getModelManager().get(Core.matchClass(AbstractCoreClient.class));
        return cachedClients.stream()
                .map(CoreClient::getUsername)
                .filter(name -> input.remainingInput().isBlank() || name.startsWith(input.remainingInput()))
                .collect(Collectors.toList());
    }

}
