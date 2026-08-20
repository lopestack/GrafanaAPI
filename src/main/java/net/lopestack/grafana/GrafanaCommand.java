package net.lopestack.grafana;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public final class GrafanaCommand implements CommandExecutor {

    private final GrafanaAPI plugin;

    public GrafanaCommand(GrafanaAPI plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!sender.hasPermission("grafana.admin")) {
            sender.sendMessage(ChatColor.RED + "Sem permissão.");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            MetricsCollector.MetricsSnapshot s = plugin.getCollector().getSnapshot();

            sender.sendMessage(ChatColor.GOLD + "GrafanaAPI");
            sender.sendMessage(ChatColor.GRAY + "Players: " + ChatColor.WHITE + s.playersOnline());
            sender.sendMessage(ChatColor.GRAY + "TPS: " + ChatColor.WHITE + String.format("%.2f", s.tps()));
            sender.sendMessage(ChatColor.GRAY + "Mundos: " + ChatColor.WHITE + s.worlds());
            sender.sendMessage(ChatColor.GRAY + "RAM: " + ChatColor.WHITE
                    + (s.memoryUsedBytes() / 1024 / 1024) + " MB");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPlugin();
            sender.sendMessage(ChatColor.GREEN + "GrafanaAPI recarregado.");
            return true;
        }

        sender.sendMessage(ChatColor.YELLOW + "Uso: /grafana <status|reload>");
        return true;
    }
}
