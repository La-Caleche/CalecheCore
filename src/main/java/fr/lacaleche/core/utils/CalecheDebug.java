package fr.lacaleche.core.utils;

import fr.lacaleche.core.utils.logger.Logger;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class CalecheDebug {

    private static Map<String, Long> millis = new HashMap<>();

    public static String here() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        return "%s:%s:%d".formatted(shortPackage((elems[2].getClassName())), elems[2].getMethodName(), elems[2].getLineNumber());
    }

    public static String getFrom() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        return "%s:%s:%d".formatted(shortPackage((elems[3].getClassName())), elems[3].getMethodName(), elems[3].getLineNumber());
    }

    public static void printStack() {
        Logger.customDebug("Stack called at %s", new SimpleDateFormat().format(new Date()));
        Arrays.stream(CalecheDebug.getStack()).forEach(System.out::println);
    }

    public static String[] getStack() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        String[] stack = new String[elems.length - 2];
        for (int i = 2; i < elems.length - 1; i++) {
            StackTraceElement elem = elems[i];
            stack[i - 2] = "%s:%s:%d".formatted(shortPackage((elem.getClassName())), elem.getMethodName(), elem.getLineNumber());
        }
        return stack;
    }

    public static String shortPackage(String value) {
        return value.replaceAll("\\B\\w+(\\.[a-z])","$1");
    }

    public static void startMillis(String name) {
        millis.put(name, System.currentTimeMillis());
    }

    public static void endMillis(String name) {
        Logger.customDebug("Time for %s: %dms", name, System.currentTimeMillis() - millis.get(name));
    }

}
