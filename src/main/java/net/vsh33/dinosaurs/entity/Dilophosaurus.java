package net.vsh33.dinosaurs.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Dilophosaurus (1.8.0): a hostile, medium-sized carnivore of jungles and swamps. Besides biting it spits venom
 * (a {@link VenomSpit}) at targets 3-12 blocks away, every 3-4 seconds: Poison I for 5 s and Blindness for 3 s.
 * It spreads its neck frill while it is angry. The Amulet of Dino Protection keeps it away like the other carnivores.
 */
public class Dilophosaurus extends HostileDino {
	/** Spit range (blocks): not when the target is in biting range, not from too far away. */
	public static final double SPIT_MIN = 3.0, SPIT_MAX = 12.0;
	/** Ticks between two spits (random in [min, min + spread)). */
	public static final int SPIT_COOLDOWN = 60, SPIT_COOLDOWN_SPREAD = 25;

	private int spitCooldown = 20;

	public Dilophosaurus(EntityType<? extends Dilophosaurus> type, Level level) {
		super(type, level);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() || !this.isAlive()) {
			return;
		}
		if (this.spitCooldown > 0) {
			this.spitCooldown--;
			return;
		}
		LivingEntity target = this.getTarget();
		if (target == null || !target.isAlive() || !this.canAttack(target)) {
			return;
		}
		double dist = this.distanceTo(target);
		if (dist >= SPIT_MIN && dist <= SPIT_MAX && this.getSensing().hasLineOfSight(target)) {
			this.spitAt(target);
			this.spitCooldown = SPIT_COOLDOWN + this.random.nextInt(SPIT_COOLDOWN_SPREAD);
		}
	}

	/** Shoots one venom spit at the target (server side). */
	public void spitAt(LivingEntity target) {
		VenomSpit spit = new VenomSpit(this.level(), this);
		double dx = target.getX() - this.getX();
		double dy = target.getY(0.5) - spit.getY();
		double dz = target.getZ() - this.getZ();
		double horizontal = Math.sqrt(dx * dx + dz * dz);
		spit.shoot(dx, dy + horizontal * 0.1, dz, 1.3F, 3.0F);
		this.setYRot((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F);
		this.yBodyRot = this.yHeadRot = this.getYRot();
		this.level().addFreshEntity(spit);
		this.playSound(SoundEvents.LLAMA_SPIT, 1.0F, 0.7F + this.random.nextFloat() * 0.2F);
		this.level().broadcastEntityEvent(this, ATTACK_EVENT);
	}

	/** Frill spread: while angry (has a target and is attacking). */
	public boolean isFrillSpread() {
		return this.isAggressive();
	}
}
