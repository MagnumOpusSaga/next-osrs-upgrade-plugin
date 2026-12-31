package com.nextosrsupgrade;

import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.LinkBrowser;

@Slf4j
@PluginDescriptor(
	name = "Next OSRS Upgrade",
	description = "Scans your bank for owned gear milestones, suggests your next upgrade, finds profitable High Alchs and spots gear to sell, with 1-click sync to nextosrsupgrade.com",
	tags = {"progression", "bank", "alch", "gear", "upgrade", "planner", "ironman"}
)
public class NextUpgradePlugin extends Plugin
{
	private static final int COINS = 995;
	private static final int PLATINUM_TOKEN = 13204;
	private static final int NATURE_RUNE = 561;

	/** Re-analyse at most once per this many game ticks (0.6s each), so busy inventories stay cheap. */
	private static final int MIN_TICKS_BETWEEN_SCANS = 3;
	private static final int MAX_ADVISOR_LINES = 7;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ItemManager itemManager;

	@Inject
	private NextUpgradeConfig config;

	private final Map<Integer, Integer> bankCounts = new HashMap<>();
	private final Map<Integer, Integer> inventoryCounts = new HashMap<>();
	private final Map<Integer, Integer> equipmentCounts = new HashMap<>();
	private PriceSource prices;
	private boolean bankScanned;

	private boolean dirty;
	private int ticksSinceScan = MIN_TICKS_BETWEEN_SCANS;

	private NextUpgradePanel panel;
	private NavigationButton navButton;

	@Provides
	NextUpgradeConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(NextUpgradeConfig.class);
	}

	@Override
	protected void startUp()
	{
		panel = new NextUpgradePanel(this::openWebPlanner);
		final BufferedImage icon = ImageUtil.loadImageResource(getClass(), "nav_icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Next OSRS Upgrade")
			.icon(icon)
			.priority(7)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		// If the plugin is switched on while already logged in, pick up what is already open.
		clientThread.invokeLater(() -> {
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				fill(inventoryCounts, client.getItemContainer(InventoryID.INVENTORY));
				fill(equipmentCounts, client.getItemContainer(InventoryID.EQUIPMENT));
				dirty = true;
			}
		});
	}

	@Override
	protected void shutDown()
	{
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
		}
		clearState();
	}

	private void clearState()
	{
		bankCounts.clear();
		inventoryCounts.clear();
		equipmentCounts.clear();
		bankScanned = false;
		dirty = false;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			// Do not carry one account's bank over to the next account.
			clearState();
			if (panel != null)
			{
				SwingUtilities.invokeLater(() -> panel.showMessage("Log in to see your progress.", config.panelTextSize()));
			}
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if ("nextosrsupgrade".equals(event.getGroup()))
		{
			dirty = true;
			ticksSinceScan = MIN_TICKS_BETWEEN_SCANS;
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		final int id = event.getContainerId();
		final ItemContainer container = event.getItemContainer();
		if (container == null)
		{
			return;
		}

		if (id == InventoryID.BANK.getId())
		{
			fill(bankCounts, container);
			bankScanned = true;
			dirty = true;
		}
		else if (id == InventoryID.INVENTORY.getId())
		{
			fill(inventoryCounts, container);
			dirty = true;
		}
		else if (id == InventoryID.EQUIPMENT.getId())
		{
			fill(equipmentCounts, container);
			dirty = true;
		}
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		ticksSinceScan++;
		if (dirty && ticksSinceScan >= MIN_TICKS_BETWEEN_SCANS && client.getGameState() == GameState.LOGGED_IN)
		{
			dirty = false;
			ticksSinceScan = 0;
			final Report report = analyze();
			final int size = config.panelTextSize();
			SwingUtilities.invokeLater(() -> panel.update(report, size));
		}
	}

	private static void fill(Map<Integer, Integer> target, ItemContainer container)
	{
		target.clear();
		if (container == null)
		{
			return;
		}
		for (Item item : container.getItems())
		{
			if (item.getId() > 0 && item.getQuantity() > 0)
			{
				target.merge(item.getId(), item.getQuantity(), Integer::sum);
			}
		}
	}

	private int countOf(int itemId)
	{
		return bankCounts.getOrDefault(itemId, 0)
			+ inventoryCounts.getOrDefault(itemId, 0)
			+ equipmentCounts.getOrDefault(itemId, 0);
	}

	private boolean owns(int[] ids)
	{
		for (int id : ids)
		{
			if (countOf(id) > 0)
			{
				return true;
			}
		}
		return false;
	}

	private long cash()
	{
		return (long) countOf(COINS) + (long) countOf(PLATINUM_TOKEN) * 1000L;
	}

	/** Milestone keys that are done, directly or because a better milestone is done. */
	private Set<String> doneKeys()
	{
		final Set<String> done = new HashSet<>();
		for (Milestone m : MilestoneLibrary.ALL)
		{
			if (owns(m.itemIds))
			{
				done.add(m.key);
			}
		}
		boolean changed = true;
		while (changed)
		{
			changed = false;
			for (Milestone m : MilestoneLibrary.ALL)
			{
				if (done.contains(m.key))
				{
					continue;
				}
				for (String better : m.impliedBy)
				{
					if (done.contains(better))
					{
						done.add(m.key);
						changed = true;
						break;
					}
				}
			}
		}
		return done;
	}

	/** Cost of a milestone in gp, or -1 if it is tradeable but has no known price. */
	private long costOf(Milestone m)
	{
		if (m.tradeable)
		{
			final long price = prices.price(m.itemIds[0]);
			if (price > 0)
			{
				return price;
			}
			return m.staticCostGp > 0 ? m.staticCostGp : -1;
		}
		return m.staticCostGp;
	}

	private String costText(long cost)
	{
		return cost < 0 ? "price unknown" : (cost == 0 ? "free unlock" : Format.gp(cost));
	}

	private Report analyze()
	{
		if (prices == null)
		{
			prices = new ItemManagerPrices(itemManager);
		}
		final Report r = new Report();
		r.loggedIn = true;
		r.bankScanned = bankScanned;
		r.ironman = config.ironman();
		r.cash = cash();

		final Set<String> done = doneKeys();
		r.total = MilestoneLibrary.ALL.size();
		r.done = done.size();
		for (Milestone.Tier tier : Milestone.Tier.values())
		{
			int have = 0;
			int all = 0;
			for (Milestone m : MilestoneLibrary.ALL)
			{
				if (m.tier == tier)
				{
					all++;
					if (done.contains(m.key))
					{
						have++;
					}
				}
			}
			r.tierLines.add(tier.label + ": " + have + "/" + all);
		}

		// Value of the bank, and the part of it that is idle loot rather than gear you are working towards.
		final List<Idle> idle = new ArrayList<>();
		long sellable = 0;
		if (bankScanned && !r.ironman)
		{
			for (Map.Entry<Integer, Integer> e : bankCounts.entrySet())
			{
				final int id = e.getKey();
				if (id == COINS || id == PLATINUM_TOKEN)
				{
					continue;
				}
				final long ge = prices.price(id);
				if (ge <= 0)
				{
					continue;
				}
				final long qty = e.getValue();
				r.bankValue += ge * qty;
				if (!MilestoneLibrary.isMilestoneItem(id))
				{
					final long net = Format.geNet(ge) * qty;
					sellable += net;
					idle.add(new Idle(id, qty, net));
				}
			}
		}
		r.sellableValue = sellable;
		idle.sort(Comparator.comparingLong((Idle i) -> i.netValue).reversed());

		addNextSection(r, done, sellable);
		if (!r.ironman && bankScanned)
		{
			addAdvisorSection(r, done, idle);
			addAlchSection(r);
		}
		return r;
	}

	private void addNextSection(Report r, Set<String> done, long sellable)
	{
		final List<Milestone> missing = new ArrayList<>();
		for (Milestone m : MilestoneLibrary.ALL)
		{
			if (!done.contains(m.key))
			{
				missing.add(m);
			}
		}

		final Report.Section next = r.section("Next upgrades", Report.Accent.GOLD);
		if (missing.isEmpty())
		{
			next.lines.add("You own every gear milestone in the library. Nicely done.");
			return;
		}

		for (int i = 0; i < Math.min(3, missing.size()); i++)
		{
			final Milestone m = missing.get(i);
			if (r.ironman)
			{
				next.lines.add((i + 1) + ". " + m.name + " (" + m.tier.label + ")");
				if (i == 0)
				{
					next.lines.add("How: " + m.hint);
				}
				continue;
			}
			final long cost = costOf(m);
			String line = (i + 1) + ". " + m.name + " (" + m.tier.label + "): " + costText(cost);
			if (cost > 0 && cost > r.cash)
			{
				line += ", need " + Format.gp(cost - r.cash) + " more";
			}
			else if (cost > 0)
			{
				line += ", you can afford it";
			}
			next.lines.add(line);
			if (i == 0)
			{
				next.lines.add("How: " + m.hint);
				if (cost > r.cash && sellable > 0 && r.cash + sellable >= cost)
				{
					next.lines.add("Selling your idle bank loot (~" + Format.gp(sellable) + " after tax) would cover it.");
				}
			}
		}

		// Free unlocks are the most motivating thing to show: no gold needed, just time.
		final List<String> free = new ArrayList<>();
		for (int i = 3; i < missing.size() && free.size() < 4; i++)
		{
			final Milestone m = missing.get(i);
			if (!m.tradeable && m.staticCostGp <= 0)
			{
				free.add(m.name);
			}
		}
		if (!free.isEmpty())
		{
			next.lines.add("Unlocks you can earn by playing: " + String.join(", ", free) + ".");
		}

		if (!r.ironman)
		{
			final List<String> affordable = new ArrayList<>();
			for (int i = 3; i < missing.size() && affordable.size() < 3; i++)
			{
				final Milestone m = missing.get(i);
				final long cost = costOf(m);
				if (cost > 0 && cost <= r.cash)
				{
					affordable.add(m.name + " (" + Format.gp(cost) + ")");
				}
			}
			if (!affordable.isEmpty())
			{
				next.lines.add("Also affordable right now: " + String.join(", ", affordable) + ".");
			}
		}
	}

	private void addAdvisorSection(Report r, Set<String> done, List<Idle> idle)
	{
		final Report.Section advisor = r.section("Sell / upgrade advisor", Report.Accent.ORANGE);

		// Expensive armour or boots while a weapon-type upgrade is still missing.
		for (AdvisorRules.Trap trap : AdvisorRules.TRAPS)
		{
			if (advisor.lines.size() >= MAX_ADVISOR_LINES || !owns(trap.ids))
			{
				continue;
			}
			Milestone target = null;
			for (String key : trap.targetKeys)
			{
				final Milestone m = MilestoneLibrary.byKey(key);
				if (m != null && !done.contains(key))
				{
					target = m;
					break;
				}
			}
			if (target == null)
			{
				continue;
			}
			final long value = Format.geNet(prices.price(trap.ids[0]));
			final long cost = costOf(target);
			String line = "Sell " + trap.name + " (~" + Format.gp(value) + ")? " + capitalise(trap.why) + ". Your next weapon-type upgrade is " + target.name;
			if (cost > 0)
			{
				line += " (" + Format.gp(cost) + ").";
				if (r.cash >= cost)
				{
					line += " You can already afford it.";
				}
				else if (r.cash + value >= cost)
				{
					line += " Your cash plus this sale covers it.";
				}
				else
				{
					line += " Even with this sale you would be " + Format.gp(cost - r.cash - value) + " short.";
				}
			}
			else
			{
				line += ".";
			}
			advisor.lines.add(line);
		}

		// Items you own that a better item you also own has replaced.
		for (AdvisorRules.Redundancy rule : AdvisorRules.REDUNDANT)
		{
			if (advisor.lines.size() >= MAX_ADVISOR_LINES || !owns(rule.spareIds) || !owns(rule.betterIds))
			{
				continue;
			}
			int spareId = rule.spareIds[0];
			for (int id : rule.spareIds)
			{
				if (countOf(id) > 0)
				{
					spareId = id;
					break;
				}
			}
			final long value = Format.geNet(prices.price(spareId)) * countOf(spareId);
			advisor.lines.add("Spare " + rule.spareName + " (~" + Format.gp(value) + "): you already have " + rule.betterName
				+ ". Sell or alch it (" + rule.caveat + ").");
		}

		// The biggest piece of idle capital in the bank.
		final List<String> top = new ArrayList<>();
		for (Idle i : idle)
		{
			if (top.size() >= 3 || i.netValue < 100_000)
			{
				break;
			}
			final String name = prices.name(i.itemId);
			top.add(name + (i.qty > 1 ? " x" + i.qty : "") + " (" + Format.gp(i.netValue) + ")");
		}
		if (!top.isEmpty())
		{
			advisor.lines.add("Biggest idle bank items: " + String.join(", ", top) + ".");
		}

		if (advisor.lines.isEmpty())
		{
			advisor.lines.add("Nothing to sell. Your bank has no obvious gear traps or spares.");
		}
	}

	private void addAlchSection(Report r)
	{
		final long nature = Math.max(1L, prices.price(NATURE_RUNE));
		r.naturePrice = nature;
		final int minHa = config.minHaValue();
		final int minProfit = config.minAlchProfit();

		final List<Alch> candidates = new ArrayList<>();
		for (Map.Entry<Integer, Integer> entry : bankCounts.entrySet())
		{
			final int id = entry.getKey();
			if (id == COINS || id == PLATINUM_TOKEN || MilestoneLibrary.isMilestoneItem(id))
			{
				continue;
			}
			if (!prices.tradeable(id))
			{
				continue;
			}
			final int ha = prices.haPrice(id);
			if (ha < minHa)
			{
				continue;
			}
			final long ge = prices.price(id);
			if (ge <= 0)
			{
				continue;
			}
			final long alchNet = ha - nature;
			final long geNet = Format.geNet(ge);
			final long gain = alchNet - geNet;
			if (gain >= minProfit)
			{
				candidates.add(new Alch(prices.name(id), entry.getValue(), alchNet, geNet, gain * entry.getValue()));
			}
		}
		candidates.sort(Comparator.comparingLong((Alch c) -> c.totalGain).reversed());

		final Report.Section alch = r.section("High Alch beats the GE (Nature rune now " + nature + " gp)", Report.Accent.GREEN);
		for (int i = 0; i < Math.min(5, candidates.size()); i++)
		{
			final Alch c = candidates.get(i);
			alch.lines.add(c.name + (c.qty > 1 ? " x" + c.qty : "") + ": alch gives " + Format.gp(c.alchNet)
				+ " each, GE gives " + Format.gp(c.geNet) + " after tax. +" + Format.gp(c.totalGain) + " total.");
		}
		if (alch.lines.isEmpty())
		{
			alch.lines.add("No item in your bank is worth more alched than sold right now.");
		}
	}

	private static String capitalise(String s)
	{
		return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	public void openWebPlanner()
	{
		clientThread.invokeLater(() -> {
			if (client.getGameState() != GameState.LOGGED_IN || client.getLocalPlayer() == null)
			{
				LinkBrowser.browse("https://nextosrsupgrade.com/");
				return;
			}
			final List<String> siteKeys = new ArrayList<>();
			for (String key : doneKeys())
			{
				final Milestone m = MilestoneLibrary.byKey(key);
				if (m != null && m.onSite)
				{
					siteKeys.add(key);
				}
			}
			final String rsn = client.getLocalPlayer().getName();
			final long cashM = Math.max(0, Math.round(cash() / 1_000_000.0));
			final String url = "https://nextosrsupgrade.com/?rsn="
				+ URLEncoder.encode(rsn == null ? "" : rsn, StandardCharsets.UTF_8)
				+ "&owned=" + URLEncoder.encode(String.join(",", siteKeys), StandardCharsets.UTF_8)
				+ "&cash=" + cashM;
			LinkBrowser.browse(url);
			log.debug("Opened Next OSRS Upgrade web planner with {} synced milestones.", siteKeys.size());
		});
	}

	private static final class Idle
	{
		final int itemId;
		final long qty;
		final long netValue;

		Idle(int itemId, long qty, long netValue)
		{
			this.itemId = itemId;
			this.qty = qty;
			this.netValue = netValue;
		}
	}

	private static final class Alch
	{
		final String name;
		final int qty;
		final long alchNet;
		final long geNet;
		final long totalGain;

		Alch(String name, int qty, long alchNet, long geNet, long totalGain)
		{
			this.name = name;
			this.qty = qty;
			this.alchNet = alchNet;
			this.geNet = geNet;
			this.totalGain = totalGain;
		}
	}
}
