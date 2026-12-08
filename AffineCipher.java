import java.util.ArrayList;
import java.util.List;

/**
 * Affine Cipher - algorithm class only (no GUI code here).
 *
 * Encryption : C = (a * P + b) mod 26
 * Decryption : P = a^-1 * (C - b) mod 26
 *
 * a must be coprime with 26 (1,3,5,7,9,11,15,17,19,21,23,25),
 * otherwise a has no modular inverse and decryption is impossible.
 */
public class AffineCipher {

    private static final int M = 26;

    /** Check that a is valid (gcd(a, 26) = 1). */
    public static boolean isValidA(int a) {
        return gcd(((a % M) + M) % M, M) == 1;
    }

    private static int gcd(int x, int y) {
        return y == 0 ? x : gcd(y, x % y);
    }

    private static int mod(int x) {
        return ((x % M) + M) % M;
    }

    /** Modular inverse of a mod 26 (the number x such that a*x mod 26 = 1). */
    public static int modInverse(int a) {
        a = mod(a);
        for (int x = 1; x < M; x++) {
            if ((a * x) % M == 1) return x;
        }
        throw new IllegalArgumentException(
            "a = " + a + " has no inverse mod 26. Choose a from: 1,3,5,7,9,11,15,17,19,21,23,25");
    }

    private static void check(int a) {
        if (!isValidA(a)) {
            throw new IllegalArgumentException(
                "Invalid a = " + a + ". It must be coprime with 26: 1,3,5,7,9,11,15,17,19,21,23,25");
        }
    }

    public static String encrypt(String text, int a, int b) {
        check(a);
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (isEnglishLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int p = c - base;
                sb.append((char) (mod(a * p + b) + base));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String decrypt(String text, int a, int b) {
        check(a);
        int inv = modInverse(a);
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (isEnglishLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int y = c - base;
                sb.append((char) (mod(inv * (y - b)) + base));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Step-by-step table used by the GUI.
     * Each row: {letter, P, calculation, result letter}.
     */
    public static List<String[]> steps(String text, int a, int b, boolean encrypt) {
        check(a);
        int inv = modInverse(a);
        List<String[]> rows = new ArrayList<>();
        for (char c : text.toCharArray()) {
            if (!isEnglishLetter(c)) continue;
            char base = Character.isUpperCase(c) ? 'A' : 'a';
            int x = c - base;
            int r;
            String calc;
            if (encrypt) {
                int raw = a * x + b;
                r = mod(raw);
                calc = a + "*" + x + " + " + b + " = " + raw + "  ->  " + raw + " mod 26 = " + r;
            } else {
                int raw = inv * (x - b);
                r = mod(raw);
                calc = inv + "*(" + x + " - " + b + ") = " + raw + "  ->  " + raw + " mod 26 = " + r;
            }
            rows.add(new String[] {String.valueOf(c), String.valueOf(x), calc,
                                   String.valueOf((char) (r + base))});
        }
        return rows;
    }

    private static boolean isEnglishLetter(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }
}
