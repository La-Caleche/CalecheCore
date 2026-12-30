package fr.lacaleche.core.settings;

/**
 * The section {@code redis} of {@code caleche.yml}: how the servers talk to each other.
 *
 * @param timeout     in milliseconds
 * @param pass        empty for a Redis without a password
 * @param database    the number of the Redis database
 * @param mainChannel the channel every server listens to
 */
public record RedisSettings(String ip, int port, int timeout, Secret pass, int database, String mainChannel) {

    public static RedisSettings read(SettingsReader reader) {
        return new RedisSettings(
                reader.text("ip", "localhost"),
                reader.number("port", 6379),
                reader.number("timeout", 300),
                reader.secret("pass"),
                reader.number("database", 0),
                reader.text("mainChannel", "nymbis")
        );
    }
}
