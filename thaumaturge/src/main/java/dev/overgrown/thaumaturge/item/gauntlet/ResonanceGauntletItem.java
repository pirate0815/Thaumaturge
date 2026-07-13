package dev.overgrown.thaumaturge.item.gauntlet;

import dev.overgrown.thaumaturge.block.api.AspectContainer;
import dev.overgrown.thaumaturge.block.faucet.FaucetBlockEntity;
import dev.overgrown.thaumaturge.item.focus.FocusItem;
import dev.overgrown.thaumaturge.spell.input.ComboPattern;
import dev.overgrown.thaumaturge.spell.input.GauntletInteractionBlocklist;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Base class for all gauntlet items in the Thaumaturge mod.
 *
 * <h3>Right-click (RIGHT input) behavior</h3>
 * <ul>
 *   <li>If the player <strong>is not sneaking</strong>: register a RIGHT combo input.
 *       If that completes a {@link ComboPattern} the corresponding focus slot fires.</li>
 *   <li>If the player <strong>is sneaking</strong>: enter Faucet-linking mode
 *       (unchanged from the original system).</li>
 * </ul>
 *
 * <p>The RIGHT input is suppressed when the player is looking at a block registered
 * in {@link GauntletInteractionBlocklist} (e.g. Vessel, Jar, Faucet).
 *
 * <h3>Slot count</h3>
 * <p>Subclasses supply {@link #getFocusSlots()} (1, 2, or 3).  The combo system
 * will only recognize patterns for slots that exist.
 */
public abstract class ResonanceGauntletItem extends Item {

    private static final String KEY_FOCI   = "Foci";
    private static final String KEY_FAUCET = "faucet_cords";

    protected ResonanceGauntletItem(Properties settings) {
        super(settings);
    }

    /** Number of focus slots this gauntlet tier exposes (1, 2, or 3). */
    public abstract int getFocusSlots();

    // Item.use -> RIGHT input
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (world.isClientSide) return InteractionResultHolder.pass(stack);

        ServerPlayer player = (ServerPlayer) user;

        // Sneak-right: faucet management / focus drop
        if (player.isShiftKeyDown()) {
            return handleSneak(stack, player, world);
        }

        // Check block interaction suppression
        HitResult hit = user.pick(4.5, 1.0f, false);
        if (hit instanceof BlockHitResult blockHit
                && GauntletInteractionBlocklist.isSuppressed(world, blockHit.getBlockPos())) {
            // The block will handle this interaction; don't count as spell input.
            return InteractionResultHolder.pass(stack);
        }

        // Combo inputs are handled client-side by GauntletComboMixin.
        // The client detects the 3-input pattern and sends a C2S packet.
        return InteractionResultHolder.success(stack);
    }

    // Focus NBT management
    public ListTag getFoci(ItemStack stack) {
        CompoundTag nbt = stack.getOrCreateTag();
        if (!nbt.contains(KEY_FOCI, Tag.TAG_LIST)) {
            nbt.put(KEY_FOCI, new ListTag());
        }
        return nbt.getList(KEY_FOCI, CompoundTag.TAG_COMPOUND);
    }

    public void setFoci(ItemStack stack, ListTag foci) {
        stack.getOrCreateTag().put(KEY_FOCI, foci);
    }

    /**
     * Inserts a focus into the next available slot.
     *
     * @return {@code true} if there was a free slot and the focus was added
     */
    public boolean addFocus(ItemStack gauntletStack, ItemStack focusStack) {
        if (!(focusStack.getItem() instanceof FocusItem)) return false;

        ListTag foci = getFoci(gauntletStack);
        if (foci.size() >= getFocusSlots()) return false;

        ItemStack copy = focusStack.copy();
        copy.setCount(1);
        CompoundTag focusNbt = new CompoundTag();
        copy.save(focusNbt);
        foci.add(focusNbt);
        setFoci(gauntletStack, foci);
        return true;
    }

    /**
     * Removes and returns the focus in the given slot, or empty if none.
     */
    public Optional<ItemStack> removeFocus(ItemStack gauntletStack, int slot) {
        ListTag foci = getFoci(gauntletStack);
        if (slot >= foci.size()) return Optional.empty();
        CompoundTag removed = foci.getCompound(slot);
        foci.remove(slot);
        setFoci(gauntletStack, foci);
        return Optional.of(ItemStack.of(removed));
    }

    /** Tooltip */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world,
                              List<Component> tooltip, TooltipFlag context) {
        super.appendHoverText(stack, world, tooltip, context);

        tooltip.add(Component.translatable("gauntlet.thaumaturge.slots",
                getFocusSlots()).withStyle(ChatFormatting.GRAY));

        ListTag foci = getFoci(stack);
        for (int i = 0; i < getFocusSlots(); i++) {
            ComboPattern pattern = ComboPattern.ALL.get(i);
            if (i < foci.size()) {
                ItemStack focus = ItemStack.of(foci.getCompound(i));
                String name = focus.hasCustomHoverName()
                        ? focus.getHoverName().getString()
                        : focus.getItem().getName(focus).getString();
                tooltip.add(Component.literal("  " + pattern.getName() + ": ")
                        .withStyle(ChatFormatting.DARK_AQUA)
                        .append(Component.literal(name).withStyle(ChatFormatting.WHITE)));
            } else {
                tooltip.add(Component.literal("  " + pattern.getName() + ": ")
                        .withStyle(ChatFormatting.DARK_AQUA)
                        .append(Component.translatable("gauntlet.thaumaturge.empty_slot")
                                .withStyle(ChatFormatting.DARK_GRAY)));
            }
        }
    }

    // Private helpers:
    /**
     * Sneak + right-click: drop all foci back to player, or enter faucet-link mode.
     */
    private InteractionResultHolder<ItemStack> handleSneak(ItemStack stack,
                                                     ServerPlayer player,
                                                     Level world) {
        ListTag foci = getFoci(stack);
        if (!foci.isEmpty()) {
            // Return all foci to the player
            for (int i = 0; i < foci.size(); i++) {
                ItemStack focus = ItemStack.of(foci.getCompound(i));
                if (!player.addItem(focus)) {
                    player.drop(focus, false);
                }
            }
            setFoci(stack, new ListTag());
            return InteractionResultHolder.success(stack);
        }

        // Faucet-link management
        CompoundTag nbt = stack.getOrCreateTag();
        if (nbt.contains(KEY_FAUCET)) {
            return handleFaucetTarget(stack, player, world, nbt);
        } else {
            return handleFaucetSelection(stack, player, world, nbt);
        }
    }

    private InteractionResultHolder<ItemStack> handleFaucetSelection(ItemStack stack,
                                                               ServerPlayer player,
                                                               Level world,
                                                               CompoundTag nbt) {
        BlockHitResult result = getPlayerPOVHitResult(world, player, ClipContext.Fluid.ANY);
        if (result.getType() == HitResult.Type.BLOCK
                && world.getBlockEntity(result.getBlockPos()) instanceof FaucetBlockEntity) {
            nbt.putLong(KEY_FAUCET, result.getBlockPos().asLong());
            if (world.isClientSide) {
                player.displayClientMessage(Component.translatable("block.thaumaturge.faucet.selection"), true);
            }
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    private InteractionResultHolder<ItemStack> handleFaucetTarget(ItemStack stack,
                                                            ServerPlayer player,
                                                            Level world,
                                                            CompoundTag nbt) {
        BlockPos faucetPos = BlockPos.of(nbt.getLong(KEY_FAUCET));
        if (!world.isClientSide) nbt.remove(KEY_FAUCET);

        boolean loaded = world.hasChunk(
                SectionPos.blockToSectionCoord(faucetPos.getX()),
                SectionPos.blockToSectionCoord(faucetPos.getZ()));

        if (loaded && world.getBlockEntity(faucetPos) instanceof FaucetBlockEntity faucet) {
            BlockHitResult result = getPlayerPOVHitResult(world, player, ClipContext.Fluid.ANY);
            if (result.getType() == HitResult.Type.BLOCK) {
                BlockPos targetPos = result.getBlockPos();
                BlockEntity te = world.getBlockEntity(targetPos);
                if (te instanceof AspectContainer && targetPos.closerThan(faucetPos, 16)) {
                    if (!world.isClientSide) faucet.setTarget(targetPos);
                    else player.displayClientMessage(Component.translatable("block.thaumaturge.faucet.success"), true);
                    return InteractionResultHolder.success(stack);
                } else if (targetPos.equals(faucetPos)) {
                    if (!world.isClientSide) faucet.setTarget(null);
                    else player.displayClientMessage(Component.translatable("block.thaumaturge.faucet.unlink"), true);
                    return InteractionResultHolder.success(stack);
                }
            }
        }

        if (world.isClientSide) {
            player.displayClientMessage(Component.translatable("block.thaumaturge.faucet.failure"), true);
        }
        return InteractionResultHolder.fail(stack);
    }
}