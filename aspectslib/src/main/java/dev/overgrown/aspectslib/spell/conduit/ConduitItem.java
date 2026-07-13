package dev.overgrown.aspectslib.spell.conduit;

import dev.overgrown.aspectslib.spell.SpellContext;
import dev.overgrown.aspectslib.spell.modifier.ModifierRegistry;
import dev.overgrown.aspectslib.spell.modifier.SpellModifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ConduitItem extends Item implements IConduit {

    private static final String KEY_SPELL_ID  = "SpellId";
    private static final String KEY_MODIFIERS = "Modifiers";

    public ConduitItem(Properties settings) {
        super(settings);
    }

    @Override
    public boolean canCast(ItemStack stack, LivingEntity caster) {
        return !stack.isEmpty();
    }

    @Override
    public ResourceLocation getStoredSpellId(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        if (nbt != null && nbt.contains(KEY_SPELL_ID, Tag.TAG_STRING)) {
            return ResourceLocation.tryParse(nbt.getString(KEY_SPELL_ID));
        }
        return null;
    }

    @Override
    public List<SpellModifier> getStoredModifiers(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        if (nbt == null || !nbt.contains(KEY_MODIFIERS, Tag.TAG_LIST)) {
            return Collections.emptyList();
        }

        ListTag list = nbt.getList(KEY_MODIFIERS, Tag.TAG_STRING);
        List<SpellModifier> modifiers = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null) {
                // FIX: use ModifierRegistry.get() directly and add if not null
                SpellModifier mod = ModifierRegistry.get(id);
                if (mod != null) {
                    modifiers.add(mod);
                }
            }
        }
        return modifiers;
    }

    @Override
    public void onSpellCast(ItemStack stack, SpellContext ctx) {}

    public static void setSpellId(ItemStack stack, ResourceLocation spellId) {
        stack.getOrCreateTag().putString(KEY_SPELL_ID, spellId.toString());
    }

    public static void clearSpell(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        if (nbt != null) nbt.remove(KEY_SPELL_ID);
    }

    public static void setModifiers(ItemStack stack, List<ResourceLocation> modifierIds) {
        ListTag list = new ListTag();
        modifierIds.forEach(id -> list.add(StringTag.valueOf(id.toString())));
        stack.getOrCreateTag().put(KEY_MODIFIERS, list);
    }

    public static void addModifier(ItemStack stack, ResourceLocation modifierId) {
        CompoundTag nbt = stack.getOrCreateTag();
        ListTag list = nbt.contains(KEY_MODIFIERS, Tag.TAG_LIST)
                ? nbt.getList(KEY_MODIFIERS, Tag.TAG_STRING)
                : new ListTag();
        list.add(StringTag.valueOf(modifierId.toString()));
        nbt.put(KEY_MODIFIERS, list);
    }

    public static void clearModifiers(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        if (nbt != null) nbt.remove(KEY_MODIFIERS);
    }
}