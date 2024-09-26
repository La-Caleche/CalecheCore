package fr.lacaleche.core.commands.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.models.clients.CoreClient;
import fr.lacaleche.core.models.clients.AbstractCoreClient;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.caption.CaptionVariable;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import java.util.Locale;
import java.util.stream.Collectors;

public class ClientParser<C, T extends CoreClient> implements ArgumentParser<C, T>, BlockingSuggestionProvider.Strings<C> {

    protected static CloudParserException exception(
            final @NonNull String input,
            final @NonNull CommandContext<?> context
    ) {
        return CloudParserException.buildException(
                ClientParser.class,
                context, "client.illegal_argument",
                CaptionVariable.of("input", input)
        );
    }

    public static <C> @NonNull ParserDescriptor<C, CoreClient> clientParser() {
        return ParserDescriptor.of(new ClientParser<>(), CoreClient.class);
    }

    @Override
    public @NonNull ArgumentParseResult<T> parse(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput commandInput
    ) {
        final String input = commandInput.readString();
        try {
            final CoreClient coreClient = new ModelFilter<AbstractCoreClient>()
                    .model((Class<AbstractCoreClient>) Core.matchClass(AbstractCoreClient.class))
                    .cache(cached -> cached.getUsername().equalsIgnoreCase(input))
                    .sql(sql -> sql.where("username", input))
                    .getOneOrThrow(() -> new IllegalArgumentException("Client not found"));
            return (ArgumentParseResult<T>) ArgumentParseResult.success(coreClient);
        } catch (final IllegalArgumentException exception) {
            return ArgumentParseResult.failure(exception(input, commandContext));
        }
    }

    @Override
    public @NonNull Iterable<@NonNull String> stringSuggestions(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput input
    ) {
        return CoreClient.allClientUsernames()
                .filter(name -> input.remainingInput().isBlank() || name.toLowerCase(Locale.ROOT).startsWith(input.remainingInput().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

}
