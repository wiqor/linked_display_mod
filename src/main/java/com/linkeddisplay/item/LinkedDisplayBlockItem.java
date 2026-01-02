package com.linkeddisplay.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class LinkedDisplayBlockItem extends BlockItem {
    private static final String TAG_LINKED_DIMENSION = "LinkedDimension";
    private static final String TAG_LINKED_POS = "LinkedPos";

    public LinkedDisplayBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull TooltipDisplay tooltip, @NotNull Consumer<Component> lines, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, lines, flag);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || data.isEmpty()) {
            lines.accept(Component.translatable("item.linked_display.linked_display_block.unlinked").withStyle(ChatFormatting.GRAY));
            return;
        }

        var tag = data.copyTag();
        var posValue = tag.getLong(TAG_LINKED_POS);
        var dimensionValue = tag.getString(TAG_LINKED_DIMENSION);
        if (posValue.isEmpty() || dimensionValue.isEmpty()) {
            lines.accept(Component.translatable("item.linked_display.linked_display_block.unlinked").withStyle(ChatFormatting.GRAY));
            return;
        }

        BlockPos pos = BlockPos.of(posValue.get());
        lines.accept(Component.translatable("item.linked_display.linked_display_block.linked", pos.getX(), pos.getY(), pos.getZ(), dimensionValue.get()).withStyle(ChatFormatting.AQUA));
    }
}
