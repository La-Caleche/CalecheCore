package fr.lacaleche.core.utils;

import fr.lacaleche.core.utils.logger.Logger;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class CalecheDebug {

    private static Map<String, Long> millis = new HashMap<>();

    public static String here() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        return format(elems[2]);
    }

    public static String getFrom() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        return format(elems[3]);
    }

    public static void printStack() {
        Logger.customDebug("Stack called at %s",
                new SimpleDateFormat().format(LocalDateTime.now(ZoneId.systemDefault())));
        Arrays.stream(CalecheDebug.getStack()).forEach(System.out::println);
    }

    public static String[] getStack() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        String[] stack = new String[elems.length - 2];
        for (int i = 2; i < elems.length - 1; i++) {
            StackTraceElement elem = elems[i];
            stack[i - 2] = format(elem);
        }
        return stack;
    }

    public static String shortPackage(String value) {
        return value.replaceAll("\\B\\w+(\\.[a-z])", "$1");
    }

    private static String format(StackTraceElement elem) {
        return "%s:%s:%d".formatted(shortPackage(elem.getClassName()), elem.getMethodName(), elem.getLineNumber());
    }

    public static void startMillis(String name) {
        millis.put(name, System.currentTimeMillis());
    }

    public static void endMillis(String name) {
        Logger.customDebug("Time for %s: %dms", name, System.currentTimeMillis() - millis.get(name));
    }

}
