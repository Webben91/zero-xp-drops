package com.webben.zeroxpdrops;

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.Player;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

final class ZeroXpDropSceneOverlay extends Overlay
{
	private final Client client;
	private final ZeroXpDropsPlugin plugin;
	private final ZeroXpDropsConfig config;
	private final ZeroXpDropOverlay renderer;

	@Inject
	ZeroXpDropSceneOverlay(Client client, ZeroXpDropsPlugin plugin, ZeroXpDropsConfig config,
		ZeroXpDropOverlay renderer)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.renderer = renderer;
		setLayer(OverlayLayer.UNDER_WIDGETS);
		setPosition(OverlayPosition.DYNAMIC);
		setPriority(Overlay.PRIORITY_HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if ((!config.attachToPlayer() && !config.attachToTarget()) || plugin.visibleMillisRemaining() <= 0)
		{
			return null;
		}

		Player player = client.getLocalPlayer();
		Actor actor = config.attachToTarget() ? plugin.activeTarget() : null;
		if (actor == null && config.attachToPlayer())
		{
			actor = player;
		}
		if (actor == null)
		{
			return null;
		}

		Point point = actor.getCanvasTextLocation(graphics, "x", Math.min(actor.getLogicalHeight(), 140));
		if (point == null)
		{
			return null;
		}

		double elapsed = plugin.animationElapsedSeconds();
		int movementX = (int) Math.round(config.xPixelsPerSecond() * elapsed)
			* (config.xDirection() == HorizontalDirection.LEFT ? -1 : 1);
		int movementY = (int) Math.round(config.yPixelsPerSecond() * elapsed)
			* (config.fadeDirection() == FadeDirection.UP ? -1 : 1);
		int x = point.getX() + config.attachToOffsetX() + movementX;
		int y = point.getY() - config.attachToOffsetY() + movementY;
		renderer.drawCentered(graphics, x, y);
		return null;
	}
}
