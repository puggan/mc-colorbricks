package se.puggan.colorbricks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ColorBricks implements ModInitializer {
    public static final String MOD_ID = "colorbricks";

    @Override
    public void onInitialize() {
        String[] blockTypes = {"bricks", "brick_slab", "brick_stairs", "brick_wall"};

        Block[] blocks = new Block[DyeColor.values().length * blockTypes.length];
        int blockIndex = 0;

        BlockState brickState = Blocks.BRICKS.defaultBlockState();

        class BrickStairs extends StairBlock {
            public BrickStairs(BlockBehaviour.Properties settings) {
                super(brickState, settings);
            }
        }

        for (DyeColor color : DyeColor.values()) {
            for (String blockType : blockTypes) {
                String name = color.getName() + "_" + blockType;
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
                ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
                ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

                BlockBehaviour.Properties blockSettings = BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS)
                        .mapColor(color)
                        .setId(blockKey);

                Block block = switch (blockType) {
                    case "brick_slab" -> new SlabBlock(blockSettings);
                    case "brick_stairs" -> new BrickStairs(blockSettings);
                    case "brick_wall" -> new WallBlock(blockSettings);
                    default -> new Block(blockSettings);
                };

                Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
                Item item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
                Registry.register(BuiltInRegistries.ITEM, itemKey, item);

                blocks[blockIndex++] = block;
            }
        }
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COLORED_BLOCKS).register(content -> {
            for (Block block : blocks) {
                content.accept(block);
            }
        });
    }
}
