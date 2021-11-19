package fr.lacaleche.core.utils.mysql;

import com.mysql.jdbc.PreparedStatement;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.mysql.interfaces.ISQLServer;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class SQLServer implements ISQLServer {
    
    @Override
    public boolean exist(String table, String where, String... args) {
        ResultSet set   = this.query("SELECT * FROM %s WHERE %s".formatted(table, where), args);
        boolean   exist = false;
        
        try {
            exist = set != null && set.next();
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
        
        close(set);
        
        return exist;
    }
    
    @Override
    public ResultSet get(String table, String where, String... args) {
        return this.query("SELECT * FROM %s WHERE %s".formatted(table, where), args);
    }
    
    @Override
    public ResultSet set(String table, String columns, String... args) {
        if (columns.split(",").length != args.length) return null;
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < args.length; i++) builder.append("?").append(i + 1 == args.length ? "" : ", ");
        return this.queryUpdate("INSERT INTO %s (%s) VALUES(%s)".formatted(table, columns, builder.toString()), args);
    }
    
    @Override
    public ResultSet delete(String table, String where, String... args) {
        return this.queryUpdate("DELETE FROM %s WHERE %s".formatted(table, where), args);
    }
    
    @Override
    public ResultSet selectAll(String table) {
        return this.query("SELECT * FROM %s".formatted(table));
    }
    
    @Override
    public ResultSet query(String query, String... args) {
        try {
            PreparedStatement statement = SQLManager.newTransact(query, SQLManager.connection);
            for (int i = 0; i < args.length; i++) statement.setString(i + 1, args[i]);
            return statement.executeQuery();
        } catch (Exception exception) {
            SentryAPIImpl.getInstance().captureException(exception);
        }
        return null;
    }
    
    @Override
    public ResultSet queryUpdate(String query, String... args) {
        try {
            PreparedStatement statement = SQLManager.newTransact(query, SQLManager.connection, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++)
                 statement.setString(i + 1, args[i]);
            statement.executeUpdate();
            
            return statement.getGeneratedKeys();
        } catch (Exception exception) {
            SentryAPIImpl.getInstance().captureException(exception);
        }
        return null;
    }
    
    @Override
    public void close(PreparedStatement statement) {
        if (statement != null)
            SQLManager.closePreparedStatement(statement);
    }
    
    @Override
    public void close(ResultSet set) {
        if (set != null) {
            try {
                if (set.getStatement() != null && set.getStatement() instanceof PreparedStatement preparedStatement)
                    this.close(preparedStatement);
            } catch (SQLException throwables) {
                SentryAPIImpl.getInstance().captureException(throwables);
            }
            SQLManager.closeResultSet(set);
        }
    }
    
    @Override
    public void close(PreparedStatement statement, ResultSet set) {
        this.close(statement);
        this.close(set);
    }

}
