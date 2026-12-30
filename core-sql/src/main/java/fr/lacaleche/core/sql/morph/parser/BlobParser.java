package fr.lacaleche.core.sql.morph.parser;

import org.joor.Reflect;

/** For an annotation that names the {@link BlobSerializer} of its field. */
public abstract class BlobParser extends AbstractParser {

    /** @param serializer has a constructor without parameters */
    protected <U extends BlobSerializer<?>> U instantiate(Class<U> serializer) {
        return Reflect.onClass(serializer).create().get();
    }
}
