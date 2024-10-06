package fr.lacaleche.core.databases.mysql.morph.builder.builders;

import com.google.common.base.Splitter;
import com.mysql.cj.QueryReturnType;
import com.mysql.cj.jdbc.ClientPreparedStatement;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SimpleQueryBuilder<T> extends SqlQueryBuilder<T> {

    private final String stringQuery;
    private final List<Object> parameters;

    public SimpleQueryBuilder(Query<T> query, String stringQuery) {
        super(query);
        this.stringQuery = stringQuery;

        final List<String> split = Splitter.on(' ').splitToList(stringQuery);
        for (int i = 0; i < split.size(); i++) {
            if (split.get(i).equalsIgnoreCase("FROM") ||
                    split.get(i).equalsIgnoreCase("UPDATE") ||
                    split.get(i).equalsIgnoreCase("INTO")) {
                this.setTable(split.get(i + 1));
                break;
            }
        }

        if (this.getTable() == null || this.getTable().isBlank())
            this.setTable("Unknown");

        this.parameters = new ArrayList<>();
    }

    public SimpleQueryBuilder<T> params(Object... values) {
        this.parameters.addAll(Arrays.stream(values).toList());
        return this;
    }

    @Override
    public String build() {
        return this.stringQuery;
    }

    @Override
    public PreparedStatement prepare() throws SQLException, IllegalArgumentException {
        final PreparedStatement statement = super.prepare();

        if (parameters != null && !parameters.isEmpty()) {
            for (int i = 0; i < parameters.size(); i++) {
                this.setValue(i + 1, parameters.get(i));
            }
        }

        return statement;
    }

    @Override
    public ResultSet execute() throws SQLException, IllegalArgumentException {
        if (this.getStatement() == null) {
            this.prepare();
        }
        super.execute();

        final ClientPreparedStatement statement = (ClientPreparedStatement) this.getStatement();
        final QueryReturnType type = statement.getQueryInfo().getQueryReturnType();
        if (type == QueryReturnType.PRODUCES_RESULT_SET || type == QueryReturnType.MAY_PRODUCE_RESULT_SET) {
            this.setResultSet(statement.executeQuery());
        } else {
            statement.executeUpdate();
        }
        return this.getResultSet();
    }
}
