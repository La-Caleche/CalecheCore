package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.Insert;
import fr.lacaleche.core.sql.morph.builder.InsertQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Update;
import fr.lacaleche.core.sql.morph.builder.UpdateQueryBuilder;
import fr.lacaleche.core.sql.morph.parser.BlobParser;
import fr.lacaleche.core.sql.morph.query.Query;
import org.joor.Reflect;

import java.io.IOException;
import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Written as PaperBlobParser of PipePaper is, out of the packages of Morph. */
public class TextBlobParser extends BlobParser {

    @Override
    public <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) throws SQLException {
        for (Field field : ModelAnnotations.fields(query.getClazz(), TextBlob.class)) {
            try {
                String text = this.instantiate(TextSerializer.class).deserialize(rows.getBlob(this.column(field, ".")).getBinaryStream());
                this.setValue(Reflect.on(model), field.getName(), text);
            } catch (IOException exception) {
                throw new IllegalStateException(exception);
            }
        }
    }

    @Override
    public <T> void updateQuery(Reflect model, UpdateQueryBuilder<T> builder) {
        for (Field field : ModelAnnotations.fields(builder.getQuery().getClazz(), TextBlob.class))
            builder.set(new Update(this.column(field, "."), this.instantiate(TextSerializer.class).serialize(model.get(field.getName()))));
    }

    @Override
    public <T> void insertQuery(Reflect model, InsertQueryBuilder<T> builder) {
        for (Field field : ModelAnnotations.fields(builder.getQuery().getClazz(), TextBlob.class))
            builder.insert(new Insert(this.column(field, "."), this.instantiate(TextSerializer.class).serialize(model.get(field.getName()))));
    }
}
