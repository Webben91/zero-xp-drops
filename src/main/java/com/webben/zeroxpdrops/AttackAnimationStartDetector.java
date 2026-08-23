package com.webben.zeroxpdrops;

final class AttackAnimationStartDetector
{
	enum Start
	{
		NONE,
		NEW_ANIMATION,
		REPEATED_ANIMATION
	}

	private int previousAnimation = -1;
	private int previousFrame = -1;

	Start observe(int animation, int frame)
	{
		Start start = Start.NONE;
		if (animation != -1)
		{
			if (animation != previousAnimation)
			{
				start = Start.NEW_ANIMATION;
			}
			else if (frame == 0 && previousFrame > 0)
			{
				start = Start.REPEATED_ANIMATION;
			}
		}

		previousAnimation = animation;
		previousFrame = frame;
		return start;
	}

	void clear()
	{
		previousAnimation = -1;
		previousFrame = -1;
	}
}
