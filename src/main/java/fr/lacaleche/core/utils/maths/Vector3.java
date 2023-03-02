package fr.lacaleche.core.utils.maths;

public class Vector3 {

    private double x;
    private double y;
    private double z;

    public Vector3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3() {
        this(0, 0, 0);
    }

    public Vector3(Vector3 vector) {
        this(vector.x, vector.y, vector.z);
    }

    public Vector3 add(Vector3 vector) {
        return new Vector3(x + vector.x, y + vector.y, z + vector.z);
    }

    public Vector3 add(double x, double y, double z) {
        return new Vector3(this.x + x, this.y + y, this.z + z);
    }

    public Vector3 subtract(Vector3 vector) {
        return new Vector3(x - vector.x, y - vector.y, z - vector.z);
    }

    public Vector3 subtract(double x, double y, double z) {
        return new Vector3(this.x - x, this.y - y, this.z - z);
    }

    public Vector3 multiply(Vector3 vector) {
        return new Vector3(x * vector.x, y * vector.y, z * vector.z);
    }

    public Vector3 multiply(double x, double y, double z) {
        return new Vector3(this.x * x, this.y * y, this.z * z);
    }

    public Vector3 multiply(double scalar) {
        return new Vector3(x * scalar, y * scalar, z * scalar);
    }

    public Vector3 divide(Vector3 vector) {
        return new Vector3(x / vector.x, y / vector.y, z / vector.z);
    }

    public Vector3 divide(double x, double y, double z) {
        return new Vector3(this.x / x, this.y / y, this.z / z);
    }

    public Vector3 divide(double scalar) {
        return new Vector3(x / scalar, y / scalar, z / scalar);
    }

    public Vector3 normalize() {
        double length = length();
        return new Vector3(x / length, y / length, z / length);
    }

    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public double dot(Vector3 vector) {
        return x * vector.x + y * vector.y + z * vector.z;
    }

    public Vector3 cross(Vector3 vector) {
        return new Vector3(y * vector.z - z * vector.y, z * vector.x - x * vector.z, x * vector.y - y * vector.x);
    }

    public Vector3 rotate(Vector3 axis, double angle) {
        double sinAngle = Math.sin(-angle);
        double cosAngle = Math.cos(-angle);

        return this.cross(axis.multiply(sinAngle)).add( //Rotation on local X
                (this.multiply(cosAngle)).add( //Rotation on local Z
                        axis.multiply(this.dot(axis.multiply(1 - cosAngle))))); //Rotation on local Y
    }

    public Vector3 lerp(Vector3 dest, double lerpFactor) {
        return dest.subtract(this).multiply(lerpFactor).add(this);
    }

    public Vector3 lerp(Vector3 dest, Vector3 lerpFactor) {
        return dest.subtract(this).multiply(lerpFactor).add(this);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public double[] toArray() {
        return new double[] {x, y, z};
    }

    public float[] toFloatArray() {
        return new float[] {(float) x, (float) y, (float) z};
    }

    public int[] toIntArray() {
        return new int[] {(int) x, (int) y, (int) z};
    }

    @Override
    public String toString() {
        return "Vector3{" +
                "x=" + x +
                ", y=" + y +
                ", z=" + z +
                '}';
    }
}
