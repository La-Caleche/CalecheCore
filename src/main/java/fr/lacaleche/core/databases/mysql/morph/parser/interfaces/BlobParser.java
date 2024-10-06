package fr.lacaleche.core.databases.mysql.morph.parser.interfaces;

import fr.lacaleche.core.databases.mysql.morph.serializer.interfaces.Serializer;

public interface BlobParser extends Parser {

    <U extends Serializer<?>> U instantiate(Class<U> clazz);

}
