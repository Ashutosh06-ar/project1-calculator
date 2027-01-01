
import javax.swing.*;
import java.awt.*;

public class Button extends JButton {

    private final Color buttonColor;

    public Button(String text, Color color) {
        super(text);

        buttonColor = color;

        setFont(new Font("Arial", Font.BOLD, 21));
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        Color color = buttonColor;

        if (getModel().isPressed()) {
            color = color.darker();
        } else if (getModel().isRollover()) {
            color = color.brighter();
        }

        g2.setColor(color);

        g2.fillRoundRect(
                2, 2,
                getWidth() - 4,
                getHeight() - 4,
                24, 24
        );

        g2.setColor(new Color(255, 255, 255, 75));

        g2.drawRoundRect(
                2, 2,
                getWidth() - 5,
                getHeight() - 5,
                24, 24
        );

        g2.dispose();

        super.paintComponent(g);
    }
}
