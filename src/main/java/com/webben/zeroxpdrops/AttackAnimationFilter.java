package com.webben.zeroxpdrops;

import java.util.Arrays;

final class AttackAnimationFilter
{
	// Attack-slot animations from Weapon Animation Replacer's bundled animation sets.
	private static final int[] ATTACK_ANIMATIONS =
	{
		245, 376, 377, 380, 381, 382, 386, 390, 391, 393, 395, 400, 401, 406, 407, 414,
		419, 422, 423, 426, 428, 429, 438, 440, 1056, 1058, 1060, 1062, 1064, 1067, 1074,
		1132, 1167, 1203, 1378, 1428, 1658, 1665, 1667, 1710, 1711, 1712, 1833, 1872, 2062,
		2066, 2067, 2068, 2075, 2080, 2081, 2082, 2323, 2661, 2876, 2890, 3157, 3294, 3297,
		3298, 3299, 3300, 3678, 3852, 4503, 4505, 5061, 5063, 5439, 5865, 5870, 6118, 6147,
		6278, 6997, 7004, 7045, 7046, 7054, 7055, 7275, 7328, 7511, 7512, 7514, 7515, 7516,
		7521, 7541, 7552, 7554, 7555, 7556, 7558, 7617, 7618, 7638, 7640, 7642, 7644, 8010,
		8056, 8145, 8194, 8195, 8209, 8288, 8289, 8290, 8291, 8292, 9168, 9171, 9173, 9347,
		9471, 9493, 9848, 9858, 10078, 10079, 10171, 10172, 10173, 10501, 10601, 10602,
		10656, 10989, 10990, 11057, 11222, 11275, 11938, 12397, 13142, 13143, 13144, 13145,
		15114, 15116, 15122, 15123, 15139, 15140, 15141
	};
	private static final int[] MAGIC_CAST_ANIMATIONS =
	{
		708, 811, 1162, 1166, 1167, 1576, 1978, 1979, 7855, 8972, 8977, 11423, 11430, 12397
	};
	private static final int[] NON_DAMAGE_MAGIC_CAST_ANIMATIONS =
	{
		1161, 1163, 1164, 1165, 1168, 1169, 8974
	};

	private AttackAnimationFilter()
	{
	}

	static boolean isAttack(int animationId)
	{
		return Arrays.binarySearch(ATTACK_ANIMATIONS, animationId) >= 0 || isMagicCast(animationId);
	}

	static boolean isMagicCast(int animationId)
	{
		return Arrays.binarySearch(MAGIC_CAST_ANIMATIONS, animationId) >= 0;
	}

	static boolean isNonDamageMagicCast(int animationId)
	{
		return Arrays.binarySearch(NON_DAMAGE_MAGIC_CAST_ANIMATIONS, animationId) >= 0;
	}
}
