package dev.overgrown.aspectslib.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.overgrown.aspectslib.aspects.api.AspectsAPI;
import dev.overgrown.aspectslib.aspects.data.Aspect;
import dev.overgrown.aspectslib.aspects.data.AspectData;
import dev.overgrown.aspectslib.aspects.data.BiomeAspectModifier;
import dev.overgrown.aspectslib.aspects.data.ModRegistries;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Optional;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class AspectDebugCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess) {
        dispatcher.register(Commands.literal("aspectdebug")
                .requires(source -> source.hasPermission(2))
                .executes(AspectDebugCommand::showHeldItemAspects)
                .then(Commands.literal("item")
                        .executes(AspectDebugCommand::showHeldItemAspects))
                .then(Commands.literal("entity")
                        .executes(AspectDebugCommand::showLookingAtEntity))
                .then(Commands.literal("block")
                        .executes(AspectDebugCommand::showLookingAtBlock))
                .then(Commands.literal("biome")
                        .executes(AspectDebugCommand::showCurrentBiome)));
    }

    private static int showHeldItemAspects(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        ItemStack heldItem = player.getMainHandItem();
        if (heldItem.isEmpty()) {
            source.sendSuccess(() -> Component.literal("You're not holding any item"), false);
            return 0;
        }

        AspectData aspectData = AspectsAPI.getAspectData(heldItem);

        if (aspectData.isEmpty()) {
            source.sendSuccess(() -> Component.literal("Item '" + heldItem.getItem().getDescription().getString() +
                    "' has no aspects"), false);
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Aspects for '" + heldItem.getItem().getDescription().getString() + "':"), false);

        for (Object2IntMap.Entry<ResourceLocation> entry : aspectData.getMap().object2IntEntrySet()) {
            ResourceLocation aspectId = entry.getKey();
            int amount = entry.getIntValue();

            Aspect aspect = ModRegistries.ASPECTS.get(aspectId);
            String aspectName = aspect != null ? aspect.name() : aspectId.toString();

            source.sendSuccess(() -> Component.literal("  " + aspectName + ": " + amount), false);
        }

        return 1;
    }

    private static int showLookingAtEntity(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        Entity targetEntity = getTargetedEntity(player, 20.0);

        if (targetEntity == null) {
            source.sendSuccess(() -> Component.literal("You're not looking at any entity"), false);
            return 0;
        }

        Entity entity = targetEntity;
        ResourceLocation entityId = entity.getType().builtInRegistryHolder().key().location();

        AspectData aspectData = AspectsAPI.getEntityAspectData(entityId);

        if (aspectData.isEmpty()) {
            source.sendSuccess(() -> Component.literal("Entity '" + entity.getType().getDescription().getString() +
                    "' has no aspects"), false);
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Aspects for entity '" + entity.getType().getDescription().getString() + "':"), false);

        for (Object2IntMap.Entry<ResourceLocation> entry : aspectData.getMap().object2IntEntrySet()) {
            ResourceLocation aspectId = entry.getKey();
            int amount = entry.getIntValue();

            Aspect aspect = ModRegistries.ASPECTS.get(aspectId);
            String aspectName = aspect != null ? aspect.name() : aspectId.toString();

            source.sendSuccess(() -> Component.literal("  " + aspectName + ": " + amount), false);
        }

        return 1;
    }

    private static int showLookingAtBlock(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        HitResult hitResult = player.pick(20.0, 0.0f, false);

        if (!(hitResult instanceof BlockHitResult blockHit)) {
            source.sendSuccess(() -> Component.literal("You're not looking at any block"), false);
            return 0;
        }

        BlockPos pos = blockHit.getBlockPos();
        BlockState blockState = player.level().getBlockState(pos);
        ResourceLocation blockId = blockState.getBlock().builtInRegistryHolder().key().location();

        AspectData aspectData = AspectsAPI.getBlockAspectData(blockId);

        if (aspectData.isEmpty()) {
            source.sendSuccess(() -> Component.literal("Block '" + blockState.getBlock().getName().getString() +
                    "' has no aspects"), false);
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Aspects for block '" + blockState.getBlock().getName().getString() + "':"), false);

        for (Object2IntMap.Entry<ResourceLocation> entry : aspectData.getMap().object2IntEntrySet()) {
            ResourceLocation aspectId = entry.getKey();
            int amount = entry.getIntValue();

            Aspect aspect = ModRegistries.ASPECTS.get(aspectId);
            String aspectName = aspect != null ? aspect.name() : aspectId.toString();

            source.sendSuccess(() -> Component.literal("  " + aspectName + ": " + amount), false);
        }

        return 1;
    }

    private static int showCurrentBiome(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        BlockPos pos = player.blockPosition();
        ResourceKey<Biome> biomeKey = player.level().getBiome(pos).unwrapKey().orElse(null);

        if (biomeKey == null) {
            source.sendSuccess(() -> Component.literal("Could not determine current biome"), false);
            return 0;
        }

        ResourceLocation biomeId = biomeKey.location();
        AspectData aspectData = BiomeAspectModifier.getCombinedBiomeAspects(biomeId);

        if (aspectData.isEmpty()) {
            source.sendSuccess(() -> Component.literal("Biome '" + biomeKey.location().toString() +
                    "' has no aspects"), false);
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Aspects for biome '" + biomeKey.location().toString() + "':"), false);

        for (Object2IntMap.Entry<ResourceLocation> entry : aspectData.getMap().object2IntEntrySet()) {
            ResourceLocation aspectId = entry.getKey();
            int amount = entry.getIntValue();

            Aspect aspect = ModRegistries.ASPECTS.get(aspectId);
            String aspectName = aspect != null ? aspect.name() : aspectId.toString();

            source.sendSuccess(() -> Component.literal("  " + aspectName + ": " + amount), false);
        }

        return 1;
    }

    private static Entity getTargetedEntity(ServerPlayer player, double maxDistance) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getViewVector(1.0f);
        Vec3 endPos = eyePos.add(lookVec.scale(maxDistance));

        AABB searchBox = player.getBoundingBox().expandTowards(lookVec.scale(maxDistance)).inflate(1.0);

        double closestDistance = maxDistance;
        Entity closestEntity = null;

        for (Entity entity : player.level().getEntities(player, searchBox)) {
            AABB entityBox = entity.getBoundingBox().inflate(entity.getPickRadius());
            Optional<Vec3> hitPos = entityBox.clip(eyePos, endPos);

            if (hitPos.isPresent()) {
                double distance = eyePos.distanceTo(hitPos.get());
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closestEntity = entity;
                }
            }
        }

        return closestEntity;
    }
}