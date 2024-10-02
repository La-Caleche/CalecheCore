package fr.lacaleche.core.databases.mysql.morph.parser;

import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.ClassMatcher;

import java.util.HashMap;
import java.util.Map;

public class ClassMatcherImpl implements ClassMatcher {

    private final Map<Class<?>, Class<?>> classMap;

    public ClassMatcherImpl() {
        this.classMap = new HashMap<>();
    }

    @Override
    public <T> ClassMatcher registerMatch(Class<? extends T> s, Class<? extends T> t) {
        if (s == null || t == null) throw new IllegalArgumentException("Cannot register null classes");
        if (classMap.containsKey(s)) throw new IllegalArgumentException("Class " + s.getName() + " is already registered");

        classMap.put(s, t);
        return this;
    }

    @Override
    public <T> Class<? extends T> match(Class<? extends T> s) {
        if (s == null) throw new IllegalArgumentException("Cannot match null class");
        return (Class<T>) classMap.getOrDefault(s, s);
    }
}
