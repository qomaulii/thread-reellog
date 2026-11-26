import java.awt.Color;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    // Palet REELLOG mengikuti referensi pengguna.
    public static final Color BLUSH = new Color(0xF9, 0xED, 0xF0);       // #F9EDF0
    public static final Color CHAMPAGNE = new Color(0xE6, 0xC8, 0xB7);   // #E6C8B7
    public static final Color COGNAC = new Color(0xC3, 0x95, 0x5B);      // #C3955B
    public static final Color AMBER = new Color(0xBA, 0x6A, 0x36);        // #BA6A36
    public static final Color EMERALD = new Color(0x1C, 0x39, 0x34);      // #1C3934
    public static final Color ESPRESSO = new Color(0x26, 0x13, 0x11);     // #261311
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = ESPRESSO;
    public static final Color MUTED = new Color(105, 86, 80);
    public static final Color BORDER = new Color(230, 211, 207);

    public static Font font(float size, int style) {
        return new Font("Segoe UI", style, Math.round(size));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIManager.put("Label.font", font(13, Font.PLAIN));
            UIManager.put("Button.font", font(13, Font.BOLD));
            UIManager.put("TextField.font", font(13, Font.PLAIN));
            UIManager.put("TextArea.font", font(13, Font.PLAIN));
            UIManager.put("ComboBox.font", font(13, Font.PLAIN));
            UIManager.put("Table.font", font(13, Font.PLAIN));
            UIManager.put("TableHeader.font", font(12, Font.BOLD));
            UIManager.put("OptionPane.messageFont", font(13, Font.PLAIN));
            UIManager.put("OptionPane.buttonFont", font(13, Font.BOLD));
            UIManager.put("Panel.background", BLUSH);
            UIManager.put("OptionPane.background", SURFACE);
            UIManager.put("Button.background", CHAMPAGNE);
            UIManager.put("Button.foreground", ESPRESSO);

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
