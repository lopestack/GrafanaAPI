package net.lopestack.grafana;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class GrafanaAPI extends JavaPlugin {

    private MetricsServer metricsServer;
    private MetricsCollector collector;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        collector = new MetricsCollector(this);
        collector.start();

        if (getConfig().getBoolean("http.enabled", true)
                && getConfig().getBoolean("metrics.enabled", true)) {
            metricsServer = new MetricsServer(
                    this,
                    collector,
                    getConfig().getString("http.host", "0.0.0.0"),
                    getConfig().getInt("http.port", 9100),
                    getConfig().getString("http.path", "/metrics"),
                    getConfig().getString("security.bearer-token", "")
            );
            metricsServer.start();
        }

        PluginCommand command = getCommand("grafana");
        if (command != null) {
            command.setExecutor(new GrafanaCommand(this));
        }

        getLogger().info("GrafanaAPI enabled.");
    }

    @Override
    public void onDisable() {
        if (metricsServer != null) {
            metricsServer.stop();
        }

        if (collector != null) {
            collector.stop();
        }

        getLogger().info("GrafanaAPI disabled.");
    }

    public void reloadPlugin() {
        if (metricsServer != null) {
            metricsServer.stop();
        }

        if (collector != null) {
            collector.stop();
        }

        reloadConfig();

        collector = new MetricsCollector(this);
        collector.start();

        if (getConfig().getBoolean("http.enabled", true)
                && getConfig().getBoolean("metrics.enabled", true)) {
            metricsServer = new MetricsServer(
                    this,
                    collector,
                    getConfig().getString("http.host", "0.0.0.0"),
                    getConfig().getInt("http.port", 9100),
                    getConfig().getString("http.path", "/metrics"),
                    getConfig().getString("security.bearer-token", "")
            );
            metricsServer.start();
        }
    }

    public MetricsCollector getCollector() {
        return collector;
    }
}
