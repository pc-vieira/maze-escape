package maze.manager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeManagerTest {

    @Test
    void pauseAndResume_togglesPausedFlag() {
        TimeManager tm = new TimeManager(1_000);

        assertFalse(tm.isPaused());

        tm.pause();
        assertTrue(tm.isPaused());

        tm.resume();
        assertFalse(tm.isPaused());
    }

    @Test
    void addPausedTime_increasesRemainingTime() {
        TimeManager tm = new TimeManager(1_000);

        long r1 = tm.getRemainingTime();

        tm.addPausedTime(200);

        long r2 = tm.getRemainingTime();

        assertTrue(r2 >= r1);
    }

    @Test
    void timeUp_becomesTrueWhenRemainingIsZero() throws Exception {
        TimeManager tm = new TimeManager(30);

        Thread.sleep(40);

        assertTrue(tm.timeUp());
        assertEquals(0, tm.getRemainingTime());
    }
}
