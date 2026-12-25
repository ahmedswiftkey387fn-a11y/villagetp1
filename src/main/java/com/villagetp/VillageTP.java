package com.villagetp;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.Structure;

public class VillageTP implements ModInitializer {
    public static final String MOD_ID = "villagetp";
    public static final Identifier TELEPORT_PACKET = new Identifier(MOD_ID, "teleport");

    private static final TagKey<Structure> VILLAGE =
            TagKey.of(RegistryKeys.STRUCTURE, new Identifier("minecraft", "village"));

    @Override
    public void onInitialize() {
        ServerPlayNetworking.registerGlobalReceiver(TELEPORT_PACKET,
                (server, player, handler, buf, responseSender) ->
                        server.execute(() -> teleportToNearestVillage(player)));
    }

    private static void teleportToNearestVillage(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        player.sendMessage(Text.translatable("message.villagetp.searching"), true);

        // radius is in chunks (same as /locate structure)
        BlockPos village = world.locateStructure(VILLAGE, player.getBlockPos(), 100, false);
        if (village == null) {
            player.sendMessage(Text.translatable("message.villagetp.notfound"), true);
            return;
        }

        int x = village.getX();
        int z = village.getZ();
        world.getChunk(x >> 4, z >> 4); // force-load the chunk so the height is known
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);

        player.teleport(world, x + 0.5, y, z + 0.5, player.getYaw(), player.getPitch());
        player.fallDistance = 0;
        player.sendMessage(Text.translatable("message.villagetp.done"), true);
    }
}
