package com.webben.zeroxpdrops;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

public class AttackMissTrackerTest
{
	@Test
	public void reportsMissAfterResolutionWindow()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		Object target = new Object();
		tracker.attackAnimation(MissType.MELEE, 10, 100, 104, target);

		assertTrue(tracker.pollMisses(103).isEmpty());
		List<AttackMissTracker.ResolvedAttack> misses = tracker.pollMisses(104);
		assertEquals(1, misses.size());
		assertEquals(MissType.MELEE, misses.get(0).getType());
		assertEquals(target, misses.get(0).getTarget());
	}

	@Test
	public void hitpointsXpCancelsAttack()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		tracker.attackAnimation(MissType.MELEE, 10, 100, 104, new Object());

		tracker.hitpointsXpReceived(10, 102);
		assertTrue(tracker.pollMisses(104).isEmpty());
		assertEquals(0, tracker.size());
	}

	@Test
	public void fastConsecutiveAttacksRemainSeparate()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		Object target = new Object();
		tracker.attackAnimation(MissType.RANGED, 50, 500, 504, target);
		tracker.attackAnimation(MissType.RANGED, 52, 560, 564, target);

		tracker.hitpointsXpReceived(50, 502);
		assertEquals(1, tracker.size());
		assertEquals(1, tracker.pollMisses(564).size());
	}

	@Test
	public void xpBeforeAnimationDoesNotCreatePhantomMiss()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		Object target = new Object();
		tracker.hitpointsXpReceived(60, 600);

		assertFalse(tracker.attackAnimation(MissType.MAGIC, 60, 620, 624, target));
		assertEquals(0, tracker.size());
	}

	@Test
	public void hpXpProtectsEntireServerTick()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		Object target = new Object();
		tracker.hitpointsXpReceived(70, 700);

		assertFalse(tracker.attackAnimation(MissType.RANGED, 70, 730, 734, target));
		assertEquals(0, tracker.size());
	}
}
