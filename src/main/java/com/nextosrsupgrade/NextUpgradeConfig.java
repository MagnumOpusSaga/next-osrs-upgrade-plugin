package com.nextosrsupgrade;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("nextosrsupgrade")
public interface NextUpgradeConfig extends Config
{
	@ConfigItem(
		keyName = "minAlchProfit",
		name = "Min High Alch Profit (GP)",
		description = "Minimum GP profit over GE sell price (after Nature Rune cost) to suggest High Alching an item",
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
}
