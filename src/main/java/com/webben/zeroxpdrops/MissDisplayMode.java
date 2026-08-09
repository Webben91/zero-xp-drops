package com.webben.zeroxpdrops;

public enum MissDisplayMode
{
	MISS("MISS"),
	ZERO("0");

	private final String text;

	MissDisplayMode(String text)
	{
		this.text = text;
	}

	String getText()
	{
		return text;
	}
}

