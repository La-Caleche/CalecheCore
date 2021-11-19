package fr.lacaleche.core.mysql;

import fr.lacaleche.core.CalecheCore;

import java.sql.ResultSet;
import java.util.UUID;

public class GlobalSQL extends SQLServer {

    /**
     * Vestige Aldostra
     * */
    /*public Client getClient(UUID uuid) {
        return this.getClient(uuid, false);
    }

    public Client getClient(UUID uuid, boolean recursed) {
        if (!exist("global_users", "uuid = ?", uuid.toString()))
            return recursed ? null : this.createClient(uuid);
        Client client = null;

        try {
            ResultSet set = get("global_users", "uuid = ?", uuid.toString());

            if (set.next())
                client = new AldostraClient(set.getInt("id_mc_user"), uuid);

            close(set);
        } catch (Exception exception) {
            CalecheCore.get().getSentry().captureException(exception);
        }
        return client;
    }

    public Client createClient(UUID uuid) {
        if (exist("global_users", "uuid = ?", uuid.toString()))
            return getClient(uuid);

        try {
            close(set("global_users", "uuid", uuid.toString()));
        } catch (Exception exception) {
            CalecheCore.get().getSentry().captureException(exception);
        }
        return getClient(uuid, true);
    }

    public Client getClient(int id) {
        if (!exist("global_users", "id_mc_user = ?", "%d".formatted(id)))
            return null;
        Client client = null;

        try {
            ResultSet set = get("global_users", "id_mc_user = ?", "%d".formatted(id));
            if (set.next()) client = CalecheCore.get().getClient(UUID.fromString(set.getString("uuid")));
            close(set);
        } catch (Exception exception) {
            CalecheCore.get().getSentry().captureException(exception);
        }

        return client;
    }*/
    
}
