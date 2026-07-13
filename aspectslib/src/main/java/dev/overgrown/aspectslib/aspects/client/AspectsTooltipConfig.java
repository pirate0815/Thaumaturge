package dev.overgrown.aspectslib.aspects.client;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AspectsTooltipConfig {
    private static final List<BiPredicate<ItemStack, Player>> visibilityConditions = new ArrayList<>();
    private static boolean alwaysShow = true;

    static {
        visibilityConditions.add((stack, player) -> alwaysShow);
    }

    public static void addVisibilityCondition(BiPredicate<ItemStack, Player> condition) {
        visibilityConditions.add(condition);
    }

    public static void setAlwaysShow(boolean alwaysShow) {
        AspectsTooltipConfig.alwaysShow = alwaysShow;
    }

    public static boolean shouldShowTooltip(ItemStack stack, @Nullable Player player) {
        return visibilityConditions.stream().anyMatch(condition -> condition.test(stack, player));
    }
}