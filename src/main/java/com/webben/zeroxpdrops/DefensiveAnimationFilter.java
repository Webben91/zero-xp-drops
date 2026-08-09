package com.webben.zeroxpdrops;

import java.util.Arrays;

final class DefensiveAnimationFilter
{
	// Player block/defend animations from RuneLite's AnimationID table.
	private static final int[] DEFENSIVE_ANIMATIONS = {
		378, 383, 387, 397, 403, 410, 415, 420, 424, 430, 435,
		1429, 1659, 1666, 1709, 1715, 1834, 2063, 2079, 3002, 3176,
		3333, 3679, 7512, 7517, 9160, 9271, 10603, 12334, 12335,
		12337, 14247, 14471, 14472
	};

	static
	{
		Arrays.sort(DEFENSIVE_ANIMATIONS);
	}

	private DefensiveAnimationFilter()
	{
	}

	static boolean isDefensive(int animationId)
	{
		return Arrays.binarySearch(DEFENSIVE_ANIMATIONS, animationId) >= 0;
	}
}

