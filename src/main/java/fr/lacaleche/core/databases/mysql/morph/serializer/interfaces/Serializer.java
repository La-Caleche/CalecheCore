package fr.lacaleche.core.databases.mysql.morph.serializer.interfaces;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public interface Serializer<T> {

    ByteArrayInputStream serialize(T t) throws IOException;

    T deserialize(InputStream serialized) throws IOException, ClassNotFoundException;

}
