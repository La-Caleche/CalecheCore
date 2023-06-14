package fr.lacaleche.core.utils.commons.pairs;

public interface ITriple<L, M, R> {

    L getLeft();

    M getMiddle();

    R getRight();

    void setLeft(L left);

    void setMiddle(M middle);

    void setRight(R right);

    void set(L left, M middle, R right);

    boolean equals(ITriple<L, M, R> triple);

    boolean equals(L left, M middle, R right);

    int hashCode();

    String toString();


}
