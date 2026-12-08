package net.vsh33.dinosaurs.entity;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.vsh33.dinosaurs.item.ModItems;
import org.jspecify.annotations.Nullable;

/**
 * Quetzalcoatlus (1.8.0): a peaceful giant pterosaur and a flying mount.
 * <ul>
 *     <li>tame: feed it fish while carrying the Amulet of Dino Protection (1 in 3 per fish);</li>
 *     <li>owner: use a Flying Saddle (tier I-III) on it, then use it with an empty hand to fly;
 *     sneak + empty hand takes the saddle off; fish heals it;</li>
 *     <li>flying works like the happy ghast: W/S/A/D relative to where you look, Jump = up, Sprint key = down,
 *     it hovers in place without input. No stamina, no fall damage. The saddle tier sets the speed
 *     ({@link #TIER_SPEED}: well above the happy ghast's ~0.18 blocks/tick, below elytra-with-rockets).</li>
 * </ul>
 * A tamed Quetzalcoatlus stays where it is left (no wandering or perching) and never despawns.
 */
public class Quetzalcoatlus extends Pteranodon implements OwnableEntity {
	private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_OWNER =
			SynchedEntityData.defineId(Quetzalcoatlus.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
	private static final EntityDataAccessor<Integer> DATA_SADDLE_TIER = SynchedEntityData.defineId(Quetzalcoatlus.class, EntityDataSerializers.INT);

	/** Cruising speed (blocks per tick) per Flying Saddle tier; index 0 = no saddle. 20 ticks = 1 second. */
	public static final double[] TIER_SPEED = {0.0, 0.45, 0.65, 0.85};
	/** How fast the velocity follows the input (fraction of the difference per tick): smooth start and stop. */
	public static final double ACCELERATION = 0.12;
	/** Taming chance per fish (1 in N). */
	public static final int TAME_CHANCE = 3;
	/** Client hook: is the "fly down" key (Sprint) held? Set by the client initializer. */
	public static BooleanSupplier descendKey = () -> false;

	public Quetzalcoatlus(EntityType<? extends Quetzalcoatlus> type, Level level) {
		super(type, level);
		this.xpReward = 8;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6) {
			@Override
			public boolean canUse() {
				return !Quetzalcoatlus.this.isTamed() && super.canUse();
			}
		});
		this.goalSelector.addGoal(3, new PerchOnHighPointGoal(this) {
			@Override
			public boolean canUse() {
				return !Quetzalcoatlus.this.isTamed() && super.canUse();
			}
		});
		this.goalSelector.addGoal(4, new WaterAvoidingRandomFlyingGoal(this, 1.0) {
			@Override
			public boolean canUse() {
				return !Quetzalcoatlus.this.isTamed() && super.canUse();
			}
		});
		this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_OWNER, Optional.empty());
		builder.define(DATA_SADDLE_TIER, 0);
	}

	// ---- owner and saddle

	@Override
	public @Nullable EntityReference<LivingEntity> getOwnerReference() {
		return this.entityData.get(DATA_OWNER).orElse(null);
	}

	public boolean isTamed() {
		return this.entityData.get(DATA_OWNER).isPresent();
	}

	public boolean isOwnedBy(@Nullable Entity entity) {
		EntityReference<LivingEntity> owner = this.getOwnerReference();
		return owner != null && entity != null && owner.getUUID().equals(entity.getUUID());
	}

	public void tame(Player owner) {
		this.entityData.set(DATA_OWNER, Optional.of(EntityReference.of(owner)));
		this.setPersistenceRequired();
		this.getNavigation().stop();
	}

	/** 0 = no saddle, 1-3 = Flying Saddle tier. */
	public int getSaddleTier() {
		return this.entityData.get(DATA_SADDLE_TIER);
	}

	public void setSaddleTier(int tier) {
		this.entityData.set(DATA_SADDLE_TIER, Math.clamp(tier, 0, 3));
	}

	public static double flightSpeed(int tier) {
		return TIER_SPEED[Math.clamp(tier, 0, 3)];
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		EntityReference.store(this.getOwnerReference(), output, "Owner");
		output.putInt("FlyingSaddle", this.getSaddleTier());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		EntityReference<LivingEntity> owner = EntityReference.read(input, "Owner");
		this.entityData.set(DATA_OWNER, Optional.ofNullable(owner));
		this.setSaddleTier(input.getIntOr("FlyingSaddle", 0));
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		boolean server = !this.level().isClientSide();
		if (!this.isAlive()) {
			return super.mobInteract(player, hand);
		}
		if (!this.isTamed()) {
			if (stack.is(ItemTags.FISHES)) {
				if (!DinoProtection.hasAmulet(player)) {
					if (server) {
						player.sendOverlayMessage(Component.translatable("message.dinosaurs.quetzalcoatlus.need_amulet").withStyle(ChatFormatting.RED));
					}
					return InteractionResult.FAIL;
				}
				if (server) {
					stack.consume(1, player);
					this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 0.8F);
					if (this.random.nextInt(TAME_CHANCE) == 0) {
						this.tame(player);
						((ServerLevel) this.level()).sendParticles(ParticleTypes.HEART, this.getX(), this.getEyeY(), this.getZ(), 7, 0.8, 0.5, 0.8, 0.02);
						player.sendOverlayMessage(Component.translatable("message.dinosaurs.quetzalcoatlus.tamed").withStyle(ChatFormatting.GREEN));
					} else {
						((ServerLevel) this.level()).sendParticles(ParticleTypes.SMOKE, this.getX(), this.getEyeY(), this.getZ(), 7, 0.5, 0.5, 0.5, 0.02);
					}
				}
				return InteractionResult.SUCCESS;
			}
			if (ModItems.flyingSaddleTier(stack) > 0) {
				if (server) {
					player.sendOverlayMessage(Component.translatable("message.dinosaurs.quetzalcoatlus.tame_first").withStyle(ChatFormatting.YELLOW));
				}
				return InteractionResult.FAIL;
			}
			return super.mobInteract(player, hand);
		}
		if (!this.isOwnedBy(player)) {
			if (server && (stack.isEmpty() || ModItems.flyingSaddleTier(stack) > 0)) {
				player.sendOverlayMessage(Component.translatable("message.dinosaurs.quetzalcoatlus.not_yours").withStyle(ChatFormatting.YELLOW));
			}
			return InteractionResult.FAIL;
		}
		if (this.isVehicle()) {
			return super.mobInteract(player, hand);
		}
		int tier = ModItems.flyingSaddleTier(stack);
		if (tier > 0) {
			if (tier == this.getSaddleTier()) {
				return InteractionResult.PASS;
			}
			if (server) {
				int old = this.getSaddleTier();
				this.setSaddleTier(tier);
				stack.consume(1, player);
				if (old > 0) {
					giveOrDrop(player, ModItems.flyingSaddle(old));
				}
				this.level().playSound(null, this, SoundEvents.HORSE_SADDLE.value(), this.getSoundSource(), 1.0F, 0.9F);
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(ItemTags.FISHES) && this.getHealth() < this.getMaxHealth()) {
			if (server) {
				this.heal(6.0F);
				stack.consume(1, player);
				this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 0.8F);
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.isEmpty()) {
			if (player.isSecondaryUseActive()) {
				if (this.getSaddleTier() > 0) {
					if (server) {
						giveOrDrop(player, ModItems.flyingSaddle(this.getSaddleTier()));
						this.setSaddleTier(0);
						this.level().playSound(null, this, SoundEvents.SADDLE_UNEQUIP.value(), this.getSoundSource(), 1.0F, 0.9F);
					}
					return InteractionResult.SUCCESS;
				}
				return InteractionResult.PASS;
			}
			if (this.getSaddleTier() > 0) {
				if (server) {
					this.getNavigation().stop();
					player.startRiding(this);
				}
				return InteractionResult.SUCCESS;
			}
			if (server) {
				player.sendOverlayMessage(Component.translatable("message.dinosaurs.quetzalcoatlus.need_saddle").withStyle(ChatFormatting.YELLOW));
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	private void giveOrDrop(Player player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			this.spawnAtLocation((ServerLevel) this.level(), stack);
		}
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
		super.dropCustomDeathLoot(level, source, killedByPlayer);
		if (this.getSaddleTier() > 0) {
			this.spawnAtLocation(level, ModItems.flyingSaddle(this.getSaddleTier()));
			this.setSaddleTier(0);
		}
	}

	// ---- riding

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		if (this.getSaddleTier() > 0 && this.getFirstPassenger() instanceof Player player && this.isOwnedBy(player)) {
			return player;
		}
		return super.getControllingPassenger();
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getControllingPassenger() instanceof Player) {
			// No gravity while ridden: it hovers in place when there is no input (and the server does not think it floats illegally).
			this.setNoGravity(true);
			this.resetFallDistance();
		}
		// Not ridden: FlyingMoveControl switches gravity back on whenever it is not flying somewhere.
	}

	/**
	 * Happy-ghast-style input: forward/back follow the rider's look direction (pitch included), strafe sideways,
	 * Jump flies straight up, the Sprint key straight down.
	 */
	@Override
	public Vec3 getRiddenInput(Player controller, Vec3 selfInput) {
		float strafe = controller.xxa;
		float forward = 0.0F;
		float up = 0.0F;
		if (controller.zza != 0.0F) {
			float forwardLook = Mth.cos(controller.getXRot() * Mth.DEG_TO_RAD);
			float upLook = -Mth.sin(controller.getXRot() * Mth.DEG_TO_RAD);
			if (controller.zza < 0.0F) {
				forwardLook *= -0.5F;
				upLook *= -0.5F;
			}
			forward = forwardLook;
			up = upLook;
		}
		if (controller.isJumping()) {
			up += 0.6F;
		}
		if (this.level().isClientSide() && descendKey.getAsBoolean()) {
			up -= 0.6F;
		}
		return new Vec3(strafe * 0.6F, up, forward);
	}

	@Override
	protected void tickRidden(Player controller, Vec3 riddenInput) {
		super.tickRidden(controller, riddenInput);
		float yRot = this.getYRot();
		yRot += Mth.wrapDegrees(controller.getYRot() - yRot) * 0.4F;
		this.setRot(yRot, controller.getXRot() * 0.5F);
		this.yRotO = this.yBodyRot = this.yHeadRot = yRot;
	}

	@Override
	public void travel(Vec3 input) {
		if (this.isAlive() && this.getControllingPassenger() instanceof Player) {
			this.flyRidden(input);
			return;
		}
		super.travel(input);
	}

	/** Velocity eases towards (input direction x tier speed); no input = it slows to a hover. */
	private void flyRidden(Vec3 input) {
		double speed = flightSpeed(this.getSaddleTier());
		double len = input.length();
		Vec3 local = len > 1.0 ? input.scale(1.0 / len) : input;
		float yaw = this.getYRot() * Mth.DEG_TO_RAD;
		double sin = Mth.sin(yaw), cos = Mth.cos(yaw);
		Vec3 wanted = new Vec3(local.x * cos - local.z * sin, local.y, local.z * cos + local.x * sin).scale(speed);
		Vec3 v = this.getDeltaMovement();
		v = v.add(wanted.subtract(v).scale(ACCELERATION));
		if (v.lengthSqr() < 1.0E-6) {
			v = Vec3.ZERO;
		}
		this.setDeltaMovement(v);
		this.move(MoverType.SELF, this.getDeltaMovement());
	}

	@Override
	protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
		super.positionRider(passenger, moveFunction);
		if (passenger instanceof LivingEntity living) {
			living.yBodyRot = this.yBodyRot;
		}
	}

	@Override
	public boolean canBeLeashed() {
		return this.isTamed() && super.canBeLeashed();
	}

	@Override
	public float getVoicePitch() {
		return 0.35F + this.random.nextFloat() * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 1.6F;
	}
}
