package com.github.manu585;

import com.github.manu585.commands.SpawnCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public class Main extends JavaPlugin {
    @Override
    public void onEnable() {
        Objects.requireNonNull(getCommand("spawnplayer")).setExecutor(new SpawnCommand());
    }
}
