package fr.lacaleche.core.databases.mysql.morph.parser.interfaces;

import fr.lacaleche.core.databases.mysql.morph.serializer.interfaces.Serializer;

public interface BlobParser<T> extends Parser<T> {

    <U extends Serializer> U instantiate(Class<U> clazz);

}
