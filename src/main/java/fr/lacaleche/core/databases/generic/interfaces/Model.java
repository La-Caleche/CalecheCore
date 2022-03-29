package fr.lacaleche.core.databases.generic.interfaces;

import fr.lacaleche.core.utils.Token;

public interface Model {

    public void save();

    public void insert();

    public Token cacheExpirationToken();

    public void setCacheExpirationToken(Token token);

    public void cancelExpiration();

    public void expireIn(long time);

    public void expireNow();

}
