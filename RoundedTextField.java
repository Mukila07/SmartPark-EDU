package utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RoundedTextField extends JTextField {

    private String placeholder = "";

    public RoundedTextField() {
        this(null, 0);
    }

    public RoundedTextField(int columns) {
        this(null, columns);
    }

    public RoundedTextField(String text) {
        this(text, 0);
    }

    public RoundedTextField(String text, int columns) {
        super(text, columns);
        setOpaque(false);
        setBackground(new Color(0x18, 0x18, 0x22));
        setForeground(Color.WHITE);
        setCaretColor(Theme.PRIMARY);
        setBorder(new EmptyBorder(10, 15, 10, 15));
        setFont(new Font("Segoe UI", Font.PLAIN, 15));
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

        super.paintComponent(g);

        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty() && !isFocusOwner()) {
            g2.setColor(Theme.GRAY);
            g2.setFont(getFont());
            Insets insets = getInsets();
            int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(placeholder, insets.left, y);
        }

        g2.dispose();
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isFocusOwner() ? Theme.PRIMARY : new Color(0x32, 0x32, 0x42));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.dispose();
    }
}
