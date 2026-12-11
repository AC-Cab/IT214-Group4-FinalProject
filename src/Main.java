import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(
                "Hotel Reservation Management System"
            );

            frame.setSize(600, 400);
            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );
            frame.setLocationRelativeTo(null);

            JLabel title = new JLabel(
                "HOTEL RESERVATION MANAGEMENT SYSTEM",
                SwingConstants.CENTER
            );

            title.setFont(new Font(
                "Arial", Font.BOLD, 20
            ));

            JLabel welcome = new JLabel(
                "Welcome to our Hotel System!",
                SwingConstants.CENTER
            );

            welcome.setFont(new Font(
                "Arial", Font.PLAIN, 16
            ));

            JPanel panel = new JPanel(
                new GridLayout(2, 1, 10, 10)
            );

            panel.setBorder(
                BorderFactory.createEmptyBorder(
                    40, 20, 40, 20
                )
            );

            panel.add(title);
            panel.add(welcome);

            frame.add(panel);
            frame.setVisible(true);
        });
    }
}
