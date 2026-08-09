package com.webben.zeroxpdrops;

import net.runelite.api.Skill;

enum MissType
{
	MELEE,
	RANGED,
	MAGIC,
	UNSUPPORTED;

	static MissType fromSkill(Skill skill)
	{
		if (skill == Skill.RANGED)
		{
			return RANGED;
		}
		if (skill == Skill.MAGIC)
		{
			return MAGIC;
		}
		if (skill == Skill.ATTACK || skill == Skill.STRENGTH || skill == Skill.DEFENCE)
		{
			return MELEE;
		}
		return UNSUPPORTED;
	}
}
