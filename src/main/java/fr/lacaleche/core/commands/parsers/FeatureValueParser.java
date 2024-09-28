package fr.lacaleche.core.commands.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.commands.interfaces.ArgumentsCommandManager;
import fr.lacaleche.core.modules.features.interfaces.IFeature;
import fr.lacaleche.core.modules.features.interfaces.IFeatureValue;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.caption.CaptionVariable;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import java.util.Collections;
import java.util.StringJoiner;
import java.util.function.BiFunction;
import java.util.function.Function;

public class FeatureValueParser<C> implements ArgumentParser<C, IFeatureValue>, BlockingSuggestionProvider.Strings<C> {

    protected static CloudParserException exception(
            final @NonNull String input,
            final @NonNull CommandContext<?> context,
            final @NonNull String caption
    ) {
        return CloudParserException.buildException(
                AvailableModulesParser.class,
                context, caption,
                CaptionVariable.of("input", input)
        );
    }

    public static <C> @NonNull ParserDescriptor<C, IFeatureValue> parser() {
        return ParserDescriptor.of(new FeatureValueParser<>(), IFeatureValue.class);
    }

    @Override
    public @NonNull ArgumentParseResult<IFeatureValue> parse(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput commandInput
    ) {
        final String input = this.parseGreedyInput(commandInput);
        try {
            final IFeature<Object> feature = commandContext.get("feature");
            final Class<?> type = feature.value().type();

            final BiFunction<Class<?>, String, ?> parser = getArgumentCommandManager().getArgumentParser(type);
            if (parser == null)
                return ArgumentParseResult.failure(exception(input, commandContext, "feature_value.no_parser"));

            return ArgumentParseResult.success(feature.value().copyWith(parser.apply(type, input)));
        } catch (final IllegalArgumentException exception) {
            return ArgumentParseResult.failure(exception(input, commandContext, "feature_value.illegal_argument"));
        }
    }

    @Override
    public @NonNull Iterable<@NonNull String> stringSuggestions(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput input
    ) {
        final IFeature<?> inputFeature = commandContext.get("feature");
        final Function<Class<?>, BlockingSuggestionProvider.Strings<C>> provider = getArgumentCommandManager().getSuggestionProvider(inputFeature.value().type());
        if (provider == null) return Collections.emptyList();
        return provider.apply(inputFeature.value().type()).stringSuggestions(commandContext, input);
    }

    private String parseGreedyInput(final @NonNull CommandInput commandInput) {
        final int size = commandInput.remainingTokens();
        final StringJoiner stringJoiner = new StringJoiner(" ");

        for (int i = 0; i < size; i++) {
            final String string = commandInput.peekString();
            if (string.isEmpty())
                break;
            stringJoiner.add(commandInput.readStringSkipWhitespace(false));
        }

        return stringJoiner.toString();
    }

    private ArgumentsCommandManager<C> getArgumentCommandManager() {
        return (ArgumentsCommandManager<C>) Core.get().getCommandManager().getArgumentsCommandManager();
    }

}
