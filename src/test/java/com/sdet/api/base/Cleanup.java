package com.sdet.api.base;

import java.util.ArrayDeque;
import java.util.Deque;

/** Cleanup jobs to run after each test. */
public final class Cleanup {

    private static final ThreadLocal<Deque<Runnable>> JOBS =
            ThreadLocal.withInitial(ArrayDeque::new);

    private Cleanup() {
    }

    /** Queues a job to run after the test. */
    public static void add(Runnable job) {
        JOBS.get().push(job);
    }

    /** Runs the newest job first. If one fails, the rest still run. */
    static void runAll() {
        Deque<Runnable> jobs = JOBS.get();
        while (!jobs.isEmpty()) {
            try {
                jobs.pop().run();
            } catch (Exception | AssertionError e) {
                System.err.println("Cleanup job failed: " + e.getMessage());
            }
        }
        JOBS.remove();
    }
}
