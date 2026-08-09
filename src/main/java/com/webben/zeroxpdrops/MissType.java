package com.webben.zeroxpdrops;

import net.runelite.api.Skill;

enum MissType
{
	MELEE,
	RANGED,
	UNSUPPORTED;

	static MissType fromSkill(Skill skill)
	{
		if (skill == Skill.RANGED)
		{
			return RANGED;
		}
		if (skill == Skill.ATTACK || skill == Skill.STRENGTH || skill == Skill.DEFENCE)
		{
			return MELEE;
		}
		return UNSUPPORTED;
	}
}

