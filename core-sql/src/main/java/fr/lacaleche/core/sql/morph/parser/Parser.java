package fr.lacaleche.core.sql.morph.parser;

import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.InsertQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.UpdateQueryBuilder;
import fr.lacaleche.core.sql.morph.query.Query;
import org.joor.Reflect;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Takes care of the fields that have one annotation, between a row and a model. A platform writes its own, from
 * {@link AbstractParser} or {@link BlobParser}, and gives it to {@link fr.lacaleche.core.sql.Database#addParser}.
 *
 * <p>One parser serves every database it is given to: it finds the one at work in the query.
 */
public interface Parser {

    /** Fills the model's fields from the row the results are at. */
    <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) throws SQLException;

    /** Adds the columns of the fields to an update. */
    default <T> void updateQuery(Reflect model, UpdateQueryBuilder<T> builder) {
    }

    /** Adds the columns of the fields to an insert. */
    default <T> void insertQuery(Reflect model, InsertQueryBuilder<T> builder) {
    }
}
