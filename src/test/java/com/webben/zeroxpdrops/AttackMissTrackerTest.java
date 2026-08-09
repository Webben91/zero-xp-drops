package com.webben.zeroxpdrops;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AttackMissTrackerTest
{
	@Test
	public void reportsMissWhenNoXpArrives()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		tracker.arm(MissType.MELEE, 100);
		assertEquals(MissType.UNSUPPORTED, tracker.poll(101));
		assertEquals(MissType.MELEE, tracker.poll(102));
		assertEquals(MissType.UNSUPPORTED, tracker.poll(103));
	}

	@Test
	public void combatXpCancelsPendingMiss()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		tracker.arm(MissType.RANGED, 20);
		tracker.combatXpReceived();
		assertEquals(MissType.UNSUPPORTED, tracker.poll(30));
	}

	@Test
	public void latestAttackReplacesEarlierAnimation()
	{
		AttackMissTracker tracker = new AttackMissTracker();
		tracker.arm(MissType.MELEE, 10);
		tracker.arm(MissType.RANGED, 11);
		assertEquals(MissType.UNSUPPORTED, tracker.poll(12));
		assertEquals(MissType.RANGED, tracker.poll(13));
	}
}

