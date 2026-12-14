package earth.terrarium.athena.api.client.models;

import com.mojang.serialization.MapCodec;
import earth.terrarium.athena.api.client.utils.AppearanceAndTintGetter;
import earth.terrarium.athena.impl.loading.AthenaResourceLoader;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public interface AthenaBlockModel {
    MapCodec<AthenaBlockModel> CODEC = AthenaModelType.CODEC
        .dispatchMap(
            AthenaResourceLoader.KEY,
            AthenaBlockModel::type,
            AthenaModelType::codec
        );

    AthenaModelType type();

    /**
     * Select 1 or more {@link Part} to render, parts this method select must have been chosen as possible before via {@link getAllParts}
     *
     * @param random The positional random to select the parts based on
     * @param state  The block state to select parts for
     * @return The parts to be rendered
     */
    List<Part> selectParts(RandomSource random, BlockState state);

    /**
     * {@return every {@link Part} that this model can select via {@link selectParts}}
     *
     * @param state The block state to select the possible parts for
     */
    List<Part> getAllParts(BlockState state);

    interface Part {
        List<AthenaQuad> getQuads(AppearanceAndTintGetter level, BlockState state, BlockPos pos, Direction direction);

        /**
         * Returns the default quads for this model part. These quads will be rendered if the part does not have any quads for
         *
         * @param direction The direction to get the quads for or null if the quads are not cullable
         * @return The default quads for this model
         */
        default Map<Direction, List<AthenaQuad>> getDefaultQuads(@Nullable Direction direction) {
            return Object2ObjectMaps.emptyMap();
        }

        Int2ObjectMap<Material.Baked> getTextures(Function<Material, Material.Baked> getter);

        default AthenaModelAttributes getAttributes() {
            return AthenaModelAttributes.EMPTY;
        }
    }
}
