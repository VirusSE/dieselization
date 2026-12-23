package mods.dieselization.block.cauldron;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Data map value for blocks that heat a water cauldron placed directly above them.
 *
 * @param speed heating speed multiplier (1.0 = default boil time, higher = faster)
 */
public record CauldronHeatSource(double speed) {

    public static final Codec<CauldronHeatSource> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.doubleRange(0.01, 100.0).optionalFieldOf("speed", 1.0).forGetter(CauldronHeatSource::speed)
    ).apply(instance, CauldronHeatSource::new));
}
