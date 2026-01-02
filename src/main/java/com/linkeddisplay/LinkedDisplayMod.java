package com.linkeddisplay;

import com.linkeddisplay.block.LinkedDisplayBlock;
import com.linkeddisplay.block.LinkedDisplayBlockEntity;
import com.linkeddisplay.item.LinkedDisplayBlockItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(LinkedDisplayMod.MODID)
public class LinkedDisplayMod {
    public static final String MODID = "linked_display";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredBlock<LinkedDisplayBlock> LINKED_DISPLAY_BLOCK = BLOCKS.register("linked_display",
            () -> new LinkedDisplayBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredItem<BlockItem> LINKED_DISPLAY_ITEM = ITEMS.register("linked_display",
            () -> new LinkedDisplayBlockItem(LINKED_DISPLAY_BLOCK.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LinkedDisplayBlockEntity>> LINKED_DISPLAY_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("linked_display",
            () -> new BlockEntityType<>(LinkedDisplayBlockEntity::new, java.util.Set.of(LINKED_DISPLAY_BLOCK.get())));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = CREATIVE_MODE_TABS.register("linked_display",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.linked_display"))
                    .icon(() -> new ItemStack(LINKED_DISPLAY_ITEM.get()))
                    .withTabsBefore(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                    .displayItems((parameters, output) -> output.accept(LINKED_DISPLAY_ITEM.get()))
                    .build());

    public LinkedDisplayMod(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        NeoForge.EVENT_BUS.addListener(InteractionEvents::onLeftClickBlock);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS || event.getTabKey() == CREATIVE_TAB.getKey()) {
            event.accept(LINKED_DISPLAY_ITEM);
        }
    }
}
