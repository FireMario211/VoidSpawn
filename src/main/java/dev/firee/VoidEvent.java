package dev.firee;

import com.hypixel.hytale.component.query.Query;

import javax.annotation.Nullable;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.spawn.ISpawnProvider;
import com.hypixel.hytale.math.vector.Transform;

public class VoidEvent extends EntityTickingSystem<EntityStore> {
    private final double yThres;
    public VoidEvent() {
        this.yThres = VoidSpawn.get().manager.teleportAtY;
    }

    @Override
    public void tick(float dt, int index, ArchetypeChunk<EntityStore> chunk, Store<EntityStore> store, CommandBuffer<EntityStore> commandBuffer) {
        Ref<EntityStore> ref = chunk.getReferenceTo(index);
        TransformComponent transform = store.getComponent(ref, TransformComponent.getComponentType());
        PlayerRef playerRef = store.getComponent(ref, PlayerRef.getComponentType());
        Player player = store.getComponent(ref, Player.getComponentType());
        if (transform.getPosition().getY() < yThres) {
            World world = player.getWorld();
            ISpawnProvider spawnProvider = world.getWorldConfig().getSpawnProvider();
            world.execute(() -> {
                Transform transformDst;
                int spawnIndex = VoidSpawn.get().manager.spawnIndex;
                if (spawnIndex < 0) {
                    transformDst = spawnProvider.getSpawnPoint(world, playerRef.getUuid());
                } else {
                    Transform[] spawnPoints = spawnProvider.getSpawnPoints();
                    if (spawnIndex >= 0 && spawnIndex < spawnPoints.length) {
                        transformDst = spawnPoints[spawnIndex];
                    } else {
                        transformDst = spawnProvider.getSpawnPoint(world, playerRef.getUuid());
                        VoidSpawn.get().getLogger().atWarning().log("Invalid spawn index, defaulting to default (-1)");
                    }
                }
                Teleport teleportComponent = Teleport.createForPlayer(world, transformDst);
                store.addComponent(ref, Teleport.getComponentType(), teleportComponent);
                VoidSpawn.get().getLogger().atInfo().log("Teleported %s to spawn.", playerRef.getUsername());
            });
        }
    }

    @Nullable
    @Override
    public Query<EntityStore> getQuery() {
        return PlayerRef.getComponentType();
    }
}
