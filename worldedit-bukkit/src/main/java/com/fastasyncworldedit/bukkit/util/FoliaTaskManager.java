package com.fastasyncworldedit.bukkit.util;

import com.fastasyncworldedit.core.util.TaskManager;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import javax.annotation.Nonnull;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Folia-compatible task manager that uses Folia's regionized scheduler APIs
 * instead of the traditional Bukkit scheduler.
 */
public class FoliaTaskManager extends TaskManager {

    private final Plugin plugin;
    private final AtomicInteger taskIdCounter = new AtomicInteger(0);
    private final Map<Integer, ScheduledTask> scheduledTasks = new ConcurrentHashMap<>();

    public FoliaTaskManager(final Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public int repeat(@Nonnull final Runnable runnable, final int interval) {
        int id = taskIdCounter.incrementAndGet();
        long intervalTicks = Math.max(1, interval);
        ScheduledTask task = Bukkit.getGlobalRegionScheduler().runAtFixedRate(
                this.plugin,
                scheduledTask -> runnable.run(),
                intervalTicks,
                intervalTicks
        );
        scheduledTasks.put(id, task);
        return id;
    }

    @Override
    public int repeatAsync(@Nonnull final Runnable runnable, final int interval) {
        int id = taskIdCounter.incrementAndGet();
        long intervalMs = Math.max(1, interval) * 50L;
        ScheduledTask task = Bukkit.getAsyncScheduler().runAtFixedRate(
                this.plugin,
                scheduledTask -> runnable.run(),
                intervalMs,
                intervalMs,
                TimeUnit.MILLISECONDS
        );
        scheduledTasks.put(id, task);
        return id;
    }

    @Override
    public void async(@Nonnull final Runnable runnable) {
        Bukkit.getAsyncScheduler().runNow(this.plugin, scheduledTask -> runnable.run());
    }

    @Override
    public void task(@Nonnull final Runnable runnable) {
        Bukkit.getGlobalRegionScheduler().run(this.plugin, scheduledTask -> runnable.run());
    }

    @Override
    public void later(@Nonnull final Runnable runnable, final int delay) {
        long delayTicks = Math.max(1, delay);
        Bukkit.getGlobalRegionScheduler().runDelayed(
                this.plugin,
                scheduledTask -> runnable.run(),
                delayTicks
        );
    }

    @Override
    public void laterAsync(@Nonnull final Runnable runnable, final int delay) {
        long delayMs = Math.max(1, delay) * 50L;
        Bukkit.getAsyncScheduler().runDelayed(
                this.plugin,
                scheduledTask -> runnable.run(),
                delayMs,
                TimeUnit.MILLISECONDS
        );
    }

    @Override
    public void cancel(final int task) {
        if (task != -1) {
            ScheduledTask scheduledTask = scheduledTasks.remove(task);
            if (scheduledTask != null) {
                scheduledTask.cancel();
            }
        }
    }

}
