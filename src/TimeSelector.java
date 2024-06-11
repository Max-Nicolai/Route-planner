import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.HashSet;

public class TimeSelector extends JFrame {
    public static JComboBox<String> startHourComboBox;
    public static JComboBox<String> startMinuteComboBox;

    public static JPanel createTimeSelectorPanel() {
        JPanel timeSelectorPanel = new JPanel();
        timeSelectorPanel.setLayout(new GridLayout(2, 2, 5, 5)); // 2 rows, 2 columns, 5px padding
        timeSelectorPanel.setBackground(Color.BLACK);
    
        // Start time selectors
        startHourComboBox = createHourComboBox();
        startMinuteComboBox = createMinuteComboBox();
        JPanel startTimePanel = createTimePanel(startHourComboBox, startMinuteComboBox);
    
        // End time selectors
        JComboBox<String> endHourComboBox = createHourComboBox();
        JComboBox<String> endMinuteComboBox = createMinuteComboBox();
        JPanel endTimePanel = createTimePanel(endHourComboBox, endMinuteComboBox);
    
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
        panel.setBackground(Color.BLACK);
        panel.add(hourComboBox);
        panel.add(new JLabel(":"));
        panel.add(minuteComboBox);
        return panel;
    }
    
}
