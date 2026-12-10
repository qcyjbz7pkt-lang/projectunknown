package com.projectunknown.registry;

import com.projectunknown.ProjectUnknown;
import com.projectunknown.block.ResearchTerminalBlock;
import com.projectunknown.block.SealedDoorBlock;
import com.projectunknown.item.SignalReceiverItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Every custom block and item is registered here, in creative tab order. */
public final class ModContent {
    private static final List<Item> TAB_ITEMS = new ArrayList<>();

    public static final Block ANOMALY_CORE = block("anomaly_core", Block::new, props().lightLevel(s -> 10), BlockItem::new);
    public static final Block STRANGE_SYMBOL = block("strange_symbol", Block::new, props(), BlockItem::new);
    public static final Block CORRUPTED_BLOCK = block("corrupted_block", Block::new, props(), BlockItem::new);
    public static final Block RESEARCH_TERMINAL = block("research_terminal", ResearchTerminalBlock::new,
            props().lightLevel(s -> 6), BlockItem::new);
    public static final Block SEALED_DOOR = block("sealed_door", SealedDoorBlock::new,
            props().noOcclusion().pushReaction(PushReaction.DESTROY), DoubleHighBlockItem::new);
    public static final Block UNKNOWN_MATERIAL = block("unknown_material", Block::new, props(), BlockItem::new);
    public static final Block SIGNAL_BLOCK = block("signal_block", Block::new, props().lightLevel(s -> 7), BlockItem::new);

    public static final Item UNKNOWN_FRAGMENT = item("unknown_fragment", Item::new, 64);
    public static final Item ENCRYPTED_DOCUMENT = item("encrypted_document", Item::new, 16);
    public static final Item RESEARCH_KEYCARD = item("research_keycard", Item::new, 1);
    public static final Item STRANGE_PHOTOGRAPH = item("strange_photograph", Item::new, 16);
    public static final Item SIGNAL_RECEIVER = item("signal_receiver", SignalReceiverItem::new, 1);
    public static final Item CLASSIFIED_FILE = item("classified_file", Item::new, 16);

    private ModContent() {}

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.projectunknown"))
                .icon(() -> new ItemStack(ANOMALY_CORE))
                .displayItems((parameters, output) -> TAB_ITEMS.forEach(output::accept))
                .build());
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(ProjectUnknown.MOD_ID, name);
    }

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().strength(1.5f);
    }

    private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory,
                               BlockBehaviour.Properties properties,
                               BiFunction<Block, Item.Properties, Item> itemFactory) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties.setId(blockKey)));

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
        Item item = itemFactory.apply(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
        TAB_ITEMS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, item));
        return block;
    }

    private static Item item(String name, Function<Item.Properties, Item> factory, int stackSize) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        Item.Properties properties = new Item.Properties().setId(key).stacksTo(stackSize)
                .component(DataComponents.LORE, new ItemLore(List.of(
                        Component.translatable("lore.projectunknown." + name))));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties));
        TAB_ITEMS.add(item);
        return item;
    }
}
