package net.vsh33.dinosaurs.block;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.vsh33.dinosaurs.entity.ModEntities;
import net.vsh33.dinosaurs.entity.Quetzalcoatlus;
import net.vsh33.dinosaurs.item.ModItems;
import org.jetbrains.annotations.Nullable;

/**
 * Core of the Quetzalcoatlus summoning altar (1.9.0).
 * Structure: 3x3 Bone Block base with this block in the centre, and a Bone Block on each of the four corners.
 * Right-click with a Sky Offering to spawn an untamed adult Quetzalcoatlus above the altar.
 */
public class QuetzalcoatlusAltarBlock extends BaseEntityBlock {
	/** Five minutes: long enough that the altar cannot be farmed by clicking. */
	public static final int COOLDOWN_TICKS = 20 * 60 * 5;

	public static final MapCodec<QuetzalcoatlusAltarBlock> CODEC = simpleCodec(QuetzalcoatlusAltarBlock::new);

	public QuetzalcoatlusAltarBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new QuetzalcoatlusAltarBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide()) {
			Component problem = structureProblem(level, pos);
			tell(player, problem != null ? problem : Component.translatable("message.dinosaurs.altar.need_offering"));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		InteractionResult result = trySummon(stack, level, pos, player);
		return result.consumesAction() ? ItemInteractionResult.sidedSuccess(level.isClientSide()) : ItemInteractionResult.FAIL;
	}

	/** Shared by right-click and the server game test. */
	public InteractionResult trySummon(ItemStack stack, Level level, BlockPos pos, Player player) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		Component problem = structureProblem(level, pos);
		if (problem != null) {
			tell(player, problem);
			return InteractionResult.FAIL;
		}
		if (!stack.is(ModItems.SKY_OFFERING)) {
			tell(player, Component.translatable("message.dinosaurs.altar.need_offering"));
			return InteractionResult.FAIL;
		}
		QuetzalcoatlusAltarBlockEntity altar = level.getBlockEntity(pos) instanceof QuetzalcoatlusAltarBlockEntity be ? be : null;
		if (altar != null && altar.isOnCooldown(level.getGameTime())) {
			int seconds = (int) Math.ceil(altar.remainingCooldown(level.getGameTime()) / 20.0);
			tell(player, Component.translatable("message.dinosaurs.altar.cooldown", seconds));
			return InteractionResult.FAIL;
		}
		BlockPos spawnPos = pos.above(2);
		if (!level.getBlockState(spawnPos).getCollisionShape(level, spawnPos).isEmpty()
				|| !level.getBlockState(spawnPos.above()).getCollisionShape(level, spawnPos.above()).isEmpty()) {
			tell(player, Component.translatable("message.dinosaurs.altar.blocked"));
			return InteractionResult.FAIL;
		}
		if (!(level instanceof ServerLevel server)) {
			return InteractionResult.FAIL;
		}
		Quetzalcoatlus spawned = ModEntities.QUETZALCOATLUS.spawn(server, spawnPos, MobSpawnType.MOB_SUMMONED);
		if (spawned == null) {
			tell(player, Component.translatable("message.dinosaurs.altar.blocked"));
			return InteractionResult.FAIL;
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		if (altar != null) {
			altar.markSummoned(level.getGameTime());
		}
		server.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 24, 0.6, 0.4, 0.6, 0.02);
		server.sendParticles(ParticleTypes.END_ROD, spawnPos.getX() + 0.5, spawnPos.getY() + 0.4, spawnPos.getZ() + 0.5, 18, 0.4, 0.5, 0.4, 0.01);
		level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.2F);
		tell(player, Component.translatable("message.dinosaurs.altar.summoned").withStyle(ChatFormatting.GOLD));
		return InteractionResult.SUCCESS;
	}

	/** Null when the multiblock is complete; otherwise the action-bar message explaining what is missing. */
	public static @Nullable Component structureProblem(Level level, BlockPos core) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) {
					continue;
				}
				if (!level.getBlockState(core.offset(dx, 0, dz)).is(Blocks.BONE_BLOCK)) {
					return Component.translatable("message.dinosaurs.altar.need_base");
				}
			}
		}
		for (int dx : new int[] {-1, 1}) {
			for (int dz : new int[] {-1, 1}) {
				if (!level.getBlockState(core.offset(dx, 1, dz)).is(Blocks.BONE_BLOCK)) {
					return Component.translatable("message.dinosaurs.altar.need_pillars");
				}
			}
		}
		return null;
	}

	private static void tell(Player player, Component message) {
		player.displayClientMessage(message, true);
	}
}
