package earth.terrarium.athena.api.client.models;

import earth.terrarium.athena.api.client.utils.AppearanceAndTintGetter;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public abstract class AthenaSimpleModel implements AthenaBlockModel, AthenaBlockModel.Part {
    private final List<AthenaBlockModel.Part> parts = List.of(this);

    @Override
    public abstract List<AthenaQuad> getQuads(AppearanceAndTintGetter level, BlockState state, BlockPos pos, Direction direction);

    @Override
    public Map<Direction, List<AthenaQuad>> getDefaultQuads(@Nullable Direction direction) {
        return AthenaBlockModel.Part.super.getDefaultQuads(direction);
    }

    @Override
    public abstract Int2ObjectMap<Material.Baked> getTextures(Function<Material, Material.Baked> getter);

    @Override
    public AthenaModelAttributes getAttributes() {
        return AthenaBlockModel.Part.super.getAttributes();
    }

    @Override
    public final List<Part> selectParts(RandomSource random, BlockState state) {
        return parts;
    }

    @Override
    public final List<Part> getAllParts(BlockState state) {
        return parts;
    }
}
