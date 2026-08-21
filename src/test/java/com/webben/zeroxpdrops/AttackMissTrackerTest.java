package com.webben.zeroxpdrops;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

public class AttackMissTrackerTest
{
	@Test
	public void reportsMissWhenNoXpArrives()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		Object target = new Object();
		tracker.arm(MissType.MELEE, 100, 422, target);
		assertTrue(tracker.poll(105).isEmpty());
		List<AttackMissTracker.ResolvedAttack> resolved = tracker.poll(106);
		assertEquals(1, resolved.size());
		assertEquals(MissType.MELEE, resolved.get(0).getType());
		assertEquals(target, resolved.get(0).getTarget());
	}

	@Test
	public void queuesFastConsecutiveAttacks()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		tracker.arm(MissType.RANGED, 10, 5061, new Object());
		tracker.arm(MissType.RANGED, 12, 5061, new Object());
		assertEquals(2, tracker.size());
		assertEquals(1, tracker.poll(16).size());
		assertEquals(1, tracker.poll(18).size());
	}

	@Test
	public void xpBatchCancelsOnlyOneAttack()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		tracker.arm(MissType.RANGED, 10, 5061, new Object());
		tracker.arm(MissType.RANGED, 12, 5061, new Object());
		assertEquals(MissType.RANGED, tracker.combatXpReceived(13).getType());
		assertNull(tracker.combatXpReceived(13));
		assertEquals(1, tracker.size());
	}

	@Test
	public void projectileDelaysResolutionUntilImpact()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		Object target = new Object();
		tracker.arm(MissType.MAGIC, 20, 1167, target);
		tracker.projectile(MissType.MAGIC, 21, 35, target);
		assertTrue(tracker.poll(26).isEmpty());
		assertTrue(tracker.poll(36).isEmpty());
		assertEquals(MissType.MAGIC, tracker.poll(37).get(0).getType());
	}

	@Test
	public void zeroHitsplatResolvesMatchingTarget()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		Object first = new Object();
		Object second = new Object();
		tracker.arm(MissType.MELEE, 10, 422, first);
		tracker.arm(MissType.RANGED, 11, 5061, second);
		assertEquals(MissType.RANGED, tracker.zeroHitsplat(second, MissType.MELEE).getType());
		assertEquals(1, tracker.size());
	}

	@Test
	public void incomingAnimationOnlyCancelsMatchingFallback()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		tracker.arm(MissType.MELEE, 10, 422, new Object());
		assertFalse(tracker.cancelIfAnimation(424));
		assertEquals(1, tracker.size());
		assertTrue(tracker.cancelIfAnimation(422));
		assertEquals(0, tracker.size());
	}
}
