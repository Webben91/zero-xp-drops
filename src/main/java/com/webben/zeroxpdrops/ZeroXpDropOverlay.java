package com.webben.zeroxpdrops;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.inject.Inject;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

final class ZeroXpDropOverlay extends Overlay
{
	private static final int PADDING = 8;
	private static final Color SHADOW = new Color(0, 0, 0, 220);
	private final ZeroXpDropsPlugin plugin;
	private final ZeroXpDropsConfig config;

	@Inject
	ZeroXpDropOverlay(ZeroXpDropsPlugin plugin, ZeroXpDropsConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_CENTER);
		setLayer(OverlayLayer.ABOVE_SCENE);
		setPriority(Overlay.PRIORITY_HIGH);
		setMovable(true);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		long remaining = plugin.visibleMillisRemaining();
		if (remaining <= 0)
		{
			return null;
		}

		String text = config.displayMode().getText();
		Font font = FontManager.getRunescapeBoldFont().deriveFont((float) config.fontSize());
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		graphics.setFont(font);
		FontMetrics metrics = graphics.getFontMetrics();
		int travel = config.travelDistance();
		int width = metrics.stringWidth(text) + PADDING * 2;
		int height = metrics.getHeight() + travel + PADDING * 2;
		int x = PADDING;
		double progress = plugin.animationProgress();
		int travelled = (int) Math.round(progress * travel);
		int yOffset = config.fadeDirection() == FadeDirection.UP ? travel - travelled : travelled;
		int y = PADDING + yOffset + metrics.getAscent();

		double fadeStart = 0.60;
		float fade = progress <= fadeStart ? 1f : (float) ((1.0 - progress) / (1.0 - fadeStart));
		Color configured = config.textColor();
		Color textColor = new Color(configured.getRed(), configured.getGreen(), configured.getBlue(),
			Math.max(0, Math.min(255, Math.round(configured.getAlpha() * fade))));
		Color shadow = new Color(SHADOW.getRed(), SHADOW.getGreen(), SHADOW.getBlue(),
			Math.max(0, Math.min(255, Math.round(SHADOW.getAlpha() * fade))));

		graphics.setColor(shadow);
		graphics.drawString(text, x + 2, y + 2);
		graphics.setColor(textColor);
		graphics.drawString(text, x, y);
		return new Dimension(width, height);
	}
}
