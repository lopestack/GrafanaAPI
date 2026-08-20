package net.lopestack.grafana;

public final class PrometheusFormatter {

    private PrometheusFormatter() {}

    public static String format(
            String serverName,
            MetricsCollector.MetricsSnapshot s
    ) {
        StringBuilder out = new StringBuilder(8192);
        String server = escape(serverName);

        gauge(out, "grafana_spigot_up", "Whether the Spigot metrics exporter is running.", 1);
        gauge(out, "grafana_spigot_players_online", "Players currently online.", s.playersOnline());
        gauge(out, "grafana_spigot_players_max", "Maximum configured players.", s.maxPlayers());
        gauge(out, "grafana_spigot_tps", "Estimated server TPS.", s.tps());
        gauge(out, "grafana_spigot_worlds", "Loaded worlds.", s.worlds());
        gauge(out, "grafana_spigot_online_mode", "Whether online mode is enabled.", s.onlineMode());
        gauge(out, "grafana_spigot_cpu_cores", "Available CPU cores.", s.cpuCores());
        gauge(out, "grafana_spigot_system_cpu_percent", "Estimated system CPU load percentage.", s.systemCpuPercent());

        gauge(out, "grafana_spigot_memory_used_bytes", "JVM process memory used.", s.memoryUsedBytes());
        gauge(out, "grafana_spigot_memory_allocated_bytes", "JVM process memory allocated.", s.memoryAllocatedBytes());
        gauge(out, "grafana_spigot_memory_max_bytes", "JVM maximum memory.", s.memoryMaxBytes());
        gauge(out, "grafana_spigot_heap_used_bytes", "JVM heap memory used.", s.heapUsedBytes());
        gauge(out, "grafana_spigot_heap_max_bytes", "JVM heap maximum.", s.heapMaxBytes());

        for (MetricsCollector.WorldMetric world : s.worldsMetrics()) {
            String labels = "{server=\"" + server + "\",world=\"" + escape(world.name()) + "\"}";
            gauge(out, "grafana_spigot_world_players", "Players by world.", labels, world.players());
            gauge(out, "grafana_spigot_world_entities", "Entities by world.", labels, world.entities());
            gauge(out, "grafana_spigot_world_loaded_chunks", "Loaded chunks by world.", labels, world.loadedChunks());
        }

        for (MetricsCollector.PluginMetric plugin : s.plugins()) {
            String labels = "{server=\"" + server + "\",plugin=\"" + escape(plugin.name()) + "\"}";
            gauge(out, "grafana_spigot_plugin_enabled", "Plugin enabled state.", labels, plugin.enabled() ? 1 : 0);
        }

        return out.toString();
    }

    private static void gauge(StringBuilder out, String name, String help, double value) {
        gauge(out, name, help, "", value);
    }

    private static void gauge(StringBuilder out, String name, String help, String labels, double value) {
        out.append("# HELP ").append(name).append(' ').append(help).append('\n');
        out.append("# TYPE ").append(name).append(" gauge\n");
        out.append(name).append(labels).append(' ').append(value).append('\n');
    }

    private static String escape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }
}
