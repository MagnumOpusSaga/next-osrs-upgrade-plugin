package com.nextosrsupgrade;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

public class NextUpgradePanel extends PluginPanel
{
	private final JLabel summaryLabel;
	private final JLabel alchLabel;
	private final JLabel sellLabel;

	public NextUpgradePanel(Runnable onOpenWebClick)
	{
		setLayout(new BorderLayout(0, 10));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JLabel title = new JLabel("<html><b>Next OSRS Upgrade</b><br><small>Open bank once to scan owned gear, Alchs &amp; traps.</small></html>");
		title.setForeground(new Color(255, 198, 56));
		title.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

		JButton openBtn = new JButton("Open Roadmap on Web");
		openBtn.setFont(openBtn.getFont().deriveFont(Font.BOLD));
		openBtn.addActionListener(e -> onOpenWebClick.run());

		summaryLabel = new JLabel("<html><i>Open your bank to scan owned gear...</i></html>");
		summaryLabel.setForeground(new Color(0, 230, 118));
		summaryLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 8, 0));

		sellLabel = new JLabel("<html><b>Sell / Upgrade Advisor:</b><br><small>Waiting for bank scan.</small></html>");
		sellLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		sellLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 8, 0));

		alchLabel = new JLabel("<html><b>High Alch Beats GE:</b><br><small>Waiting for bank scan.</small></html>");
		alchLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		alchLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 8, 0));

		content.add(title);
		content.add(openBtn);
		content.add(summaryLabel);
		content.add(sellLabel);
		content.add(alchLabel);

		add(content, BorderLayout.NORTH);
	}

	public void updateAnalysis(String summary, List<String> alchLines, List<String> sellLines)
	{
		summaryLabel.setText("<html><b>" + summary + "</b></html>");

		StringBuilder sellHtml = new StringBuilder("<html><b style='color:#ff981f'>Sell / Upgrade Advisor:</b><br>");
		for (String s : sellLines)
		{
			sellHtml.append("<small>&bull; ").append(s).append("</small><br>");
		}
		sellHtml.append("</html>");
		sellLabel.setText(sellHtml.toString());

		StringBuilder alchHtml = new StringBuilder("<html><b style='color:#00e676'>High Alch Beats GE:</b><br>");
		if (alchLines.isEmpty())
		{
			alchHtml.append("<small>No profitable High Alchs found.</small>");
		}
		else
		{
			for (String a : alchLines)
			{
				alchHtml.append("<small>&bull; ").append(a).append("</small><br>");
			}
		}
		alchHtml.append("</html>");
		alchLabel.setText(alchHtml.toString());
	}
}
