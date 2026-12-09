package com.webben.zeroxpdrops;

import java.awt.Color;
import net.runelite.api.Client;
import net.runelite.api.Prayer;

final class PrayerColorResolver
{
	private static final int PRAYER_ZEAL_VARBIT = 16577;
	private static final Prayer[] MELEE_PRAYERS =
	{
		Prayer.BURST_OF_STRENGTH, Prayer.CLARITY_OF_THOUGHT,
		Prayer.SUPERHUMAN_STRENGTH, Prayer.IMPROVED_REFLEXES,
		Prayer.ULTIMATE_STRENGTH, Prayer.INCREDIBLE_REFLEXES,
		Prayer.CHIVALRY, Prayer.PIETY, Prayer.RP_ANCIENT_STRENGTH, Prayer.RP_DECIMATE
	};
	private static final Prayer[] RANGED_PRAYERS =
	{
		Prayer.SHARP_EYE, Prayer.HAWK_EYE, Prayer.EAGLE_EYE, Prayer.DEADEYE,
		Prayer.RIGOUR, Prayer.RP_ANCIENT_SIGHT, Prayer.RP_ANNIHILATE
	};
	private static final Prayer[] MAGIC_PRAYERS =
	{
		Prayer.MYSTIC_WILL, Prayer.MYSTIC_LORE, Prayer.MYSTIC_MIGHT, Prayer.MYSTIC_VIGOUR,
		Prayer.AUGURY, Prayer.RP_ANCIENT_WILL, Prayer.RP_VAPORISE
	};
	private static final Prayer[] ALL_STYLE_PRAYERS =
	{
		Prayer.RP_TRINITAS, Prayer.RP_INTENSIFY
	};

	private PrayerColorResolver()
	{
	}

	static Color resolve(Client client, ZeroXpDropsConfig config, MissType type)
	{
		if (type == null || type == MissType.UNSUPPORTED)
		{
			return config.textColor();
		}

		Prayer[] stylePrayers = prayersFor(type);
		boolean zealActive = type == MissType.MELEE
			&& client.getVarbitValue(PRAYER_ZEAL_VARBIT) != 0;
		if (!zealActive && !hasActive(client, stylePrayers) && !hasActive(client, ALL_STYLE_PRAYERS))
		{
			return config.textColor();
		}

		switch (type)
		{
			case MELEE:
				return config.meleePrayerColor();
			case RANGED:
				return config.rangedPrayerColor();
			case MAGIC:
				return config.magicPrayerColor();
			default:
				return config.textColor();
		}
	}

	static boolean supports(Prayer prayer, MissType type)
	{
		return contains(prayersFor(type), prayer) || contains(ALL_STYLE_PRAYERS, prayer);
	}

	private static Prayer[] prayersFor(MissType type)
	{
		if (type == null)
		{
			return new Prayer[0];
		}
		switch (type)
		{
			case MELEE:
				return MELEE_PRAYERS;
			case RANGED:
				return RANGED_PRAYERS;
			case MAGIC:
				return MAGIC_PRAYERS;
			default:
				return new Prayer[0];
		}
	}

	private static boolean hasActive(Client client, Prayer[] prayers)
	{
		for (Prayer prayer : prayers)
		{
			if (client.isPrayerActive(prayer))
			{
				return true;
			}
		}
		return false;
	}

	private static boolean contains(Prayer[] prayers, Prayer sought)
	{
		for (Prayer prayer : prayers)
		{
			if (prayer == sought)
			{
				return true;
			}
		}
		return false;
	}
}
