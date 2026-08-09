package com.webben.zeroxpdrops;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MissDisplayModeTest
{
	@Test
	public void exposesConfiguredText()
	{
		assertEquals("MISS", MissDisplayMode.MISS.getText());
		assertEquals("0", MissDisplayMode.ZERO.getText());
	}
}
