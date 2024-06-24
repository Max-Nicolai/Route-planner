import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.HashSet;

public class TimeSelector extends JFrame {
    public static JComboBox<String> startHourComboBox;
    public static JComboBox<String> startMinuteComboBox;

    // public static JComboBox<String> endHourComboBox;
    public static JComboBox<String> endMinuteComboBox;

    public static JPanel createTimeSelectorPanel() {
        JPanel timeSelectorPanel = new JPanel();
        timeSelectorPanel.setLayout(new GridLayout(2, 2, 5, 5)); // 2 rows, 2 columns, 5px padding
        timeSelectorPanel.setBackground(new java.awt.Color(10, 10, 10));
    
        // Start time selectors
        startHourComboBox = createHourComboBox();
        startMinuteComboBox = createMinuteComboBox();
        JPanel startTimePanel = createTimePanel(startHourComboBox, startMinuteComboBox);
    

        // startHourComboBox.setSelectedItem("19");
        setCurrentTime(startHourComboBox, startMinuteComboBox, false);

    
        // Labels and components
        timeSelectorPanel.add(new JLabel("<html>Text color: <font color='white'>Start Time: </font></html>"));
        timeSelectorPanel.add(startTimePanel);
    
        return timeSelectorPanel;
    }

    public static String getStartingTime(){
        return getStartingHour() + ":" + getStartingMinute() + ":00";
    }

    public static String getStartingHour(){
        return startHourComboBox.getSelectedItem() + "";
    }
    public static String getStartingMinute(){
        return startMinuteComboBox.getSelectedItem() + "";
    }
    
    public static String getEndingTime() {
        // Parse the starting hour and minute
        int startHour = Integer.parseInt(getStartingHour());
        int startMinute = Integer.parseInt(getStartingMinute());

        // Create a LocalTime object with the starting time
        LocalTime startTime = LocalTime.of(startHour, startMinute);

        // Add two hours to the starting time
        LocalTime endTime = startTime.plusHours(2);

        // Format the end time back to a string
        String endHour = String.format("%02d", endTime.getHour());
        String endMinute = String.format("%02d", endTime.getMinute());

        return endHour + ":" + endMinute + ":00";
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

    public static void setCurrentTime(JComboBox<String> hourComboBox, JComboBox<String> minuteComboBox, boolean adjustTime) {
        LocalTime currentTime = LocalTime.now();
        
        if (adjustTime) {
            if (currentTime.isBefore(LocalTime.of(23, 0))) {
                currentTime = currentTime.plusHours(2);
            } else {
                currentTime = currentTime.plusHours(7);
            }
        }

        String currentHour = String.format("%02d", currentTime.getHour());
        String currentMinute = String.format("%02d", (currentTime.getMinute() / 5) * 5); // Rounds to the nearest 5 minutes

        hourComboBox.setSelectedItem(currentHour);
        minuteComboBox.setSelectedItem(currentMinute);
    }
    
    private static JPanel createTimePanel(JComboBox<String> hourComboBox, JComboBox<String> minuteComboBox) {
        JPanel panel = new JPanel();
        panel.setBackground(new java.awt.Color(10, 10, 10));
        panel.add(hourComboBox);
        panel.add(new JLabel("<html><font color='white'>:</font></html>"));
        panel.add(minuteComboBox);
        return panel;
    }
    
}
