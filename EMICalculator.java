import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * EMI (Equated Monthly Installment) Calculator — pure Java, no libraries needed.
 * Enter Loan Amount, Annual Interest Rate, and Tenure (in years) to get:
 *   - Monthly EMI
 *   - Total Interest Payable
 *   - Total Payment (Principal + Interest)
 *   - Full month-by-month amortization schedule
 *
 * Compile: javac EMICalculator.java
 * Run:     java EMICalculator
 */
public class EMICalculator extends JFrame {

    private static final Color BG = new Color(18, 20, 26);
    private static final Color PANEL_BG = new Color(26, 29, 38);
    private static final Color ACCENT = new Color(94, 156, 255);
    private static final Color TEXT = new Color(230, 233, 240);
    private static final Color SUBTEXT = new Color(150, 155, 170);
    private static final Font FONT_LABEL = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font FONT_INPUT = new Font("SansSerif", Font.PLAIN, 16);
    private static final Font FONT_RESULT_VALUE = new Font("SansSerif", Font.BOLD, 22);
    private static final Font FONT_RESULT_LABEL = new Font("SansSerif", Font.PLAIN, 13);

    private final NumberFormat currency = NumberFormat.getCurrencyInstance(
            new Locale.Builder().setLanguage("en").setRegion("IN").build());

    private JTextField principalField;
    private JTextField rateField;
    private JTextField tenureField;
    private JComboBox<String> tenureUnit;

    private JLabel emiValue;
    private JLabel interestValue;
    private JLabel totalValue;

    private DefaultTableModel tableModel;

    public EMICalculator() {
        setTitle("EMI Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 640);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 20));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(10, 24, 24, 24));
        body.add(buildInputAndResultsPanel(), BorderLayout.NORTH);
        body.add(buildSchedulePanel(), BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setBackground(BG);
        header.setBorder(new EmptyBorder(24, 24, 8, 24));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("EMI Calculator");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Work out your monthly loan installment and full repayment schedule");
        subtitle.setFont(FONT_LABEL);
        subtitle.setForeground(SUBTEXT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    private JPanel buildInputAndResultsPanel() {
        JPanel container = new JPanel(new GridLayout(1, 2, 20, 0));
        container.setBackground(BG);

        container.add(buildInputPanel());
        container.add(buildResultsPanel());
        return container;
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 0);
        gc.gridx = 0;
        gc.weightx = 1;

        gc.gridy = 0;
        panel.add(makeLabel("Loan Amount (₹)"), gc);
        gc.gridy = 1;
        principalField = makeInput("500000");
        panel.add(principalField, gc);

        gc.gridy = 2;
        panel.add(makeLabel("Annual Interest Rate (%)"), gc);
        gc.gridy = 3;
        rateField = makeInput("9.5");
        panel.add(rateField, gc);

        gc.gridy = 4;
        panel.add(makeLabel("Loan Tenure"), gc);
        gc.gridy = 5;

        JPanel tenureRow = new JPanel(new BorderLayout(8, 0));
        tenureRow.setBackground(PANEL_BG);
        tenureField = makeInput("5");
        tenureUnit = new JComboBox<>(new String[]{"Years", "Months"});
        tenureUnit.setFont(FONT_INPUT);
        tenureUnit.setBackground(new Color(38, 42, 54));
        tenureUnit.setForeground(TEXT);
        tenureRow.add(tenureField, BorderLayout.CENTER);
        tenureRow.add(tenureUnit, BorderLayout.EAST);
        panel.add(tenureRow, gc);

        gc.gridy = 6;
        gc.insets = new Insets(20, 0, 0, 0);
        JButton calcButton = new JButton("Calculate EMI");
        calcButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        calcButton.setBackground(ACCENT);
        calcButton.setForeground(Color.WHITE);
        calcButton.setFocusPainted(false);
        calcButton.setBorderPainted(false);
        calcButton.setOpaque(true);
        calcButton.setPreferredSize(new Dimension(0, 42));
        calcButton.addActionListener(e -> calculate());
        panel.add(calcButton, gc);

        return panel;
    }

    private JPanel buildResultsPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setLayout(new GridLayout(3, 1, 0, 16));

        JPanel emiBox = resultBox("MONTHLY EMI", "—");
        emiValue = (JLabel) emiBox.getClientProperty("valueLabel");
        JPanel interestBox = resultBox("TOTAL INTEREST PAYABLE", "—");
        interestValue = (JLabel) interestBox.getClientProperty("valueLabel");
        JPanel totalBox = resultBox("TOTAL PAYMENT (PRINCIPAL + INTEREST)", "—");
        totalValue = (JLabel) totalBox.getClientProperty("valueLabel");

        panel.add(emiBox);
        panel.add(interestBox);
        panel.add(totalBox);
        return panel;
    }

    private JPanel resultBox(String labelText, String initialValue) {
        JPanel box = new JPanel();
        box.setBackground(new Color(34, 38, 48));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel label = new JLabel(labelText);
        label.setFont(FONT_RESULT_LABEL);
        label.setForeground(SUBTEXT);

        JLabel value = new JLabel(initialValue);
        value.setFont(FONT_RESULT_VALUE);
        value.setForeground(ACCENT);

        box.add(label);
        box.add(Box.createVerticalStrut(6));
        box.add(value);
        box.putClientProperty("valueLabel", value);
        return box;
    }

    private JPanel buildSchedulePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);

        JLabel scheduleTitle = new JLabel("Amortization Schedule");
        scheduleTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        scheduleTitle.setForeground(TEXT);
        panel.add(scheduleTitle, BorderLayout.NORTH);

        String[] columns = {"Month", "EMI", "Principal Paid", "Interest Paid", "Remaining Balance"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setFont(FONT_LABEL);
        table.setRowHeight(26);
        table.setBackground(PANEL_BG);
        table.setForeground(TEXT);
        table.setGridColor(new Color(45, 49, 60));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(38, 42, 54));
        table.getTableHeader().setForeground(TEXT);
        table.setSelectionBackground(new Color(48, 60, 84));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL_BG);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(SUBTEXT);
        return label;
    }

    private JTextField makeInput(String defaultValue) {
        JTextField field = new JTextField(defaultValue);
        field.setFont(FONT_INPUT);
        field.setBackground(new Color(38, 42, 54));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(new EmptyBorder(8, 10, 8, 10));
        return field;
    }

    private void calculate() {
        double principal;
        double annualRate;
        double tenureInput;

        try {
            principal = Double.parseDouble(principalField.getText().trim());
            annualRate = Double.parseDouble(rateField.getText().trim());
            tenureInput = Double.parseDouble(tenureField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numbers for loan amount, rate, and tenure.",
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (principal <= 0 || annualRate < 0 || tenureInput <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Loan amount and tenure must be greater than zero, and rate cannot be negative.",
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int months = "Years".equals(tenureUnit.getSelectedItem())
                ? (int) Math.round(tenureInput * 12)
                : (int) Math.round(tenureInput);

        double monthlyRate = annualRate / 12.0 / 100.0;
        double emi;

        if (monthlyRate == 0) {
            emi = principal / months;
        } else {
            double factor = Math.pow(1 + monthlyRate, months);
            emi = principal * monthlyRate * factor / (factor - 1);
        }

        double totalPayment = emi * months;
        double totalInterest = totalPayment - principal;

        emiValue.setText(currency.format(emi));
        interestValue.setText(currency.format(totalInterest));
        totalValue.setText(currency.format(totalPayment));

        fillSchedule(principal, monthlyRate, emi, months);
    }

    private void fillSchedule(double principal, double monthlyRate, double emi, int months) {
        tableModel.setRowCount(0);
        double balance = principal;

        for (int month = 1; month <= months; month++) {
            double interestPaid = balance * monthlyRate;
            double principalPaid = emi - interestPaid;

            // guard against floating point drift on the final installment
            if (month == months) {
                principalPaid = balance;
                emi = principalPaid + interestPaid;
            }

            balance = Math.max(0, balance - principalPaid);

            tableModel.addRow(new Object[]{
                    month,
                    currency.format(emi),
                    currency.format(principalPaid),
                    currency.format(interestPaid),
                    currency.format(balance)
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EMICalculator().setVisible(true));
    }
}