package com.webben.zeroxpdrops;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.events.FakeXpDrop;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Zero XP Drops",
	description = "Shows a customizable MISS or 0 when a melee or ranged attack misses",
	tags = {"xp", "experience", "miss", "combat", "melee", "ranged", "overlay"}
)
public class ZeroXpDropsPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ZeroXpDropsConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ZeroXpDropOverlay overlay;

	private volatile long visibleUntilNanos;
	private int lastMissTick = Integer.MIN_VALUE;

	@Provides
	ZeroXpDropsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ZeroXpDropsConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		visibleUntilNanos = 0L;
		lastMissTick = Integer.MIN_VALUE;
	}

	@Subscribe
	public void onFakeXpDrop(FakeXpDrop event)
	{
		MissType type = MissType.fromSkill(event.getSkill());
		if (type == MissType.UNSUPPORTED
			|| type == MissType.MELEE && !config.showMelee()
			|| type == MissType.RANGED && !config.showRanged())
		{
			return;
		}

		int tick = client.getTickCount();
		if (tick == lastMissTick)
		{
			return;
		}
		lastMissTick = tick;
		showOverlay(config.displayDuration());
	}

	void showOverlay(int durationMillis)
	{
		visibleUntilNanos = System.nanoTime() + durationMillis * 1_000_000L;
	}

	long visibleMillisRemaining()
	{
		if (config.previewOverlay())
		{
			return Long.MAX_VALUE;
		}
		return Math.max(0L, (visibleUntilNanos - System.nanoTime()) / 1_000_000L);
	}
}
