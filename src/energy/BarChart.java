package energy;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

/** A simple horizontal bar chart. */
public class BarChart extends JPanel {
	private static final long serialVersionUID = 1L;

	private String[] names = new String[0];
	private double[] values = new double[0];

	public void setData(String[] names, double[] values) {
		this.names = names;
		this.values = values;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
				RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		if (values.length == 0) {
			g.drawString("No equipment yet.", 20, 40);
			return;
		}
		double biggest = 0;
		for (int i = 0; i < values.length; i++) {
			biggest = Math.max(biggest, values[i]);
		}
		int top = 24;
		int labelWidth = 140;
		int valueWidth = 90;
		int row = Math.min(34, (getHeight() - top - 8) / values.length);
		int room = getWidth() - labelWidth - valueWidth - 20;
		for (int i = 0; i < values.length; i++) {
			int y = top + i * row;
			int width = biggest == 0 ? 0 : (int) (room * values[i] / biggest);
			g.setColor(getForeground());
			g.drawString(names[i], 14, y + row / 2 + 4);
			g.drawString(String.format("%,.2f", values[i]), labelWidth + width + 8, y + row / 2 + 4);
			g.setColor(Theme.ACCENT);
			g.fillRect(labelWidth, y + 3, width, Math.max(4, row - 6));
		}
	}
}
