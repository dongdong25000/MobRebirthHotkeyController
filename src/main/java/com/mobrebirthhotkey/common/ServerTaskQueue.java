package com.mobrebirthhotkey.common;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class ServerTaskQueue {
    private static final Queue<Runnable> TASKS = new ConcurrentLinkedQueue<Runnable>();

    private ServerTaskQueue() {
    }

    public static void submit(Runnable task) {
        TASKS.add(task);
    }

    public static Runnable poll() {
        return TASKS.poll();
    }
}
