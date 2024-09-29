package fr.lacaleche.core.commands.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.models.clients.AbstractCoreClient;
import fr.lacaleche.core.models.clients.ranks.AbstractCoreRank;
import fr.lacaleche.core.models.clients.ranks.interfaces.CoreRank;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.caption.CaptionVariable;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import java.util.stream.Collectors;

public class RankParser<C, T extends CoreRank> implements ArgumentParser<C, T>, BlockingSuggestionProvider.Strings<C> {

    protected static CloudParserException exception(
            final @NonNull String input,
            final @NonNull CommandContext<?> context
    ) {
        return CloudParserException.buildException(
                RankParser.class,
                context, "rank.illegal_argument",
                CaptionVariable.of("input", input)
        );
    }

    public static <C> @NonNull ParserDescriptor<C, CoreRank> parser() {
        return ParserDescriptor.of(new RankParser<>(), CoreRank.class);
    }

    @Override
    public @NonNull ArgumentParseResult<T> parse(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput commandInput
    ) {
        final String input = commandInput.readString();
        try {
            final CoreRank coreRank = new ModelFilter<AbstractCoreRank>()
                    .model((Class<AbstractCoreRank>) Core.matchClass(AbstractCoreRank.class))
                    .cache(cached -> cached.getSlug().equalsIgnoreCase(input))
                    .sql(sql -> sql.where("slug", input))
                    .getOneOrThrow(() -> new IllegalArgumentException("Rank not found"));
            return (ArgumentParseResult<T>) ArgumentParseResult.success(coreRank);
        } catch (final IllegalArgumentException exception) {
            return ArgumentParseResult.failure(exception(input, commandContext));
        }
    }

    @Override
    public @NonNull Iterable<@NonNull String> stringSuggestions(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput input
    ) {
        return new ModelFilter<AbstractCoreRank>()
                .model(AbstractCoreRank.class)
                .cache(rank -> input.remainingInput().isBlank() || rank.getSlug().startsWith(input.remainingInput()))
                .getAll()
                .map(CoreRank::getSlug)
                .map(String::toLowerCase)
                .collect(Collectors.toList());
    }

}
