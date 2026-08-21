package com.webben.zeroxpdrops;

import com.google.inject.Provides;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.Skill;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.FakeXpDrop;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.events.StatChanged;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Zero XP Drops",
	description = "Shows MISS or 0 when an attack gives no combat XP",
	tags = {"xp", "experience", "miss", "combat", "melee", "ranged", "magic", "overlay"}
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
	private ZeroXpDropSceneOverlay sceneOverlay;

	@Inject
	private CombatStyleDetector combatStyleDetector;

	private volatile long visibleUntilNanos;
	private volatile long shownAtNanos;
	private volatile int activeDurationMillis;
	private int lastMissTick = Integer.MIN_VALUE;
	private Actor activeTarget;
	private final AttackMissTracker attackMissTracker = new AttackMissTracker();
	private final IncomingHitGuard incomingHitGuard = new IncomingHitGuard();
	private final Map<Projectile, Integer> trackedProjectiles = new IdentityHashMap<>();
	private final Map<Skill, Integer> lastSkillXp = new EnumMap<>(Skill.class);
	private int xpBatchCycle = Integer.MIN_VALUE;
	private int xpBatchPrimaryXp;
	private AttackMissTracker.ResolvedAttack xpBatchAttack;

	@Provides
	ZeroXpDropsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ZeroXpDropsConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		overlayManager.add(sceneOverlay);
		for (Skill skill : Skill.values())
		{
			if (isCombatXp(skill))
			{
				lastSkillXp.put(skill, client.getSkillExperience(skill));
			}
		}
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		overlayManager.remove(sceneOverlay);
		visibleUntilNanos = 0L;
		lastMissTick = Integer.MIN_VALUE;
		attackMissTracker.clear();
		incomingHitGuard.clear();
		activeTarget = null;
		trackedProjectiles.clear();
		lastSkillXp.clear();
		xpBatchCycle = Integer.MIN_VALUE;
		xpBatchPrimaryXp = 0;
		xpBatchAttack = null;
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
			return;
		}

		MissType type = combatStyleDetector.currentType();
		if (isEnabled(type))
		{
			attackMissTracker.arm(type, client.getGameCycle(), localPlayer.getAnimation(), localPlayer.getInteracting());
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (isCombatXp(event.getSkill()))
		{
			int currentCycle = client.getGameCycle();
			if (xpBatchCycle != currentCycle)
			{
				finishXpBatch();
				xpBatchCycle = currentCycle;
				xpBatchAttack = attackMissTracker.combatXpReceived(currentCycle);
			}

			Integer previousXp = lastSkillXp.put(event.getSkill(), event.getXp());
			int gained = previousXp == null ? 0 : event.getXp() - previousXp;
			if (event.getSkill() != Skill.HITPOINTS && gained > 0)
			{
				xpBatchPrimaryXp += gained;
			}
		}
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile projectile = event.getProjectile();
		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null || projectile == null || !isLocalProjectile(projectile, localPlayer)
			|| trackedProjectiles.containsKey(projectile))
		{
			return;
		}
		Actor target = projectile.getTargetActor();
		if (!(target instanceof NPC) && localPlayer.getInteracting() instanceof NPC)
		{
			target = localPlayer.getInteracting();
		}
		if (!(target instanceof NPC))
		{
			return;
		}

		trackedProjectiles.put(projectile, projectile.getEndCycle());
		MissType type = combatStyleDetector.currentType();
		if (isEnabled(type))
		{
			attackMissTracker.projectile(type, client.getGameCycle(), projectile.getEndCycle(), target);
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (event.getActor() == client.getLocalPlayer())
		{
			Player localPlayer = client.getLocalPlayer();
			int animation = localPlayer == null ? -1 : localPlayer.getAnimation();
			incomingHitGuard.record(animation, client.getGameCycle());
			// Only cancel an animation that was itself the incoming block animation. A real outgoing
			// attack may still be waiting for its XP event when the player is hit.
			if (attackMissTracker.cancelIfAnimation(animation))
			{
				return;
			}
		}
		else if (event.getHitsplat() != null && event.getHitsplat().isMine())
		{
			if (event.getHitsplat().getAmount() == 0)
			{
				AttackMissTracker.ResolvedAttack missed = attackMissTracker.zeroHitsplat(
					event.getActor(), combatStyleDetector.currentType(), client.getGameCycle());
				if (missed != null && isEnabled(missed.getType()))
				{
					triggerMiss((Actor) missed.getTarget());
				}
			}
			else
			{
				attackMissTracker.successfulHitsplat(event.getActor(), client.getGameCycle());
			}
		}
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		int gameCycle = client.getGameCycle();
		if (xpBatchCycle != Integer.MIN_VALUE && gameCycle > xpBatchCycle + 3)
		{
			finishXpBatch();
		}
		Iterator<Map.Entry<Projectile, Integer>> projectiles = trackedProjectiles.entrySet().iterator();
		while (projectiles.hasNext())
		{
			if (projectiles.next().getValue() + 5 < gameCycle)
			{
				projectiles.remove();
			}
		}

		for (AttackMissTracker.ResolvedAttack missed : attackMissTracker.poll(gameCycle))
		{
			if (isEnabled(missed.getType()))
			{
				triggerMiss((Actor) missed.getTarget());
			}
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
		Player localPlayer = client.getLocalPlayer();
		triggerMiss(localPlayer == null ? null : localPlayer.getInteracting());
	}

	private void triggerMiss(Actor target)
	{
		int tick = client.getTickCount();
		if (tick != lastMissTick)
		{
			lastMissTick = tick;
			activeTarget = target;
			showOverlay(config.framesPerDrop() * 20);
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

	private static boolean isLocalProjectile(Projectile projectile, Player localPlayer)
	{
		if (projectile.getSourceActor() != null)
		{
			return projectile.getSourceActor() == localPlayer;
		}
		WorldPoint source = projectile.getSourcePoint();
		WorldPoint player = localPlayer.getWorldLocation();
		return source != null && player != null && source.distanceTo(player) == 0;
	}

	double animationElapsedSeconds()
	{
		return animationProgress() * activeDurationMillis / 1000.0;
	}

	Actor activeTarget()
	{
		return activeTarget;
	}

	private void finishXpBatch()
	{
		int minimumXp = config.minimumValidXpDrop();
		if (minimumXp > 0 && xpBatchPrimaryXp > 0 && xpBatchPrimaryXp < minimumXp
			&& xpBatchAttack != null && isEnabled(xpBatchAttack.getType())
			&& !attackMissTracker.hasSuccessfulHitsplat(xpBatchAttack.getTarget(), xpBatchCycle))
		{
			triggerMiss((Actor) xpBatchAttack.getTarget());
		}
		xpBatchCycle = Integer.MIN_VALUE;
		xpBatchPrimaryXp = 0;
		xpBatchAttack = null;
	}
}
