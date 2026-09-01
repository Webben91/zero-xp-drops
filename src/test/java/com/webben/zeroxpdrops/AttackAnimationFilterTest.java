package com.webben.zeroxpdrops;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AttackAnimationFilterTest
{
	@Test
	public void recognisesCommonCombatAnimations()
	{
		assertTrue(AttackAnimationFilter.isAttack(422));
		assertTrue(AttackAnimationFilter.isAttack(5061));
		assertTrue(AttackAnimationFilter.isAttack(1167));
		assertTrue(AttackAnimationFilter.isAttack(12397));
		assertTrue(AttackAnimationFilter.isAttack(1162));
		assertTrue(AttackAnimationFilter.isAttack(1979));
		assertTrue(AttackAnimationFilter.isAttack(11430));
		assertTrue(AttackAnimationFilter.isAttack(11938));
		assertTrue(AttackAnimationFilter.isAttack(13144));
		assertTrue(AttackAnimationFilter.isAttack(13145));
		assertTrue(AttackAnimationFilter.isMagicCast(1162));
		assertTrue(AttackAnimationFilter.isMagicCast(1979));
		assertTrue(AttackAnimationFilter.isNonDamageMagicCast(1161));
		assertTrue(AttackAnimationFilter.isNonDamageMagicCast(1165));
	}

	@Test
	public void ignoresIdleAndDefendAnimations()
	{
		assertFalse(AttackAnimationFilter.isAttack(-1));
		assertFalse(AttackAnimationFilter.isAttack(808));
		assertFalse(AttackAnimationFilter.isAttack(424));
		assertFalse(AttackAnimationFilter.isAttack(712));
		assertFalse(AttackAnimationFilter.isAttack(713));
		assertFalse(AttackAnimationFilter.isMagicCast(5061));
		assertFalse(AttackAnimationFilter.isAttack(1161));
		assertFalse(AttackAnimationFilter.isAttack(1165));
	}
}
