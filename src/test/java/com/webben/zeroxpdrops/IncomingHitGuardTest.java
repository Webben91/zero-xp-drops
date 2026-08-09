package com.webben.zeroxpdrops;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class IncomingHitGuardTest
{
	@Test
	public void rejectsMatchingAnimationAcrossEventOrderWindow()
	{
		IncomingHitGuard guard = new IncomingHitGuard();
		guard.record(424, 100);
		assertTrue(guard.isIncomingAnimation(424, 100));
		assertTrue(guard.isIncomingAnimation(424, 103));
		assertFalse(guard.isIncomingAnimation(424, 104));
	}

	@Test
	public void doesNotRejectDifferentPlayerAttackAnimation()
	{
		IncomingHitGuard guard = new IncomingHitGuard();
		guard.record(424, 100);
		assertTrue(guard.isIncomingAnimation(422, 100));
		assertFalse(guard.isIncomingAnimation(422, 101));
		assertFalse(guard.isIncomingAnimation(423, 101));
	}

	@Test
	public void clearRemovesRecordedIncomingAnimation()
	{
		IncomingHitGuard guard = new IncomingHitGuard();
		guard.record(424, 100);
		guard.clear();
		assertFalse(guard.isIncomingAnimation(424, 101));
	}
}
