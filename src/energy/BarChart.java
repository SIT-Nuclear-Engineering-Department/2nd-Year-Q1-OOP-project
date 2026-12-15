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
