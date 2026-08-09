package com.webben.zeroxpdrops;

final class AttackMissTracker
{
	private static final int XP_WAIT_CYCLES = 2;
	private MissType pendingType = MissType.UNSUPPORTED;
	private int resolveCycle = Integer.MAX_VALUE;

	void arm(MissType type, int currentCycle)
	{
		if (type == null || type == MissType.UNSUPPORTED)
		{
			return;
		}
		pendingType = type;
		resolveCycle = currentCycle + XP_WAIT_CYCLES;
	}

	void combatXpReceived()
	{
		clear();
	}

	void clear()
	{
		pendingType = MissType.UNSUPPORTED;
		resolveCycle = Integer.MAX_VALUE;
	}

	MissType poll(int currentCycle)
	{
		if (pendingType == MissType.UNSUPPORTED || currentCycle < resolveCycle)
		{
			return MissType.UNSUPPORTED;
		}
		MissType result = pendingType;
		clear();
		return result;
	}
}

