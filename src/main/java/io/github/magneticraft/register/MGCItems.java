package io.github.magneticraft.register;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.item.HammerItem;
import io.github.magneticraft.util.MGCResource;
import io.github.magneticraft.util.MGCTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.Tags;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public class MGCItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Magneticraft.MODID);

    public static final RegistryObject<Item> MAGNET = simpleItem("magnet");
    public static final RegistryObject<Item> SULFUR = simpleItem("sulfur");
    public static final RegistryObject<Item> FABRIC_MESH = simpleItem("mesh_fabric");
    public static final RegistryObject<Item> IRON_MESH = simpleItem("mesh_iron");
    public static final RegistryObject<Item> FINE_COPPER_WIRE = simpleItem("fine_copper_wire");
    public static final RegistryObject<Item> MOTOR = simpleItem("motor");
    public static final RegistryObject<Item> ALTERNATOR = simpleItem("alternator");

    public static final RegistryObject<Item> STONE_HAMMER = ITEMS.register("stone_hammer",
            () -> new HammerItem(Ingredient.of(Tags.Items.STONE),
                    new Item.Properties().defaultDurability(130)));
    public static final RegistryObject<Item> IRON_HAMMER = ITEMS.register("iron_hammer",
            () -> new HammerItem(Ingredient.of(Tags.Items.INGOTS_IRON),
                    new Item.Properties().defaultDurability(250)));
    public static final RegistryObject<Item> STEEL_HAMMER = ITEMS.register("steel_hammer",
            () -> new HammerItem(Ingredient.of(MGCTags.Items.INGOTS.get(MGCResource.STEEL)),
                    new Item.Properties().defaultDurability(750)));

    public static final Map<MGCResource, RegistryObject<Item>> INGOTS = new EnumMap<>(MGCResource.class);
    public static final Map<MGCResource, RegistryObject<Item>> PLATES = new EnumMap<>(MGCResource.class);
    public static final Map<MGCResource, RegistryObject<Item>> HEAVY_PLATES = new EnumMap<>(MGCResource.class);
    public static final Map<MGCResource, RegistryObject<Item>> CHUNKS = new EnumMap<>(MGCResource.class);
    public static final Map<MGCResource, RegistryObject<Item>> ROCKY_CHUNKS = new EnumMap<>(MGCResource.class);
    public static final Map<MGCResource, RegistryObject<Item>> DUSTS = new EnumMap<>(MGCResource.class);
    public static final Map<MGCResource, RegistryObject<Item>> NUGGETS = new EnumMap<>(MGCResource.class);

    private static RegistryObject<Item> simpleItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    static {
        for (MGCResource resource : MGCResource.values()) {
            String name = resource.getName();
            if (resource.hasIngot()) {
                INGOTS.put(resource, simpleItem("ingot_" + name));
            }
            if (resource.hasPlate()) {
                PLATES.put(resource, simpleItem("plate_" + name));
                HEAVY_PLATES.put(resource, simpleItem("heavy_plate_" + name));
            }
            if (resource.hasChunk()) {
                CHUNKS.put(resource, simpleItem("chunk_" + name));
                ROCKY_CHUNKS.put(resource, simpleItem("rocky_chunk_" + name));
            }
            if (resource.hasNugget()) {
                NUGGETS.put(resource, simpleItem("nugget_" + name));
            }
            if (resource != MGCResource.PYRITE) {
                DUSTS.put(resource, simpleItem("dust_" + name));
            }
        }
    }

    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
