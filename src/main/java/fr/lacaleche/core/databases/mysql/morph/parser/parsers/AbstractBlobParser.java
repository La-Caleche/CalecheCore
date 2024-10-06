package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.BlobParser;
import fr.lacaleche.core.databases.mysql.morph.serializer.interfaces.Serializer;
import org.joor.Reflect;

public abstract class AbstractBlobParser extends AbstractParser implements BlobParser {

    @Override
    public <U extends Serializer<?>> U instantiate(Class<U> clazz) {
        return Reflect.onClass(clazz).create().get();
    }
}
