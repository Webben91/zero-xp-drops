package com.webben.zeroxpdrops;

final class IncomingHitGuard
{
	private static final int EVENT_ORDER_WINDOW = 3;
	private int animationId = -1;
	private int gameCycle = Integer.MIN_VALUE;

	void record(int currentAnimationId, int currentGameCycle)
	{
		animationId = currentAnimationId;
		gameCycle = currentGameCycle;
	}

	boolean isIncomingAnimation(int currentAnimationId, int currentGameCycle)
	{
		long cycleDifference = (long) currentGameCycle - gameCycle;
		boolean sameClientCycle = cycleDifference == 0;
		boolean matchingAnimation = currentAnimationId != -1 && currentAnimationId == animationId
			&& cycleDifference >= 0 && cycleDifference <= EVENT_ORDER_WINDOW;
		return sameClientCycle || matchingAnimation;
	}

	void clear()
	{
		animationId = -1;
		gameCycle = Integer.MIN_VALUE;
	}
}
