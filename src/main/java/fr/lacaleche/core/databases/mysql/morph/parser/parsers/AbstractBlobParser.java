package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.BlobParser;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.Parser;
import fr.lacaleche.core.databases.mysql.morph.serializer.interfaces.Serializer;
import org.joor.Reflect;

public abstract class AbstractBlobParser<T> extends AbstractParser<T> implements BlobParser<T> {

    public AbstractBlobParser(Query<T> query, Object parent) {
        super(query, parent);
    }

    @Override
    public <U extends Serializer> U instantiate(Class<U> clazz) {
        return Reflect.onClass(clazz).create().get();
    }
}
