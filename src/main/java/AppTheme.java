import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AppTheme {

    public static final Color BG = new Color(244, 247, 250);
    public static final Color CARD = Color.WHITE;
    public static final Color BLUE = new Color(68, 125, 170);
    public static final Color BLUE_DARK = new Color(43, 86, 128);
    public static final Color TEXT = new Color(40, 40, 40);
    public static final Color BORDER = new Color(215, 222, 230);

    public static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    public static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 16);
    public static final Font NORMAL_FONT = new Font("Arial", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 13);

    public static JPanel createBasePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        return panel;
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(18, 18, 18, 18)
        ));
        return panel;
    }

    public static JLabel createPageTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(NORMAL_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }
}