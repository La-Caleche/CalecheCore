package fr.lacaleche.core.utils;

import fr.lacaleche.core.utils.seripet.annotations.Serializer;

import java.util.Objects;
import java.util.Random;

@Serializer(variables = {"size", "tokenValue"})
public class Token {

    private final int size;
    private final String tokenValue;

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz123456789";
    private static final String SPECIALS = "{[(!@$%&*<>/_-+=|)]}";

    public Token() {
        this(16, true);
    }

    public Token(String token) {
        this(token, token.length());
    }

    public Token(int size) {
        this(size, true);
    }

    public Token(String tokenValue, int size) throws IllegalArgumentException {
        if (tokenValue.length() != size) throw new IllegalArgumentException(String.format("Given size is not the same as token size. (%d != %d)", size, tokenValue.length()));
        this.tokenValue = tokenValue;
        this.size = size;
    }
    
    public Token(boolean specials) {
        this(16, specials);
    }
    
    public Token(int size, boolean specials) {
        this(randomToken(size, specials), size);
    }

    public static String randomToken(int size, boolean specials) {
        StringBuilder builder = new StringBuilder();
        Random random = new Random();
        String toUse = CHARS + (specials ? SPECIALS : "");
        for (int i = 0; i < size; i++) {
            builder.append(toUse.charAt(random.nextInt(toUse.length())));
        }
        return builder.toString();
    }

    @Override
    public String toString() {
        return getToken();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o instanceof Token _token) return size == _token.size &&
                Objects.equals(tokenValue, _token.tokenValue);
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(size, tokenValue);
    }

    public String getToken() {
        return tokenValue;
    }

    public int getSize() {
        return size;
    }
}
