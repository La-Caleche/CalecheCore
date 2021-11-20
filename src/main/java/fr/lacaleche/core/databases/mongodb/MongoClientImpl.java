package fr.lacaleche.core.databases.mongodb;

import com.mongodb.client.*;
import org.bson.Document;

public class MongoClientImpl {

    private MongoClient client;
    private MongoCollection mongoCollection;

    public MongoClientImpl(String collection) {
        client = MongoDBManager.createConnection();
        mongoCollection = client.getDatabase(MongoDBManager.DATABASE).getCollection(collection);
    }

    public MongoCursor find(Document query) {
        FindIterable<Document> result = mongoCollection.find(query);
        this.close();
        return result.cursor();
    }

    public Document findOne(Document query) {
        FindIterable<Document> result = mongoCollection.find(query);
        MongoCursor<Document> doc = result.cursor();

        Document res = null;
        if (doc.hasNext()) {
            res = doc.next();
        }
        this.close();
        return res;
    }

    public void insert(Document insert) {
        mongoCollection.insertOne(insert);
        this.close();
    }

    public void update(Document query, Document update) {
        mongoCollection.updateMany(query, update);
        this.close();
    }

    public void delete(Document query) {
        mongoCollection.deleteMany(query);
        this.close();
    }


    private void close() {
        client.close();
    }

}
