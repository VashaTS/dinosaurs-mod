package net.vsh33.dinosaurs.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Animation state of a placed T-Rex Skull. Like a Dragon Head, the jaw chatters while the block is powered by redstone.
 */
public class TRexSkullBlockEntity extends BlockEntity {
	private int animationTickCount;
	private boolean isAnimating;

	public TRexSkullBlockEntity(BlockPos worldPosition, BlockState blockState) {
		super(ModBlocks.T_REX_SKULL_ENTITY, worldPosition, blockState);
	}

	public static void animation(Level level, BlockPos pos, BlockState state, TRexSkullBlockEntity entity) {
		if (state.hasProperty(BlockStateProperties.POWERED) && state.getValue(BlockStateProperties.POWERED)) {
			entity.isAnimating = true;
			entity.animationTickCount++;
		} else {
			entity.isAnimating = false;
		}
	}

	public float getAnimation(float partialTick) {
		return this.isAnimating ? this.animationTickCount + partialTick : this.animationTickCount;
	}
}
