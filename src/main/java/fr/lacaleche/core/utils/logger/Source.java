package fr.lacaleche.core.utils.logger;

public class Source {

    private final String AT;

    public Source(String at) {
        this.AT = at;
    }

    public static Source at(String at) {
        return new Source(at);
    }

    public String get() {
        return AT;
    }

}
