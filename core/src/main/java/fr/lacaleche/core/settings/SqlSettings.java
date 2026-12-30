package fr.lacaleche.core.settings;

/** The section {@code sql} of {@code caleche.yml}: where the MySQL database is. */
public record SqlSettings(String host, int port, String database, String username, Secret password) {

    public static SqlSettings read(SettingsReader reader) {
        return new SqlSettings(
                reader.requiredText("host", "localhost"),
                reader.number("port", 3306),
                reader.requiredText("database", "caleche"),
                reader.requiredText("username", "caleche"),
                reader.secret("password")
        );
    }
}
