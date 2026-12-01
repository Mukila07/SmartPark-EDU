package utils.components;

import service.BookingService;
import utils.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ParkingGrid extends JPanel {

    private ParkingSlotButton selectedSlot;
    private List<ParkingSlotButton> slots;
    private Consumer<String> onSlotSelectedCallback;
    private String currentZone = "Zone A";
    private BookingService bookingService = new BookingService();

    public ParkingGrid() {
        this("Zone A", null);
    }

    public ParkingGrid(String zone, Consumer<String> onSlotSelected) {
        this.currentZone = zone;
        this.onSlotSelectedCallback = onSlotSelected;
        setLayout(new GridLayout(3, 4, 15, 15));
        setOpaque(false);
        slots = new ArrayList<>();
        loadZoneSlots(zone);
    }

    public void setOnSlotSelected(Consumer<String> callback) {
        this.onSlotSelectedCallback = callback;
    }

    public void loadZoneSlots(String zone) {
        this.currentZone = zone;
        removeAll();
        slots.clear();
        selectedSlot = null;

        Map<String, String> statusMap = bookingService.getSlotStatusMap(zone);

        // Fallback default slots if database returned empty for zone
        if (statusMap == null || statusMap.isEmpty()) {
            String prefix = zone.contains("B") ? "B" : (zone.contains("C") ? "C" : "A");
            for (int i = 1; i <= 4; i++) {
                createSlot(String.format("%s%02d", prefix, i), false);
            }
        } else {
            for (Map.Entry<String, String> entry : statusMap.entrySet()) {
                String slotNum = entry.getKey();
                String status = entry.getValue();
                boolean occupied = "Occupied".equalsIgnoreCase(status) || "Reserved".equalsIgnoreCase(status);
                ParkingSlotButton btn = new ParkingSlotButton(slotNum);
                btn.setSlotStatus(status);
                btn.addActionListener(e -> selectSlot(btn));
                slots.add(btn);
                add(btn);
            }
        }

        revalidate();
        repaint();
    }

    private void createSlot(String slotName, boolean occupied) {
        ParkingSlotButton slot = new ParkingSlotButton(slotName);
        if (occupied) {
            slot.setOccupied(true);
        }
        slot.addActionListener(e -> selectSlot(slot));
        slots.add(slot);
        add(slot);
    }

    private void selectSlot(ParkingSlotButton slot) {
        if (slot.isOccupied()) {
            return;
        }

        if (selectedSlot != null) {
            selectedSlot.setSelectedSlot(false);
        }

        if (selectedSlot == slot) {
            selectedSlot = null;
            if (onSlotSelectedCallback != null) {
                onSlotSelectedCallback.accept(null);
            }
            return;
        }

        selectedSlot = slot;
        selectedSlot.setSelectedSlot(true);

        if (onSlotSelectedCallback != null) {
            onSlotSelectedCallback.accept(selectedSlot.getSlotNumber());
        }
    }

    public String getSelectedSlot() {
        if (selectedSlot == null) {
            return null;
        }
        return selectedSlot.getSlotNumber();
    }

    public void clearSelection() {
        if (selectedSlot != null) {
            selectedSlot.setSelectedSlot(false);
            selectedSlot = null;
        }
        if (onSlotSelectedCallback != null) {
            onSlotSelectedCallback.accept(null);
        }
    }
}
