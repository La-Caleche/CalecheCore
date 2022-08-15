package fr.lacaleche.core.databases.mysql.morph.builder;

import com.github.vertical_blank.sqlformatter.SqlFormatter;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.QueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.*;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.colors.AsciiColors;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.apache.commons.text.WordUtils;

import java.nio.channels.Pipe;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.stream.Collectors;

public abstract class SqlQueryBuilder<T> implements QueryBuilder<T> {

    private Query<T> query;

    private StringBuilder debugBuilder;
    private PreparedStatement statement;
    private ResultSet resultSet;
    private String table;

    public SqlQueryBuilder(Query<T> query) {
        this.debugBuilder = new StringBuilder();
        this.query = query;
    }

    @Override
    public void close() {
        try {
            if (resultSet != null) {
                resultSet.close();
            }
            if (statement != null) {
                statement.close();
            }
        } catch (SQLException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
    }

    @Override
    public void setTable(String table) {
        this.table = table;
    }

    @Override
    public String getTable() {
        return table;
    }

    @Override
    public StringBuilder getDebugBuilder() {
        return debugBuilder;
    }

    @Override
    public Query<T> getQuery() {
        return query;
    }

    @Override
    public PreparedStatement getStatement() {
        return statement;
    }

    @Override
    public void setResultSet(ResultSet resultSet) {
        this.resultSet = resultSet;
    }

    @Override
    public ResultSet getResultSet() {
        return resultSet;
    }

    @Override
    public String reduceQuery(String query) {
        return query.replaceAll("\\((\\?([, ]*))+\\)", "(?)");
    }

    @Override
    public PreparedStatement prepare() throws SQLException, IllegalArgumentException {
        String query = this.build();
        if (query.split("\n").length > 1) {
            query = SqlFormatter.format(query);
        }
        this.debugBuilder.append(AsciiColors.CYAN).append(this.reduceQuery(query)).append(AsciiColors.RESET).append(" (");

        this.statement = this.query.getConnection().prepareStatement(query, Statement.RETURN_GENERATED_KEYS);

        return this.statement;
    }

    @Override
    public ResultSet execute() throws SQLException, IllegalArgumentException {
        if (statement != null) {
            if (this.debugBuilder.toString().endsWith(", ")) {
                this.debugBuilder.delete(this.debugBuilder.lastIndexOf(", "), this.debugBuilder.length());
                this.debugBuilder.append(AsciiColors.RESET).append(")");
            } else this.debugBuilder.delete(this.debugBuilder.lastIndexOf("("), this.debugBuilder.length());
        }

        if (CalecheCore.get().inDev()) {
            String from = WordUtils.capitalizeFully(this.getTable().replace("_", " ")).replace(" ", "");
            String query = this.debugBuilder.toString();
            Arrays.stream(query.split("\n")).forEach(line -> Logger.customDebug(from, "%s%s%s".formatted(AsciiColors.CYAN, line, AsciiColors.RESET)));
        }

        return null;
    }

    @Override
    public void setValue(int id, Object value) throws SQLException {
        this.setValue(id, value, true);
    }

    @Override
    public void setValue(int id, Object value, boolean debug) throws SQLException {
        if (debug) this.debugBuilder.append(AsciiColors.GREEN).append("[%d, %s]".formatted(id, value)).append(AsciiColors.RESET).append(", ");

        if (value instanceof String str) {
            statement.setString(id, str);
        } else {
            statement.setObject(id, value);
        }
    }

    @Override
    public void debugList(int from, int to, Object value) {
        String printableValue = value.toString();
        if (printableValue.length() > 25 && !CalecheCore.get().debugEnabled()) printableValue = "[.. debug mode to expand ..]";
        this.debugBuilder.append(AsciiColors.GREEN).append("[%d..%d, %s]".formatted(from, to, printableValue)).append(AsciiColors.RESET).append(", ");
    }
}
