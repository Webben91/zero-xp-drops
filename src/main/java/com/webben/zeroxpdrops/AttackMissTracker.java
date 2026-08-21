package com.webben.zeroxpdrops;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

final class AttackMissTracker
{
	private static final int FALLBACK_WAIT_CYCLES = 6;
	private static final int PROJECTILE_GRACE_CYCLES = 2;
	private static final int MAX_PENDING_ATTACKS = 12;
	private final Deque<PendingAttack> pending = new ArrayDeque<>();
	private int lastXpCycle = Integer.MIN_VALUE;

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
		if (lastXpCycle == currentCycle)
		{
			return null;
		}
		lastXpCycle = currentCycle;
		PendingAttack attack = pending.pollFirst();
		return attack == null ? null : attack.resolve();
	}

	ResolvedAttack zeroHitsplat(Object target, MissType fallbackType)
	{
		Iterator<PendingAttack> iterator = pending.iterator();
		while (iterator.hasNext())
		{
			PendingAttack attack = iterator.next();
			if (attack.target == target)
			{
				iterator.remove();
				return attack.resolve();
			}
		}
		return isSupported(fallbackType) ? new ResolvedAttack(fallbackType, target) : null;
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
