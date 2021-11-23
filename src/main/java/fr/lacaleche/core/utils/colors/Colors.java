package fr.lacaleche.core.utils.colors;

import fr.lacaleche.core.utils.colors.enums.AldostraColor;

import static fr.lacaleche.core.utils.colors.enums.AldostraColor.*;

public class Colors {

    public static final String
            black = c(BLACK),
            darkBlue = c(DARK_BLUE),
            darkGreen = c(DARK_GREEN),
            darkAqua = c(DARK_AQUA),
            darkRed = c(DARK_RED),
            darkPurple = c(DARK_PURPLE),
            gold = c(GOLD),
            gray = c(GRAY),
            darkGray = c(DARK_GRAY),
            blue = c(BLUE),
            green = c(GREEN),
            aqua = c(AQUA),
            red = c(RED),
            lightPurple = c(LIGHT_PURPLE),
            yellow = c(YELLOW),
            white = c(WHITE),
            magic = c(MAGIC),
            bold = c(BOLD),
            strike = c(STRIKETHROUGH),
            underline = c(UNDERLINE),
            italic = c(ITALIC),
            reset = c(RESET);

    private static String c(AldostraColor color) {
        return color.toString();
    }

}
