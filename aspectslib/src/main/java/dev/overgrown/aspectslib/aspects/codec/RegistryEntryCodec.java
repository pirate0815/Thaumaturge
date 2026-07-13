package dev.overgrown.aspectslib.aspects.codec;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Codec for RegistryEntry serialization (currently unused in AspectsLib).
 * <p>
 * Provided as utility for possible future use.
 * </p>
 */
public class RegistryEntryCodec<T> implements Codec<Holder<T>> {
    private final Registry<T> registry;

    public RegistryEntryCodec(Registry<T> registry) {
        this.registry = registry;
    }

    @Override
    public <S> DataResult<Pair<Holder<T>, S>> decode(DynamicOps<S> ops, S input) {
        return ResourceLocation.CODEC.decode(ops, input).flatMap(idPair -> {
            ResourceLocation id = idPair.getFirst();
            ResourceKey<T> key = ResourceKey.create(registry.key(), id);
            
            return registry.getHolder(key)
                    .<DataResult<Pair<Holder<T>, S>>>map(entry ->
                            DataResult.success(Pair.of((Holder<T>) entry, idPair.getSecond()))
                    )
                    .orElseGet(() -> {
                        T value = registry.get(id);
                        if (value != null) {
                            return registry.getHolder(registry.getId(value))
                                    .<DataResult<Pair<Holder<T>, S>>>map(entry ->
                                            DataResult.success(Pair.of((Holder<T>) entry, idPair.getSecond()))
                                    )
                                    .orElseGet(() -> {
                                        Holder<T> entry = Holder.direct(value);
                                        return DataResult.success(Pair.of(entry, idPair.getSecond()));
                                    });
                        }
                        return DataResult.error(() -> "Unknown registry key: " + id);
                    });
        });
    }

    @Override
    public <S> DataResult<S> encode(Holder<T> input, DynamicOps<S> ops, S prefix) {
        return input.unwrapKey()
                .map(key -> ResourceLocation.CODEC.encode(key.location(), ops, prefix))
                .orElseGet(() -> {
                    if (input.isBound()) {
                        ResourceLocation id = registry.getKey(input.value());
                        if (id != null) {
                            return ResourceLocation.CODEC.encode(id, ops, prefix);
                        }
                    }
                    return DataResult.error(() -> "Registry entry has no key or value");
                });
    }
}