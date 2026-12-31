package com.nextosrsupgrade;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

public class NextUpgradePanel extends PluginPanel
{
	private static final Color GOLD = new Color(255, 198, 56);
	private static final Color GREEN = new Color(0, 230, 118);
	private static final Color ORANGE = new Color(255, 152, 31);
	private static final Color BLUE = new Color(100, 181, 246);
	private static final Color TEXT = new Color(228, 228, 228);
	private static final Color MUTED = new Color(176, 176, 176);

	private static final int TEXT_WIDTH = PluginPanel.PANEL_WIDTH - 36;

	private final JPanel dynamic = new JPanel();

	public NextUpgradePanel(Runnable onOpenWebClick)
	{
		setLayout(new BorderLayout(0, 10));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

		final JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(ColorScheme.DARK_GRAY_COLOR);

		final JLabel title = new JLabel("Next OSRS Upgrade");
		title.setForeground(GOLD);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
		title.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

		final JButton openBtn = new JButton("Open Roadmap on Web");
		openBtn.setFont(openBtn.getFont().deriveFont(Font.BOLD));
		openBtn.setAlignmentX(LEFT_ALIGNMENT);
		openBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, openBtn.getPreferredSize().height));
		openBtn.addActionListener(e -> onOpenWebClick.run());

		dynamic.setLayout(new BoxLayout(dynamic, BoxLayout.Y_AXIS));
		dynamic.setBackground(ColorScheme.DARK_GRAY_COLOR);
		dynamic.setAlignmentX(LEFT_ALIGNMENT);
		title.setAlignmentX(LEFT_ALIGNMENT);

		content.add(title);
		content.add(openBtn);
		content.add(Box10());
		content.add(dynamic);

		add(content, BorderLayout.NORTH);
		showMessage("Log in to see your progress.", 13);
	}

	private static JPanel Box10()
	{
		final JPanel p = new JPanel();
		p.setBackground(ColorScheme.DARK_GRAY_COLOR);
		p.setPreferredSize(new Dimension(1, 10));
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
		return p;
	}

	void showMessage(String message, int size)
	{
		dynamic.removeAll();
		dynamic.add(textLabel(message, MUTED, size, Font.PLAIN));
		dynamic.revalidate();
		dynamic.repaint();
	}

	void update(Report r, int size)
	{
		dynamic.removeAll();

		if (!r.loggedIn)
		{
			showMessage("Log in to see your progress.", size);
			return;
		}

		if (!r.bankScanned)
		{
			dynamic.add(textLabel("Open your bank once so I can see everything you own.", ORANGE, size, Font.BOLD));
			dynamic.add(spacer(6));
		}

		if (!r.ironman)
		{
			dynamic.add(textLabel("Cash: " + Format.gp(r.cash), GREEN, size + 1, Font.BOLD));
			if (r.bankScanned)
			{
				dynamic.add(textLabel("Bank value (GE): " + Format.gp(r.bankValue), TEXT, size, Font.PLAIN));
				dynamic.add(textLabel("Sellable loot: " + Format.gp(r.sellableValue) + " (not milestone gear, after 2% tax)", MUTED, size - 1, Font.PLAIN));
			}
			dynamic.add(spacer(8));
		}

		final JProgressBar bar = new JProgressBar(0, Math.max(1, r.total));
		bar.setValue(r.done);
		bar.setStringPainted(true);
		bar.setString(r.done + " / " + r.total + " gear milestones");
		bar.setForeground(new Color(0, 150, 80));
		bar.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		bar.setAlignmentX(LEFT_ALIGNMENT);
		bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
		dynamic.add(bar);
		for (String t : r.tierLines)
		{
			dynamic.add(textLabel(t, MUTED, size - 1, Font.PLAIN));
		}

		for (Report.Section s : r.sections)
		{
			if (s.lines.isEmpty())
			{
				continue;
			}
			dynamic.add(spacer(12));
			dynamic.add(textLabel(s.title, accent(s.accent), size + 1, Font.BOLD));
			dynamic.add(spacer(3));
			for (String line : s.lines)
			{
				dynamic.add(textLabel("\u2022 " + line, TEXT, size, Font.PLAIN));
				dynamic.add(spacer(3));
			}
		}

		dynamic.revalidate();
		dynamic.repaint();
	}

	private static Color accent(Report.Accent a)
	{
		switch (a)
		{
			case GREEN:
				return GREEN;
			case ORANGE:
				return ORANGE;
			case BLUE:
				return BLUE;
			case GOLD:
			default:
				return GOLD;
		}
	}

	private static JPanel spacer(int h)
	{
		final JPanel p = new JPanel();
		p.setBackground(ColorScheme.DARK_GRAY_COLOR);
		p.setPreferredSize(new Dimension(1, h));
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
		p.setAlignmentX(LEFT_ALIGNMENT);
		return p;
	}

	private static JTextArea textLabel(String text, Color color, int size, int style)
	{
		final JTextArea area = new JTextArea(text);
		area.setEditable(false);
		area.setFocusable(false);
		area.setOpaque(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setBorder(null);
		area.setForeground(color);
		area.setFont(area.getFont().deriveFont(style, (float) size));
		area.setAlignmentX(LEFT_ALIGNMENT);
		// BoxLayout asks for the preferred size with no width limit, so fix the width and let the height follow the wrapped text.
		area.setSize(new Dimension(TEXT_WIDTH, Short.MAX_VALUE));
		final int height = area.getPreferredSize().height;
		area.setPreferredSize(new Dimension(TEXT_WIDTH, height));
		area.setMaximumSize(new Dimension(TEXT_WIDTH, height));
		return area;
	}
}
