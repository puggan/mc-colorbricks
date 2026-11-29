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
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod("colorbricks")
public class ColorBricks {
    public static String MOD_ID = "colorbricks";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public ColorBricks(FMLJavaModLoadingContext context) {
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
                RegistryObject<Block> roBlock = BLOCKS.register(name, () -> {
                    BlockBehaviour.Properties properties = blockProperties.get().setId(BLOCKS.key(name));
                    return switch (blockType) {
                        case "brick_slab" -> new SlabBlock(properties);
                        case "brick_stairs" -> new StairBlock(Blocks.BRICKS.defaultBlockState(), properties);
                        case "brick_wall" -> new WallBlock(properties);
                        default -> new Block(properties);
                    };
                });
                ITEMS.register(name, () -> new BlockItem(roBlock.get(),
                        new Item.Properties().setId(ITEMS.key(name)).useBlockDescriptionPrefix()));
            }
        }

        BusGroup modBusGroup = context.getModBusGroup();
        BLOCKS.register(modBusGroup);
        ITEMS.register(modBusGroup);
        BuildCreativeModeTabContentsEvent.BUS.addListener(ColorBricks::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COLORED_BLOCKS) {
            ITEMS.getEntries().forEach(event::accept);
        }
    }
}
