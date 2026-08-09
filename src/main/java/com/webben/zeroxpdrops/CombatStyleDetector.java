package com.webben.zeroxpdrops;

import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.game.ItemEquipmentStats;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;

final class CombatStyleDetector
{
	private final Client client;
	private final ItemManager itemManager;

	@Inject
	CombatStyleDetector(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
	}

	MissType currentType()
	{
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		if (worn == null)
		{
			return MissType.MELEE;
		}
		Item weapon = worn.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());
		if (weapon == null)
		{
			return MissType.MELEE;
		}
		ItemStats itemStats = itemManager.getItemStats(weapon.getId());
		return itemStats == null ? MissType.MELEE : fromEquipment(itemStats.getEquipment());
	}

	static MissType fromEquipment(ItemEquipmentStats equipment)
	{
		if (equipment == null)
		{
			return MissType.MELEE;
		}
		int meleeAccuracy = Math.max(equipment.getAstab(), Math.max(equipment.getAslash(), equipment.getAcrush()));
		if (equipment.getArange() > meleeAccuracy && equipment.getArange() >= equipment.getAmagic())
		{
			return MissType.RANGED;
		}
		if (equipment.getAmagic() > meleeAccuracy && equipment.getAmagic() > equipment.getArange())
		{
			return MissType.UNSUPPORTED;
		}
		return MissType.MELEE;
	}
}

