package earth.terrarium.athena.api.client.models;

import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FactoryManager {

    private static final Map<Identifier, AthenaModelType> TYPES = new ConcurrentHashMap<>();
    private static final Map<AthenaModelType, Identifier> TYPE_IDS = new ConcurrentHashMap<>();

    /**
     * Registers a new model factory, which will be used to create models for the given json.
     * @param id The id of the model type
     * @param type The model type to register
     */
    public static void register(Identifier id, AthenaModelType type) {
        TYPES.put(id, type);
        TYPE_IDS.put(type, id);
    }

    @ApiStatus.Internal
    public static AthenaModelType getType(Identifier id) {
        return TYPES.get(id);
    }

    public static Identifier getTypeId(AthenaModelType type) {
        return TYPE_IDS.get(type);
    }
}
