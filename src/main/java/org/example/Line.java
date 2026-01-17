package org.example;

public class Line {
    public double a;
    public double b;
    public double c;

    public Line(double a, double b, double c) {
        this.a = a;
        this.b = b;
        this.c = c;
    }

    public double[] getDirectionVector() {
        if (Math.abs(b) < 1e-9) {
            return new double[]{1.0, 0.0};
        }
        double ratio = a / b;
        return new double[]{ratio, 1.0};
    }
}