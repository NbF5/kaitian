package com.example.examplemod;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A block that has an attached BlockEntity (CompressedRoomBlockEntity).
 * Extending BaseEntityBlock is the standard way to say "this block carries data / needs tick logic".
 */
public class CompressedRoomBlock extends BaseEntityBlock {

    // MapCodec plumbing required by BaseEntityBlock in 1.21+. Not important for now.
    public static final com.mojang.serialization.MapCodec<CompressedRoomBlock> CODEC = simpleCodec(CompressedRoomBlock::new);

    public CompressedRoomBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    /**
     * Tell MC: "when you place this block, spawn this BlockEntity next to it".
     */
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CompressedRoomBlockEntity(pos, state);
    }

    /**
     * Tell MC: "please tick my BlockEntity every game tick, and here's the function to call".
     * The @Nullable return type means "return null if you don't want ticks", but we always want them.
     */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null; // no ticking on the client for now
        }
        return createTickerHelper(type, ModRegistry.COMPRESSED_ROOM_BE.get(), CompressedRoomBlockEntity::serverTick);
    }

    /**
     * BaseEntityBlock defaults to INVISIBLE (used for blocks fully rendered by their BlockEntity, like chests).
     * We override back to MODEL so the block uses its normal cube model, at least for now.
     */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /**
     * Called when a player right-clicks the block. For now we just print a message client-side.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            // Server side: send a chat message to that player only
            player.displayClientMessage(Component.literal("You right-clicked a compressed room at " + pos), false);
        }
        return InteractionResult.SUCCESS;
    }
}