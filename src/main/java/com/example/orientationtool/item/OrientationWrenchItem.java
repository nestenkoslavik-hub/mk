package com.example.orientationtool.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * A simple wrench: right-click an already placed block with it and it will
 * cycle that block's orientation property (axis / facing / rotation),
 * instead of you having to break and re-place the block.
 */
public class OrientationWrenchItem extends Item {

    public OrientationWrenchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();

        BlockState rotated = rotateState(state);

        if (rotated == null || rotated == state) {
            if (player != null && !level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("item.orientationtool.orientation_wrench.no_orientation"),
                        true
                );
            }
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            level.setBlock(pos, rotated, Block_UPDATE_FLAGS());
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.5F, 1.4F);

            // Damage the tool by 1, like a normal tool use.
            if (player != null) {
                context.getItemInHand().hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static int Block_UPDATE_FLAGS() {
        // Notify neighbors + clients. Equivalent to Block.UPDATE_ALL (flag 3).
        return 3;
    }

    /**
     * Looks at the block's state properties and rotates whichever
     * orientation-related property it has. Returns null if the block
     * has no orientation to change.
     */
    private BlockState rotateState(BlockState state) {

        // Logs, pillars, quartz blocks, etc. — 3-way axis (X/Y/Z).
        if (state.hasProperty(BlockStateProperties.AXIS)) {
            Direction.Axis axis = state.getValue(BlockStateProperties.AXIS);
            Direction.Axis next = switch (axis) {
                case X -> Direction.Axis.Y;
                case Y -> Direction.Axis.Z;
                case Z -> Direction.Axis.X;
            };
            return state.setValue(BlockStateProperties.AXIS, next);
        }

        // Full 6-way facing — dispensers, observers, pistons, etc.
        if (state.hasProperty(BlockStateProperties.FACING)) {
            Direction facing = state.getValue(BlockStateProperties.FACING);
            Direction[] all = Direction.values();
            Direction next = all[(facing.ordinal() + 1) % all.length];
            return state.setValue(BlockStateProperties.FACING, next);
        }

        // Horizontal-only facing — furnaces, stairs, chests, etc.
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            return state.setValue(BlockStateProperties.HORIZONTAL_FACING, facing.getClockWise());
        }

        // 16-step rotation — signs, banners, etc.
        if (state.hasProperty(BlockStateProperties.ROTATION_16)) {
            int rot = state.getValue(BlockStateProperties.ROTATION_16);
            return state.setValue(BlockStateProperties.ROTATION_16, (rot + 1) % 16);
        }

        return null;
    }
}
