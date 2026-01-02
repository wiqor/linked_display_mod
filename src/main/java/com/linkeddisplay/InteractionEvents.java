package com.linkeddisplay;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class InteractionEvents {
    private static final String TAG_LINKED_DIMENSION = "LinkedDimension";
    private static final String TAG_LINKED_POS = "LinkedPos";

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!event.getEntity().isSecondaryUseActive()) {
            return;
        }

        if (!event.getItemStack().is(LinkedDisplayMod.LINKED_DISPLAY_ITEM.get())) {
            return;
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockEntity targetEntity = level.getBlockEntity(pos);
        if (targetEntity == null) {
            return;
        }

        if (!level.isClientSide()) {
            net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, event.getItemStack(), tag -> {
                tag.putString(TAG_LINKED_DIMENSION, level.dimension().identifier().toString());
                tag.putLong(TAG_LINKED_POS, pos.asLong());
            });
            if (event.getEntity() instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("message.linked_display.link_success", pos.getX(), pos.getY(), pos.getZ()), true);
            }
        }

        event.setCanceled(true);
    }
}
