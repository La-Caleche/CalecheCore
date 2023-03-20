package fr.lacaleche.core.utils.commons.pairs;

public interface IPair<L, R> {

    L getLeft();

    R getRight();

    void setLeft(L left);

    void setRight(R right);

    void set(L left, R right);

    boolean equals(IPair<L, R> pair);

    boolean equals(L left, R right);

    int hashCode();

    String toString();

}
