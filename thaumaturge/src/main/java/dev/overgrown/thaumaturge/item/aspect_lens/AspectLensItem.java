package dev.overgrown.thaumaturge.item.aspect_lens;

import dev.overgrown.aspectslib.aether.AetherChunkData;
import dev.overgrown.aspectslib.aether.AetherManager;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class AspectLensItem extends Item {
    private static final DecimalFormat DF = new DecimalFormat();

    static {
        DF.setMaximumFractionDigits(2);
        DF.setMinimumFractionDigits(2);
    }

    public AspectLensItem(Properties settings) {
        super(settings);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        super.appendHoverText(stack, world, tooltip, context);
        tooltip.add(Component.translatable("item.thaumaturge.aspect_lens.tooltip").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (!world.isClientSide()) {
            // Get player position and biome information
            BlockPos pos = user.blockPosition();
            ChunkPos chunkPos = new ChunkPos(pos); // For chunk-based aether data

            // Get current aether data from AetherManager
            AetherChunkData aetherData = AetherManager.getAetherData((ServerLevel) world, chunkPos);

            // Get biome ID for modifications
            ResourceLocation biomeId = world.getBiome(pos).unwrapKey().orElseThrow().location();


            // Send information to player
            user.sendSystemMessage(Component.literal("=== Aether Density Report ===").withStyle(ChatFormatting.GOLD));
            user.sendSystemMessage(Component.literal("Biome: " + biomeId));
            user.sendSystemMessage(Component.literal("Chunk: " + chunkPos));

            user.sendSystemMessage(Component.literal("---").withStyle(ChatFormatting.GRAY));
            for (ResourceLocation aspectId : aetherData.getAspectIds()) {
                float current = aetherData.getCurrentAether(aspectId) / (float) AetherChunkData.AETHER_SCALE;
                float max = aetherData.getMaxAether(aspectId) / (float) AetherChunkData.AETHER_SCALE;
                double percentage = aetherData.getAetherPercentage(aspectId);
                ChatFormatting color = percentage > 0.7 ? ChatFormatting.GREEN :
                        percentage > 0.3 ? ChatFormatting.YELLOW : ChatFormatting.RED;

                user.sendSystemMessage(Component.literal(
                        String.format("  %s: %s/%s (%.1f%%)",
                                aspectId.getPath(), DF.format(current), DF.format(max), percentage * 100)
                ).withStyle(color));
            }

            // Display dead zone information
            if (AetherManager.isDeadZone(world, chunkPos)) {
                user.sendSystemMessage(Component.literal("---").withStyle(ChatFormatting.GRAY));
                user.sendSystemMessage(Component.literal("⚠ DEAD ZONE DETECTED!").withStyle(ChatFormatting.DARK_RED));
                user.sendSystemMessage(Component.literal("Aether regeneration disabled in this chunk").withStyle(ChatFormatting.RED));
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
    }

    public static boolean hasLens(Player player) {
        if (player == null) return false;

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof AspectLensItem) {
                return true;
            }
        }
        return false;
    }
}