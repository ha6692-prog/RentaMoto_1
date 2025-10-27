package utils;

import javax.swing.*;
import java.awt.*;

/**
 * Utility class for styling UI components
 */
public class UIHelper {

    /**
     * Style a button with background color that works across all platforms
     * 
     * @param button          The button to style
     * @param backgroundColor Background color
     * @param foregroundColor Text color
     */
    public static void styleButton(JButton button, Color backgroundColor, Color foregroundColor) {
        button.setBackground(backgroundColor);
        button.setForeground(foregroundColor);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Style a button with default padding
     * 
     * @param button          The button to style
     * @param backgroundColor Background color
     * @param foregroundColor Text color
     * @param padding         Padding value
     */
    public static void styleButton(JButton button, Color backgroundColor, Color foregroundColor, int padding) {
        styleButton(button, backgroundColor, foregroundColor);
        button.setBorder(BorderFactory.createEmptyBorder(padding, padding * 2, padding, padding * 2));
    }

    /**
     * Create a styled button
     * 
     * @param text            Button text
     * @param backgroundColor Background color
     * @param fontSize        Font size
     * @return Styled JButton
     */
    public static JButton createStyledButton(String text, Color backgroundColor, int fontSize) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, fontSize));
        styleButton(button, backgroundColor, Color.WHITE, 10);
        return button;
    }
}
