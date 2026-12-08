import java.util.ArrayList;
import java.util.List;

/**
 * شيفرة Affine - كلاس الخوارزمية فقط (بدون أي كود واجهة).
 *
 * التشفير : C = (a * P + b) mod 26
 * الفك    : P = a^-1 * (C - b) mod 26
 *
 * شرط المفتاح a: لازم يكون أولي مع 26 (1,3,5,7,9,11,15,17,19,21,23,25)،
 * وإلا ما يكون له معكوس ضربي ويستحيل الفك.
 */
public class AffineCipher {

    // عدد حروف الأبجدية الإنجليزية، نستخدمه في كل عمليات mod
    private static final int M = 26;

    /**
     * تتأكد إن المفتاح a صالح.
     * يكون صالح إذا القاسم المشترك الأكبر بينه وبين 26 يساوي 1.
     * أول شي نحوّل a لرقم بين 0 و25 عشان نتعامل مع الأرقام السالبة.
     */
    public static boolean isValidA(int a) {
        return gcd(((a % M) + M) % M, M) == 1;
    }

    /**
     * تحسب القاسم المشترك الأكبر لرقمين (خوارزمية إقليدس).
     * تنادي نفسها: إذا y صفر ترجع x، وإلا تعيد الحساب بـ (y, باقي x÷y).
     */
    private static int gcd(int x, int y) {
        return y == 0 ? x : gcd(y, x % y);
    }

    /**
     * mod تشتغل صح مع الأرقام السالبة.
     * في جافا (-5 % 26) تطلع -5، ونحن نبي نتيجة بين 0 و25،
     * فنضيف 26 ثم نأخذ الباقي مرة ثانية: (-5 + 26) % 26 = 21.
     */
    private static int mod(int x) {
        return ((x % M) + M) % M;
    }

    /**
     * المعكوس الضربي لـ a بنظام mod 26.
     * هو الرقم x اللي يحقق: (a * x) mod 26 = 1.
     * نجرب x من 1 إلى 25 وأول رقم يحقق الشرط نرجعه.
     * مثال: معكوس 5 هو 21 لأن 5*21 = 105 و 105 mod 26 = 1.
     */
    public static int modInverse(int a) {
        a = mod(a);
        for (int x = 1; x < M; x++) {
            if ((a * x) % M == 1) return x;
        }
        // وصلنا هنا يعني ما فيه معكوس (a غير صالح)
        throw new IllegalArgumentException(
            "a = " + a + " has no inverse mod 26. Choose a from: 1,3,5,7,9,11,15,17,19,21,23,25");
    }

    /**
     * حارس: يوقف البرنامج برسالة خطأ إذا a غير صالح.
     * ننادي عليه في بداية encrypt وdecrypt وsteps قبل أي حساب.
     */
    private static void check(int a) {
        if (!isValidA(a)) {
            throw new IllegalArgumentException(
                "Invalid a = " + a + ". It must be coprime with 26: 1,3,5,7,9,11,15,17,19,21,23,25");
        }
    }

    /**
     * تشفير النص.
     * لكل حرف إنجليزي: نحوله لرقم P، نطبق C = (a*P + b) mod 26، ونرجعه حرف.
     * أي رمز ثاني (مسافة، رقم، حرف عربي...) نتركه كما هو.
     */
    public static String encrypt(String text, int a, int b) {
        check(a);                                    // نتأكد إن المفتاح صالح
        StringBuilder sb = new StringBuilder();      // نبني فيه النص المشفر
        for (char c : text.toCharArray()) {          // نمر على كل حرف في النص
            if (isEnglishLetter(c)) {
                // نحدد الأساس: 'A' للحرف الكبير و 'a' للصغير (عشان نحافظ على حالة الحرف)
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int p = c - base;                    // رقم الحرف من 0 إلى 25 (A=0 ... Z=25)
                // نطبق المعادلة ثم نرجع الرقم لحرف بإضافة الأساس
                sb.append((char) (mod(a * p + b) + base));
            } else {
                sb.append(c);                        // رمز غير إنجليزي: ننسخه بدون تغيير
            }
        }
        return sb.toString();
    }

    /**
     * فك التشفير.
     * نفس فكرة التشفير لكن بالمعادلة العكسية: P = a^-1 * (C - b) mod 26.
     * لازم نحسب المعكوس a^-1 أول شي.
     */
    public static String decrypt(String text, int a, int b) {
        check(a);                                    // نتأكد إن المفتاح صالح
        int inv = modInverse(a);                     // المعكوس الضربي لـ a
        StringBuilder sb = new StringBuilder();      // نبني فيه النص الأصلي
        for (char c : text.toCharArray()) {
            if (isEnglishLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int y = c - base;                    // رقم الحرف المشفر
                // (y - b) ممكن يكون سالب، وmod عندنا تعالج هذي الحالة
                sb.append((char) (mod(inv * (y - b)) + base));
            } else {
                sb.append(c);                        // رمز غير إنجليزي: ننسخه كما هو
            }
        }
        return sb.toString();
    }

    /**
     * جدول الخطوات اللي تعرضه الواجهة.
     * كل صف فيه 4 خانات: {الحرف, رقمه, نص الحساب, الحرف الناتج}.
     * encrypt = true للتشفير، و false للفك.
     */
    public static List<String[]> steps(String text, int a, int b, boolean encrypt) {
        check(a);
        int inv = modInverse(a);
        List<String[]> rows = new ArrayList<>();
        for (char c : text.toCharArray()) {
            if (!isEnglishLetter(c)) continue;       // الرموز ما تحتاج صف في الجدول
            char base = Character.isUpperCase(c) ? 'A' : 'a';
            int x = c - base;                        // رقم الحرف
            int r;                                   // الرقم الناتج بعد mod
            String calc;                             // نص الحساب اللي يظهر في الجدول
            if (encrypt) {
                int raw = a * x + b;                 // القيمة قبل mod
                r = mod(raw);
                calc = a + "*" + x + " + " + b + " = " + raw + "  ->  " + raw + " mod 26 = " + r;
            } else {
                int raw = inv * (x - b);             // القيمة قبل mod (ممكن تكون سالبة)
                r = mod(raw);
                calc = inv + "*(" + x + " - " + b + ") = " + raw + "  ->  " + raw + " mod 26 = " + r;
            }
            rows.add(new String[] {String.valueOf(c), String.valueOf(x), calc,
                                   String.valueOf((char) (r + base))});
        }
        return rows;
    }

    /** هل الرمز حرف إنجليزي (A-Z أو a-z)؟ هذي اللي تمنع تشفير العربي والأرقام. */
    private static boolean isEnglishLetter(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }
}
