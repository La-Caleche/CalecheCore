package fr.lacaleche.core.commands.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.commands.interfaces.CoreCommandManager;
import fr.lacaleche.core.models.i18n.LocaleCaptionProvider;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.caption.Caption;
import org.incendo.cloud.caption.CaptionVariable;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.exception.parsing.ParserException;

import java.io.Serial;

public final class CloudParserException extends ParserException {

    @Serial
    private static final long serialVersionUID = 109843284562290316L;

    public CloudParserException(@NonNull Class<?> argumentParser, @NonNull CommandContext<?> context, @NonNull Caption errorCaption, @NonNull CaptionVariable... captionVariables) {
        super(null, argumentParser, context, errorCaption, captionVariables);
    }

    public static CloudParserException buildException(@NonNull Class<?> argumentParser, @NonNull CommandContext<?> context, @NonNull String errorCaption, @NonNull CaptionVariable... captionVariables) {
        final CoreCommandManager<?> commandManager = Core.get().getCommandManager();
        final LocaleCaptionProvider<?> captionProvider = commandManager.getCaptionProvider();
        final Caption caption = Caption.of("argument.parse.failure." + errorCaption);
        captionProvider.putCaption(caption);
        return new CloudParserException(argumentParser, context, caption, captionVariables);
    }

}
