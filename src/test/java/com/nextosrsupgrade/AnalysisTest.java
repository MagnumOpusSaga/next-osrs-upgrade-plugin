package com.nextosrsupgrade;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Runs the bank analysis against fake prices, so no RuneLite client is needed. */
public class AnalysisTest
{
	private static final int COINS = 995;
	private static final int NATURE = 561;
	private static final int WHIP = 4151;
	private static final int TENTACLE = 12006;
	private static final int BANDOS = 11832;
	private static final int FANG = 26219;
	private static final int DRAGON_MED = 1149;

	private final Map<Integer, Long> price = new HashMap<>();
	private final Map<Integer, Integer> ha = new HashMap<>();

	private final PriceSource fake = new PriceSource()
	{
		@Override
		public long price(int id)
		{
			return price.getOrDefault(id, 0L);
		}

		@Override
		public String name(int id)
		{
			return "Item " + id;
		}

		@Override
		public boolean tradeable(int id)
		{
			return price.containsKey(id);
		}

		@Override
		public int haPrice(int id)
		{
			return ha.getOrDefault(id, 0);
		}
	};

	private Report run(boolean ironman, Map<Integer, Integer> bank, Map<Integer, Integer> inv) throws Exception
	{
		price.put(NATURE, 100L);
		price.put(COINS, 1L);
		final NextUpgradePlugin plugin = new NextUpgradePlugin();
		set(plugin, "prices", fake);
		set(plugin, "config", new NextUpgradeConfig()
		{
			@Override
			public boolean ironman()
			{
				return ironman;
			}
		});
		counts(plugin, "bankCounts").putAll(bank);
		counts(plugin, "inventoryCounts").putAll(inv);
		set(plugin, "bankScanned", true);
		final Method analyze = NextUpgradePlugin.class.getDeclaredMethod("analyze");
		analyze.setAccessible(true);
		return (Report) analyze.invoke(plugin);
	}

	private static void set(Object target, String field, Object value) throws Exception
	{
		final Field f = target.getClass().getDeclaredField(field);
		f.setAccessible(true);
		f.set(target, value);
	}

	@SuppressWarnings("unchecked")
	private static Map<Integer, Integer> counts(Object target, String field) throws Exception
	{
		final Field f = target.getClass().getDeclaredField(field);
		f.setAccessible(true);
		return (Map<Integer, Integer>) f.get(target);
	}

	private static Report.Section find(Report r, String titleStart)
	{
		for (Report.Section s : r.sections)
		{
			if (s.title.startsWith(titleStart))
			{
				return s;
			}
		}
		return null;
	}

	@Test
	public void totalIsTheLibrarySizeNotAHardcodedNumber()
	{
		assertTrue(MilestoneLibrary.ALL.size() > 21);
	}

	@Test
	public void cashCountsBankAndInventoryCoinsAndPlatinumTokens() throws Exception
	{
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(COINS, 1_000_000);
		bank.put(13204, 2);
		final Map<Integer, Integer> inv = new HashMap<>();
		inv.put(COINS, 500_000);
		final Report r = run(false, bank, inv);
		assertEquals(1_000_000 + 2_000 + 500_000, r.cash);
	}

	@Test
	public void betterItemMakesTheLowerMilestoneDone() throws Exception
	{
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(TENTACLE, 1);
		final Report r = run(false, bank, new HashMap<>());
		// tentacle itself, whip (implied) and dragon scimitar (implied by whip) are all done.
		assertEquals(3, r.done);
	}

	@Test
	public void highAlchUsesNetValueAfterGeTax() throws Exception
	{
		// Alch gives 60,000 - 100 = 59,900. GE sale of 30,000 nets 29,400 after 2% tax. Gain 30,500 each.
		price.put(DRAGON_MED, 30_000L);
		ha.put(DRAGON_MED, 60_000);
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(DRAGON_MED, 10);
		final Report r = run(false, bank, new HashMap<>());
		final Report.Section alch = find(r, "High Alch");
		assertEquals(1, alch.lines.size());
		assertTrue(alch.lines.get(0), alch.lines.get(0).contains("+305K total"));
	}

	@Test
	public void alchIsNotSuggestedWhenTheGeTaxEatsTheProfit() throws Exception
	{
		// Alch nets 2,900, GE price 2,950 nets 2,892 after tax: gain 8, below the 100 gp default minimum.
		price.put(DRAGON_MED, 2_950L);
		ha.put(DRAGON_MED, 3_000);
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(DRAGON_MED, 10);
		final Report r = run(false, bank, new HashMap<>());
		assertTrue(find(r, "High Alch").lines.get(0).startsWith("No item"));
	}

	@Test
	public void milestoneGearIsNeverCountedAsSellableLoot() throws Exception
	{
		price.put(BANDOS, 28_000_000L);
		price.put(DRAGON_MED, 100_000L);
		ha.put(DRAGON_MED, 90_000);
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(BANDOS, 1);
		bank.put(DRAGON_MED, 1);
		final Report r = run(false, bank, new HashMap<>());
		assertEquals(28_000_000L + 100_000L, r.bankValue);
		assertEquals(Format.geNet(100_000L), r.sellableValue);
	}

	@Test
	public void bandosWithoutAFangTriggersTheTrapAdvice() throws Exception
	{
		price.put(BANDOS, 28_000_000L);
		price.put(FANG, 13_000_000L);
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(BANDOS, 1);
		final Report r = run(false, bank, new HashMap<>());
		boolean found = false;
		for (String line : find(r, "Sell / upgrade").lines)
		{
			found |= line.startsWith("Sell Bandos chestplate");
		}
		assertTrue(found);
	}

	@Test
	public void ironmanHidesPricesAndSellAdvice() throws Exception
	{
		price.put(BANDOS, 28_000_000L);
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(BANDOS, 1);
		bank.put(WHIP, 1);
		final Report r = run(true, bank, new HashMap<>());
		assertEquals(0, r.bankValue);
		assertEquals(null, find(r, "Sell / upgrade"));
		assertEquals(null, find(r, "High Alch"));
		for (String line : find(r, "Next upgrades").lines)
		{
			assertFalse(line, line.contains("need ") && line.contains(" more"));
		}
	}
}
