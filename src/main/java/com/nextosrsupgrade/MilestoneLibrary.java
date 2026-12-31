package com.nextosrsupgrade;

import com.nextosrsupgrade.Milestone.Tier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The gear milestone library. The list order is the suggested progression order: the first
 * milestone you do not have yet is what the panel recommends next.
 *
 * Item ids are plain numbers (checked against the OSRS item database) so the plugin does not
 * depend on the deprecated ItemID constants.
 */
final class MilestoneLibrary
{
	static final List<Milestone> ALL;
	private static final Map<String, Milestone> BY_KEY = new LinkedHashMap<>();
	private static final Map<Integer, String> KEY_BY_ITEM = new HashMap<>();

	private static final List<Milestone> LIST = new ArrayList<>();

	private static void add(String key, String name, Tier tier, boolean tradeable, long cost, boolean onSite, String hint, int... ids)
	{
		LIST.add(new Milestone(key, name, tier, tradeable, cost, onSite, hint, ids));
	}

	private static Milestone last()
	{
		return LIST.get(LIST.size() - 1);
	}

	private static int[] range(int from, int to)
	{
		final int[] out = new int[to - from + 1];
		for (int i = 0; i < out.length; i++)
		{
			out[i] = from + i;
		}
		return out;
	}

	private static int[] join(int[]... parts)
	{
		int n = 0;
		for (int[] p : parts)
		{
			n += p.length;
		}
		final int[] out = new int[n];
		int at = 0;
		for (int[] p : parts)
		{
			System.arraycopy(p, 0, out, at, p.length);
			at += p.length;
		}
		return out;
	}

	static
	{
		// ---------------------------------------------------------------- EARLY
		add("ddef", "Dragon defender", Tier.EARLY, false, 0, true,
			"Warriors' Guild cyclopes drop it (you need a Rune defender first).", 12954);
		add("torso", "Fighter torso", Tier.EARLY, false, 0, true,
			"Barbarian Assault reward shop (40 Defence to wear).", 10551);
		last().impliedBy("bandos", "torva");
		add("d_scim", "Dragon scimitar", Tier.EARLY, true, 60_000, true,
			"Needs Monkey Madness I to wield. Buy it on the GE.", 4587);
		last().impliedBy("whip", "fang");
		add("neitiznot", "Helm of Neitiznot", Tier.EARLY, true, 50_000, true,
			"Unlocked by The Fremennik Isles. Buy it on the GE.", 10828);
		add("bgloves", "Barrows gloves", Tier.EARLY, false, 130_000, true,
			"Unlocked through Recipe for Disaster (Culinaromancer's chest).", 7462);
		last().impliedBy("ferocious");
		add("dboots", "Dragon boots", Tier.EARLY, true, 220_000, true,
			"Buy on the GE (60 Defence). Cheap Strength bonus.", 11840);
		last().impliedBy("primordial");
		add("void", "Void Knight set", Tier.EARLY, false, 0, false,
			"Buy with Pest Control points (42 combat stats and 22 Prayer).", 8839, 13072, 26469);
		add("slayhelm", "Slayer helmet (i)", Tier.EARLY, false, 1_200_000, true,
			"Unlock the Slayer helmet with Slayer points, then imbue it (NMZ, Soul Wars or Emir's Arena).",
			join(new int[]{11865, 19641, 19645, 19649, 21266, 21890, 23075, 24444, 25900, 25906, 25912, 29818, 33068, 33439, 33445},
				new int[]{25177, 25179, 25181, 25183, 25185, 25187, 25189, 25191}, range(26674, 26684)));
		add("dpick", "Dragon pickaxe", Tier.EARLY, true, 0, false,
			"Buy on the GE (60 Mining). Big Mining XP/hr jump.", 11920, 23680);

		// ------------------------------------------------------------------ MID
		add("firecape", "Fire cape", Tier.MID, false, 250_000, true,
			"Beat TzTok-Jad in the Fight Caves. A Blowpipe or Twisted bow makes it much easier.", 6570, 13329);
		last().impliedBy("inferno");
		add("whip", "Abyssal whip", Tier.MID, true, 1_600_000, true,
			"Buy on the GE (70 Attack). Base for the Abyssal tentacle.", 4151);
		last().impliedBy("tentacle");
		add("fury", "Amulet of fury", Tier.MID, true, 0, false,
			"Buy on the GE. Cheap all-round amulet until Torture, Anguish or Occult.", 6585, 12436);
		last().impliedBy("torture");
		add("berserker_i", "Berserker ring (i)", Tier.MID, true, 0, false,
			"Buy it imbued on the GE, or imbue it yourself. Cheap melee ring.", 11773, 25264, 26770);
		add("assembler", "Ava's assembler", Tier.MID, false, 0, true,
			"Needs Dragon Slayer II (Vorkath head) and an Ava's accumulator.", 22109, 21898, 27374, 27363);
		add("occult", "Occult necklace", Tier.MID, true, 600_000, true,
			"Buy on the GE. Best budget Magic amulet.", 12002);
		add("blowpipe", "Toxic blowpipe", Tier.MID, true, 4_200_000, true,
			"Zulrah (tanzanite fang) or buy on the GE. Best budget Ranged weapon.", 12926, 12924);
		add("tentacle", "Abyssal tentacle", Tier.MID, true, 0, false,
			"Abyssal whip + Kraken tentacle (Kraken boss), or buy on the GE.", 12006, 26484);
		add("dcb", "Dragon crossbow", Tier.MID, true, 0, false,
			"Buy on the GE. Solid budget Ranged weapon.", 21902);
		last().impliedBy("zaryte", "tbow");
		add("trident", "Trident of the swamp", Tier.MID, true, 0, false,
			"Buy on the GE. Budget Magic weapon with a built-in powered spell.", 12899, 12900, 22292, 22294);
		last().impliedBy("sang", "shadow");
		add("salve", "Salve amulet (ei)", Tier.MID, true, 0, false,
			"Imbue it or buy it on the GE. Big boost against undead.", 12018, 12017, 25250, 25278, 26763, 26782, 10588);
		add("dfs", "Dragonfire shield", Tier.MID, false, 0, false,
			"Anti-dragon shield + draconic visage. Protects you from dragonfire.", 11283, 11284);
		add("magecape", "Imbued god cape", Tier.MID, false, 0, false,
			"Mage Arena II reward (Saradomin, Guthix or Zamorak).", 21791, 21793, 21795, 21776, 21780, 21784);
		add("fang", "Osmumten's fang", Tier.MID, true, 13_000_000, true,
			"Tombs of Amascut unique. Buy on the GE.", 26219, 27246);
		add("lightbearer", "Lightbearer", Tier.MID, true, 3_000_000, true,
			"Buy on the GE. Doubles special attack energy regeneration.", 25975);

		// ----------------------------------------------------------------- LATE
		add("anguish", "Necklace of anguish", Tier.LATE, true, 16_500_000, true,
			"Buy on the GE. Needs a zenyte shard (Demonic gorillas).", 19547, 22249);
		add("torture", "Amulet of torture", Tier.LATE, true, 0, false,
			"Buy on the GE. Best melee amulet for most players.", 19553, 20366);
		add("tormented", "Tormented bracelet", Tier.LATE, true, 0, false,
			"Buy on the GE. Best Magic bracelet.", 19544, 23444);
		add("bandos", "Bandos chestplate", Tier.LATE, true, 50_000_000, true,
			"General Graardor (God Wars Dungeon) or buy on the GE.", 11832);
		add("ferocious", "Ferocious gloves", Tier.LATE, true, 11_500_000, true,
			"Alchemical Hydra (hydra leather). Buy on the GE.", 22981);
		add("zaryte", "Zaryte crossbow", Tier.LATE, true, 0, false,
			"Nex unique. Buy on the GE. Best Ranged weapon before the Twisted bow.", 26374);
		add("avernic", "Avernic defender", Tier.LATE, true, 0, false,
			"Avernic defender hilt (Theatre of Blood) + Dragon defender.", 22322);
		last().impliedBy("scythe");
		add("ancestral", "Ancestral robe top", Tier.LATE, true, 0, false,
			"Chambers of Xeric unique. Best Magic body armour.", 21021, 24666);
		add("masori", "Masori body (f)", Tier.LATE, true, 0, false,
			"Tombs of Amascut unique. Best Ranged body armour.", 27238, 27229);
		add("kodai", "Kodai wand", Tier.LATE, true, 0, false,
			"Chambers of Xeric unique. Strong Magic weapon with a built-in spell boost.", 21006);
		add("ghrazi", "Ghrazi rapier", Tier.LATE, true, 0, false,
			"Theatre of Blood unique. Excellent stab weapon.", 22324, 25734);
		add("dhcb", "Dragon hunter crossbow", Tier.LATE, true, 0, false,
			"Chambers of Xeric unique. Huge boost against dragons.", 21012, 25916, 25918);
		add("dclaws", "Dragon claws", Tier.LATE, true, 0, false,
			"Chambers of Xeric unique. Top special attack for fast kills.", 13652, 26708, 28039);
		add("primordial", "Primordial boots", Tier.LATE, true, 0, false,
			"Primordial crystal (Cerberus) + Dragon boots. Best melee boots.", 13239);
		add("pegasian", "Pegasian boots", Tier.LATE, true, 0, false,
			"Pegasian crystal (Cerberus) + Ranger boots. Best Ranged boots.", 13237);
		add("eternal", "Eternal boots", Tier.LATE, true, 0, false,
			"Eternal crystal (Cerberus) + Infinity boots. Best Magic boots.", 13235);
		add("bowfa", "Bow of Faerdhinen", Tier.LATE, true, 145_000_000, true,
			"The Gauntlet (enhanced crystal weapon seed). Buy on the GE.",
			join(new int[]{25865, 25867, 25862}, range(25884, 25896)));
		add("sang", "Sanguinesti staff", Tier.LATE, true, 0, false,
			"Theatre of Blood unique. Top Magic weapon before Tumeken's shadow.", 22323, 22481, 25731, 25733);
		last().impliedBy("shadow");
		add("inquisitor", "Inquisitor's mace", Tier.LATE, true, 0, false,
			"The Nightmare unique. Crush weapon, great with the Inquisitor armour set.", 24417);
		add("venator", "Venator bow", Tier.LATE, true, 0, false,
			"Desert Treasure II boss unique. Fast, accurate Ranged weapon.", 27610, 27612);
		add("dt2ring", "Desert Treasure II ring", Tier.LATE, true, 0, false,
			"Ultor, Magus, Venator or Bellator ring from the Desert Treasure II bosses.", 28307, 28313, 28310, 28316);
		add("quiver", "Dizana's quiver", Tier.LATE, false, 0, false,
			"Fortis Colosseum reward. Extra Ranged accuracy and damage.", 28947, 28951, 28955);

		// -------------------------------------------------------------- ENDGAME
		add("scythe", "Scythe of Vitur", Tier.ENDGAME, true, 0, false,
			"Theatre of Blood mega-rare. Best melee weapon for large monsters.", 22325, 22486, 25736, 25738, 25739, 25741);
		add("torva", "Torva platebody", Tier.ENDGAME, true, 0, false,
			"Nex (Torva armour). Best melee body armour.", 26384, 28256);
		add("inferno", "Infernal cape", Tier.ENDGAME, false, 0, true,
			"Complete the Inferno (TzKal-Zuk).", 21295, 21285);
		add("shadow", "Tumeken's shadow", Tier.ENDGAME, true, 1_150_000_000L, true,
			"Tombs of Amascut mega-rare. Best Magic weapon.", 27275, 27277);
		add("tbow", "Twisted bow", Tier.ENDGAME, true, 1_550_000_000L, true,
			"Chambers of Xeric mega-rare. Best Ranged weapon against high-Magic bosses.", 20997);

		ALL = Collections.unmodifiableList(new ArrayList<>(LIST));
		for (Milestone m : ALL)
		{
			BY_KEY.put(m.key, m);
			for (int id : m.itemIds)
			{
				KEY_BY_ITEM.putIfAbsent(id, m.key);
			}
		}
	}

	private MilestoneLibrary()
	{
	}

	static Milestone byKey(String key)
	{
		return BY_KEY.get(key);
	}

	/** The milestone an item id belongs to, or null. */
	static String keyForItem(int itemId)
	{
		return KEY_BY_ITEM.get(itemId);
	}

	static boolean isMilestoneItem(int itemId)
	{
		return KEY_BY_ITEM.containsKey(itemId);
	}
}
