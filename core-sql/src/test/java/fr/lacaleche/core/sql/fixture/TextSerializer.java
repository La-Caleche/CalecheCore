package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.morph.parser.BlobSerializer;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class TextSerializer implements BlobSerializer<String> {

    @Override
    public ByteArrayInputStream serialize(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String deserialize(InputStream serialized) throws IOException {
        return new String(serialized.readAllBytes(), StandardCharsets.UTF_8);
    }
}
