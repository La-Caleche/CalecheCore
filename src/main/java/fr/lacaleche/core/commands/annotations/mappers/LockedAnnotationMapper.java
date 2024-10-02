package fr.lacaleche.core.commands.annotations.mappers;

import fr.lacaleche.core.commands.CoreParameters;
import fr.lacaleche.core.commands.annotations.Locked;
import io.leangen.geantyref.TypeToken;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.parser.ParserParameter;
import org.incendo.cloud.parser.ParserParameters;
import org.incendo.cloud.parser.ParserRegistry;

public class LockedAnnotationMapper implements ParserRegistry.AnnotationMapper<Locked> {

    @Override
    public @NonNull ParserParameters mapAnnotation(final @NonNull Locked locked, final @NonNull TypeToken<?> typeToken) {
        final ParserParameter<Boolean> parameter = switch (locked.value()) {
            case MODULE -> CoreParameters.MODULE_LOCKED;
            case FEATURE -> CoreParameters.FEATURE_LOCKED;
        };
        return ParserParameters.single(parameter, true);
    }
}
