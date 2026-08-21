package com.webben.zeroxpdrops;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

final class AttackMissTracker
{
	private static final int FALLBACK_WAIT_CYCLES = 45;
	private static final int PROJECTILE_GRACE_CYCLES = 2;
	private static final int ATTEMPT_GROUP_CYCLES = 8;
	private static final int EVENT_ORDER_CYCLES = 3;
	private static final int MAX_PENDING_ATTACKS = 12;
	private final Deque<PendingAttack> pending = new ArrayDeque<>();
	private int lastXpCycle = Integer.MIN_VALUE;
	private int ignoreXpThroughCycle = Integer.MIN_VALUE;
	private Object lastResolvedTarget;
	private int lastResolvedCycle = Integer.MIN_VALUE;
	private Object lastSuccessfulTarget;
	private int lastSuccessfulCycle = Integer.MIN_VALUE;

	void arm(MissType type, int currentCycle, int animationId, Object target)
	{
		if (!isSupported(type))
		{
			return;
		}

		PendingAttack newest = pending.peekLast();
		if (newest != null && newest.startedCycle == currentCycle && newest.animationId == animationId)
		{
			return;
		}

		add(new PendingAttack(type, currentCycle, currentCycle + FALLBACK_WAIT_CYCLES, animationId, target));
	}

	void projectile(MissType type, int currentCycle, int endCycle, Object target)
	{
		if (!isSupported(type))
		{
			return;
		}
		if (target == lastResolvedTarget && cycleDistance(currentCycle, lastResolvedCycle) <= EVENT_ORDER_CYCLES)
		{
			return;
		}

		PendingAttack match = null;
		Iterator<PendingAttack> descending = pending.descendingIterator();
		while (descending.hasNext())
		{
			PendingAttack attack = descending.next();
			if (!attack.projectileTimed && attack.target == target && currentCycle - attack.startedCycle <= FALLBACK_WAIT_CYCLES)
			{
				match = attack;
				break;
			}
		}

		int resolveCycle = Math.max(currentCycle + 1, endCycle + PROJECTILE_GRACE_CYCLES);
		if (match == null)
		{
			match = new PendingAttack(type, currentCycle, resolveCycle, -1, target);
			add(match);
		}
		else
		{
			match.resolveCycle = resolveCycle;
		}
		match.projectileTimed = true;
	}

	ResolvedAttack combatXpReceived(int currentCycle)
	{
		// Attack, hitpoints and defensive XP can all change during one XP drop.
		if (lastXpCycle == currentCycle || currentCycle <= ignoreXpThroughCycle)
		{
			return null;
		}
		lastXpCycle = currentCycle;
		PendingAttack attack = pending.pollFirst();
		if (attack == null)
		{
			return null;
		}
		removeDuplicates(attack);
		rememberResolved(attack.target, currentCycle);
		return attack.resolve();
	}

	ResolvedAttack zeroHitsplat(Object target, MissType fallbackType, int currentCycle)
	{
		PendingAttack attack = removeFirstGroupForTarget(target);
		rememberResolved(target, currentCycle);
		return attack == null
			? (isSupported(fallbackType) ? new ResolvedAttack(fallbackType, target) : null)
			: attack.resolve();
	}

	void successfulHitsplat(Object target, int currentCycle)
	{
		lastSuccessfulTarget = target;
		lastSuccessfulCycle = currentCycle;
		if (target == lastResolvedTarget && cycleDistance(currentCycle, lastResolvedCycle) <= EVENT_ORDER_CYCLES)
		{
			return;
		}

		PendingAttack attack = removeFirstGroupForTarget(target);
		if (attack != null)
		{
			rememberResolved(target, currentCycle);
			ignoreXpThroughCycle = currentCycle + EVENT_ORDER_CYCLES;
		}
	}

	boolean hasSuccessfulHitsplat(Object target, int eventCycle)
	{
		return target != null && target == lastSuccessfulTarget
			&& Math.abs((long) eventCycle - lastSuccessfulCycle) <= EVENT_ORDER_CYCLES;
	}

	boolean cancelIfAnimation(int animationId)
	{
		if (animationId == -1)
		{
			return false;
		}

		Iterator<PendingAttack> descending = pending.descendingIterator();
		while (descending.hasNext())
		{
			PendingAttack attack = descending.next();
			if (attack.animationId == animationId && !attack.projectileTimed)
			{
				descending.remove();
				return true;
			}
		}
		return false;
	}

	List<ResolvedAttack> poll(int currentCycle)
	{
		List<ResolvedAttack> resolved = new ArrayList<>();
		Iterator<PendingAttack> iterator = pending.iterator();
		while (iterator.hasNext())
		{
			PendingAttack attack = iterator.next();
			if (currentCycle >= attack.resolveCycle)
			{
				resolved.add(attack.resolve());
				iterator.remove();
			}
		}
		return resolved;
	}

	void clear()
	{
		pending.clear();
		lastXpCycle = Integer.MIN_VALUE;
		ignoreXpThroughCycle = Integer.MIN_VALUE;
		lastResolvedTarget = null;
		lastResolvedCycle = Integer.MIN_VALUE;
		lastSuccessfulTarget = null;
		lastSuccessfulCycle = Integer.MIN_VALUE;
	}

	int size()
	{
		return pending.size();
	}

	private void add(PendingAttack attack)
	{
		while (pending.size() >= MAX_PENDING_ATTACKS)
		{
			pending.removeFirst();
		}
		pending.addLast(attack);
	}

	private PendingAttack removeFirstGroupForTarget(Object target)
	{
		PendingAttack first = null;
		Iterator<PendingAttack> iterator = pending.iterator();
		while (iterator.hasNext())
		{
			PendingAttack attack = iterator.next();
			if (attack.target == target)
			{
				first = attack;
				iterator.remove();
				break;
			}
		}
		if (first != null)
		{
			removeDuplicates(first);
		}
		return first;
	}

	private void removeDuplicates(PendingAttack resolved)
	{
		Iterator<PendingAttack> iterator = pending.iterator();
		while (iterator.hasNext())
		{
			PendingAttack attack = iterator.next();
			if (attack.target == resolved.target
				&& cycleDistance(attack.startedCycle, resolved.startedCycle) <= ATTEMPT_GROUP_CYCLES)
			{
				iterator.remove();
			}
		}
	}

	private void rememberResolved(Object target, int currentCycle)
	{
		lastResolvedTarget = target;
		lastResolvedCycle = currentCycle;
	}

	private static long cycleDistance(int later, int earlier)
	{
		return Math.max(0L, (long) later - earlier);
	}

	private static boolean isSupported(MissType type)
	{
		return type != null && type != MissType.UNSUPPORTED;
	}

	static final class ResolvedAttack
	{
		private final MissType type;
		private final Object target;

		private ResolvedAttack(MissType type, Object target)
		{
			this.type = type;
			this.target = target;
		}

		MissType getType()
		{
			return type;
		}

		Object getTarget()
		{
			return target;
		}
	}

	private static final class PendingAttack
	{
		private final MissType type;
		private final int startedCycle;
		private int resolveCycle;
		private final int animationId;
		private final Object target;
		private boolean projectileTimed;

		private PendingAttack(MissType type, int startedCycle, int resolveCycle, int animationId, Object target)
		{
			this.type = type;
			this.startedCycle = startedCycle;
			this.resolveCycle = resolveCycle;
			this.animationId = animationId;
			this.target = target;
		}

		private ResolvedAttack resolve()
		{
			return new ResolvedAttack(type, target);
		}
	}
}
