package fr.lacaleche.core.databases.mongodb;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoDriverInformation;
import com.mongodb.client.MongoClient;
import com.mongodb.client.internal.MongoClientImpl;
import com.mongodb.connection.ClusterConnectionMode;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.mapping.MapperOptions;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.jyaml.Config;
import org.bson.UuidRepresentation;

import java.util.concurrent.TimeUnit;

public class MongoDatabaseImpl implements MongoDatabase {

    private static MongoDatabaseImpl instance = null;
    private MongoClient client;
    private MongoClientSettings.Builder settings;
    private Datastore datastore;

    public MongoDatabaseImpl() {
        instance = this;
        CalecheCore core = CalecheCore.get();
        Config config = core.getConfig();
        this.settings = MongoClientSettings.builder();
        this.settings.applyConnectionString(new ConnectionString("mongodb://%s:%s@%s:%s".formatted(config.get("mongodb.username"), config.get("mongodb.password"), config.get("mongodb.host"), config.get("mongodb.port"))));
        this.settings.applicationName(core.getAppName());
        this.settings.uuidRepresentation(UuidRepresentation.STANDARD);
        this.settings.applyToClusterSettings(builder -> builder.mode(ClusterConnectionMode.SINGLE));
        this.settings.applyToSocketSettings(builder -> builder.connectTimeout(10, TimeUnit.SECONDS).readTimeout(10, TimeUnit.SECONDS));
    }

    @Override
    public com.mongodb.client.MongoDatabase getDatabase() {
        return this.client.getDatabase(CalecheCore.get().getConfig().getString("mongodb.database"));
    }

    @Override
    public MongoClient getClient() {
        return client;
    }

    @Override
    public boolean openClient(ClassLoader classLoader) {
        if (this.client != null) return false;
        MapperOptions.Builder builder = MapperOptions.builder();
        builder.mapSubPackages(true);
        if (classLoader != null) builder.classLoader(classLoader);
        MapperOptions options = builder.build();

        this.client = new MongoClientImpl(this.settings.build(), MongoDriverInformation.builder().build());
        this.datastore = Morphia.createDatastore(this.client, this.getDatabase().getName(), options);
        this.datastore.ensureIndexes();

        return this.client != null;
    }

    @Override
    public Datastore getDatastore() {
        return datastore;
    }

    @Override
    public void closeClient() {
        if (this.client != null) {
            this.client.close();
        }
    }
}
