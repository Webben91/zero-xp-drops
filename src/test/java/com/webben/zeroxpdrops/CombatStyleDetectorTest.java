package com.webben.zeroxpdrops;

import static org.junit.Assert.assertEquals;

import net.runelite.client.game.ItemEquipmentStats;
import org.junit.Test;

public class CombatStyleDetectorTest
{
	@Test
	public void treatsUnarmedAndMeleeWeaponsAsMelee()
	{
		assertEquals(MissType.MELEE, CombatStyleDetector.fromEquipment(null));
		assertEquals(MissType.MELEE, CombatStyleDetector.fromEquipment(ItemEquipmentStats.builder()
			.astab(4).aslash(30).acrush(-2).build()));
	}

	@Test
	public void identifiesRangedWeapons()
	{
		assertEquals(MissType.RANGED, CombatStyleDetector.fromEquipment(ItemEquipmentStats.builder()
			.arange(75).rstr(20).build()));
	}

	@Test
	public void ignoresMagicWeapons()
	{
		assertEquals(MissType.UNSUPPORTED, CombatStyleDetector.fromEquipment(ItemEquipmentStats.builder()
			.amagic(25).mdmg(10f).build()));
	}
}
