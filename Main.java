import org.json.*;
import java.nio.file.*;
import java.util.*;
import java.math.BigInteger;

public class Main {

    static BigInteger decode(String value, int base) {
        return new BigInteger(value, base);
    }

    // Helper class to handle rational numbers exactly
    static class Fraction {
        BigInteger num, den;

        Fraction(BigInteger num, BigInteger den) {
            if (den.signum() == 0) throw new ArithmeticException("Division by zero");
            if (den.signum() < 0) { // Keep denominator positive
                num = num.negate();
                den = den.negate();
            }
            BigInteger g = num.gcd(den);
            this.num = num.divide(g);
            this.den = den.divide(g);
        }

        Fraction add(Fraction other) {
            return new Fraction(
                this.num.multiply(other.den).add(other.num.multiply(this.den)),
                this.den.multiply(other.den)
            );
        }

        Fraction multiply(Fraction other) {
            return new Fraction(
                this.num.multiply(other.num),
                this.den.multiply(other.den)
            );
        }

        Fraction divide(Fraction other) {
            return new Fraction(
                this.num.multiply(other.den),
                this.den.multiply(other.num)
            );
        }
    }

    static Fraction lagrangeConstant(List<BigInteger> xs, List<BigInteger> ys, int k) {
        Fraction result = new Fraction(BigInteger.ZERO, BigInteger.ONE);

        for (int i = 0; i < k; i++) {
            Fraction term = new Fraction(ys.get(i), BigInteger.ONE);
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    term = term.multiply(
                        new Fraction(xs.get(j).negate(), xs.get(i).subtract(xs.get(j)))
                    );
                }
            }
            result = result.add(term);
        }

        return result;
    }

    public static void main(String[] args) throws Exception {
        // Read JSON file (adjust path as needed)
        String jsonText = Files.readString(Paths.get("input.json"));
        JSONObject obj = new JSONObject(jsonText);

        JSONObject keysObj = obj.getJSONObject("keys");
        int n = keysObj.getInt("n");
        int k = keysObj.getInt("k");

        List<BigInteger> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (String key : obj.keySet()) {
            if (key.equals("keys")) continue;
            BigInteger x = new BigInteger(key);
            JSONObject point = obj.getJSONObject(key);
            int base = Integer.parseInt(point.getString("base"));
            String val = point.getString("value");
            BigInteger y = decode(val, base);

            xs.add(x);
            ys.add(y);

            if (xs.size() == k) break;
        }

        Fraction constant = lagrangeConstant(xs, ys, k);

        if (constant.den.equals(BigInteger.ONE)) {
            System.out.println(constant.num); // Exact integer
        } else {
            System.out.println(constant.num + "/" + constant.den + " ≈ " +
                               constant.num.doubleValue() / constant.den.doubleValue());
        }
    }
}
