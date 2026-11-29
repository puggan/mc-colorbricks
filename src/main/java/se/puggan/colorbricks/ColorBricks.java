package se.puggan.colorbricks;

import java.util.function.Supplier;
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
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("colorbricks")
public class ColorBricks {
    public static String MOD_ID = "colorbricks";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);

    public ColorBricks(IEventBus modEventBus) {
        String[] blockTypes = {"bricks", "brick_slab", "brick_stairs", "brick_wall"};

        for (DyeColor color : DyeColor.values()) {
            // Same strength as vanilla bricks; needs a pickaxe (via the minecraft:mineable/pickaxe tag)
            Supplier<BlockBehaviour.Properties> blockProperties = () -> BlockBehaviour.Properties.of()
                    .mapColor(color.getMapColor())
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F);

            for (String blockType : blockTypes) {
                String name = color.getName() + "_" + blockType;
                // Since 1.21.2 the block and item properties carry their registry keys
                DeferredHolder<Block, Block> roBlock = BLOCKS.register(name, id -> {
                    BlockBehaviour.Properties properties = blockProperties.get().setId(ResourceKey.create(Registries.BLOCK, id));
                    return switch (blockType) {
                        case "brick_slab" -> new SlabBlock(properties);
                        case "brick_stairs" -> new StairBlock(Blocks.BRICKS.defaultBlockState(), properties);
                        case "brick_wall" -> new WallBlock(properties);
                        default -> new Block(properties);
                    };
                });
                ITEMS.register(name, id -> new BlockItem(roBlock.get(),
                        new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
            }
        }

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(ColorBricks::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COLORED_BLOCKS) {
            ITEMS.getEntries().forEach(item -> event.accept(item.get()));
        }
    }
}
