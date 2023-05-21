package fr.lacaleche.core.utils.logger;

import fr.lacaleche.core.Core;

public class Source {

    private final String AT;

    public Source(String at) {
        this.AT = at;
    }

    public static Source at(String at) {
        return new Source(at);
    }

    public static Source searchPackage() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        for (int i = elems.length - 1; i >= 0; i--) {
            if (elems[i].getClassName().startsWith("fr.lacaleche.")) {
                return new Source(elems[i].getClassName().split("\\.")[2]);
            }
        }
        return new Source(Core.get().getAppName());
    }

    public static Source searchFullPackage() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        for (int i = elems.length - 1; i >= 0; i--) {
            if (elems[i].getClassName().startsWith("fr.lacaleche.")) {
                return new Source(elems[i].getClassName());
            }
        }
        return new Source(Core.get().getAppName());
    }


    public static Source searchClass() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        for (int i = elems.length - 1; i >= 0; i--) {
            if (elems[i].getClassName().startsWith("fr.lacaleche.")) {
                return new Source(elems[i].getClassName().split("\\.")[elems[i].getClassName().split("\\.").length - 1]);
            }
        }
        return new Source(Core.get().getAppName());
    }

    public String get() {
        return AT;
    }

}
