package com.webben.zeroxpdrops;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AttackAnimationStartDetectorTest
{
	@Test
	public void detectsNewAnimationOnce()
	{
		AttackAnimationStartDetector detector = new AttackAnimationStartDetector();
		assertEquals(AttackAnimationStartDetector.Start.NEW_ANIMATION, detector.observe(5061, 0));
		assertEquals(AttackAnimationStartDetector.Start.NONE, detector.observe(5061, 0));
		assertEquals(AttackAnimationStartDetector.Start.NONE, detector.observe(5061, 1));
	}

	@Test
	public void detectsSameAnimationOnlyWhenItRestartsAtFrameZero()
	{
		AttackAnimationStartDetector detector = new AttackAnimationStartDetector();
		detector.observe(5061, 0);
		detector.observe(5061, 1);
		detector.observe(5061, 3);

		assertEquals(AttackAnimationStartDetector.Start.REPEATED_ANIMATION, detector.observe(5061, 0));
		assertEquals(AttackAnimationStartDetector.Start.NONE, detector.observe(5061, 0));
	}

	@Test
	public void ignoresInternalFrameRewindsAndAnimationEnd()
	{
		AttackAnimationStartDetector detector = new AttackAnimationStartDetector();
		detector.observe(12397, 0);
		detector.observe(12397, 5);

		assertEquals(AttackAnimationStartDetector.Start.NONE, detector.observe(12397, 2));
		assertEquals(AttackAnimationStartDetector.Start.NONE, detector.observe(-1, 0));
	}
}
