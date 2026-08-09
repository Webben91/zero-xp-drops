package com.webben.zeroxpdrops;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DefensiveAnimationFilterTest
{
	@Test
	public void filtersUnarmedAndCommonWeaponBlocks()
	{
		assertTrue(DefensiveAnimationFilter.isDefensive(424));
		assertTrue(DefensiveAnimationFilter.isDefensive(387));
		assertTrue(DefensiveAnimationFilter.isDefensive(415));
	}

	@Test
	public void keepsPunchKickBowAndStaffAttacks()
	{
		assertFalse(DefensiveAnimationFilter.isDefensive(422));
		assertFalse(DefensiveAnimationFilter.isDefensive(423));
		assertFalse(DefensiveAnimationFilter.isDefensive(426));
		assertFalse(DefensiveAnimationFilter.isDefensive(412));
	}
}
