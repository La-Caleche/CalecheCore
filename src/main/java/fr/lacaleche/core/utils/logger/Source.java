package fr.lacaleche.core.utils.logger;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import fr.lacaleche.core.Core;

public class Source {

    private final String at;

    public Source(String at) {
        this.at = at;
    }

    public static Source at(String at) {
        return new Source(at);
    }

    public static Source searchPackage() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        for (int i = elems.length - 1; i >= 0; i--) {
            if (elems[i].getClassName().startsWith("fr.lacaleche.")) {
                return new Source(Iterables.get(Splitter.on('.').split(elems[i].getClassName()), 2));
            }
        }
        return new Source(Core.get().conf().getAppName());
    }

    public static Source searchFullPackage() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        for (int i = elems.length - 1; i >= 0; i--) {
            if (elems[i].getClassName().startsWith("fr.lacaleche.")) {
                return new Source(elems[i].getClassName());
            }
        }
        return new Source(Core.get().conf().getAppName());
    }

    public static Source searchClass() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        for (int i = elems.length - 1; i >= 0; i--) {
            if (elems[i].getClassName().startsWith("fr.lacaleche.")) {
                return new Source(Iterables.get(Splitter.on('.').split(elems[i].getClassName()), 2));
            }
        }
        return new Source(Core.get().conf().getAppName());
    }

    public String get() {
        return at;
    }

}
