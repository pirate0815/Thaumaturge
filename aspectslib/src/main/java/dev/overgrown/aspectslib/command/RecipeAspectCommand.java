package dev.overgrown.aspectslib.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.overgrown.aspectslib.aspects.recipe.RecipeAspectManager;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class RecipeAspectCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess) {
        dispatcher.register(Commands.literal("aspectslib")
            .requires(source -> source.hasPermission(2))
            .then(Commands.literal("recipe")
                .then(Commands.literal("recalculate")
                    .executes(RecipeAspectCommand::recalculate))
                .then(Commands.literal("enable")
                    .then(Commands.argument("enabled", BoolArgumentType.bool())
                        .executes(RecipeAspectCommand::setEnabled)))
            )
        );
    }
    
    private static int recalculate(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        source.sendSuccess(() -> Component.literal("Starting recipe aspect recalculation..."), true);
        
        RecipeAspectManager manager = RecipeAspectManager.getInstance();
        manager.setServer(source.getServer());
        manager.recalculateAspects();
        
        return 1;
    }
    
    private static int setEnabled(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        boolean enabled = BoolArgumentType.getBool(context, "enabled");
        
        RecipeAspectManager manager = RecipeAspectManager.getInstance();
        manager.setEnabled(enabled);
        
        source.sendSuccess(() -> Component.literal("Recipe aspect calculation " + 
            (enabled ? "enabled" : "disabled")), true);
        
        return 1;
    }
}