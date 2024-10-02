package fr.lacaleche.core.utils.commons.pairs;

import java.util.Objects;

public class Pair<L, R> implements IPair<L, R> {

    private L left;
    private R right;

    public Pair() {
    }

    public Pair(L left, R right) {
        this.left = left;
        this.right = right;
    }

    public static <L, R> Pair<L, R> of(L left, R right) {
        return new Pair<>(left, right);
    }

    @Override
    public L getLeft() {
        return this.left;
    }

    @Override
    public R getRight() {
        return this.right;
    }

    @Override
    public void setLeft(L left) {
        this.left = left;
    }

    @Override
    public void setRight(R right) {
        this.right = right;
    }

    @Override
    public void set(L left, R right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;

        if (!(object instanceof IPair<?, ?> pair))
            return false;

        return Objects.equals(this.getLeft(), pair.getLeft()) &&
                Objects.equals(this.getRight(), pair.getRight());
    }

    @Override
    public boolean equals(L left, R right) {
        return this.left.equals(left) && this.right.equals(right);
    }

    @Override
    public int hashCode() {
        return this.left.hashCode() + this.right.hashCode();
    }

    @Override
    public String toString() {
        return String.format("Pair(%s, %s)", this.left, this.right);
    }

}
