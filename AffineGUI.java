import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * GUI class only. It contains NO cipher math: it calls AffineCipher and shows the results.
 */
public class AffineGUI extends JFrame {

    private final JTextArea inputArea = new JTextArea(4, 30);
    private final JTextArea outputArea = new JTextArea(4, 30);
    private final JComboBox<Integer> aBox = new JComboBox<>(
        new Integer[] {1, 3, 5, 7, 9, 11, 15, 17, 19, 21, 23, 25});
    private final JSpinner bSpinner = new JSpinner(new SpinnerNumberModel(8, 0, 25, 1));
    private final JLabel infoLabel = new JLabel(" ");
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[] {"Letter", "x (0-25)", "Calculation", "Result"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public AffineGUI() {
        super("Affine Cipher");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // Top: input text + key
        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        inputArea.setLineWrap(true);
        inputArea.setText("HELLO");
        top.add(new JLabel("Input text:"), BorderLayout.NORTH);
        top.add(new JScrollPane(inputArea), BorderLayout.CENTER);

        JPanel keyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        keyPanel.add(new JLabel("Key a:"));
        aBox.setSelectedItem(5);
        keyPanel.add(aBox);
        keyPanel.add(new JLabel("Key b:"));
        keyPanel.add(bSpinner);
        JButton enc = new JButton("Encrypt");
        JButton dec = new JButton("Decrypt");
        JButton clr = new JButton("Clear");
        keyPanel.add(enc);
        keyPanel.add(dec);
        keyPanel.add(clr);
        top.add(keyPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // Center: result + info + steps table
        JPanel center = new JPanel(new BorderLayout(6, 6));
        center.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        JPanel res = new JPanel(new BorderLayout());
        res.add(new JLabel("Result:"), BorderLayout.NORTH);
        res.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        res.add(infoLabel, BorderLayout.SOUTH);
        center.add(res, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        JPanel stepsPanel = new JPanel(new BorderLayout());
        stepsPanel.add(new JLabel("Steps:"), BorderLayout.NORTH);
        stepsPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(stepsPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        enc.addActionListener(e -> run(true));
        dec.addActionListener(e -> run(false));
        clr.addActionListener(e -> {
            inputArea.setText("");
            outputArea.setText("");
            infoLabel.setText(" ");
            tableModel.setRowCount(0);
        });

        setSize(700, 560);
        setLocationRelativeTo(null);
    }

    private void run(boolean encrypt) {
        try {
            String text = inputArea.getText();
            int a = (Integer) aBox.getSelectedItem();
            int b = (Integer) bSpinner.getValue();

            String res = encrypt ? AffineCipher.encrypt(text, a, b)
                                 : AffineCipher.decrypt(text, a, b);
            outputArea.setText(res);

            if (encrypt) {
                infoLabel.setText("C = (" + a + " * P + " + b + ") mod 26");
            } else {
                int inv = AffineCipher.modInverse(a);
                infoLabel.setText("P = " + inv + " * (C - " + b + ") mod 26     (inverse of "
                                  + a + " mod 26 = " + inv + ")");
            }

            tableModel.setRowCount(0);
            List<String[]> rows = AffineCipher.steps(text, a, b, encrypt);
            for (String[] r : rows) tableModel.addRow(r);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AffineGUI().setVisible(true));
    }
}
