package fr.lacaleche.core.commands.annotations.mappers;

import fr.lacaleche.core.commands.CoreParameters;
import fr.lacaleche.core.commands.annotations.DisabledOnly;
import io.leangen.geantyref.TypeToken;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.parser.ParserParameters;
import org.incendo.cloud.parser.ParserRegistry;

public class DisabledOnlyAnnotationMapper implements ParserRegistry.AnnotationMapper<DisabledOnly> {

    @Override
    public @NonNull ParserParameters mapAnnotation(final @NonNull DisabledOnly disabledOnly, final @NonNull TypeToken<?> typeToken) {
        return ParserParameters.single(CoreParameters.DISABLED_ONLY, true);
    }

}
