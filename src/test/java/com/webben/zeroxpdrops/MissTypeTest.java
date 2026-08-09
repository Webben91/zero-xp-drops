package com.webben.zeroxpdrops;

import static org.junit.Assert.assertEquals;

import net.runelite.api.Skill;
import org.junit.Test;

public class MissTypeTest
{
	@Test
	public void classifiesMeleeCombatSkills()
	{
		assertEquals(MissType.MELEE, MissType.fromSkill(Skill.ATTACK));
		assertEquals(MissType.MELEE, MissType.fromSkill(Skill.STRENGTH));
		assertEquals(MissType.MELEE, MissType.fromSkill(Skill.DEFENCE));
	}

	@Test
	public void classifiesRanged()
	{
		assertEquals(MissType.RANGED, MissType.fromSkill(Skill.RANGED));
	}

	@Test
	public void classifiesMagic()
	{
		assertEquals(MissType.MAGIC, MissType.fromSkill(Skill.MAGIC));
	}

	@Test
	public void ignoresHitpointsAndNonCombatSkills()
	{
		assertEquals(MissType.UNSUPPORTED, MissType.fromSkill(Skill.HITPOINTS));
		assertEquals(MissType.UNSUPPORTED, MissType.fromSkill(Skill.SLAYER));
	}
}
