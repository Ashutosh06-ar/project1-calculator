
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class Frame extends JFrame {

    private final Engine engine = new Engine();
    private final SoundManager sound = new SoundManager();

    private JLabel display;
    private JPanel historyPanel;
    private JPanel buttonPanel;

    private final Map<String, Button> buttons = new HashMap<>();

    private FlyingLayer flyingLayer;

    private boolean historyVisible = true;

    public Frame() {

        setTitle("Glass Calculator");
        setSize(720, 650);
        setMinimumSize(new Dimension(550, 550));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setIconImage(createAppIcon());

        createInterface();
        installKeyboardSupport();

        setVisible(true);
    }

    private void createInterface() {

        JPanel background = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setPaint(new GradientPaint(
                        0, 0,
                        new Color(10, 16, 38),
                        getWidth(), getHeight(),
                        new Color(48, 26, 80)
                ));

                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(125, 65, 255, 55));
                g2.fillOval(-100, 100, 300, 300);

                g2.setColor(new Color(30, 130, 255, 45));
                g2.fillOval(
                        getWidth() - 200,
                        getHeight() - 250,
                        300, 300
                );

                g2.dispose();
            }
        };

        background.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Top bar

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("GLASS CALCULATOR");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 17));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        JButton historyToggle = smallButton("HISTORY");
        JButton soundToggle = smallButton("SOUND ON");

        historyToggle.addActionListener(e -> {
            historyVisible = !historyVisible;
            historyPanel.setVisible(historyVisible);
            historyToggle.setText(
                    historyVisible ? "HISTORY" : "SHOW HISTORY"
            );
            revalidate();
            repaint();
        });

        soundToggle.addActionListener(e -> {
            sound.setEnabled(!sound.isEnabled());
            soundToggle.setText(
                    sound.isEnabled() ? "SOUND ON" : "SOUND OFF"
            );
        });

        controls.add(historyToggle);
        controls.add(soundToggle);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(controls, BorderLayout.EAST);

        background.add(topBar, BorderLayout.NORTH);

        // Main content

        JPanel content = new JPanel(new BorderLayout(15, 0));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 0, 0, 0));

        JPanel calculator = createCalculatorPanel();

        historyPanel = createHistoryPanel();

        content.add(calculator, BorderLayout.CENTER);
        content.add(historyPanel, BorderLayout.EAST);

        background.add(content, BorderLayout.CENTER);

        setContentPane(background);

        // Animation overlay

        flyingLayer = new FlyingLayer();

        setGlassPane(flyingLayer);
    }

    private JPanel createCalculatorPanel() {

        JPanel panel = new GlassPanel();
        panel.setLayout(new BorderLayout(10, 15));
        panel.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel smallTitle = new JLabel("YOUR CALCULATOR");
        smallTitle.setForeground(new Color(190, 185, 230));
        smallTitle.setFont(new Font("Arial", Font.PLAIN, 12));

        display = new JLabel("0");
        display.setForeground(Color.WHITE);
        display.setFont(new Font("Arial", Font.BOLD, 42));
        display.setHorizontalAlignment(SwingConstants.RIGHT);

        display.setPreferredSize(new Dimension(300, 85));

        JPanel displayArea = new JPanel(new BorderLayout(5, 5));
        displayArea.setOpaque(false);

        displayArea.add(smallTitle, BorderLayout.NORTH);
        displayArea.add(display, BorderLayout.CENTER);

        panel.add(displayArea, BorderLayout.NORTH);

        String[][] layout = {
                {"AC", "C", "DEL", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "−"},
                {"1", "2", "3", "+"},
                {"±", "0", ".", "="}
        };

        buttonPanel = new JPanel(new GridLayout(5, 4, 10, 10));
        buttonPanel.setOpaque(false);

        for (String[] row : layout) {

            for (String value : row) {

                Color color;

                if (value.equals("=")) {
                    color = new Color(110, 75, 220, 220);
                } else if ("÷×−+".contains(value) && value.length() == 1) {
                    color = new Color(75, 105, 190, 165);
                } else if (
                        value.equals("AC") ||
                                value.equals("C") ||
                                value.equals("DEL") ||
                                value.equals("±")
                ) {
                    color = new Color(100, 110, 145, 130);
                } else {
                    color = new Color(255, 255, 255, 35);
                }

                Button button = new Button(value, color);

                button.setPreferredSize(new Dimension(65, 65));

                buttons.put(value, button);

                button.addActionListener(e -> {
                    sound.click();
                    handleButton(value);
                });

                buttonPanel.add(button);
            }
        }

        panel.add(buttonPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createHistoryPanel() {

        JPanel panel = new GlassPanel();
        panel.setPreferredSize(new Dimension(210, 400));
        panel.setLayout(new BorderLayout(5, 10));
        panel.setBorder(new EmptyBorder(15, 12, 15, 12));

        JLabel heading = new JLabel("HISTORY");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 15));

        JButton clearHistory = smallButton("CLEAR");

        clearHistory.addActionListener(e -> {
            engine.getHistory().clear();
            historyPanel.removeAll();

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(heading, BorderLayout.WEST);
            top.add(clearHistory, BorderLayout.EAST);

            historyPanel.add(top, BorderLayout.NORTH);
            historyPanel.revalidate();
            historyPanel.repaint();
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(clearHistory, BorderLayout.EAST);

        JPanel entries = new JPanel();
        entries.setOpaque(false);
        entries.setLayout(new BoxLayout(entries, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(entries);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        historyPanel = panel;

        return panel;
    }

    private void refreshHistory() {

        historyPanel.removeAll();

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("HISTORY");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 15));

        JButton clear = smallButton("CLEAR");

        clear.addActionListener(e -> {
            engine.clearHistory();
            refreshHistory();
        });

        top.add(heading, BorderLayout.WEST);
        top.add(clear, BorderLayout.EAST);

        JPanel entries = new JPanel();
        entries.setOpaque(false);
        entries.setLayout(new BoxLayout(entries, BoxLayout.Y_AXIS));

        for (String item : engine.getHistory()) {

            JButton entry = smallButton(item);

            entry.setHorizontalAlignment(SwingConstants.LEFT);

            entry.addActionListener(e -> {
                engine.restoreHistoryResult(item);
                updateDisplay();
            });

            entries.add(entry);
            entries.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(entries);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);

        historyPanel.add(top, BorderLayout.NORTH);
        historyPanel.add(scroll, BorderLayout.CENTER);

        historyPanel.revalidate();
        historyPanel.repaint();
    }

    private void handleButton(String value) {

        switch (value) {

            case "AC":
                flyDeletedDigits(true);
                engine.clearAll();
                break;

            case "C":
                flyDeletedDigits(true);
                engine.clearEntry();
                break;

            case "DEL":
                flyDeletedDigits(false);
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
                refreshHistory();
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
                if (value.matches("\\d")) {
                    engine.inputDigit(value);
                }
                break;
        }

        updateDisplay();
    }

    private void updateDisplay() {

        display.setText(engine.getDisplay());

        // Pulse animation

        display.setForeground(new Color(205, 190, 255));

        Timer timer = new Timer(180, e -> {
            display.setForeground(Color.WHITE);
        });

        timer.setRepeats(false);
        timer.start();
    }

    private void flyDeletedDigits(boolean all) {

        String oldValue = engine.getDisplay();

        if (oldValue.equals("Error")) return;

        String removed;

        if (all) {
            removed = oldValue.replace("-", "").replace(".", "");
        } else {
            if (oldValue.length() == 0) return;

            char last = oldValue.charAt(oldValue.length() - 1);

            if (!Character.isDigit(last)) return;

            removed = String.valueOf(last);
        }

        Point source = SwingUtilities.convertPoint(
                display,
                display.getWidth() - 30,
                display.getHeight() / 2,
                flyingLayer
        );

        int delay = 0;

        for (int i = removed.length() - 1; i >= 0; i--) {

            String digit = String.valueOf(removed.charAt(i));

            Button target = buttons.get(digit);

            if (target == null) continue;

            Point destination = SwingUtilities.convertPoint(
                    target,
                    target.getWidth() / 2,
                    target.getHeight() / 2,
                    flyingLayer
            );

            flyingLayer.addDigit(
                    digit,
                    source,
                    destination,
                    delay
            );

            delay += 65;
        }

        if (!flyingLayer.digits.isEmpty()) {
            flyingLayer.setVisible(true);
            flyingLayer.animate();
        };
    }

    private class FlyingLayer extends JComponent {

        private final java.util.List<FlyingDigit> digits =
                new java.util.ArrayList<>();

        FlyingLayer() {
            setOpaque(false);
        }

        void addDigit(String value, Point from, Point to, int delay) {

            digits.add(new FlyingDigit(value, from, to, delay));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            for (FlyingDigit digit : digits) {

                if (!digit.started) continue;

                double t = digit.progress;
                double x = digit.from.x + (digit.to.x - digit.from.x) * t;
                double y = digit.from.y + (digit.to.y - digit.from.y) * t
                        - Math.sin(t * Math.PI) * 45;

                float alpha = (float) (1.0 - t * 0.45);

                g2.setComposite(
                        AlphaComposite.getInstance(
                                AlphaComposite.SRC_OVER,
                                Math.max(0, alpha)
                        )
                );

                int size = (int) (28 * (1 - 0.4 * t));

                g2.setFont(new Font("Arial", Font.BOLD, size));
                g2.setColor(new Color(200, 175, 255));

                g2.drawString(digit.value, (int) x, (int) y);
            }

            g2.dispose();
        }

        void animate() {

            Timer timer = new Timer(16, null);

            timer.addActionListener(e -> {

                boolean active = false;

                for (FlyingDigit digit : digits) {

                    if (!digit.started) {
                        digit.waited += 16;

                        if (digit.waited >= digit.delay) {
                            digit.started = true;
                        }
                    }

                    if (digit.started && digit.progress < 1) {
                        digit.progress = Math.min(
                                1,
                                digit.progress + 0.045
                        );

                        active = true;
                    }
                }

                repaint();

                if (!active) {
                    timer.stop();
                    digits.clear();
                    setVisible(false);
                }
            });

            timer.start();
        }
    }

    private static class FlyingDigit {

        String value;
        Point from;
        Point to;
        int delay;
        int waited = 0;
        boolean started = false;
        double progress = 0;

        FlyingDigit(String value, Point from, Point to, int delay) {
            this.value = value;
            this.from = from;
            this.to = to;
            this.delay = delay;
        }
    }

    private class GlassPanel extends JPanel {

        GlassPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(new Color(255, 255, 255, 23));

            g2.fillRoundRect(
                    0, 0,
                    getWidth(),
                    getHeight(),
                    30, 30
            );

            g2.setColor(new Color(255, 255, 255, 75));

            g2.drawRoundRect(
                    0, 0,
                    getWidth() - 1,
                    getHeight() - 1,
                    30, 30
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    private JButton smallButton(String text) {

        JButton button = new JButton(text);

        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 10));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createLineBorder(
                new Color(255, 255, 255, 65), 1
        ));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private BufferedImage createAppIcon() {

        BufferedImage image = new BufferedImage(
                128, 128,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = image.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setPaint(new GradientPaint(
                0, 0,
                new Color(110, 70, 220),
                128, 128,
                new Color(30, 130, 220)
        ));

        g.fillRoundRect(5, 5, 118, 118, 30, 30);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 62));
        g.drawString("±", 31, 88);

        g.dispose();

        return image;
    }

    private void installKeyboardSupport() {

        JComponent root = getRootPane();

        for (char c = '0'; c <= '9'; c++) {
            final String digit = String.valueOf(c);

            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(c), "digit" + c);

            root.getActionMap().put("digit" + c,
                    new AbstractAction() {
                        public void actionPerformed(ActionEvent e) {
                            sound.click();
                            handleButton(digit);
                        }
                    });
        }

        bindKey(root, "ENTER", "equals", "=");
        bindKey(root, "BACK_SPACE", "delete", "DEL");
        bindKey(root, "ESCAPE", "clear", "AC");
        bindKey(root, "ADD", "add", "+");
        bindKey(root, "SUBTRACT", "subtract", "−");
        bindKey(root, "MULTIPLY", "multiply", "×");
        bindKey(root, "DIVIDE", "divide", "÷");
        bindKey(root, "DECIMAL", "decimal", ".");
        bindKey(root, "PERIOD", "period", ".");
    }

    private void bindKey(
            JComponent root,
            String key,
            String name,
            String value
    ) {

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(key), name);

        root.getActionMap().put(name, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                sound.click();
                handleButton(value);
            }
        });
    }
}
