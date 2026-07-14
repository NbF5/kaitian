package com.example.examplemod;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Central place where we declare every new Block / Item / BlockEntityType this mod adds.
 *
 * DeferredRegister is a NeoForge helper: it lets us describe registrations up-front,
 * and NeoForge actually performs them at the right time in the game's lifecycle.
 */
public final class ModRegistry {

    private ModRegistry() {}

    // -----------------------------------------------------------------------
    // The three registers we need: Blocks, Items, and BlockEntityTypes.
    // -----------------------------------------------------------------------
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ExampleMod.MODID);

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ExampleMod.MODID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ExampleMod.MODID);

    // -----------------------------------------------------------------------
    // 1) The compressed room block itself.
    //    Properties.of() builds a bag of settings (hardness, sound, etc.).
    // -----------------------------------------------------------------------
    public static final DeferredBlock<CompressedRoomBlock> COMPRESSED_ROOM_BLOCK =
            BLOCKS.register(
                    "compressed_room",
                    () -> new CompressedRoomBlock(
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.METAL)
                                    .strength(3.0f)
                    )
            );

    // -----------------------------------------------------------------------
    // 2) The item form so players can carry / place the block.
    //    Every "placeable block" needs a matching BlockItem.
    // -----------------------------------------------------------------------
    public static final DeferredItem<BlockItem> COMPRESSED_ROOM_ITEM =
            ITEMS.registerSimpleBlockItem("compressed_room", COMPRESSED_ROOM_BLOCK);

    // -----------------------------------------------------------------------
    // 3) The BlockEntityType. Think of BlockEntityType as the "class descriptor"
    //    that tells MC: "this kind of BlockEntity is attached to these blocks".
    //    The @SuppressWarnings("null") is fine, BlockEntityType.Builder.build(null)
    //    is the vanilla-recommended way to build one.
    // -----------------------------------------------------------------------
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressedRoomBlockEntity>>
            COMPRESSED_ROOM_BE = BLOCK_ENTITIES.register(
                    "compressed_room",
                    () -> BlockEntityType.Builder
                            .of(CompressedRoomBlockEntity::new, COMPRESSED_ROOM_BLOCK.get())
                            .build(null)
            );

    /**
     * Called from ExampleMod's constructor so all three registers hook into the mod event bus.
     */
    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
    }
}
