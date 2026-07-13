package dev.overgrown.thaumaturge.networking;

import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.block.focal_manipulator.screen.FocalManipulatorScreenHandler;
import dev.overgrown.thaumaturge.spell.focal.SpellNode;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * C2S packets for the Focal Manipulator.
 */
public final class FocalManipulatorPackets {

    public static final ResourceLocation CRAFT_SPELL = Thaumaturge.identifier("focal_craft");

    private FocalManipulatorPackets() {}

    /**
     * Registers all server-side packet receivers. Call from mod init.
     */
    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(CRAFT_SPELL, (server, player, handler, buf, responseSender) -> {
            CompoundTag treeNbt = buf.readNbt();
            String spellName = buf.readUtf(50);

            server.execute(() -> {
                if (player.containerMenu instanceof FocalManipulatorScreenHandler fmHandler) {
                    SpellNode tree = treeNbt != null ? SpellNode.fromNbt(treeNbt) : null;
                    fmHandler.handleCraftRequest(player, tree, spellName);
                }
            });
        });
    }

    /**
     * Client-side: sends a craft request to the server.
     */
    public static FriendlyByteBuf writeCraftPacket(SpellNode tree, String spellName) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeNbt(tree.toNbt());
        buf.writeUtf(spellName, 50);
        return buf;
    }
}
