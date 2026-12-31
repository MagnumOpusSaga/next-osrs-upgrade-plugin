package com.nextosrsupgrade;

/**
 * One progression goal (a piece of gear) that the plugin can detect from item ids.
 */
final class Milestone
{
	enum Tier
	{
		EARLY("Early"),
		MID("Mid"),
		LATE("Late"),
		ENDGAME("Endgame");

		final String label;

		Tier(String label)
		{
			this.label = label;
		}
	}

	/** Stable key. Keys with {@link #onSite} = true are the same ids nextosrsupgrade.com uses. */
	final String key;
	final String name;
	final Tier tier;
	/** True if the first item id can be priced on the Grand Exchange. */
	final boolean tradeable;
	/** Rough cost for untradeable unlocks, and the fallback when no GE price exists. 0 = free / unknown. */
	final long staticCostGp;
	/** True if nextosrsupgrade.com knows this key, so it can be sent in the web link. */
	final boolean onSite;
	/** Short "how do I get it" text. */
	final String hint;
	/** Any one of these item ids counts as owning the milestone. The first id is used for GE pricing. */
	final int[] itemIds;
	/** This milestone counts as done if any of these better milestones is done. */
	String[] impliedBy = new String[0];

	Milestone(String key, String name, Tier tier, boolean tradeable, long staticCostGp, boolean onSite, String hint, int[] itemIds)
	{
		this.key = key;
		this.name = name;
		this.tier = tier;
		this.tradeable = tradeable;
		this.staticCostGp = staticCostGp;
		this.onSite = onSite;
		this.hint = hint;
		this.itemIds = itemIds;
	}

	Milestone impliedBy(String... keys)
	{
		this.impliedBy = keys;
		return this;
	}
}
