package com.webben.zeroxpdrops;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup(ZeroXpDropsConfig.GROUP)
public interface ZeroXpDropsConfig extends Config
{
	String GROUP = "zeroXpDrops";

	@ConfigItem(
		keyName = "displayMode",
		name = "Display",
		description = "Show MISS or 0 when an attack misses",
		position = 0
	)
	default MissDisplayMode displayMode()
	{
		return MissDisplayMode.MISS;
	}

	@Alpha
	@ConfigItem(
		keyName = "textColor",
		name = "Colour",
		description = "Colour of the miss text",
		position = 1
	)
	default Color textColor()
	{
		return new Color(65, 165, 255);
	}

	@Range(min = 12, max = 72)
	@ConfigItem(
		keyName = "fontSize",
		name = "Size",
		description = "Size of the miss text",
		position = 2
	)
	default int fontSize()
	{
		return 30;
	}

	@Range(min = 250, max = 3000)
	@ConfigItem(
		keyName = "displayDuration",
		name = "Duration",
		description = "How long the text remains visible, in milliseconds",
		position = 3
	)
	default int displayDuration()
	{
		return 900;
	}

	@ConfigItem(
		keyName = "showMelee",
		name = "Melee misses",
		description = "Show the overlay for missed melee attacks",
		position = 4
	)
	default boolean showMelee()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showRanged",
		name = "Ranged misses",
		description = "Show the overlay for missed ranged attacks",
		position = 5
	)
	default boolean showRanged()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showMagic",
		name = "Magic misses",
		description = "Show the overlay for powered staves and other magic attacks",
		position = 6
	)
	default boolean showMagic()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fadeDirection",
		name = "Movement",
		description = "Move the text up or down while it fades",
		position = 7
	)
	default FadeDirection fadeDirection()
	{
		return FadeDirection.UP;
	}

	@Range(min = 0, max = 150)
	@ConfigItem(
		keyName = "travelDistance",
		name = "Travel distance",
		description = "How many pixels the text moves during its animation",
		position = 8
	)
	default int travelDistance()
	{
		return 42;
	}

	@ConfigItem(
		keyName = "previewOverlay",
		name = "Preview and move",
		description = "Keep the overlay visible so it can be moved while holding Alt",
		position = 9
	)
	default boolean previewOverlay()
	{
		return false;
	}
}
