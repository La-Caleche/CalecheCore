package fr.lacaleche.core.commands.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.modules.ModuleClass;
import fr.lacaleche.core.utils.CalecheDebug;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.caption.CaptionVariable;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

public class AvailableModulesParser<C> implements ArgumentParser<C, ModuleClass>, BlockingSuggestionProvider.Strings<C> {

    private final boolean moduleLocked;
    private final boolean disabledOnly;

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

    public static <C> @NonNull ParserDescriptor<C, ModuleClass> parser() {
        return ParserDescriptor.of(new AvailableModulesParser<>(), ModuleClass.class);
    }

    public AvailableModulesParser() {
        this(false, false);
    }

    public AvailableModulesParser(boolean moduleLocked, boolean disabledOnly) {
        this.moduleLocked = moduleLocked;
        this.disabledOnly = disabledOnly;
    }

    @Override
    public @NonNull ArgumentParseResult<ModuleClass> parse(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput commandInput
    ) {
        final String input = commandInput.readString();
        try {
            final ModuleClass moduleClass = ModuleClass.of(Core.get().getCentralModuleManager()
                    .getAnyAvailableModule(input));

            if ((moduleClass.locked() && this.moduleLocked)) {
                return ArgumentParseResult.failure(exception(input, commandContext, "module.not_allowed"));
            }

            if (this.disabledOnly && Core.get().getCentralModuleManager().moduleEnabled(moduleClass.clazz())) {
                return ArgumentParseResult.failure(exception(input, commandContext, "module.not_disabled"));
            }

            return ArgumentParseResult.success(moduleClass);
        } catch (final IllegalArgumentException exception) {
            return ArgumentParseResult.failure(exception(input, commandContext, "availablemodules.illegal_argument"));
        }
    }

    @Override
    public @NonNull Iterable<@NonNull String> stringSuggestions(
            final @NonNull CommandContext<C> commandContext,
            final @NonNull CommandInput input
    ) {
        return Core.get().getCentralModuleManager().getAvailableModules().stream()
                .filter(clazz -> !this.disabledOnly || !Core.get().getCentralModuleManager().moduleEnabled(clazz))
                .map(clazz -> CalecheDebug.shortPackage(clazz.getName())).toList();
    }
}
