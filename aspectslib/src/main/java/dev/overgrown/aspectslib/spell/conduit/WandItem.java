package dev.overgrown.aspectslib.spell.conduit;

import dev.overgrown.aspectslib.spell.SpellContext;
import dev.overgrown.aspectslib.spell.modifier.SpellModifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A concrete, ready-to-register conduit item that implements the classic
 * "wand" archetype:
 *
 * <ul>
 *   <li>Stores a bound spell id and modifier list in NBT via {@link ConduitItem}.</li>
 *   <li>Consumes durability on every cast ({@code durabilityCostPerCast} points).</li>
 *   <li>Enforces a per-wand cooldown in ticks ({@code cooldownTicks}) by storing
 *       the "ready at" game-time in NBT.</li>
 *   <li>Dispatches casts through {@link ConduitDispatcher} on right-click.</li>
 *   <li>Shows spell name + modifier list in the item tooltip.</li>
 * </ul>
 *
 * <h3>Creating a wand type</h3>
 * <pre>{@code
 * public static final WandItem OAK_WAND = new WandItem(
 *     "Oak Wand",
 *     new Item.Settings().maxDamage(64).fireproof(),
 *     // 3 durability per cast, 20-tick cooldown
 *     3, 20
 * );
 * }</pre>
 *
 * <h3>Binding a spell to an ItemStack at runtime</h3>
 * <pre>{@code
 * WandItem.setSpellId(wandStack, IgnisSpell.ID);
 * WandItem.addModifier(wandStack, new Identifier("aspectslib", "power"));
 * }</pre>
 */
public class WandItem extends ConduitItem {

    // NBT key for cooldown tracking
    private static final String KEY_READY_AT = "ReadyAt";

    // Config set at item construction
    /** Durability consumed per successful cast. */
    private final int durabilityCostPerCast;

    /** Ticks the wand must "rest" between casts. */
    private final int cooldownTicks;

    // Constructor
    /**
     * @param settings              item settings; use {@code .maxDamage(n)} for
     *                              a finite-use wand, omit for infinite
     * @param durabilityCostPerCast durability removed per cast (0 = infinite)
     * @param cooldownTicks         ticks between casts (0 = no cooldown)
     */
    public WandItem(Properties settings, int durabilityCostPerCast, int cooldownTicks) {
        super(settings);
        this.durabilityCostPerCast = durabilityCostPerCast;
        this.cooldownTicks = cooldownTicks;
    }

    // IConduit overrides
    /**
     * A wand can cast when:
     * <ol>
     *   <li>The stack is not empty.</li>
     *   <li>It has durability remaining (or has no durability cap).</li>
     *   <li>Its cooldown has elapsed.</li>
     * </ol>
     */
    @Override
    public boolean canCast(ItemStack stack, LivingEntity caster) {
        if (stack.isEmpty()) return false;
        if (stack.getMaxDamage() > 0 && stack.getDamageValue() >= stack.getMaxDamage()) return false;
        if (cooldownTicks > 0 && !isCooldownElapsed(stack, caster)) return false;
        return true;
    }

    /**
     * Applies durability damage and starts the cooldown timer after a cast.
     */
    @Override
    public void onSpellCast(ItemStack stack, SpellContext ctx) {
        LivingEntity caster = ctx.getCaster();

        // Durability damage
        if (durabilityCostPerCast > 0 && stack.getMaxDamage() > 0) {
            stack.hurtAndBreak(durabilityCostPerCast, caster,
                    e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }

        // Cooldown - store the world game time when the wand is next ready
        if (cooldownTicks > 0 && caster.level() != null) {
            long readyAt = caster.level().getGameTime() + cooldownTicks;
            stack.getOrCreateTag().putLong(KEY_READY_AT, readyAt);
        }
    }

    // Item overrides
    /**
     * Right-click fires the stored spell through {@link ConduitDispatcher}.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (!world.isClientSide) {
            ConduitDispatcher.dispatch(user, stack);
        }
        return InteractionResultHolder.success(stack);
    }

    /**
     * Appends spell name and modifier list to the item's tooltip.
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world,
                              List<Component> tooltip, TooltipFlag context) {
        super.appendHoverText(stack, world, tooltip, context);

        // Bound spell
        String spellName = getSpellDisplayName(stack);
        tooltip.add(Component.translatable("tooltip.aspectslib.bound_spell",
                Component.literal(spellName).withStyle(ChatFormatting.AQUA)));

        // Modifiers
        List<SpellModifier> mods = getStoredModifiers(stack);
        if (!mods.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.aspectslib.modifiers")
                    .withStyle(ChatFormatting.GRAY));
            mods.forEach(m -> tooltip.add(
                    Component.literal("  • " + m.getId().getPath())
                            .withStyle(ChatFormatting.DARK_GRAY)));
        }

        // Cooldown indicator
        if (cooldownTicks > 0) {
            if (!isCooldownElapsed(stack, null)) {
                tooltip.add(Component.translatable("tooltip.aspectslib.on_cooldown")
                        .withStyle(ChatFormatting.RED));
            }
        }
    }

    // Getters
    public int getDurabilityCostPerCast() {
        return durabilityCostPerCast;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    // Helpers
    /**
     * Returns {@code true} when the wand's cooldown has elapsed.
     *
     * @param entity the entity whose world provides the current game time;
     *               may be {@code null} when calling from a tooltip context
     *               (defaults to "not ready" if world time is unavailable)
     */
    private boolean isCooldownElapsed(ItemStack stack, @Nullable LivingEntity entity) {
        CompoundTag nbt = stack.getTag();
        if (nbt == null || !nbt.contains(KEY_READY_AT)) return true; // never cast yet
        long readyAt = nbt.getLong(KEY_READY_AT);
        if (entity == null || entity.level() == null) return false; // can't verify
        return entity.level().getGameTime() >= readyAt;
    }
}