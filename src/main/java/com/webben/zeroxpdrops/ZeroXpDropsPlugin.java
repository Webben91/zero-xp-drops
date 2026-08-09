package com.webben.zeroxpdrops;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.FakeXpDrop;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.StatChanged;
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

	@Inject
	private CombatStyleDetector combatStyleDetector;

	private volatile long visibleUntilNanos;
	private volatile long shownAtNanos;
	private volatile int activeDurationMillis;
	private int lastMissTick = Integer.MIN_VALUE;
	private final AttackMissTracker attackMissTracker = new AttackMissTracker();
	private final IncomingHitGuard incomingHitGuard = new IncomingHitGuard();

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
		attackMissTracker.clear();
		incomingHitGuard.clear();
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null || event.getActor() != localPlayer || localPlayer.getAnimation() == -1
			|| !(localPlayer.getInteracting() instanceof NPC))
		{
			return;
		}
		if (DefensiveAnimationFilter.isDefensive(localPlayer.getAnimation())
			|| incomingHitGuard.isIncomingAnimation(localPlayer.getAnimation(), client.getGameCycle()))
		{
			attackMissTracker.clear();
			return;
		}

		MissType type = combatStyleDetector.currentType();
		if (isEnabled(type))
		{
			attackMissTracker.arm(type, client.getGameCycle());
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (isCombatXp(event.getSkill()))
		{
			attackMissTracker.combatXpReceived();
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (event.getActor() == client.getLocalPlayer())
		{
			Player localPlayer = client.getLocalPlayer();
			incomingHitGuard.record(localPlayer == null ? -1 : localPlayer.getAnimation(), client.getGameCycle());
			// Incoming hits may report their defensive animation either before or after this event.
			attackMissTracker.clear();
		}
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		MissType missed = attackMissTracker.poll(client.getGameCycle());
		if (isEnabled(missed))
		{
			triggerMiss();
		}
	}

	@Subscribe
	public void onFakeXpDrop(FakeXpDrop event)
	{
		MissType type = MissType.fromSkill(event.getSkill());
		if (!isEnabled(type))
		{
			return;
		}
		attackMissTracker.clear();
		triggerMiss();
	}

	private void triggerMiss()
	{
		int tick = client.getTickCount();
		if (tick != lastMissTick)
		{
			lastMissTick = tick;
			showOverlay(config.displayDuration());
		}
	}

	private boolean isEnabled(MissType type)
	{
		return type == MissType.MELEE && config.showMelee()
			|| type == MissType.RANGED && config.showRanged()
			|| type == MissType.MAGIC && config.showMagic();
	}

	private static boolean isCombatXp(Skill skill)
	{
		return skill == Skill.ATTACK || skill == Skill.STRENGTH || skill == Skill.DEFENCE
			|| skill == Skill.RANGED || skill == Skill.MAGIC || skill == Skill.HITPOINTS;
	}

	void showOverlay(int durationMillis)
	{
		long now = System.nanoTime();
		shownAtNanos = now;
		activeDurationMillis = Math.max(1, durationMillis);
		visibleUntilNanos = now + activeDurationMillis * 1_000_000L;
	}

	long visibleMillisRemaining()
	{
		if (config.previewOverlay())
		{
			return Long.MAX_VALUE;
		}
		return Math.max(0L, (visibleUntilNanos - System.nanoTime()) / 1_000_000L);
	}

	double animationProgress()
	{
		if (config.previewOverlay())
		{
			return 0.0;
		}
		long elapsedNanos = Math.max(0L, System.nanoTime() - shownAtNanos);
		return Math.max(0.0, Math.min(1.0, elapsedNanos / (activeDurationMillis * 1_000_000.0)));
	}
}
