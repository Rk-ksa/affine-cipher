import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * كلاس الواجهة فقط. ما فيه أي حساب تشفير:
 * ينادي AffineCipher ويعرض النتائج وجدول الخطوات.
 */
public class AffineGUI extends JFrame {

    // مربع إدخال النص (4 أسطر × 30 عمود)
    private final JTextArea inputArea = new JTextArea(4, 30);
    // مربع النتيجة (للعرض فقط)
    private final JTextArea outputArea = new JTextArea(4, 30);
    // قائمة منسدلة بقيم a الصالحة فقط، فالمستخدم ما يقدر يختار a غلط
    private final JComboBox<Integer> aBox = new JComboBox<>(
        new Integer[] {1, 3, 5, 7, 9, 11, 15, 17, 19, 21, 23, 25});
    // عداد للمفتاح b: القيمة الابتدائية 8، من 0 إلى 25، يزيد 1
    private final JSpinner bSpinner = new JSpinner(new SpinnerNumberModel(8, 0, 25, 1));
    // سطر يعرض المعادلة المستخدمة
    private final JLabel infoLabel = new JLabel(" ");
    // بيانات جدول الخطوات: أربعة أعمدة
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[] {"Letter", "x (0-25)", "Calculation", "Result"}, 0) {
        // نمنع تعديل خلايا الجدول، هو للعرض فقط
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    /** المُنشئ: يبني شكل النافذة ويربط الأزرار. */
    public AffineGUI() {
        super("Affine Cipher");                      // عنوان النافذة
        setDefaultCloseOperation(EXIT_ON_CLOSE);     // إغلاق النافذة ينهي البرنامج
        setLayout(new BorderLayout(8, 8));

        // ===== الجزء العلوي: النص المدخل + المفاتيح والأزرار =====
        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        inputArea.setLineWrap(true);                 // التفاف النص عند نهاية السطر
        inputArea.setText("HELLO");                  // نص ابتدائي للتجربة
        top.add(new JLabel("Input text:"), BorderLayout.NORTH);
        top.add(new JScrollPane(inputArea), BorderLayout.CENTER);

        // صف المفاتيح والأزرار
        JPanel keyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        keyPanel.add(new JLabel("Key a:"));
        aBox.setSelectedItem(5);                     // a الابتدائي = 5
        keyPanel.add(aBox);
        keyPanel.add(new JLabel("Key b:"));
        keyPanel.add(bSpinner);
        JButton enc = new JButton("Encrypt");        // زر التشفير
        JButton dec = new JButton("Decrypt");        // زر الفك
        JButton clr = new JButton("Clear");          // زر المسح
        keyPanel.add(enc);
        keyPanel.add(dec);
        keyPanel.add(clr);
        top.add(keyPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // ===== الجزء الأوسط: النتيجة + المعادلة + جدول الخطوات =====
        JPanel center = new JPanel(new BorderLayout(6, 6));
        center.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        outputArea.setEditable(false);               // النتيجة للقراءة فقط
        outputArea.setLineWrap(true);
        JPanel res = new JPanel(new BorderLayout());
        res.add(new JLabel("Result:"), BorderLayout.NORTH);
        res.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        res.add(infoLabel, BorderLayout.SOUTH);      // المعادلة تحت النتيجة
        center.add(res, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);       // الجدول مربوط بـ tableModel
        JPanel stepsPanel = new JPanel(new BorderLayout());
        stepsPanel.add(new JLabel("Steps:"), BorderLayout.NORTH);
        stepsPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(stepsPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // ===== ربط الأزرار بالأوامر =====
        enc.addActionListener(e -> run(true));       // Encrypt ينفذ run بوضع التشفير
        dec.addActionListener(e -> run(false));      // Decrypt ينفذ run بوضع الفك
        clr.addActionListener(e -> {                 // Clear يفرّغ كل شي
            inputArea.setText("");
            outputArea.setText("");
            infoLabel.setText(" ");
            tableModel.setRowCount(0);
        });

        setSize(700, 560);                           // حجم النافذة
        setLocationRelativeTo(null);                 // نخليها في منتصف الشاشة
    }

    /**
     * الدالة الرئيسية للواجهة: تنفذ عند الضغط على Encrypt أو Decrypt.
     * encrypt = true للتشفير، و false للفك.
     */
    private void run(boolean encrypt) {
        try {
            // نقرأ المدخلات من الواجهة
            String text = inputArea.getText();
            int a = (Integer) aBox.getSelectedItem();
            int b = (Integer) bSpinner.getValue();

            // ننادي الخوارزمية حسب الوضع ونعرض النتيجة
            String res = encrypt ? AffineCipher.encrypt(text, a, b)
                                 : AffineCipher.decrypt(text, a, b);
            outputArea.setText(res);

            // نعرض المعادلة المستخدمة (وفي الفك نعرض المعكوس كمان)
            if (encrypt) {
                infoLabel.setText("C = (" + a + " * P + " + b + ") mod 26");
            } else {
                int inv = AffineCipher.modInverse(a);
                infoLabel.setText("P = " + inv + " * (C - " + b + ") mod 26     (inverse of "
                                  + a + " mod 26 = " + inv + ")");
            }

            // نفرّغ الجدول القديم ونملأه بخطوات الحساب الجديدة
            tableModel.setRowCount(0);
            List<String[]> rows = AffineCipher.steps(text, a, b, encrypt);
            for (String[] r : rows) tableModel.addRow(r);
        } catch (IllegalArgumentException ex) {
            // لو الخوارزمية رمت خطأ (مثل a غير صالح) نعرضه في نافذة بدل ما ينهار البرنامج
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** نقطة بداية البرنامج. */
    public static void main(String[] args) {
        // نشغّل الواجهة على خيط Swing الخاص (الطريقة الصحيحة لإنشاء النوافذ)
        SwingUtilities.invokeLater(() -> new AffineGUI().setVisible(true));
    }
}
