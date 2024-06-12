import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.HashSet;

public class TimeSelector extends JFrame {
    public static JComboBox<String> startHourComboBox;
    public static JComboBox<String> startMinuteComboBox;

    public static JComboBox<String> endHourComboBox;
    public static JComboBox<String> endMinuteComboBox;

    public static JPanel createTimeSelectorPanel() {
        JPanel timeSelectorPanel = new JPanel();
        timeSelectorPanel.setLayout(new GridLayout(2, 2, 5, 5)); // 2 rows, 2 columns, 5px padding
        timeSelectorPanel.setBackground(new java.awt.Color(10, 10, 10));
    
        // Start time selectors
        startHourComboBox = createHourComboBox();
        startMinuteComboBox = createMinuteComboBox();
        JPanel startTimePanel = createTimePanel(startHourComboBox, startMinuteComboBox);
    
        // End time selectors
        endHourComboBox = createHourComboBox();
        endMinuteComboBox = createMinuteComboBox();
        JPanel endTimePanel = createTimePanel(endHourComboBox, endMinuteComboBox);

        startHourComboBox.setSelectedItem("13");
        endHourComboBox.setSelectedItem("15");
    
        // Labels and components
        timeSelectorPanel.add(new JLabel("<html>Text color: <font color='white'>Start Time: </font></html>"));
        timeSelectorPanel.add(startTimePanel);
        timeSelectorPanel.add(new JLabel("<html>Text color: <font color='white'>End Time: </font></html>"));
        timeSelectorPanel.add(endTimePanel); 
    
        return timeSelectorPanel;
    }

    public static String getStartingTime(){
        return startHourComboBox.getSelectedItem() + ":" + startMinuteComboBox.getSelectedItem() + ":00";
    }
    
    public static String getEndingTime(){
        return endHourComboBox.getSelectedItem() + ":" + endMinuteComboBox.getSelectedItem() + ":00";
    }
    

    private static JComboBox<String> createHourComboBox() {
        String[] hours = new String[24];
        for (int i = 0; i < 24; i++) {
            hours[i] = String.format("%02d", i);
        }
        return new JComboBox<>(hours);
    }
    
    private static JComboBox<String> createMinuteComboBox() {
        String[] minutes = new String[12];
        for (int i = 0; i < 60; i += 5) {
            minutes[i / 5] = String.format("%02d", i);
        }
        return new JComboBox<>(minutes);
    }
    
    private static JPanel createTimePanel(JComboBox<String> hourComboBox, JComboBox<String> minuteComboBox) {
        JPanel panel = new JPanel();
        panel.setBackground(new java.awt.Color(10, 10, 10));
        panel.add(hourComboBox);
        panel.add(new JLabel(":"));
        panel.add(minuteComboBox);
        return panel;
    }
    
}
