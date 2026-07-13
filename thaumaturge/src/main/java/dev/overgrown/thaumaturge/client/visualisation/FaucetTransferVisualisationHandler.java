package dev.overgrown.thaumaturge.client.visualisation;

import dev.overgrown.thaumaturge.block.faucet.FaucetBlock;
import dev.overgrown.thaumaturge.registry.ModBlocks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class FaucetTransferVisualisationHandler {

    public static void receive(Minecraft client, ClientPacketListener clientPlayNetworkHandler, FriendlyByteBuf packetByteBuf, PacketSender packetSender) {
        BlockPos start = packetByteBuf.readBlockPos();
        BlockPos end = packetByteBuf.readBlockPos();
        client.execute(() -> {

           if (client.level != null) {

               Vec3 startPoint;
               BlockState startBlockState = client.level.getBlockState(start);
               if (startBlockState.getBlock() == ModBlocks.FAUCET) {
                   startPoint = FaucetBlock.nozzlePos(start, startBlockState);
               } else {
                   startPoint = new Vec3(start.getX() + 0.5, start.getY() + 0.5, start.getZ() + 0.5);
               }

               Vec3 endPoint = new Vec3(end.getX() + 0.5, end.getY() + 0.5, end.getZ() + 0.5);
               Vec3 vector = endPoint.subtract(startPoint).normalize().scale(0.3333);
               Vec3 current = startPoint;
               long steps = Math.round (startPoint.distanceTo(endPoint) * 3.0);
               for (int i = 0; i < steps; i++) {
                   client.level.addParticle(ParticleTypes.BUBBLE_POP, true, current.x, current.y, current.z, vector.x, vector.y, vector.z);
                   current = current.add(vector);
               }

           }
        });
    }


}
