package com.nextosrsupgrade;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MilestoneLibraryTest
{
	@Test
	public void keysAreUniqueAndImpliedKeysExist()
	{
		final Set<String> keys = new HashSet<>();
		for (Milestone m : MilestoneLibrary.ALL)
		{
			assertTrue("duplicate key " + m.key, keys.add(m.key));
			assertTrue("no item ids for " + m.key, m.itemIds.length > 0);
		}
		for (Milestone m : MilestoneLibrary.ALL)
		{
			for (String better : m.impliedBy)
			{
				assertNotNull(m.key + " is implied by unknown key " + better, MilestoneLibrary.byKey(better));
			}
		}
	}

	@Test
	public void eachItemIdBelongsToOneMilestone()
	{
		final Map<Integer, String> seen = new HashMap<>();
		for (Milestone m : MilestoneLibrary.ALL)
		{
			for (int id : m.itemIds)
			{
				final String prev = seen.put(id, m.key);
				assertTrue("item " + id + " is in both " + prev + " and " + m.key, prev == null || prev.equals(m.key));
			}
		}
	}

	@Test
	public void impliedByChainsHaveNoCycles()
	{
		for (Milestone m : MilestoneLibrary.ALL)
		{
			final Set<String> seen = new HashSet<>();
			assertTrue("cycle at " + m.key, noCycle(m.key, seen));
		}
	}

	private boolean noCycle(String key, Set<String> path)
	{
		if (!path.add(key))
		{
			return false;
		}
		for (String better : MilestoneLibrary.byKey(key).impliedBy)
		{
			if (!noCycle(better, new HashSet<>(path)))
			{
				return false;
			}
		}
		return true;
	}

	@Test
	public void exactlyTheOriginal21SiteKeysAreMarkedOnSite()
	{
		int n = 0;
		for (Milestone m : MilestoneLibrary.ALL)
		{
			if (m.onSite)
			{
				n++;
			}
		}
		assertEquals(21, n);
	}

	@Test
	public void advisorRulesReferenceRealKeys()
	{
		for (AdvisorRules.Trap t : AdvisorRules.TRAPS)
		{
			for (String k : t.targetKeys)
			{
				assertNotNull("trap " + t.name + " targets unknown key " + k, MilestoneLibrary.byKey(k));
			}
		}
	}

	@Test
	public void geTaxIsRoundedDownAndCapped()
	{
		assertEquals(0, Format.geNet(0));
		assertEquals(49, Format.geNet(49));
		assertEquals(98, Format.geNet(100));
		assertEquals(2_000_000_000L - 5_000_000L, Format.geNet(2_000_000_000L));
	}
}
