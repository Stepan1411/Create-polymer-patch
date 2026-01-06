package eu.pb4.createpatch.impl.poly;

import eu.pb4.createpatch.impl.CreatePolymerPatch;
import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import eu.pb4.polymer.core.api.entity.PolymerEntityUtils;
import eu.pb4.polymer.core.api.utils.PolymerUtils;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.rsm.api.RegistrySyncUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class PolymerSetup {
    private static final String CREATE_NAMESPACE = "create";

    public static void setup() {
        CreatePolymerPatch.LOGGER.info("Setting up Polymer compatibility for Create...");

        // Add Create mod assets for resource pack
        PolymerResourcePackUtils.addModAssets(CREATE_NAMESPACE);

        // Mark Create's custom registries as server-only
        markCreateRegistriesAsServerOnly();

        // Register all Create entries as server-only
        int blocks = registerEntries(Registries.BLOCK, "blocks");
        int items = registerEntries(Registries.ITEM, "items");
        int blockEntities = registerBlockEntities();
        int entities = registerEntities();
        int fluids = registerEntries(Registries.FLUID, "fluids");
        int particles = registerEntries(Registries.PARTICLE_TYPE, "particles");
        int components = registerEntries(Registries.DATA_COMPONENT_TYPE, "data components");
        int sounds = registerEntries(Registries.SOUND_EVENT, "sounds");
        int mapDecorations = registerEntries(Registries.MAP_DECORATION_TYPE, "map decorations");
        int recipeSerializers = registerEntries(Registries.RECIPE_SERIALIZER, "recipe serializers");
        int screenHandlers = registerEntries(Registries.SCREEN_HANDLER, "screen handlers");
        int creativeTabs = registerEntries(Registries.ITEM_GROUP, "creative tabs");

        // Register server lifecycle event to mark dynamic registry entries
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            markDynamicRegistryEntries(server.getRegistryManager());
        });

        CreatePolymerPatch.LOGGER.info("Polymer setup complete!");
    }

    @SuppressWarnings("unchecked")
    private static void markCreateRegistriesAsServerOnly() {
        // Mark all Create custom registries as server-only (static registries)
        String[] createRegistryIds = {
            "arm_interaction_point_type",
            "fan_processing_type",
            "item_attribute_type",
            "display_source",
            "display_target",
            "mounted_item_storage_type",
            "mounted_fluid_storage_type",
            "contraption_type",
            "potato_projectile_render_mode",
            "potato_projectile_entity_hit_action",
            "potato_projectile_block_hit_action",
            "package_port_target_type",
            "menu_type"
        };

        int count = 0;
        for (String registryId : createRegistryIds) {
            try {
                Identifier id = Identifier.of(CREATE_NAMESPACE, registryId);
                RegistryKey<? extends Registry<?>> key = RegistryKey.ofRegistry(id);
                PolymerUtils.markAsServerOnlyRegistry(key);
                CreatePolymerPatch.LOGGER.info("Marked registry {} as server-only", id);
                count++;
            } catch (Exception e) {
                CreatePolymerPatch.LOGGER.warn("Failed to mark registry {} as server-only: {}", registryId, e.getMessage());
            }
        }
        
        // Mark Create's dynamic registries as server-only
        String[] createDynamicRegistryIds = {
            "potato_projectile_type"
        };
        
        for (String registryId : createDynamicRegistryIds) {
            try {
                Identifier id = Identifier.of(CREATE_NAMESPACE, registryId);
                RegistryKey<? extends Registry<?>> key = RegistryKey.ofRegistry(id);
                PolymerUtils.markAsServerOnlyRegistry(key);
                CreatePolymerPatch.LOGGER.info("Marked dynamic registry {} as server-only", id);
                count++;
            } catch (Exception e) {
                CreatePolymerPatch.LOGGER.warn("Failed to mark dynamic registry {} as server-only: {}", registryId, e.getMessage());
            }
        }
        
        CreatePolymerPatch.LOGGER.info("Marked {} Create registries as server-only", count);
    }

    private static void markDynamicRegistryEntries(net.minecraft.registry.DynamicRegistryManager registryManager) {
        // Mark Create enchantments as server-only
        try {
            Registry<Enchantment> enchantmentRegistry = registryManager.getOrThrow(RegistryKeys.ENCHANTMENT);
            int count = 0;
            for (RegistryEntry<Enchantment> entry : enchantmentRegistry.getIndexedEntries()) {
                if (entry.getKey().isPresent()) {
                    Identifier id = entry.getKey().get().getValue();
                    if (id.getNamespace().equals(CREATE_NAMESPACE)) {
                        RegistrySyncUtils.setServerEntry(enchantmentRegistry, entry.value());
                        CreatePolymerPatch.LOGGER.info("Marked enchantment {} as server-only", id);
                        count++;
                    }
                }
            }
            CreatePolymerPatch.LOGGER.info("Marked {} Create enchantments as server-only", count);
        } catch (Exception e) {
            CreatePolymerPatch.LOGGER.warn("Failed to mark Create enchantments as server-only: {}", e.getMessage());
        }
    }

    private static <T> int registerEntries(Registry<T> registry, String name) {
        int count = 0;
        for (T entry : registry) {
            Identifier id = registry.getId(entry);
            if (id != null && id.getNamespace().equals(CREATE_NAMESPACE)) {
                RegistrySyncUtils.setServerEntry(registry, entry);
                count++;
            }
        }
        CreatePolymerPatch.LOGGER.info("Registered {} Create {} as server-only", count, name);
        return count;
    }

    private static int registerBlockEntities() {
        int count = 0;
        for (BlockEntityType<?> beType : Registries.BLOCK_ENTITY_TYPE) {
            Identifier id = Registries.BLOCK_ENTITY_TYPE.getId(beType);
            if (id != null && id.getNamespace().equals(CREATE_NAMESPACE)) {
                PolymerBlockUtils.registerBlockEntity(beType);
                RegistrySyncUtils.setServerEntry(Registries.BLOCK_ENTITY_TYPE, beType);
                count++;
            }
        }
        CreatePolymerPatch.LOGGER.info("Registered {} Create block entities", count);
        return count;
    }

    private static int registerEntities() {
        int count = 0;
        for (EntityType<?> entityType : Registries.ENTITY_TYPE) {
            Identifier id = Registries.ENTITY_TYPE.getId(entityType);
            if (id != null && id.getNamespace().equals(CREATE_NAMESPACE)) {
                PolymerEntityUtils.registerType(entityType);
                count++;
            }
        }
        CreatePolymerPatch.LOGGER.info("Registered {} Create entity types", count);
        return count;
    }
}
