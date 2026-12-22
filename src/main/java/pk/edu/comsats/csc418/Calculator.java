package pk.edu.comsats.csc418;

public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    // Personal formula for registration number ending in 044:
    // K = (44 % 9) + 2 = 10, C = 44 % 13 = 5
    public int score(int x) {
        int k = 10;
        int c = 5;
        return x * k + c;
    }
}
