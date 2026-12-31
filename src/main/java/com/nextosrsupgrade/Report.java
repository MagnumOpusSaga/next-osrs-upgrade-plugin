package com.nextosrsupgrade;

import java.util.ArrayList;
import java.util.List;

/** Everything the side panel shows, computed on the client thread and rendered on the Swing thread. */
final class Report
{
	enum Accent
	{
		GOLD, GREEN, ORANGE, BLUE
	}

	static final class Section
	{
		final String title;
		final Accent accent;
		final List<String> lines = new ArrayList<>();

		Section(String title, Accent accent)
		{
			this.title = title;
			this.accent = accent;
		}
	}

	boolean loggedIn;
	boolean bankScanned;
	boolean ironman;

	long cash;
	long bankValue;
	long sellableValue;
	long naturePrice;

	int done;
	int total;
	final List<String> tierLines = new ArrayList<>();
	final List<Section> sections = new ArrayList<>();

	Section section(String title, Accent accent)
	{
		final Section s = new Section(title, accent);
		sections.add(s);
		return s;
	}
}
