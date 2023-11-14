package fr.lacaleche.core.utils.commons.pairs;

public class Triple<L, M, R> implements ITriple<L, M, R> {

    private L left;
    private M middle;
    private R right;

    public Triple() {
    }

    public Triple(L left, M middle, R right) {
        this.left = left;
        this.middle = middle;
        this.right = right;
    }

    @Override
    public L getLeft() {
        return this.left;
    }

    @Override
    public M getMiddle() {
        return middle;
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
    public void setMiddle(M middle) {
        this.middle = middle;
    }

    @Override
    public void setRight(R right) {
        this.right = right;
    }

    @Override
    public void set(L left, M middle, R right) {
        this.left = left;
        this.middle = middle;
        this.right = right;
    }

    @Override
    public boolean equals(ITriple<L, M, R> triple) {
        return this.equals(triple.getLeft(), triple.getMiddle(), triple.getRight());
    }

    @Override
    public boolean equals(L left, M middle, R right) {
        return this.left.equals(left) && this.middle.equals(middle) && this.right.equals(right);
    }

    @Override
    public int hashCode() {
        return this.left.hashCode() + this.right.hashCode();
    }

    @Override
    public String toString() {
        return String.format("Triple(%s, %s, %s)", this.left, this.middle, this.right);
    }

}