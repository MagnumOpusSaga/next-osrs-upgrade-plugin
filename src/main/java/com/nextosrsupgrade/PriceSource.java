package com.nextosrsupgrade;

/** What the analysis needs to know about items. Wraps RuneLite's ItemManager; a fake can stand in for tests. */
interface PriceSource
{
	/** Live Grand Exchange price, or 0 if the item has none. */
	long price(int itemId);

	String name(int itemId);

	boolean tradeable(int itemId);

	/** High Alchemy value. */
	int haPrice(int itemId);
}
