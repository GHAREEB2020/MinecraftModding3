package com.example.examplemod.fruit;

import com.example.examplemod.ExampleMod;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Registry for the ten English-named Age Fruits. */
public final class AgeFruitRegistry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ExampleMod.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ExampleMod.MODID);

    public static final List<Fruit> ALL = List.of(
            register("jade_dew_pear", 8, 0.12D),
            register("vermilion_sun_peach", 10, 0.12D),
            register("azure_moon_plum", 9, 0.14D),
            register("golden_marrow_apricot", 12, 0.12D),
            register("purple_cloud_grapes", 8, 0.15D),
            register("thunderheart_fruit", 13, 0.13D),
            register("dragonblood_pomegranate", 15, 0.12D),
            register("spiritfrost_apple", 11, 0.13D),
            register("dawnstar_fruit", 18, 0.14D),
            register("immortal_peach", 22, 0.16D)
    );

    private AgeFruitRegistry() {
    }

    private static Fruit register(String id, long baseGain, double ageMultiplier) {
        AtomicReference<RegistryObject<AgeFruitItem>> itemRef = new AtomicReference<>();
        RegistryObject<AgeFruitBlock> block = BLOCKS.register(id + "_fruit",
                () -> new AgeFruitBlock(() -> itemRef.get().get()));
        RegistryObject<AgeFruitItem> item = ITEMS.register(id,
                () -> new AgeFruitItem(block::get, baseGain, ageMultiplier));
        itemRef.set(item);
        return new Fruit(id, block, item);
    }

    public record Fruit(String id, RegistryObject<AgeFruitBlock> block, RegistryObject<AgeFruitItem> item) {
    }
}
