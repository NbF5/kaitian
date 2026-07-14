package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A BlockEntity attached to every CompressedRoomBlock in the world.
 * For now, it only counts ticks and logs periodically to prove the plumbing works.
 */
public class CompressedRoomBlockEntity extends BlockEntity {

    private long tickCount = 0;

    public CompressedRoomBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.COMPRESSED_ROOM_BE.get(), pos, state);
    }

    /**
     * Called by CompressedRoomBlock.getTicker(...) every game tick on the server side.
     * We keep the signature (Level, BlockPos, BlockState, CompressedRoomBlockEntity) so
     * MC can hand it directly to a BlockEntityTicker.
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, CompressedRoomBlockEntity be) {
        be.tickCount++;
        // Log once every 5 seconds (20 tps * 5 = 100 ticks) so we don't spam the console.
        if (be.tickCount % 100 == 0) {
            ExampleMod.LOGGER.info("[CompressedRoom @ {}] alive, tick={}", pos, be.tickCount);
        }
    }
}
