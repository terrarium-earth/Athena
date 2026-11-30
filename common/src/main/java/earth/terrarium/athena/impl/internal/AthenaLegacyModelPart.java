package earth.terrarium.athena.impl.internal;

import earth.terrarium.athena.api.client.models.AthenaBlockModel;
import earth.terrarium.athena.api.client.models.AthenaModelAttributes;
import earth.terrarium.athena.api.client.models.AthenaQuad;
import earth.terrarium.athena.api.client.utils.AppearanceAndTintGetter;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.function.Function;

@Deprecated
@ApiStatus.ScheduledForRemoval(inVersion = "26.4")
public class AthenaLegacyModelPart implements AthenaBlockModel.Part {
    private final AthenaBlockModel model;

    public AthenaLegacyModelPart(AthenaBlockModel model) {
        this.model = model;
    }

    @Override
    public List<AthenaQuad> getQuads(AppearanceAndTintGetter level, BlockState state, BlockPos
    pos, Direction direction) {
        return model.getQuads(level, state, pos, direction);
    }

    @Override
    public Map<Direction, List<AthenaQuad>> getDefaultQuads(@Nullable Direction direction) {
        return model.getDefaultQuads(direction);
    }

    @Override
    public Int2ObjectMap<Material.Baked> getTextures(Function<Material, Material.Baked> getter) {
        return model.getTextures(getter);
    }

    @Override
    public AthenaModelAttributes getAttributes() {
        return model.getAttributes();
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof AthenaLegacyModelPart part && Objects.equals(this.model, part.model);
    }

    @Override
    public int hashCode() {
        return model.hashCode();
    }
}
