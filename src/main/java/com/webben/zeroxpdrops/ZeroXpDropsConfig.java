package com.webben.zeroxpdrops;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(ZeroXpDropsConfig.GROUP)
public interface ZeroXpDropsConfig extends Config
{
	String GROUP = "zeroXpDrops";

	@ConfigSection(name = "Display", description = "Miss drop appearance", position = 0)
	String displaySection = "display";

	@ConfigSection(name = "Movement", description = "Miss drop movement and lifetime", position = 1)
	String movementSection = "movement";

	@ConfigSection(name = "Attachment", description = "Attach miss drops to actors", position = 2)
	String attachmentSection = "attachment";

	@ConfigItem(
		keyName = "displayMode",
		name = "Display",
		description = "Show MISS or 0 when an attack misses",
		position = 0,
		section = displaySection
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
		position = 1,
		section = displaySection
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
		position = 2,
		section = displaySection
	)
	default int fontSize()
	{
		return 30;
	}

	@ConfigItem(
		keyName = "showHitmarkIcon",
		name = "Show blue hitsplat",
		description = "Show the blocked-hit icon beside the miss drop",
		position = 3,
		section = displaySection
	)
	default boolean showHitmarkIcon()
	{
		return false;
	}

	@Range(min = 8, max = 100)
	@ConfigItem(
		keyName = "hitmarkIconSize",
		name = "Blue hitsplat size",
		description = "Size of the blue zero-hitsplat icon",
		position = 4,
		section = displaySection
	)
	default int hitmarkIconSize()
	{
		return 24;
	}

	@ConfigItem(
		keyName = "hitsplatBehindDrop",
		name = "Hitsplat behind XP drop",
		description = "Place the blue hitsplat behind 0 instead of beside the drop",
		position = 5,
		section = displaySection
	)
	default boolean hitsplatBehindDrop()
	{
		return false;
	}

	@ConfigItem(
		keyName = "minimumValidXpDrop",
		name = "Minimum valid XP drop",
		description = "Primary combat XP below this is treated as a miss. Set to 0 to disable",
		position = 6,
		section = displaySection
	)
	@Range(min = 0, max = 1000)
	default int minimumValidXpDrop()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "showMelee",
		name = "Melee misses",
		description = "Show the overlay for missed melee attacks",
		position = 7,
		section = displaySection
	)
	default boolean showMelee()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showRanged",
		name = "Ranged misses",
		description = "Show the overlay for missed ranged attacks",
		position = 8,
		section = displaySection
	)
	default boolean showRanged()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showMagic",
		name = "Magic misses",
		description = "Show the overlay for powered staves and other magic attacks",
		position = 9,
		section = displaySection
	)
	default boolean showMagic()
	{
		return true;
	}

	@Range(min = 0, max = 500)
	@ConfigItem(
		keyName = "yPixelsPerSecond",
		name = "Vertical XP drop speed",
		description = "Pixels per second moved vertically",
		position = 0,
		section = movementSection
	)
	default int yPixelsPerSecond()
	{
		return 47;
	}

	@ConfigItem(
		keyName = "fadeDirection",
		name = "Vertical direction",
		description = "Direction the miss drop moves vertically",
		position = 1,
		section = movementSection
	)
	default FadeDirection fadeDirection()
	{
		return FadeDirection.UP;
	}

	@Range(min = 10, max = 500)
	@ConfigItem(
		keyName = "framesPerDrop",
		name = "Time until disappearance",
		description = "Lifetime in frames at 50 frames per second",
		position = 2,
		section = movementSection
	)
	default int framesPerDrop()
	{
		return 45;
	}

	@ConfigItem(
		keyName = "fadeOut",
		name = "Fade out",
		description = "Fade the miss drop near the end of its lifetime",
		position = 3,
		section = movementSection
	)
	default boolean fadeOut()
	{
		return true;
	}

	@ConfigItem(
		keyName = "attachToPlayer",
		name = "Attach to player",
		description = "Attach the miss drop to the player",
		position = 0,
		section = attachmentSection
	)
	default boolean attachToPlayer()
	{
		return false;
	}

	@ConfigItem(
		keyName = "attachToTarget",
		name = "Attach to target",
		description = "Attach the miss drop to the attacked NPC",
		position = 1,
		section = attachmentSection
	)
	default boolean attachToTarget()
	{
		return false;
	}

	@Range(min = -1000, max = 1000)
	@ConfigItem(
		keyName = "attachToOffsetX",
		name = "Attach to x offset",
		description = "Horizontal offset from the attached actor",
		position = 2,
		section = attachmentSection
	)
	default int attachToOffsetX()
	{
		return 0;
	}

	@Range(min = -1000, max = 1000)
	@ConfigItem(
		keyName = "attachToOffsetY",
		name = "Attach to y offset",
		description = "Vertical offset from the attached actor",
		position = 3,
		section = attachmentSection
	)
	default int attachToOffsetY()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "previewOverlay",
		name = "Preview and move",
		description = "Keep the fixed overlay visible so it can be moved while holding Alt",
		position = 4,
		section = attachmentSection
	)
	default boolean previewOverlay()
	{
		return false;
	}
}
