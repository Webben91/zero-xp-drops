package com.webben.zeroxpdrops;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

final class AttackMissTracker
{
	private static final int MAX_PENDING_ATTACKS = 8;
	private final Deque<PendingAttack> pending = new ArrayDeque<>();
	private int lastHitpointsXpTick = Integer.MIN_VALUE;

	boolean attackAnimation(MissType type, int currentTick, int currentCycle, int resolveCycle,
		Object target, boolean repeatedAnimation)
	{
		if (!isSupported(type) || target == null || wasRecentlyConfirmed(currentTick, repeatedAnimation))
		{
			return false;
		}

		PendingAttack existing = findDuplicate(type, currentTick, target);
		if (existing != null)
		{
			existing.resolveCycle = Math.max(existing.resolveCycle, resolveCycle);
			return false;
		}

		add(type, currentTick, currentCycle, resolveCycle, target);
		return true;
	}

	ResolvedAttack hitpointsXpReceived(int currentTick, int currentCycle)
	{
		lastHitpointsXpTick = currentTick;

		PendingAttack best = null;
		for (PendingAttack attack : pending)
		{
			if (attack.startedCycle <= currentCycle
				&& (best == null || attack.resolveCycle < best.resolveCycle))
			{
				best = attack;
			}
		}
		if (best == null)
		{
			return null;
		}

		pending.remove(best);
		return best.resolve();
	}

	List<ResolvedAttack> pollMisses(int currentCycle)
	{
		List<ResolvedAttack> misses = new ArrayList<>();
		Iterator<PendingAttack> iterator = pending.iterator();
		while (iterator.hasNext())
		{
			PendingAttack attack = iterator.next();
			if (currentCycle >= attack.resolveCycle)
			{
				misses.add(attack.resolve());
				iterator.remove();
			}
		}
		return misses;
	}

	void clear()
	{
		pending.clear();
		lastHitpointsXpTick = Integer.MIN_VALUE;
	}

	int size()
	{
		return pending.size();
	}

	private void add(MissType type, int currentTick, int currentCycle, int resolveCycle, Object target)
	{
		while (pending.size() >= MAX_PENDING_ATTACKS)
		{
			pending.removeFirst();
		}
		pending.addLast(new PendingAttack(type, currentTick, currentCycle,
			Math.max(currentCycle + 1, resolveCycle), target));
	}

	private PendingAttack findDuplicate(MissType type, int currentTick, Object target)
	{
		for (PendingAttack attack : pending)
		{
			if (attack.startedTick == currentTick && attack.target == target && attack.type == type)
			{
				return attack;
			}
		}
		return null;
	}

	private boolean wasRecentlyConfirmed(int currentTick, boolean repeatedAnimation)
	{
		long tickDifference = (long) currentTick - lastHitpointsXpTick;
		return tickDifference == 0 || repeatedAnimation && tickDifference == 1;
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
		private final int startedTick;
		private final int startedCycle;
		private int resolveCycle;
		private final Object target;

		private PendingAttack(MissType type, int startedTick, int startedCycle, int resolveCycle, Object target)
		{
			this.type = type;
			this.startedTick = startedTick;
			this.startedCycle = startedCycle;
			this.resolveCycle = resolveCycle;
			this.target = target;
		}

		private ResolvedAttack resolve()
		{
			return new ResolvedAttack(type, target);
		}
	}
}
