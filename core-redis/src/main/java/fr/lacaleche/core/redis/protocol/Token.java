package fr.lacaleche.core.redis.protocol;

import fr.lacaleche.core.serial.type.SerialName;

import java.security.SecureRandom;

/** What ties an answer to its request. */
@SerialName("fr.lacaleche.core.utils.Token")
public record Token(int size, String tokenValue) {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz123456789{[(!@$%&*<>/_-+=|)]}";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int SIZE = 64;

    public static Token random() {
        StringBuilder token = new StringBuilder(SIZE);
        for (int i = 0; i < SIZE; i++) {
            token.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return new Token(SIZE, token.toString());
    }
}
