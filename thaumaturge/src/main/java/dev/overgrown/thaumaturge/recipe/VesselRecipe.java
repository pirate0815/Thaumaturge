package dev.overgrown.thaumaturge.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class VesselRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Map<ResourceLocation, Integer> aspects;
    private final ItemStack catalyst;
    private final boolean consumesCatalyst;
    private final ItemStack output;

    public VesselRecipe(ResourceLocation id, Map<ResourceLocation, Integer> aspects, ItemStack catalyst, boolean consumesCatalyst, ItemStack output) {
        this.id = id;
        this.aspects = aspects;
        this.catalyst = catalyst;
        this.consumesCatalyst = consumesCatalyst;
        this.output = output;
    }

    public Map<ResourceLocation, Integer> getAspects() {
        return aspects;
    }

    public ItemStack getCatalyst() {
        return catalyst;
    }

    public boolean consumesCatalyst() {
        return consumesCatalyst;
    }

    @Override
    public boolean matches(Container inventory, Level world) {
        return false;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        // Return actual ingredients if needed
        return NonNullList.create();
    }

    @Override
    public ItemStack assemble(Container inventory, RegistryAccess registryManager) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryManager) {
        return output;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<VesselRecipe> {
        public Type() {}
        public static final Type INSTANCE = new Type();
    }

    public static class Serializer implements RecipeSerializer<VesselRecipe> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public VesselRecipe fromJson(ResourceLocation id, JsonObject json) {
            Map<ResourceLocation, Integer> aspects = new HashMap<>();
            JsonObject aspectsJson = GsonHelper.getAsJsonObject(json, "aspects");
            aspectsJson.entrySet().forEach(entry -> {
                    ResourceLocation identifier = ResourceLocation.tryParse(entry.getKey());
                    if (identifier == null) { throw new IllegalArgumentException(entry.getKey() + " is not an identifier");}
                    aspects.put(identifier, entry.getValue().getAsInt())
                    ;});

            ItemStack catalyst = ItemStack.EMPTY;
            if (json.has("catalyst")) {
                JsonElement catalystElement = json.get("catalyst");
                if (catalystElement.isJsonPrimitive()) {
                    // Handle string format
                    String catalystId = GsonHelper.convertToString(catalystElement, "catalyst");
                    Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(catalystId));
                    catalyst = new ItemStack(item, 1);
                } else if (catalystElement.isJsonObject()) {
                    // Handle object format
                    JsonObject catalystObj = catalystElement.getAsJsonObject();
                    Item item = GsonHelper.getAsItem(catalystObj, "item");
                    int count = GsonHelper.getAsInt(catalystObj, "count", 1);
                    catalyst = new ItemStack(item, count);
                }
            }

            boolean consumesCatalyst = GsonHelper.getAsBoolean(json, "consumes_catalyst", false);

            // Handle output
            ItemStack output;
            JsonElement outputElement = json.get("output");
            if (outputElement.isJsonObject()) {
                JsonObject outputObj = outputElement.getAsJsonObject();
                Item item = GsonHelper.getAsItem(outputObj, "item");
                int count = GsonHelper.getAsInt(outputObj, "count", 1);
                output = new ItemStack(item, count);
            } else {
                // Handle string format
                String outputId = GsonHelper.convertToString(outputElement, "output");
                Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(outputId));
                output = new ItemStack(item, 1);
            }

            return new VesselRecipe(id, aspects, catalyst, consumesCatalyst, output);
        }

        @Override
        public VesselRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Map<ResourceLocation, Integer> aspects = new HashMap<>();
            int aspectCount = buf.readVarInt();
            for (int i = 0; i < aspectCount; i++) {
                aspects.put(new ResourceLocation(buf.readUtf()), buf.readVarInt());
            }

            ItemStack catalyst = buf.readItem();
            boolean consumesCatalyst = buf.readBoolean();
            ItemStack output = buf.readItem();

            return new VesselRecipe(id, aspects, catalyst, consumesCatalyst, output);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, VesselRecipe recipe) {
            buf.writeVarInt(recipe.aspects.size());
            for (Map.Entry<ResourceLocation, Integer> entry : recipe.aspects.entrySet()) {
                buf.writeUtf(entry.getKey().toString());
                buf.writeVarInt(entry.getValue());
            }

            buf.writeItem(recipe.catalyst);
            buf.writeBoolean(recipe.consumesCatalyst);
            buf.writeItem(recipe.output);
        }
    }
}