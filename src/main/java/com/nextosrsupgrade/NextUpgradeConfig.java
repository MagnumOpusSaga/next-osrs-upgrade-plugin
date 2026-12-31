package com.nextosrsupgrade;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("nextosrsupgrade")
public interface NextUpgradeConfig extends Config
{
	@ConfigItem(
		keyName = "ironman",
		name = "Ironman mode",
		description = "Hide Grand Exchange prices, costs and sell advice. Only shows what you can unlock and how.",
		position = 0
	)
	default boolean ironman()
	{
		return false;
	}

	@ConfigItem(
		keyName = "minAlchProfit",
		name = "Min High Alch Profit (GP)",
		description = "Minimum GP you gain per item by High Alching instead of selling on the GE (after the Nature rune cost and the 2% GE tax)",
		position = 1
	)
	default int minAlchProfit()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "minHaValue",
		name = "Min Item High Alch Value (GP)",
		description = "Ignore low-value junk below this High Alchemy value",
		position = 2
	)
	default int minHaValue()
	{
		return 2500;
	}

	@Range(min = 10, max = 20)
	@ConfigItem(
		keyName = "panelTextSize",
		name = "Panel text size",
		description = "Font size of the side panel text",
		position = 3
	)
	default int panelTextSize()
	{
		return 13;
	}
}
