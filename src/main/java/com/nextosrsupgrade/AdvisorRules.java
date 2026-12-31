package com.nextosrsupgrade;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Data for the Sell / Upgrade advisor. These are heuristics, not rules: the panel words them as
 * suggestions. Only tradeable items appear here, because only those can be sold.
 */
final class AdvisorRules
{
	/** You own {@code spare} and also something strictly better, so the spare is probably idle capital. */
	static final class Redundancy
	{
		final String spareName;
		final int[] spareIds;
		final String betterName;
		final int[] betterIds;
		final String caveat;

		Redundancy(String spareName, int[] spareIds, String betterName, int[] betterIds, String caveat)
		{
			this.spareName = spareName;
			this.spareIds = spareIds;
			this.betterName = betterName;
			this.betterIds = betterIds;
			this.caveat = caveat;
		}
	}

	/**
	 * Expensive armour or boots that add little damage per gp. If you own one while a weapon upgrade is
	 * still missing, selling it may fund that upgrade.
	 */
	static final class Trap
	{
		final String name;
		final int[] ids;
		final List<String> targetKeys;
		final String why;

		Trap(String name, int[] ids, List<String> targetKeys, String why)
		{
			this.name = name;
			this.ids = ids;
			this.targetKeys = targetKeys;
			this.why = why;
		}
	}

	static final List<Redundancy> REDUNDANT = Collections.unmodifiableList(Arrays.asList(
		new Redundancy("Abyssal whip", new int[]{4151},
			"Abyssal tentacle", new int[]{12006, 26484},
			"keep one only if you need it as an upgrade base"),
		new Redundancy("Dragon scimitar", new int[]{4587},
			"a better melee weapon", new int[]{4151, 12006, 26484, 26219, 27246, 22324, 22325},
			"keep it if you still train or use it for Piety"),
		new Redundancy("Trident of the swamp", new int[]{12899, 12900, 22292, 22294},
			"a Sanguinesti staff or Tumeken's shadow", new int[]{22323, 22481, 27275, 27277},
			"keep it as a cheap backup for Barrows-style work"),
		new Redundancy("Armadyl crossbow", new int[]{11785},
			"Zaryte crossbow", new int[]{26374},
			"keep it if you use its special attack"),
		new Redundancy("Dragon boots", new int[]{11840},
			"Primordial boots", new int[]{13239},
			"you only need one pair"),
		new Redundancy("Amulet of fury", new int[]{6585, 12436},
			"Amulet of torture", new int[]{19553, 20366},
			"keep it if you make an Amulet of blood fury")
	));

	static final List<Trap> TRAPS = Collections.unmodifiableList(Arrays.asList(
		new Trap("Bandos chestplate", new int[]{11832},
			Arrays.asList("fang", "tbow"),
			"body armour adds little damage per gp compared with a weapon"),
		new Trap("Primordial boots", new int[]{13239},
			Arrays.asList("fang", "bowfa"),
			"boots add little damage per gp; Dragon boots are close"),
		new Trap("Pegasian boots", new int[]{13237},
			Arrays.asList("anguish", "bowfa"),
			"boots add little damage per gp compared with your next weapon or amulet"),
		new Trap("Eternal boots", new int[]{13235},
			Arrays.asList("occult", "sang", "shadow"),
			"boots add little damage per gp compared with your next Magic upgrade")
	));

	private AdvisorRules()
	{
	}
}
