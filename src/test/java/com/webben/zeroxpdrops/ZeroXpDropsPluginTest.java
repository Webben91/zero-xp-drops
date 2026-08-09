package com.webben.zeroxpdrops;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class ZeroXpDropsPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(ZeroXpDropsPlugin.class);
		RuneLite.main(args);
	}
}

