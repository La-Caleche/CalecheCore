package fr.lacaleche.core.settings;

/**
 * What every server reads in {@code caleche.yml}. The file can hold more: what nobody reads is ignored.
 *
 * @param appName what the server is, for the others: {@code build}, {@code lobby}
 * @param host    the unique name of this server, under which its options and its warps are kept
 * @param dev     true on a developer's computer
 * @param sql     null for a server without a database
 * @param redis   null for a server that does not talk to the others
 */
public record CalecheSettings(String appName, String host, boolean dev, SqlSettings sql, RedisSettings redis) {

    public static CalecheSettings read(SettingsReader reader) {
        return new CalecheSettings(
                reader.requiredText("appName", "build"),
                reader.requiredText("host", "build-1"),
                reader.flag("dev", false),
                reader.section("sql", SqlSettings::read),
                reader.section("redis", RedisSettings::read)
        );
    }
}
