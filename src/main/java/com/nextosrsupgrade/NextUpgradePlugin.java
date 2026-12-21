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
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.ItemID;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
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
	description = "Scans your bank for owned progression milestones, profitable High Alchs and low-ROI gear traps, with 1-click sync to nextosrsupgrade.com",
	tags = {"progression", "bank", "alch", "gear", "upgrade", "planner", "ironman"}
)
public class NextUpgradePlugin extends Plugin
{
	private static final Map<Integer, String> MILESTONE_ITEM_MAP = new HashMap<>();
	static
	{
		MILESTONE_ITEM_MAP.put(ItemID.DRAGON_SCIMITAR, "d_scim");
		MILESTONE_ITEM_MAP.put(ItemID.HELM_OF_NEITIZNOT, "neitiznot");
		MILESTONE_ITEM_MAP.put(ItemID.BARROWS_GLOVES, "bgloves");
		MILESTONE_ITEM_MAP.put(ItemID.DRAGON_DEFENDER, "ddef");
		MILESTONE_ITEM_MAP.put(ItemID.FIGHTER_TORSO, "torso");
		MILESTONE_ITEM_MAP.put(ItemID.DRAGON_BOOTS, "dboots");
		MILESTONE_ITEM_MAP.put(ItemID.SLAYER_HELMET_I, "slayhelm");
		MILESTONE_ITEM_MAP.put(ItemID.FIRE_CAPE, "firecape");
		MILESTONE_ITEM_MAP.put(ItemID.ABYSSAL_WHIP, "whip");
		MILESTONE_ITEM_MAP.put(ItemID.AVAS_ASSEMBLER, "assembler");
		MILESTONE_ITEM_MAP.put(ItemID.OCCULT_NECKLACE, "occult");
		MILESTONE_ITEM_MAP.put(ItemID.TOXIC_BLOWPIPE, "blowpipe");
		MILESTONE_ITEM_MAP.put(ItemID.TOXIC_BLOWPIPE_EMPTY, "blowpipe");
		MILESTONE_ITEM_MAP.put(ItemID.OSMUMTENS_FANG, "fang");
		MILESTONE_ITEM_MAP.put(ItemID.LIGHTBEARER, "lightbearer");
		MILESTONE_ITEM_MAP.put(ItemID.NECKLACE_OF_ANGUISH, "anguish");
		MILESTONE_ITEM_MAP.put(ItemID.BANDOS_CHESTPLATE, "bandos");
		MILESTONE_ITEM_MAP.put(ItemID.BOW_OF_FAERDHINEN, "bowfa");
		MILESTONE_ITEM_MAP.put(ItemID.BOW_OF_FAERDHINEN_C, "bowfa");
		MILESTONE_ITEM_MAP.put(ItemID.FEROCIOUS_GLOVES, "ferocious");
		MILESTONE_ITEM_MAP.put(ItemID.INFERNAL_CAPE, "inferno");
		MILESTONE_ITEM_MAP.put(ItemID.TUMEKENS_SHADOW, "shadow");
		MILESTONE_ITEM_MAP.put(ItemID.TUMEKENS_SHADOW_UNCHARGED, "shadow");
		MILESTONE_ITEM_MAP.put(ItemID.TWISTED_BOW, "tbow");
	}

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
	private final Set<Integer> allOwnedItemIds = new HashSet<>();
	private final Set<String> ownedMilestoneKeys = new HashSet<>();
	private long liquidGp = 0;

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
	}

	@Override
	protected void shutDown()
	{
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
		}
		bankCounts.clear();
		allOwnedItemIds.clear();
		ownedMilestoneKeys.clear();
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
			bankCounts.clear();
			for (Item item : container.getItems())
			{
				if (item.getId() > 0 && item.getQuantity() > 0)
				{
					bankCounts.merge(item.getId(), item.getQuantity(), Integer::sum);
					allOwnedItemIds.add(item.getId());
				}
			}
			analyzeBank();
		}
		else if (id == InventoryID.EQUIPMENT.getId() || id == InventoryID.INVENTORY.getId())
		{
			for (Item item : container.getItems())
			{
				if (item.getId() > 0 && item.getQuantity() > 0)
				{
					allOwnedItemIds.add(item.getId());
				}
			}
			updateMilestoneKeys();
		}
	}

	private void updateMilestoneKeys()
	{
		ownedMilestoneKeys.clear();
		for (Integer itemId : allOwnedItemIds)
		{
			final String key = MILESTONE_ITEM_MAP.get(itemId);
			if (key != null)
			{
				ownedMilestoneKeys.add(key);
			}
		}
	}

	private void analyzeBank()
	{
		updateMilestoneKeys();

		final long coins = bankCounts.getOrDefault(ItemID.COINS_995, 0);
		final long plat = bankCounts.getOrDefault(ItemID.PLATINUM_TOKEN, 0) * 1000L;
		liquidGp = coins + plat;

		final int naturePrice = Math.max(80, itemManager.getItemPrice(ItemID.NATURE_RUNE));
		final int minHa = config.minHaValue();
		final int minProfit = config.minAlchProfit();

		final List<AlchCandidate> alchCandidates = new ArrayList<>();
		for (Map.Entry<Integer, Integer> entry : bankCounts.entrySet())
		{
			final int itemId = entry.getKey();
			final int qty = entry.getValue();
			final ItemComposition comp = itemManager.getItemComposition(itemId);
			if (comp == null || !comp.isTradeable())
			{
				continue;
			}
			final int ha = comp.getHaPrice();
			if (ha < minHa)
			{
				continue;
			}
			final int ge = itemManager.getItemPrice(itemId);
			final int netAlchDiff = (ha - naturePrice) - ge;
			if (ge > 0 && netAlchDiff >= minProfit)
			{
				alchCandidates.add(new AlchCandidate(comp.getName(), qty, ha, (long) netAlchDiff * qty));
			}
		}

		alchCandidates.sort(Comparator.comparingLong((AlchCandidate c) -> c.totalBonusGp).reversed());
		final List<String> alchLines = new ArrayList<>();
		for (int i = 0; i < Math.min(5, alchCandidates.size()); i++)
		{
			final AlchCandidate c = alchCandidates.get(i);
			alchLines.add(String.format("%s x%d (Alch %s, +%s vs GE)", c.name, c.qty, fmtGp(c.haPrice), fmtGp(c.totalBonusGp)));
		}

		final List<String> sellLines = new ArrayList<>();
		if (allOwnedItemIds.contains(ItemID.BANDOS_CHESTPLATE) && !ownedMilestoneKeys.contains("fang"))
		{
			sellLines.add("Sell Bandos Chestplate -> Buy Osmumten's Fang (+40% Boss DPS)");
		}
		if (allOwnedItemIds.contains(ItemID.PRIMORDIAL_BOOTS) && (!ownedMilestoneKeys.contains("fang") || !ownedMilestoneKeys.contains("bowfa")))
		{
			sellLines.add("Sell Primordial Boots -> Keep Dragon Boots, invest in weapon");
		}
		if (allOwnedItemIds.contains(ItemID.PEGASIAN_BOOTS) && !ownedMilestoneKeys.contains("bowfa"))
		{
			sellLines.add("Sell Pegasian Boots -> Very low DPS/GP, fund Bowfa or Anguish");
		}
		if (sellLines.isEmpty())
		{
			sellLines.add("No major low-ROI gear traps detected in your bank.");
		}

		final String summary = String.format("Cash: %s | Milestones: %d/24", fmtGp(liquidGp), ownedMilestoneKeys.size());
		SwingUtilities.invokeLater(() -> panel.updateAnalysis(summary, alchLines, sellLines));
	}

	public void openWebPlanner()
	{
		clientThread.invokeLater(() -> {
			if (client.getGameState() != GameState.LOGGED_IN || client.getLocalPlayer() == null)
			{
				LinkBrowser.browse("https://nextosrsupgrade.com/");
				return;
			}
			updateMilestoneKeys();
			final String rsn = client.getLocalPlayer().getName();
			final String ownedParam = String.join(",", ownedMilestoneKeys);
			final long cashM = Math.max(0, Math.round(liquidGp / 1_000_000.0));
			final String url = "https://nextosrsupgrade.com/?rsn="
				+ URLEncoder.encode(rsn == null ? "" : rsn, StandardCharsets.UTF_8)
				+ "&owned=" + URLEncoder.encode(ownedParam, StandardCharsets.UTF_8)
				+ "&cash=" + cashM;
			LinkBrowser.browse(url);
			log.debug("Opened Next OSRS Upgrade web planner with {} owned milestones.", ownedMilestoneKeys.size());
		});
	}

	private static String fmtGp(long n)
	{
		if (n >= 1_000_000_000L)
		{
			return String.format("%.2fB", n / 1e9);
		}
		if (n >= 1_000_000L)
		{
			return String.format("%.1fM", n / 1e6);
		}
		if (n >= 1_000L)
		{
			return String.format("%.0fK", n / 1e3);
		}
		return n + " GP";
	}

	private static class AlchCandidate
	{
		final String name;
		final int qty;
		final int haPrice;
		final long totalBonusGp;

		AlchCandidate(String name, int qty, int haPrice, long totalBonusGp)
		{
			this.name = name;
			this.qty = qty;
			this.haPrice = haPrice;
			this.totalBonusGp = totalBonusGp;
		}
	}
}
