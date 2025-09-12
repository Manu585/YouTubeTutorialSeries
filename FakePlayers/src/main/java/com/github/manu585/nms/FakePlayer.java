package com.github.manu585.nms;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.util.MojangAPIUtil;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import io.github.retrooper.packetevents.util.SpigotReflectionUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class FakePlayer {
    private static final Map<Integer, FakePlayer> FAKE_PLAYER_BY_ENTITY_ID = new ConcurrentHashMap<>();
    private static final Map<UUID, FakePlayer> FAKE_PLAYER_BY_UUID = new ConcurrentHashMap<>();

    private final int entityId;
    private final UUID profileUuid;
    private final UUID fakeUuid;
    private final String name;
    private final Location spawnLocation;

    public FakePlayer(final UUID profileUuid, final String name, final Location spawnLocation) {
        this.entityId = SpigotReflectionUtil.generateEntityId();
        this.profileUuid = profileUuid;
        this.name = name;
        this.spawnLocation = spawnLocation;
        this.fakeUuid = UUID.randomUUID();
    }

    public void spawn() {
        // Put instance in corresponding maps
        FAKE_PLAYER_BY_UUID.put(this.profileUuid, this);
        FAKE_PLAYER_BY_ENTITY_ID.put(this.entityId, this);

        // Make Fake player a valid player for the server
        List<WrapperPlayServerPlayerInfoUpdate.PlayerInfo> playerInfoList = new ArrayList<>();

        UserProfile userProfile = new UserProfile(this.fakeUuid, this.name, MojangAPIUtil.requestPlayerTextureProperties(this.profileUuid));
        playerInfoList.add(new WrapperPlayServerPlayerInfoUpdate.PlayerInfo(userProfile));

        WrapperPlayServerPlayerInfoUpdate infoUpdatePacket = new WrapperPlayServerPlayerInfoUpdate(WrapperPlayServerPlayerInfoUpdate.Action.ADD_PLAYER, playerInfoList);

        // Send packet to all current online players
        for (Player onlinePlayers : Bukkit.getOnlinePlayers()) {
            PacketEvents.getAPI().getPlayerManager().sendPacket(onlinePlayers, infoUpdatePacket);
        }

        // Actually spawn the player
        WrapperPlayServerSpawnEntity spawnEntityPacket = new WrapperPlayServerSpawnEntity(
                this.entityId,
                this.fakeUuid,
                EntityTypes.PLAYER,
                SpigotConversionUtil.fromBukkitLocation(this.spawnLocation),
                this.spawnLocation.getYaw(),
                0,
                new Vector3d(0, 0, 0));

        for (Player onlinePlayers : Bukkit.getOnlinePlayers()) {
            PacketEvents.getAPI().getPlayerManager().sendPacket(onlinePlayers, spawnEntityPacket);
        }

        // Send metadata packets to make skin layers visible
        List<EntityData<?>> skinMeta = new ArrayList<>();
        skinMeta.add(new EntityData<>(17, EntityDataTypes.BYTE, (byte) (0x01 | 0x02 | 0x04 | 0x08 | 0x10 | 0x20 | 0x40)));

        WrapperPlayServerEntityMetadata metaPacket = new WrapperPlayServerEntityMetadata(this.entityId, skinMeta);

        for (Player onlinePlayers : Bukkit.getOnlinePlayers()) {
            PacketEvents.getAPI().getPlayerManager().sendPacket(onlinePlayers, metaPacket);
        }
    }

    public void destroy() {
        // Remove instance from corresponding maps
        FAKE_PLAYER_BY_ENTITY_ID.remove(this.entityId);
        FAKE_PLAYER_BY_UUID.remove(this.profileUuid);

        // Destroy fake player
        WrapperPlayServerDestroyEntities destroyFakePlayer = new WrapperPlayServerDestroyEntities(this.entityId);
        for (Player onlinePlayers : Bukkit.getOnlinePlayers()) {
            PacketEvents.getAPI().getPlayerManager().sendPacket(onlinePlayers, destroyFakePlayer);
        }
    }

    public static FakePlayer getByEntityId(int id) {
        return FAKE_PLAYER_BY_ENTITY_ID.get(id);
    }

    public static FakePlayer getByUUID(UUID uuid) {
        return FAKE_PLAYER_BY_UUID.get(uuid);
    }

    public static boolean hasFake(Player owner) {
        return FAKE_PLAYER_BY_UUID.containsKey(owner.getUniqueId());
    }

    public int getEntityId() {
        return entityId;
    }

    public UUID getProfileUuid() {
        return profileUuid;
    }

    public Location getSpawnLocation() {
        return spawnLocation;
    }
}
