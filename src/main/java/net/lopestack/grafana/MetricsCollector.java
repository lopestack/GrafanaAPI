package net.lopestack.grafana;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public final class MetricsCollector {

    private final GrafanaAPI plugin;
    private final AtomicReference<MetricsSnapshot> snapshot =
            new AtomicReference<>(MetricsSnapshot.empty());

    private BukkitTask task;
    private long lastTickNanos = System.nanoTime();
    private long lastTickCount = 0;
    private double tps = 20.0;

    public MetricsCollector(GrafanaAPI plugin) {
        this.plugin = plugin;
    }

    public void start() {
        int interval = Math.max(1, plugin.getConfig().getInt("collection.interval-seconds", 5));

        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            updateTps();
            snapshot.set(collect());
        }, 1L, interval * 20L);
    }

    private void updateTps() {
        long now = System.nanoTime();
        long elapsed = now - lastTickNanos;

        if (elapsed > 0) {
            double measured = 20.0 * 1_000_000_000.0 / elapsed;
            tps = Math.max(0.0, Math.min(20.0, measured));
        }

        lastTickNanos = now;
        lastTickCount++;
    }

    private MetricsSnapshot collect() {
        Runtime runtime = Runtime.getRuntime();
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();

        long maxMemory = runtime.maxMemory();
        long allocated = runtime.totalMemory();
        long free = runtime.freeMemory();
        long used = allocated - free;

        double systemCpu = -1.0;
        if (os.getSystemLoadAverage() >= 0) {
            systemCpu = (os.getSystemLoadAverage() / Math.max(1, os.getAvailableProcessors())) * 100.0;
        }

        List<WorldMetric> worlds = new ArrayList<>();
        if (plugin.getConfig().getBoolean("collection.include-worlds", true)) {
            for (World world : Bukkit.getWorlds()) {
                int entities = 0;
                for (Entity entity : world.getEntities()) {
                    entities++;
                }

                worlds.add(new WorldMetric(
                        world.getName(),
                        world.getPlayers().size(),
                        entities,
                        world.getLoadedChunks().length
                ));
            }
        }

        List<PluginMetric> plugins = new ArrayList<>();
        if (plugin.getConfig().getBoolean("collection.include-plugins", true)) {
            for (Plugin p : Bukkit.getPluginManager().getPlugins()) {
                plugins.add(new PluginMetric(p.getName(), p.isEnabled()));
            }
        }

        return new MetricsSnapshot(
                System.currentTimeMillis(),
                Bukkit.getOnlinePlayers().size(),
                Bukkit.getMaxPlayers(),
                Bukkit.getOnlineMode() ? 1 : 0,
                Bukkit.getWorlds().size(),
                Bukkit.getPort(),
                tps,
                runtime.availableProcessors(),
                used,
                allocated,
                maxMemory,
                systemCpu,
                memory.getHeapMemoryUsage().getUsed(),
                memory.getHeapMemoryUsage().getMax(),
                worlds,
                plugins
        );
    }

    public MetricsSnapshot getSnapshot() {
        return snapshot.get();
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public record MetricsSnapshot(
            long timestamp,
            int playersOnline,
            int maxPlayers,
            int onlineMode,
            int worlds,
            int serverPort,
            double tps,
            int cpuCores,
            long memoryUsedBytes,
            long memoryAllocatedBytes,
            long memoryMaxBytes,
            double systemCpuPercent,
            long heapUsedBytes,
            long heapMaxBytes,
            List<WorldMetric> worldsMetrics,
            List<PluginMetric> plugins
    ) {
        public static MetricsSnapshot empty() {
            return new MetricsSnapshot(
                    0, 0, 0, 0, 0, 0, 20.0, 0,
                    0, 0, 0, 0, 0, 0,
                    List.of(), List.of()
            );
        }
    }

    public record WorldMetric(
            String name,
            int players,
            int entities,
            int loadedChunks
    ) {}

    public record PluginMetric(
            String name,
            boolean enabled
    ) {}
}
