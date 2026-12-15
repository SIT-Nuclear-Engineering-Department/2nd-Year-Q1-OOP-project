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

	/** A white box with a thin border. */
	public static void card(JPanel panel) {
		panel.setName("card");
		panel.setOpaque(true);
		panel.setBackground(Color.WHITE);
		panel.setBorder(cardBorder());
	}

	private static Border cardBorder() {
		return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
				BorderFactory.createEmptyBorder(14, 16, 14, 16));
	}

	/** Styles every component inside the container. */
	public static void style(Container container) {
		for (Component child : container.getComponents()) {
			if (child instanceof JButton) {
				button((JButton) child);
			} else if (child instanceof JTextField) {
				child.setBackground(Color.WHITE);
				((JTextField) child).setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
			} else if (child instanceof JTable) {
				table((JTable) child);
			} else if (child instanceof JComboBox) {
				child.setBackground(Color.WHITE);
				child.setPreferredSize(new Dimension(child.getPreferredSize().width + 12, 32));
			} else if (child instanceof JTextArea) {
				((JTextArea) child).setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
			} else {
				if (child instanceof JScrollPane) {
					((JScrollPane) child).setBorder(BorderFactory.createLineBorder(LINE));
					((JScrollPane) child).getViewport().setBackground(Color.WHITE);
				} else if (child instanceof JPanel && !"card".equals(child.getName())) {
					((JPanel) child).setOpaque(false);
				} else if (child instanceof JLabel && child.getName() == null) {
					child.setForeground(TEXT);
				}
				if (child instanceof Container) {
					style((Container) child);
				}
			}
		}
	}

	/** Main actions are blue, removing is red, the rest are white. */
	private static void button(JButton button) {
		String text = button.getText();
		boolean primary = text.equals("Add") || text.equals("Register") || text.equals("Save settings")
				|| text.equals("Generate report") || text.equals("Calculate savings");
		button.setUI(new BasicButtonUI());
		button.setOpaque(true);
		button.setFocusPainted(false);
		button.setBackground(primary ? ACCENT : Color.WHITE);
		button.setForeground(primary ? Color.WHITE : text.startsWith("Remove") ? DANGER : TEXT);
		button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(primary ? ACCENT : LINE),
				BorderFactory.createEmptyBorder(8, 16, 8, 16)));
	}

	private static void table(JTable table) {
		table.setRowHeight(26);
		table.setShowVerticalLines(false);
		table.setGridColor(LINE);
		table.setFillsViewportHeight(true);
		table.setSelectionBackground(ACCENT);
		table.setSelectionForeground(Color.WHITE);
		table.getTableHeader().setReorderingAllowed(false);

		DefaultTableCellRenderer header = new DefaultTableCellRenderer();
		header.setFont(header.getFont().deriveFont(Font.BOLD));
		header.setBackground(BACKGROUND);
		header.setForeground(MUTED);
		header.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
		table.getTableHeader().setDefaultRenderer((t, value, selected, focus, row, column) -> {
			header.getTableCellRendererComponent(t, value, false, false, row, column);
			header.setFont(header.getFont().deriveFont(Font.BOLD));
			header.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
			return header;
		});

		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus,
					int row, int column) {
				super.getTableCellRendererComponent(t, value, selected, false, row, column);
				String first = String.valueOf(t.getValueAt(row, 0));
				boolean total = first.equals("TOTAL") || first.startsWith("Subtotal");
				if (!selected) {
					setBackground(total ? TOTAL_ROW : row % 2 == 0 ? Color.WHITE : STRIPE);
					setForeground(TEXT);
				}
				setFont(t.getFont().deriveFont(total ? Font.BOLD : Font.PLAIN));
				setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
				boolean number = column > 0 && String.valueOf(value).matches("[0-9][0-9,.]*");
				setHorizontalAlignment(number ? SwingConstants.RIGHT : SwingConstants.LEFT);
				return this;
			}
		});
	}
}
