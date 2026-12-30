package fr.lacaleche.core.redis.example;

import fr.lacaleche.core.serial.type.SerialName;

@SerialName("fr.lacaleche.core.redis.example.WarpPlace")
public record WarpPlace(String world, int x, int y, int z) {
}
