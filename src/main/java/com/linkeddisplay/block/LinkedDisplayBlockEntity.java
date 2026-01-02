package com.linkeddisplay.block;

import com.linkeddisplay.LinkedDisplayMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Objects;
import java.util.stream.Collectors;

public class LinkedDisplayBlockEntity extends BlockEntity {
    private static final String TAG_LINKED_DIMENSION = "LinkedDimension";
    private static final String TAG_LINKED_POS = "LinkedPos";

    private ResourceKey<Level> linkedDimension;
    private BlockPos linkedPos;
    private List<Component> cachedLines = List.of(Component.translatable("block.linked_display.linked_display.not_linked").withStyle(ChatFormatting.GRAY));

    public LinkedDisplayBlockEntity(BlockPos pos, BlockState state) {
        super(LinkedDisplayMod.LINKED_DISPLAY_BLOCK_ENTITY.get(), pos, state);
    }

    public void tickServer() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (linkedPos == null || linkedDimension == null) {
            cachedLines = List.of(Component.translatable("block.linked_display.linked_display.not_linked").withStyle(ChatFormatting.GRAY));
            setChanged();
            return;
        }

        ServerLevel targetLevel = serverLevel.getServer().getLevel(linkedDimension);
        if (targetLevel == null) {
            cachedLines = List.of(Component.translatable("block.linked_display.linked_display.dimension_unloaded").withStyle(ChatFormatting.RED));
            setChanged();
            return;
        }

        BlockState targetState = targetLevel.getBlockState(linkedPos);
        if (targetState.isAir() || targetLevel.getBlockEntity(linkedPos) == null) {
            cachedLines = List.of(Component.translatable("block.linked_display.linked_display.link_missing").withStyle(ChatFormatting.RED));
            setChanged();
            return;
        }

        cachedLines = buildLines(targetLevel, targetState);
        setChanged();
    }

    private List<Component> buildLines(ServerLevel targetLevel, BlockState targetState) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("block.linked_display.linked_display.header", targetState.getBlock().getName()).withStyle(ChatFormatting.WHITE));
        lines.add(Component.translatable("block.linked_display.linked_display.location", linkedPos.getX(), linkedPos.getY(), linkedPos.getZ(), targetLevel.dimension().identifier()).withStyle(ChatFormatting.GRAY));

        lines.add(Component.translatable("block.linked_display.linked_display.energy", Component.translatable("block.linked_display.linked_display.unknown")).withStyle(ChatFormatting.DARK_AQUA));
        appendItems(targetLevel.getBlockEntity(linkedPos), lines);
        lines.add(Component.translatable("block.linked_display.linked_display.fluids", Component.translatable("block.linked_display.linked_display.unknown")).withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("block.linked_display.linked_display.chemicals", Component.translatable("block.linked_display.linked_display.unknown")).withStyle(ChatFormatting.LIGHT_PURPLE));
        lines.add(Component.translatable("block.linked_display.linked_display.stress", Component.translatable("block.linked_display.linked_display.unknown")).withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("block.linked_display.linked_display.heat", Component.translatable("block.linked_display.linked_display.unknown")).withStyle(ChatFormatting.RED));
        lines.add(Component.translatable("block.linked_display.linked_display.source", Component.translatable("block.linked_display.linked_display.unknown")).withStyle(ChatFormatting.BLUE));
        lines.add(Component.translatable("block.linked_display.linked_display.progress", Component.translatable("block.linked_display.linked_display.unknown")).withStyle(ChatFormatting.GREEN));
        return lines;
    }

    private void appendItems(BlockEntity targetEntity, List<Component> lines) {
        if (!(targetEntity instanceof Container container)) {
            lines.add(Component.translatable("block.linked_display.linked_display.items", Component.translatable("block.linked_display.linked_display.none")).withStyle(ChatFormatting.GRAY));
            return;
        }

        List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }

        if (stacks.isEmpty()) {
            lines.add(Component.translatable("block.linked_display.linked_display.items", Component.translatable("block.linked_display.linked_display.none")).withStyle(ChatFormatting.GRAY));
            return;
        }

        Map<String, Integer> condensed = stacks.stream().collect(Collectors.toMap(
                stack -> stack.getHoverName().getString(),
                ItemStack::getCount,
                Integer::sum));

        lines.add(Component.translatable("block.linked_display.linked_display.items_header").withStyle(ChatFormatting.GRAY));
        condensed.forEach((name, count) -> lines.add(Component.literal(" • " + count + "x " + name).withStyle(ChatFormatting.WHITE)));
    }

    public void applyLinkedTarget(ResourceKey<Level> dimension, BlockPos pos) {
        this.linkedDimension = dimension;
        this.linkedPos = pos.immutable();
        setChanged();
    }

    public void applyLinkFromItem(ItemStack stack) {
        net.minecraft.world.item.component.CustomData data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (data == null || data.isEmpty()) {
            return;
        }

        var tag = data.copyTag();
        tag.getString(TAG_LINKED_DIMENSION)
                .map(Identifier::tryParse)
                .filter(java.util.Objects::nonNull)
                .ifPresent(id -> linkedDimension = ResourceKey.create(Registries.DIMENSION, id));
        tag.getLong(TAG_LINKED_POS).ifPresent(value -> linkedPos = BlockPos.of(value));
    }

    public void sendStatus(@NotNull net.minecraft.world.entity.player.Player player) {
        cachedLines.forEach(line -> player.displayClientMessage(line, true));
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        linkedDimension = input.getString(TAG_LINKED_DIMENSION)
                .map(Identifier::tryParse)
                .filter(java.util.Objects::nonNull)
                .map(id -> ResourceKey.create(Registries.DIMENSION, id))
                .orElse(null);
        linkedPos = input.getLong(TAG_LINKED_POS).map(BlockPos::of).orElse(null);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        Optional.ofNullable(linkedDimension)
                .map(ResourceKey::identifier)
                .map(Identifier::toString)
                .ifPresent(id -> output.putString(TAG_LINKED_DIMENSION, id));
        Optional.ofNullable(linkedPos).ifPresent(pos -> output.putLong(TAG_LINKED_POS, pos.asLong()));
    }
}
