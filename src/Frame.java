import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Frame extends JFrame {

    private final Engine engine =
            new Engine();

    private JLabel display;

    public Frame() {

        setTitle("Glass Calculator");

        setSize(420, 650);

        setMinimumSize(new Dimension(360, 550));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        createInterface();

        setVisible(true);
    }

    private void createInterface() {

        // Main background

        JPanel background = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                // Dark gradient background

                GradientPaint gradient = new GradientPaint(
                        0, 0,
                        new Color(12, 17, 38),
                        getWidth(), getHeight(),
                        new Color(39, 25, 70)
                );

                g2.setPaint(gradient);

                g2.fillRect(
                        0, 0,
                        getWidth(),
                        getHeight()
                );

                // Purple glow

                g2.setColor(new Color(130, 70, 255, 65));

                g2.fillOval(
                        -100, 100,
                        280, 280
                );

                // Blue glow

                g2.setColor(new Color(30, 130, 255, 55));

                g2.fillOval(
                        getWidth() - 180,
                        getHeight() - 250,
                        280, 280
                );

                g2.dispose();
            }
        };

        background.setLayout(new GridBagLayout());

        // Glass calculator panel

        JPanel glassPanel = new JPanel();

        glassPanel.setOpaque(false);

        glassPanel.setLayout(
                new BoxLayout(glassPanel, BoxLayout.Y_AXIS)
        );

        glassPanel.setBorder(
                new EmptyBorder(25, 22, 22, 22)
        );

        // Header

        JLabel heading = new JLabel("GLASS CALCULATOR");

        heading.setFont(
                new Font("Arial", Font.BOLD, 17)
        );

        heading.setForeground(Color.WHITE);

        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        glassPanel.add(heading);

        glassPanel.add(Box.createVerticalStrut(25));

        // Display

        display = new JLabel("0");

        display.setFont(
                new Font("Arial", Font.BOLD, 38)
        );

        display.setForeground(Color.WHITE);

        display.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        display.setAlignmentX(Component.RIGHT_ALIGNMENT);

        display.setPreferredSize(
                new Dimension(320, 80)
        );

        display.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 80)
        );

        glassPanel.add(display);

        glassPanel.add(Box.createVerticalStrut(25));

        // Calculator buttons

        String[][] buttons = {

                {"AC", "DEL", "%", "÷"},

                {"7", "8", "9", "×"},

                {"4", "5", "6", "−"},

                {"1", "2", "3", "+"},

                {"±", "0", ".", "="}

        };

        JPanel buttonPanel = new JPanel(
                new GridLayout(5, 4, 10, 10)
        );

        buttonPanel.setOpaque(false);

        for (String[] row : buttons) {

            for (String text : row) {

                Color color;

                if (text.equals("=")) {

                    color = new Color(110, 75, 220, 220);

                } else if (
                        text.equals("+") ||
                                text.equals("−") ||
                                text.equals("×") ||
                                text.equals("÷")
                ) {

                    color = new Color(75, 105, 190, 150);

                } else if (
                        text.equals("AC") ||
                                text.equals("DEL") ||
                                text.equals("%") ||
                                text.equals("±")
                ) {

                    color = new Color(100, 110, 145, 125);

                } else {

                    color = new Color(255, 255, 255, 30);
                }

                Button button =
                        new Button(text, color);

                button.setPreferredSize(
                        new Dimension(65, 65)
                );

                button.addActionListener(e ->
                        handleButton(text)
                );

                buttonPanel.add(button);
            }
        }

        glassPanel.add(buttonPanel);

        // Add calculator panel to background

        JPanel glassCard = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                // Translucent glass surface

                g2.setColor(
                        new Color(255, 255, 255, 22)
                );

                g2.fillRoundRect(
                        0, 0,
                        getWidth(),
                        getHeight(),
                        35, 35
                );

                // Glass border

                g2.setColor(
                        new Color(255, 255, 255, 65)
                );

                g2.drawRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        35, 35
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        glassCard.setOpaque(false);

        glassCard.add(glassPanel, BorderLayout.CENTER);

        glassCard.setPreferredSize(
                new Dimension(350, 550)
        );

        background.add(glassCard);

        setContentPane(background);
    }

    // Button functionality

    private void handleButton(String value) {

        switch (value) {

            case "AC":
                engine.clear();
                break;

            case "DEL":
                engine.delete();
                break;

            case "%":
                engine.percentage();
                break;

            case "±":
                engine.toggleSign();
                break;

            case ".":
                engine.inputDecimal();
                break;

            case "=":
                engine.calculate();
                break;

            case "+":
                engine.chooseOperator("+");
                break;

            case "−":
                engine.chooseOperator("-");
                break;

            case "×":
                engine.chooseOperator("*");
                break;

            case "÷":
                engine.chooseOperator("/");
                break;

            default:
                engine.inputDigit(value);
                break;
        }

        display.setText(engine.getDisplay());
    }
}