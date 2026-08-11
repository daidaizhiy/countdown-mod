package com.moonshot.countdown.client;

public class CountdownClientState {
    private static boolean running = false;
    private static long remainingTicks = 0;
    private static String endMessage = "\u65f6\u95f4\u7ed3\u675f";
    private static String effectId = null;

    public static void update(boolean run, long ticks, String msg, String effect) {
        running = run;
        remainingTicks = ticks;
        endMessage = msg;
        effectId = effect;
    }

    public static boolean isRunning() {
        return running;
    }

    public static long getRemainingTicks() {
        return remainingTicks;
    }

    public static String getEndMessage() {
        return endMessage;
    }

    public static String getEffectId() {
        return effectId;
    }
}
