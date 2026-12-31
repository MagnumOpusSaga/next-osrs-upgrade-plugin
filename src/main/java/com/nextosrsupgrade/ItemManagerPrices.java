package com.nextosrsupgrade;

import net.runelite.api.ItemComposition;
import net.runelite.client.game.ItemManager;

/** {@link PriceSource} backed by RuneLite's ItemManager. Call on the client thread. */
final class ItemManagerPrices implements PriceSource
{
	private final ItemManager itemManager;

	ItemManagerPrices(ItemManager itemManager)
	{
		this.itemManager = itemManager;
	}

	@Override
	public long price(int itemId)
	{
		return itemManager.getItemPrice(itemId);
	}

	@Override
	public String name(int itemId)
	{
		final ItemComposition comp = itemManager.getItemComposition(itemId);
		return comp == null ? "Item " + itemId : comp.getName();
	}

	@Override
	public boolean tradeable(int itemId)
	{
		final ItemComposition comp = itemManager.getItemComposition(itemId);
		return comp != null && comp.isTradeable();
	}

	@Override
	public int haPrice(int itemId)
	{
		final ItemComposition comp = itemManager.getItemComposition(itemId);
		return comp == null ? 0 : comp.getHaPrice();
	}
}
