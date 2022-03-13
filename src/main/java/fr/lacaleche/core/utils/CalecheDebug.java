package fr.lacaleche.core.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

public class CalecheDebug {

    public static String here() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        return "%s:%s:%d".formatted(shortPackage((elems[2].getClassName())), elems[2].getMethodName(), elems[2].getLineNumber());
    }

    public static String getFrom() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        return "%s:%s:%d".formatted(shortPackage((elems[3].getClassName())), elems[3].getMethodName(), elems[3].getLineNumber());
    }

    public static void printStack() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        System.out.printf("Stack called at %s%n", new SimpleDateFormat().format(new Date()));
        for (int i = 2; i < elems.length - 1; i++) {
            StackTraceElement elem = elems[i];
            System.out.printf("\t\t%s:%s:%d%n", shortPackage((elem.getClassName())), elem.getMethodName(), elem.getLineNumber());
        }

    }

    public static String shortPackage(String value) {
        return value.replaceAll("\\B\\w+(\\.[a-z])","$1");
    }

}
