package dev.overgrown.thaumaturge.registry;

import dev.overgrown.thaumaturge.Thaumaturge;
import dev.overgrown.thaumaturge.block.focal_manipulator.screen.FocalManipulatorScreenHandler;
import dev.overgrown.thaumaturge.screen.AlchemicalFurnaceScreenHandler;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

public class ModScreens {

    public static final MenuType<AlchemicalFurnaceScreenHandler> ALCHEMICAL_FURNACE_SCREEN_HANDLER =
            Registry.register(BuiltInRegistries.MENU, Thaumaturge.identifier("alchemical_furnace"),
                    new MenuType<>(AlchemicalFurnaceScreenHandler::new, FeatureFlagSet.of()));

    public static final MenuType<FocalManipulatorScreenHandler> FOCAL_MANIPULATOR =
            new MenuType<>(FocalManipulatorScreenHandler::new, FeatureFlagSet.of());

    public static void initialise() {
        Registry.register(BuiltInRegistries.MENU, Thaumaturge.identifier("focal_manipulator"), FOCAL_MANIPULATOR);
    }
}