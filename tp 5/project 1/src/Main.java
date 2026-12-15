import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class Main {
    static double firstNumber = 0;
    static String operator = "";
    static boolean startNewNumber = true;
    static ArrayList<String> history = new ArrayList<>();

    public static void main(String[] args) {
        JFrame window = new JFrame("Calculator");
        window.setSize(450, 450);

        JButton submitBtn0 = new JButton("0");
        JButton submitBtn1 = new JButton("1");
        JButton submitBtn2 = new JButton("2");
        JButton submitBtn3 = new JButton("3");
        JButton submitBtn4 = new JButton("4");
        JButton submitBtn5 = new JButton("5");
        JButton submitBtn6 = new JButton("6");
        JButton submitBtn7 = new JButton("7");
        JButton submitBtn8 = new JButton("8");
        JButton submitBtn9 = new JButton("9");
        JButton opBtnp = new JButton("+");
        JButton opBtnmin = new JButton("-");
        JButton opBtne = new JButton("=");
        JButton clear = new JButton("c");
        JButton historyBtn = new JButton("History");
        JButton point = new JButton(".");
        JButton opBtnd = new JButton("÷");
        JButton opBtnmul = new JButton("x");

        window.setLayout(new BorderLayout(5, 5));

        JTextField display = new JTextField();
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Arial", Font.PLAIN, 28));

        // Put Clear and History on top of the numbers (below display)
        JPanel topButtonsPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        topButtonsPanel.add(clear);
        topButtonsPanel.add(historyBtn);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(display, BorderLayout.NORTH);
        topPanel.add(topButtonsPanel, BorderLayout.SOUTH);
        window.add(topPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 4, 5, 5));
        window.add(buttonPanel, BorderLayout.CENTER);

        // Row 1: 7 8 9 /
        buttonPanel.add(submitBtn7);
        buttonPanel.add(submitBtn8);
        buttonPanel.add(submitBtn9);
        buttonPanel.add(opBtnd);

        // Row 2: 4 5 6 *
        buttonPanel.add(submitBtn4);
        buttonPanel.add(submitBtn5);
        buttonPanel.add(submitBtn6);
        buttonPanel.add(opBtnmul);

        // Row 3: 1 2 3 -
        buttonPanel.add(submitBtn1);
        buttonPanel.add(submitBtn2);
        buttonPanel.add(submitBtn3);
        buttonPanel.add(opBtnmin);

        // Row 4: 0 . = +
        buttonPanel.add(submitBtn0);
        buttonPanel.add(point);
        buttonPanel.add(opBtne);
        buttonPanel.add(opBtnp);

        // Digit buttons (0-9)
        JButton[] digitButtons = {
                submitBtn0, submitBtn1, submitBtn2, submitBtn3, submitBtn4,
                submitBtn5, submitBtn6, submitBtn7, submitBtn8, submitBtn9
        };
        for (JButton btn : digitButtons) {
            btn.addActionListener(e -> {
                String digit = btn.getText();
                if (startNewNumber) {
                    display.setText(digit);
                    startNewNumber = false;
                } else {
                    display.setText(display.getText() + digit);
                }
            });

            btn.setBackground(new Color(25, 25, 112));
            btn.setForeground(Color.WHITE);
        }

        // Decimal point button (.)
        point.setBackground(new Color(25, 25, 112));
        point.setForeground(Color.WHITE);
        point.addActionListener(e -> {
            if (startNewNumber) {
                display.setText("0.");
                startNewNumber = false;
            } else if (!display.getText().contains(".")) {
                display.setText(display.getText() + ".");
            }
        });

        // Operator buttons (+, -, *, /)
        JButton[] opButtons = { opBtnp, opBtnmin, opBtnmul, opBtnd };
        for (JButton btn : opButtons) {
            btn.addActionListener(e -> {
                String text = display.getText();
                if (text.isEmpty() || text.equals("Error")) {
                    return;
                }
                firstNumber = Double.parseDouble(text);
                operator = btn.getText();
                startNewNumber = true;
            });

            btn.setBackground(new Color(135, 206, 250));
            btn.setForeground(Color.BLACK);
        }

        // Equals button (=)
        opBtne.addActionListener(e -> {
            String text = display.getText();
            if (operator.isEmpty() || text.isEmpty() || text.equals("Error")) {
                return;
            }

            double secondNumber = Double.parseDouble(text);
            double result = 0;

            switch (operator) {
                case "+":
                    result = firstNumber + secondNumber;
                    break;
                case "-":
                    result = firstNumber - secondNumber;
                    break;
                case "x":
                    result = firstNumber * secondNumber;
                    break;
                case "÷":
                    if (secondNumber == 0) {
                        display.setText("Error");
                        operator = "";
                        startNewNumber = true;
                        return;
                    }
                    result = firstNumber / secondNumber;
                    break;
            }

            history.add(firstNumber + " " + operator + " " + secondNumber + " = " + result);
            display.setText(String.valueOf(result));
            operator = "";
            startNewNumber = true;
        });

        // History button
        historyBtn.addActionListener(e -> {
            if (history.isEmpty()) {
                JOptionPane.showMessageDialog(window, "No operations yet.", "History", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JTextArea historyArea = new JTextArea(String.join("\n", history));
            historyArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(historyArea);
            scrollPane.setPreferredSize(new Dimension(300, 200));
            JOptionPane.showMessageDialog(window, scrollPane, "History", JOptionPane.INFORMATION_MESSAGE);
        });

        // Clear button (c)
        clear.addActionListener(e -> {
            display.setText("");
            firstNumber = 0;
            operator = "";
            startNewNumber = true;
        });

        window.getContentPane().setBackground(new Color(30, 30, 30));
        buttonPanel.setBackground(new Color(30, 30, 30));
        topPanel.setBackground(new Color(30, 30, 30));
        topButtonsPanel.setBackground(new Color(30, 30, 30));

        display.setBackground(new Color(20, 20, 20));
        display.setForeground(Color.WHITE);

        opBtne.setBackground(new Color(135, 206, 250));
        opBtne.setForeground(Color.BLACK);

        clear.setBackground(new Color(220, 53, 69));
        clear.setForeground(Color.WHITE);

        historyBtn.setBackground(new Color(40, 167, 69));
        historyBtn.setForeground(Color.WHITE);

        JButton[] allButtons = {
                submitBtn0, submitBtn1, submitBtn2, submitBtn3, submitBtn4,
                submitBtn5, submitBtn6, submitBtn7, submitBtn8, submitBtn9,
                opBtnp, opBtnmin, opBtne, clear, historyBtn, point, opBtnd, opBtnmul
        };
        Font btnFont = new Font("Arial", Font.BOLD, 18);
        for (JButton btn : allButtons) {
            btn.setFont(btnFont);
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            addPressAnimation(btn);
        }

        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setVisible(true);

    }

    /** Adds a smooth press highlight and fade-back animation to a button. */
    private static void addPressAnimation(JButton btn) {
        Color baseColor = btn.getBackground();
        int brightness = (baseColor.getRed() + baseColor.getGreen() + baseColor.getBlue()) / 3;
        Color pressedColor = brightness > 150
                ? blend(baseColor, Color.BLACK, 0.30)
                : blend(baseColor, Color.WHITE, 0.45);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                stopExistingTimer(btn);
                btn.setBackground(pressedColor);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                stopExistingTimer(btn);
                final int totalSteps = 10;
                final int[] step = {0};

                javax.swing.Timer fadeTimer = new javax.swing.Timer(15, evt -> {
                    step[0]++;
                    double progress = (double) step[0] / totalSteps;
                    btn.setBackground(blend(pressedColor, baseColor, progress));
                    if (step[0] >= totalSteps) {
                        ((javax.swing.Timer) evt.getSource()).stop();
                    }
                });
                btn.putClientProperty("animTimer", fadeTimer);
                fadeTimer.start();
            }
        });
    }

    private static void stopExistingTimer(JButton btn) {
        Object existing = btn.getClientProperty("animTimer");
        if (existing instanceof javax.swing.Timer timer) {
            timer.stop();
        }
    }

    private static Color blend(Color from, Color to, double ratio) {
        int r = (int) (from.getRed() + (to.getRed() - from.getRed()) * ratio);
        int g = (int) (from.getGreen() + (to.getGreen() - from.getGreen()) * ratio);
        int b = (int) (from.getBlue() + (to.getBlue() - from.getBlue()) * ratio);
        return new Color(r, g, b);
    }
}
