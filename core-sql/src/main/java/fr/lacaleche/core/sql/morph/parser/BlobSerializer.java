package fr.lacaleche.core.sql.morph.parser;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/** How an object is held in a {@code BLOB}. */
public interface BlobSerializer<T> {

    ByteArrayInputStream serialize(T value) throws IOException;

    T deserialize(InputStream serialized) throws IOException, ClassNotFoundException;
}
