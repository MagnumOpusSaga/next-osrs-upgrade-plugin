package com.nextosrsupgrade;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class NextUpgradePluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(NextUpgradePlugin.class);
		RuneLite.main(args);
	}
}
