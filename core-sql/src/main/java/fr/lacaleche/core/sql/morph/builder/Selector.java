package fr.lacaleche.core.sql.morph.builder;

/**
 * What a query reads or groups by: a column, or a text of SQL.
 *
 * @param alias null when it has none
 */
public record Selector(String value, String alias) {

    public Selector(String value) {
        this(value, null);
    }

    public Selector as(String alias) {
        return new Selector(this.value, alias);
    }

    public String toQuery() {
        return this.alias == null ? this.value : this.value + " AS " + this.alias;
    }
}
