# Affine Cipher (Java + Swing GUI)

A Java implementation of the **Affine cipher** with a graphical interface that shows, letter by letter, how the algorithm works.

## How it works

Each letter is converted to a number (A=0, B=1, ... Z=25) and transformed with a linear equation:

- Encryption: `C = (a * P + b) mod 26`
- Decryption: `P = a^-1 * (C - b) mod 26`

The key is the pair `(a, b)`. `a` must be coprime with 26 (`1, 3, 5, 7, 9, 11, 15, 17, 19, 21, 23, 25`), otherwise `a` has no modular inverse and decryption is impossible. `a^-1` is the number such that `a * a^-1 mod 26 = 1`.

### Example (a = 5, b = 8)

| P | x | 5x + 8 | mod 26 | C |
|---|---|--------|--------|---|
| H | 7 | 43 | 17 | R |
| E | 4 | 28 | 2 | C |
| L | 11 | 63 | 11 | L |
| L | 11 | 63 | 11 | L |
| O | 14 | 78 | 0 | A |

`HELLO` -> `RCLLA`

## Project structure

- `AffineCipher.java` - the algorithm only (`encrypt`, `decrypt`, `modInverse`, `steps`).
- `AffineGUI.java` - the Swing interface; it calls `AffineCipher` and displays the result and the step table.

## Run

Requires JDK installed. Put both files in the same folder:

```
javac *.java
java AffineGUI
```

## Notes

- Only English letters are encrypted; spaces, digits and symbols stay unchanged.
- Letter case is preserved.
- Weakness: only 12 x 26 = 312 possible keys, so it can be broken by brute force or frequency analysis.
