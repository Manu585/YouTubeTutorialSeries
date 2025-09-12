package com.github.manu585.commands;

import com.github.manu585.nms.FakePlayer;
import com.github.retrooper.packetevents.util.MojangAPIUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class SpawnCommand implements CommandExecutor, TabExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if (!(commandSender instanceof Player player)) return false;
        if (!player.hasPermission("fakeplayers.spawn")) return false;
        if (!s.equalsIgnoreCase("spawnplayer")) return false;

        // No args given -> We spawn command executor as fake player
        if (strings.length < 1) {
            new FakePlayer(player.getUniqueId(), player.getName(), player.getLocation()).spawn();
            return true;
        }

        final String targetName = strings[0];
        final UUID profileUuid;

        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(targetName);

        // Player exists in server cache
        if (offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline()) {
            profileUuid = offlinePlayer.getUniqueId();
        } else {
            // Player isn't in cache, retrieve uuid from Mojang API
            profileUuid = MojangAPIUtil.requestPlayerUUID(targetName);
        }

        new FakePlayer(profileUuid, targetName, player.getLocation()).spawn();
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        return List.of();
    }
}
