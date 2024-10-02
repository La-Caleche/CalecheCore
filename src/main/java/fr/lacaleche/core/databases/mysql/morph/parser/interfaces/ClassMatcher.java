package fr.lacaleche.core.databases.mysql.morph.parser.interfaces;

public interface ClassMatcher {

    <T> Class<? extends T> match(Class<? extends T> s);

    <T> ClassMatcher registerMatch(Class<? extends T> s, Class<? extends T> t);

}
