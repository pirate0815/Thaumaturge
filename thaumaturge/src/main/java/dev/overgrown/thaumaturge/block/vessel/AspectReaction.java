package dev.overgrown.thaumaturge.block.vessel;

import java.util.Collections;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** AspectReaction
 *  Object containing the input and output sets of Aspect for a Reaction
 */
public class AspectReaction {
    public Set<ResourceLocation> input;
    public Set<ResourceLocation> output;

    public AspectReaction(Set<ResourceLocation> input, Set<ResourceLocation> output) {
        this.input = Collections.unmodifiableSet(input);
        this.output = Collections.unmodifiableSet(output);
    }
}
