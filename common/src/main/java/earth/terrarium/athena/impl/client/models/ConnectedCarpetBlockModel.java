package earth.terrarium.athena.impl.client.models;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import earth.terrarium.athena.api.client.models.AthenaBlockModel;
import earth.terrarium.athena.api.client.models.AthenaModelType;
import earth.terrarium.athena.api.client.models.AthenaQuad;
import earth.terrarium.athena.api.client.utils.AppearanceAndTintGetter;
import earth.terrarium.athena.api.client.utils.CtmState;
import earth.terrarium.athena.api.client.utils.CtmUtils;
import earth.terrarium.athena.api.client.utils.ModelConnectionCondition;
import earth.terrarium.athena.impl.client.models.ctm.ConnectedTextureMap;
import earth.terrarium.athena.impl.client.models.materials.MaterialStorage;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ConnectedCarpetBlockModel implements AthenaBlockModel {

    public static final MapCodec<ConnectedCarpetBlockModel> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
        ConnectedTextureMap.DirectionalCtmProviders.CODEC.fieldOf("ctm_textures").forGetter((model) -> model.textureProviders),
        ModelConnectionCondition.CONNECTS_TO_CODEC.forGetter((model) -> model.connectTo),
        CtmState.BlockingMode.CODEC.optionalFieldOf("ctm_blocking_mode", CtmState.BlockingMode.IGNORE).forGetter((model) -> model.mode)
    ).apply(instance, ConnectedCarpetBlockModel::new));

    public static final AthenaModelType TYPE = new AthenaModelType(CODEC);

    private static final float PIXELS_15 = 15f / 16f;
    private static final float PIXELS_1 = 1f / 16f;

    private static final List<AthenaQuad> SIDE = List.of(new AthenaQuad(0, 0, 1f, PIXELS_1, 0, Rotation.NONE, 0));
    private static final List<AthenaQuad> CENTER_TOP = List.of(new AthenaQuad(1, 0, 1, 1, 0, Rotation.NONE, PIXELS_15));
    private static final List<AthenaQuad> CENTER_BOTTOM = List.of(new AthenaQuad(1, 0, 1, 1, 0, Rotation.NONE, PIXELS_1));

    private final MaterialStorage materials;
    private final ConnectedTextureMap textures;
    private final ConnectedTextureMap.DirectionalCtmProviders textureProviders;
    private final ModelConnectionCondition connectTo;
    private final CtmState.BlockingMode mode;

    private final List<AthenaBlockModel.Part> parts = List.of(new Part());

    @Deprecated
    @ApiStatus.ScheduledForRemoval(inVersion = "26.4")
    public ConnectedCarpetBlockModel(ConnectedTextureMap.DirectionalCtmProviders textureProviders, ModelConnectionCondition connectTo) {
        this(textureProviders, connectTo, CtmState.BlockingMode.IGNORE);
    }

    public ConnectedCarpetBlockModel(ConnectedTextureMap.DirectionalCtmProviders textureProviders, ModelConnectionCondition connectTo, CtmState.BlockingMode mode) {
        this.textureProviders = textureProviders;
        this.connectTo = connectTo;
        this.mode = mode;

        this.materials = new MaterialStorage();
        this.textures = textureProviders.resolve(this.materials);
    }

    @Override
    public AthenaModelType type() {
        return TYPE;
    }

    @Override
    public List<AthenaBlockModel.Part> selectParts(RandomSource random, BlockState state) {
        return parts;
    }

    @Override
    public List<AthenaBlockModel.Part> getAllParts(BlockState state) {
        return parts;
    }

    private class Part implements AthenaBlockModel.Part {
        @Override
        public List<AthenaQuad> getQuads(AppearanceAndTintGetter level, BlockState blockState, BlockPos pos, Direction direction) {
            if (direction.getAxis().isHorizontal()) {
                return SIDE;
            }

            return textures.getQuads(
                direction,
                CtmState.from(level, blockState, pos, direction, mode, CtmUtils.check(level, blockState, pos, direction, connectTo)),
                direction == Direction.UP ? PIXELS_15 : PIXELS_1
            );
        }

        @Override
        public Map<Direction, List<AthenaQuad>> getDefaultQuads(Direction direction) {
            if (direction == null) return Object2ObjectMaps.emptyMap();
            if (direction.getAxis().isHorizontal()) return Object2ObjectMaps.singleton(direction, SIDE);
            return textures.getDefaultQuads(direction, CtmState.ALL_FALSE, direction == Direction.UP ? PIXELS_15 : PIXELS_1);
        }

        @Override
        public Int2ObjectMap<Material.Baked> getTextures(Function<Material, Material.Baked> getter) {
            return materials.resolve(getter);
        }
    }
}
