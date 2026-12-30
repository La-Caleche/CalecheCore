package fr.lacaleche.core.sql.morph.parser;

import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.SelectQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Where;
import fr.lacaleche.core.sql.morph.query.Datastore;
import fr.lacaleche.core.sql.morph.query.SimpleQuery;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * A table that joins two others.
 *
 * @param field       the column that holds the id one has
 * @param targetField the column that holds the ids one looks for
 */
record JoinTable(String name, String field, String targetField) {

    List<Integer> idsFor(int id, Datastore datastore) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (SelectQueryBuilder<SqlModel> query = new SelectQueryBuilder<>(new SimpleQuery<>(datastore))) {
            ResultSet rows = query.select("*").from(this.name).where(new Where(this.field, id)).execute();
            while (rows.next()) ids.add(rows.getInt(this.targetField));
        }
        return ids;
    }
}
