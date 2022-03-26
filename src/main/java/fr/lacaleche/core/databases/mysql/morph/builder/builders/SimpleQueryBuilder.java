package fr.lacaleche.core.databases.mysql.morph.builder.builders;

import com.mysql.cj.QueryReturnType;
import com.mysql.cj.jdbc.ClientPreparedStatement;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.queries.SimpleQuery;
import org.apache.commons.collections4.KeyValue;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class SimpleQueryBuilder<T> extends SqlQueryBuilder<T> {

    private String stringQuery;
    private List<Object> parameters;

    public SimpleQueryBuilder(Query<T> query, String stringQuery) {
        super(query);
        this.stringQuery = stringQuery;

        String[] split = stringQuery.split(" ");
        for (int i = 0; i < split.length; i++) {
            if (split[i].equalsIgnoreCase("FROM") ||
                    split[i].equalsIgnoreCase("UPDATE") ||
                    split[i].equalsIgnoreCase("INTO")) {
                this.setTable(split[i + 1]);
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
        PreparedStatement statement = super.prepare();

        if (parameters != null && parameters.size() > 0) {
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

        ClientPreparedStatement statement = (ClientPreparedStatement) this.getStatement();
        QueryReturnType type = statement.getParseInfo().getQueryReturnType();
        if (type != QueryReturnType.PRODUCES_RESULT_SET && type != QueryReturnType.MAY_PRODUCE_RESULT_SET) {
            statement.executeUpdate();
        } else {
            this.setResultSet(statement.executeQuery());
        }
        return this.getResultSet();
    }
}
