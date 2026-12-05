package com.example.examplemod.fruit;

import com.example.examplemod.core.capability.CultivationDataProvider;
import com.example.examplemod.cultivation.data.CultivationData;
import com.example.examplemod.network.CultivationNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.InteractionResult;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** Edible fruit whose age is carried by the individual item stack. */
public final class AgeFruitItem extends BlockItem {
    public static final String AGE_TAG = "AgeYears";

    private final long cultivationBase;
    private final double ageMultiplier;

    public AgeFruitItem(Supplier<? extends Block> block, long cultivationBase, double ageMultiplier) {
        super(block.get(), new Properties()
                .food(new net.minecraft.world.food.FoodProperties.Builder()
                        .nutrition(4).saturationMod(0.45F).alwaysEat().build()));
        this.cultivationBase = cultivationBase;
        this.ageMultiplier = ageMultiplier;
    }

    public static int getAge(ItemStack stack) {
        return Math.max(1, Math.min(1500, stack.getOrCreateTag().getInt(AGE_TAG) == 0
                ? 1 : stack.getOrCreateTag().getInt(AGE_TAG)));
    }

    public static void setAge(ItemStack stack, int age) {
        stack.getOrCreateTag().putInt(AGE_TAG, Math.max(1, Math.min(1500, age)));
    }

    public static ItemStack ageOne(ItemStack stack) {
        setAge(stack, 1);
        return stack;
    }

    public long cultivationGain(ItemStack stack) {
        int age = getAge(stack);
        double ageFactor = 1.0D + Math.sqrt(age - 1.0D) * ageMultiplier;
        double ancientBonus = age >= 1000 ? 2.0D : 1.0D;
        return Math.max(1L, Math.round(cultivationBase * ageFactor * ancientBonus));
    }

    @Override
    public ItemStack getDefaultInstance() {
        return ageOne(super.getDefaultInstance());
    }

    @Override
    public Component getName(ItemStack stack) {
        int ageYears = getAge(stack);
        String age = NumberFormat.getIntegerInstance(Locale.US).format(ageYears);
        return super.getName(stack).copy()
                .append(Component.literal(" — " + age + (ageYears == 1 ? " year" : " years")));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getAge(stack) >= 1000 || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        int age = getAge(stack);
        boolean isAncient = age >= 1000;

        // Age line: Pink Primary for the age value
        tooltip.add(Component.translatable("tooltip.examplemod.age_fruit.age",
                NumberFormat.getIntegerInstance(Locale.US).format(age),
                age == 1 ? "year" : "years").withStyle(s -> s.withColor(com.example.examplemod.client.UIColor.PINK_PRIMARY)));

        // Cultivation gain: Gold Primary (or Gold Highlight for ancient)
        int gainColor = isAncient ? com.example.examplemod.client.UIColor.GOLD_HIGHLIGHT : com.example.examplemod.client.UIColor.GOLD_PRIMARY;
        tooltip.add(Component.translatable("tooltip.examplemod.age_fruit.cultivation",
                NumberFormat.getIntegerInstance(Locale.US).format(cultivationGain(stack)))
                .withStyle(s -> s.withColor(gainColor)));

        // Ancient tag: Gold Primary + Pink glow effect (using Light Purple as fallback for vanilla formatting)
        if (isAncient) {
            tooltip.add(Component.translatable("tooltip.examplemod.age_fruit.ancient")
                    .withStyle(s -> s.withColor(com.example.examplemod.client.UIColor.GOLD_PRIMARY)));
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity) {
        int age = getAge(stack);
        long gain = cultivationGain(stack);
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            player.getCapability(CultivationDataProvider.CAP).ifPresent(data -> {
                long actual = data.addCultivationProgress(gain);
                player.displayClientMessage(Component.translatable(
                        "message.examplemod.age_fruit.consumed", actual), true);
                CultivationNetworking.sendCultivationData(player, data);
            });
        }
        return result;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        int placedAge = getAge(context.getItemInHand());
        InteractionResult result = super.place(context);
        if (result.consumesAction() && !context.getLevel().isClientSide) {
            BlockState state = context.getLevel().getBlockState(context.getClickedPos());
            if (state.hasProperty(AgeFruitBlock.AGE)) {
                context.getLevel().setBlock(context.getClickedPos(),
                        AgeFruitBlock.withAge(state, placedAge), 3);
            }
        }
        return result;
    }
}