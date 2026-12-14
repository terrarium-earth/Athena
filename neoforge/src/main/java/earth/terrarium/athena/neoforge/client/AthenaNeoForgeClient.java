package earth.terrarium.athena.neoforge.client;

import com.mojang.serialization.MapCodec;
import earth.terrarium.athena.impl.client.DefaultModels;
import earth.terrarium.athena.impl.client.DirectoryUnstitchSpriteSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = "athena", dist = Dist.CLIENT)
public class AthenaNeoForgeClient {

    private static final DeferredRegister<MapCodec<? extends CustomUnbakedBlockStateModel>> MODELS =
            DeferredRegister.create(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, "athena");
    private static final DeferredRegister<MapCodec<? extends SpriteSource>> SPRITE_SOURCES =
            DeferredRegister.create(ClientRegistries.SPRITE_SOURCE_TYPE, "athena");

    public AthenaNeoForgeClient(IEventBus bus) {
        DefaultModels.init();

        MODELS.register("athena", () -> AthenaCustomUnbakedBlockStateModel.CODEC);
        SPRITE_SOURCES.register("unstitch", () -> DirectoryUnstitchSpriteSource.MAP_CODEC);

        MODELS.register(bus);
        SPRITE_SOURCES.register(bus);
    }
}