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
import net.minecraftforge.eventbus.api.IEventBus;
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

        Item.Properties itemProperties = new Item.Properties();

        for (DyeColor color : DyeColor.values()) {
            // Same strength as vanilla bricks; needs a pickaxe (via the minecraft:mineable/pickaxe tag)
            BlockBehaviour.Properties blockProperties = BlockBehaviour.Properties.of()
                    .mapColor(color.getMapColor())
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F);

            for (String blockType : blockTypes) {
                String name = color.getName() + "_" + blockType;
                Supplier<Block> blockSupplier = switch (blockType) {
                    case "brick_slab" -> () -> new SlabBlock(blockProperties);
                    case "brick_stairs" -> () -> new StairBlock(Blocks.BRICKS.defaultBlockState(), blockProperties);
                    case "brick_wall" -> () -> new WallBlock(blockProperties);
                    default -> () -> new Block(blockProperties);
                };
                RegistryObject<Block> roBlock = BLOCKS.register(name, blockSupplier);
                ITEMS.register(name, () -> new BlockItem(roBlock.get(), itemProperties));
            }
        }

        IEventBus modEventBus = context.getModEventBus();
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(ColorBricks::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COLORED_BLOCKS) {
            ITEMS.getEntries().forEach(event::accept);
        }
    }
}
