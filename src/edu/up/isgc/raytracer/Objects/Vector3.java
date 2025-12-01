package edu.up.isgc.raytracer.Objects;

import java.util.Objects;

/**
 * Represents a 3D vector in Euclidean space and provides utility methods
 * for common vector operations such as dot product, cross product,
 * normalization, and vector arithmetic.
 */
public class Vector3 {
    public double x, y, z;
    private static final double EPSILON = 1e-10;

    /**
     * Constructs a vector with given x, y, and z components.
     *
     * @param x X component
     * @param y Y component
     * @param z Z component
     */
    public Vector3(double x, double y, double z) {
        setX(x);
        setY(y);
        setZ(z);
    }

    /**
     * Returns the dot product of two vectors.
     */
    public static double dotProduct(Vector3 u, Vector3 v) {
        return u.x * v.x + u.y * v.y + u.z * v.z;
    }

    /**
     * Returns the cross product of two vectors.
     */
    public static Vector3 crossProduct(Vector3 u, Vector3 v) {
        double x = u.y * v.z - u.z * v.y;
        double y = u.z * v.x - u.x * v.z;
        double z = u.x * v.y - u.y * v.x;
        return new Vector3(x, y, z);
    }

    /**
     * Returns the sum of two vectors.
     */
    public static Vector3 sumVector(Vector3 u, Vector3 v) {
        return new Vector3(u.x + v.x, u.y + v.y, u.z + v.z);
    }

    /**
     * Returns the result of summing this vector with specified components.
     */
    public Vector3 sumVector(double x1, double y1, double z1) {
        return new Vector3(x + x1, y + y1, z + z1);
    }

    /**
     * Returns the component-wise multiplication of two vectors.
     */
    public static Vector3 multiply(Vector3 u, Vector3 v) {
        return new Vector3(u.x * v.x, u.y * v.y, u.z * v.z);
    }

    /**
     * Returns the result of subtracting vector v from vector u.
     */
    public static Vector3 substractVector(Vector3 u, Vector3 v) {
        return new Vector3(u.x - v.x, u.y - v.y, u.z - v.z);
    }

    /**
     * Returns a new vector scaled by a scalar.
     */
    public static Vector3 scalarMultiplication(Vector3 u, double scalar) {
        return new Vector3(u.x * scalar, u.y * scalar, u.z * scalar);
    }

    /**
     * Returns a normalized version of this vector.
     */
    public Vector3 normalize() {
        double mag = magnitude();
        if (mag == 0) return new Vector3(0, 0, 0);
        return new Vector3(x / mag, y / mag, z / mag);
    }

    /**
     * Returns the magnitude (length) of the vector.
     */
    public double magnitude() {
        return Math.sqrt(x * x + y * y + z * z);
    }

    /**
     * Returns a copy of this vector.
     */
    public Vector3 clone() {
        return new Vector3(x, y, z);
    }

    @Override
    public String toString() {
        return String.format("Vector3 (%f, %f, %f)", x, y, z);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != this.getClass()) return false;
        Vector3 other = (Vector3) obj;
        return Math.abs(x - other.x) < EPSILON &&
               Math.abs(y - other.y) < EPSILON &&
               Math.abs(z - other.z) < EPSILON;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            Math.round(x * 1e6),
            Math.round(y * 1e6),
            Math.round(z * 1e6)
        );
    }

    /** Predefined constant for forward direction (0, 0, 1). */
    public static final Vector3 FORWARD = new Vector3(0, 0, 1);

    /** Predefined constant for zero vector (0, 0, 0). */
    public static final Vector3 ZERO = new Vector3(0, 0, 0);

    /**
     * Returns the component-wise minimum between two vectors.
     */
    public static Vector3 minVector(Vector3 u, Vector3 v) {
        return new Vector3(
            Math.min(u.x, v.x),
            Math.min(u.y, v.y),
            Math.min(u.z, v.z));
    }

    public static Vector3 invVector(Vector3 v){
        return new Vector3(
            1/v.getX(), 1/v.getY(), 1/v.getZ()
        );
    }

    /**
     * Returns the component-wise maximum between two vectors.
     */
    public static Vector3 maxVector(Vector3 u, Vector3 v) {
        return new Vector3(
            Math.max(u.x, v.x),
            Math.max(u.y, v.y),
            Math.max(u.z, v.z));
    }

    /**
     * Returns the component by axis index: 0 = x, 1 = y, 2 = z.
     *
     * @param axis Axis index (0, 1, or 2)
     * @return The component value, or 0 for invalid index
     */
    public double get(int axis) {
        switch (axis) {
            case 0: return x;
            case 1: return y;
            case 2: return z;
            default: return 0;
        }
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }
}
