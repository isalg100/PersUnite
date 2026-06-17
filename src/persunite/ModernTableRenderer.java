/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persunite;

/**
 *
 * @author cclsinformatique
 */


import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import java.awt.Color;
import java.awt.Font;
import javax.swing.border.EmptyBorder;

/**
 * Modern Swing Cell Renderer targeting Segoe UI typography,
 * alternate row highlights, and high-quality selection styles.
 */
public class ModernTableRenderer extends DefaultTableCellRenderer {
    
    // Aesthetic Color Palette
    private final Color evenColor = Color.WHITE;
    private final Color oddColor = new Color(248, 249, 250);          // Calm, eye-safe light grey alternate row
    private final Color selectBackground = new Color(224, 242, 254);  // Modern soft pastel sky-blue selection background
    private final Color selectForeground = new Color(3, 105, 161);    // High-contrast blue-sky typeface foreground
    private final Color textSlateColor = new Color(51, 65, 85);       // Low-fatigue slate grey for primary text

    public ModernTableRenderer() {
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        // Internal Cell Margins (Generous typography breathing room)
        if (cell instanceof JLabel) {
            ((JLabel) cell).setBorder(new EmptyBorder(0, 10, 0, 10));
            // Optional: Center-align the validation/status columns
            if (column == 3) {
                ((JLabel) cell).setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                ((JLabel) cell).setHorizontalAlignment(SwingConstants.LEADING);
            }
        }

        // Color Transitions & Highlights Block
        if (isSelected) {
            cell.setBackground(selectBackground);
            cell.setForeground(selectForeground);
            cell.setFont(table.getFont().deriveFont(Font.BOLD)); // Give active selections clear visual weight
        } else {
            cell.setBackground(row % 2 == 0 ? evenColor : oddColor);
            cell.setForeground(textSlateColor);
            cell.setFont(table.getFont());
        }

        return cell;
    }
}