package net.vsh33.dinosaurs.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Remembers when this altar last summoned a Quetzalcoatlus, so it cannot be spammed. */
public class QuetzalcoatlusAltarBlockEntity extends BlockEntity {
	private long lastSummonGameTime = Long.MIN_VALUE / 4;

	public QuetzalcoatlusAltarBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.QUETZALCOATLUS_ALTAR_ENTITY, pos, state);
	}

	public boolean isOnCooldown(long gameTime) {
		return gameTime - this.lastSummonGameTime < QuetzalcoatlusAltarBlock.COOLDOWN_TICKS;
	}

	public long remainingCooldown(long gameTime) {
		return Math.max(0L, QuetzalcoatlusAltarBlock.COOLDOWN_TICKS - (gameTime - this.lastSummonGameTime));
	}

	public void markSummoned(long gameTime) {
		this.lastSummonGameTime = gameTime;
		this.setChanged();
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("LastSummon", this.lastSummonGameTime);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.lastSummonGameTime = input.getLongOr("LastSummon", Long.MIN_VALUE / 4);
	}
}
