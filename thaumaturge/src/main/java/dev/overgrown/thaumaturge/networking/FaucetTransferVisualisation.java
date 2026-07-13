package dev.overgrown.thaumaturge.networking;

import dev.overgrown.thaumaturge.Thaumaturge;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

public class FaucetTransferVisualisation {

    public static final ResourceLocation ASPECT_TRANSFER_PAKET = Thaumaturge.identifier("aspect_transfer");

    public static void sendToPlayer(ServerLevel world, BlockPos start, BlockPos end) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(start);
        buf.writeBlockPos(end);
        world.getPlayers(player -> player.blockPosition().closerThan(start, 64))
                .forEach(player -> ServerPlayNetworking.send(player, ASPECT_TRANSFER_PAKET, buf));
    }


}
