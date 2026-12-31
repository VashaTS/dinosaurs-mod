package net.vsh33.dinosaurs.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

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
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putLong("LastSummon", this.lastSummonGameTime);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		this.lastSummonGameTime = tag.contains("LastSummon") ? tag.getLong("LastSummon") : Long.MIN_VALUE / 4;
	}
}
