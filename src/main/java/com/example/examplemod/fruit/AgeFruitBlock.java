package com.example.examplemod.fruit;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Supplier;

/**
 * A small, non-cubic fruit hanging beneath leaf blocks.
 * Its age is stored in blockstate so naturally spawned fruit retains its age
 * when harvested, without requiring a block entity for every fruit.
 */
public final class AgeFruitBlock extends Block {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 1, 1500);
    private static final VoxelShape SHAPE = Block.box(4.0D, 5.0D, 4.0D, 12.0D, 13.0D, 12.0D);

    private final Supplier<? extends AgeFruitItem> fruitItem;

    public AgeFruitBlock(Supplier<? extends AgeFruitItem> fruitItem) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .instabreak()
                .sound(net.minecraft.world.level.block.SoundType.GRASS)
                .noOcclusion()
                .randomTicks());
        this.fruitItem = fruitItem;
        registerDefaultState(stateDefinition.any().setValue(AGE, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).is(BlockTags.LEAVES);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
        ItemStack fruit = new ItemStack(fruitItem.get());
        AgeFruitItem.setAge(fruit, state.getValue(AGE));
        return List.of(fruit);
    }

    public static BlockState withAge(BlockState state, int age) {
        return state.setValue(AGE, Math.max(1, Math.min(1500, age)));
    }
}
