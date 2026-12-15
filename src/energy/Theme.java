package energy;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Enumeration;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;

/** The colours, fonts and component styles of the window, all in one place. */
public class Theme {
	public static final Color SIDEBAR = new Color(23, 37, 58);
	public static final Color ACCENT = new Color(37, 99, 184);
	public static final Color BACKGROUND = new Color(243, 245, 248);
	public static final Color LINE = new Color(218, 223, 230);
	public static final Color TEXT = new Color(30, 38, 50);
	public static final Color MUTED = new Color(105, 115, 130);
	private static final Color STRIPE = new Color(248, 250, 252);
	private static final Color TOTAL_ROW = new Color(230, 238, 250);
	private static final Color DANGER = new Color(178, 45, 45);

	/** Call once, before the window is created. */
	public static void apply() {
		try {
			// The cross-platform style lets us choose colours, and looks the same on every computer.
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
		} catch (Exception e) {
			// Keep the current style if it cannot be changed.
		}
		Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
		Enumeration<Object> keys = UIManager.getDefaults().keys();
		while (keys.hasMoreElements()) {
			Object key = keys.nextElement();
			if (UIManager.get(key) instanceof FontUIResource) {
				UIManager.put(key, new FontUIResource(font));
			}
		}
	}
