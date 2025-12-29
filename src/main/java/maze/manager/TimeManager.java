package maze.manager;

public class TimeManager {
    private final long timeLimit;
    private long startTime;
    private long pausedTimeAccumulated = 0;
    private boolean paused = false;
    private long pauseStart = 0;

    public TimeManager(long timeLimitMs) {
        this.timeLimit = timeLimitMs;
        this.startTime = System.currentTimeMillis();
    }

    public void start() {
        this.startTime = System.currentTimeMillis();
        this.pausedTimeAccumulated = 0;
        this.paused = false;
    }

    public void pause() {
        if (!paused) {
            paused = true;
            pauseStart = System.currentTimeMillis();
        }
    }

    public void resume() {
        if (paused) {
            paused = false;
            pausedTimeAccumulated += System.currentTimeMillis() - pauseStart;
        }
    }

    public boolean isPaused() {
        return paused;
    }

    public long getElapsedTime() {
        if (paused) {
            return pauseStart - startTime - pausedTimeAccumulated;
        } else {
            return System.currentTimeMillis() - startTime - pausedTimeAccumulated;
        }
    }

    public long getRemainingTime() {
        long remaining = timeLimit - getElapsedTime();
        return Math.max(0, remaining);
    }

    public boolean timeUp() {
        return getRemainingTime() <= 0;
    }

    public void addPausedTime(long delta) {
        pausedTimeAccumulated += delta;
    }

}
