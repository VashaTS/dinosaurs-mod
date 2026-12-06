package net.vsh33.dinosaurs.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Pachycephalosaurus (1.8.0): a neutral, dome-headed herbivore. When hit it lowers its head and charges
 * (much faster than it walks), and its headbutt throws the target back and up like a goat's ram.
 */
public class Pachycephalosaurus extends HerbivoreDino {
	/** Speed multiplier of the charge (attack goal), on top of the 0.26 base speed. */
	public static final double CHARGE_SPEED = 1.75;
	/** Extra upward push of a headbutt (blocks per tick). */
	public static final double HEADBUTT_LIFT = 0.45;

	public Pachycephalosaurus(EntityType<? extends Pachycephalosaurus> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, CHARGE_SPEED, true));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	/** Head lowered for the charge (client: synced aggressive flag). */
	public boolean isCharging() {
		return this.isAggressive();
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) {
			target.push(0.0, HEADBUTT_LIFT, 0.0);
			level.playSound(null, this, SoundEvents.GOAT_RAM_IMPACT, this.getSoundSource(), 1.0F, 0.8F);
		}
		return hit;
	}
}
