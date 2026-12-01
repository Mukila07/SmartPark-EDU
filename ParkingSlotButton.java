package utils.components;

import utils.Theme;

import javax.swing.*;
import java.awt.*;

public class ParkingSlotButton extends JButton {

    private String slotNumber;
    private String status = "Available"; // Available, Occupied, Selected, Reserved
    private boolean occupied = false;
    private boolean selected = false;

    public ParkingSlotButton(String slotNumber) {
        super(slotNumber);
        this.slotNumber = slotNumber;

        setFocusPainted(false);
        setBorderPainted(false);
        setFont(new Font("Segoe UI", Font.BOLD, 15));
        setForeground(Color.WHITE);
        setBackground(Theme.SUCCESS);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(80, 50));
    }

    public void setSlotStatus(String newStatus) {
        this.status = newStatus;
        if ("Occupied".equalsIgnoreCase(newStatus)) {
            setOccupied(true);
        } else if ("Selected".equalsIgnoreCase(newStatus)) {
            setSelectedSlot(true);
        } else if ("Reserved".equalsIgnoreCase(newStatus)) {
            occupied = true;
            selected = false;
            setBackground(new Color(0x8B, 0x5C, 0xF6));
            setForeground(Color.WHITE);
            setEnabled(false);
            setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        } else {
            occupied = false;
            selected = false;
            setBackground(Theme.SUCCESS);
            setForeground(Color.WHITE);
            setEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        repaint();
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
        if (occupied) {
            this.status = "Occupied";
            this.selected = false;
            setBackground(Theme.DANGER);
            setForeground(Color.WHITE);
            setEnabled(false);
            setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        } else {
            this.status = "Available";
            setBackground(Theme.SUCCESS);
            setForeground(Color.WHITE);
            setEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        repaint();
    }

    public void setSelectedSlot(boolean value) {
        if (occupied) return;

        selected = value;
        if (selected) {
            this.status = "Selected";
            setBackground(Theme.PRIMARY);
            setForeground(Color.BLACK);
        } else {
            this.status = "Available";
            setBackground(Theme.SUCCESS);
            setForeground(Color.WHITE);
        }
        repaint();
    }

    public boolean isSelectedSlot() {
        return selected;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public String getSlotNumber() {
        return slotNumber != null ? slotNumber : getText();
    }

    public String getStatus() {
        return status;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

        // Border
        Color border = selected ? Theme.PRIMARY_HOVER : new Color(0x32, 0x32, 0x42);
        g2.setColor(border);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

        super.paintComponent(g);
        g2.dispose();
    }
}
