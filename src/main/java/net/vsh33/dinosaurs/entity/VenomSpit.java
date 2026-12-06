package net.vsh33.dinosaurs.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.vsh33.dinosaurs.item.ModItems;

/** Dilophosaurus venom (1.8.0): 1 damage, Poison I for 5 seconds and Blindness for 3 seconds. */
public class VenomSpit extends ThrowableItemProjectile {
	public static final float DAMAGE = 1.0F;
	public static final int POISON_TICKS = 100, BLINDNESS_TICKS = 60;

	public VenomSpit(EntityType<? extends VenomSpit> type, Level level) {
		super(type, level);
	}

	public VenomSpit(Level level, LivingEntity owner) {
		super(ModEntities.VENOM_SPIT, owner, level, new ItemStack(ModItems.VENOM_SPIT));
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.VENOM_SPIT;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide() && this.random.nextInt(2) == 0) {
			this.level().addParticle(ParticleTypes.ITEM_SLIME, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		Entity target = hit.getEntity();
		if (target == this.getOwner() || !(this.level() instanceof ServerLevel level)) {
			return;
		}
		target.hurtServer(level, this.damageSources().thrown(this, this.getOwner()), DAMAGE);
		if (target instanceof LivingEntity living) {
			Entity owner = this.getEffectSource();
			living.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_TICKS, 0), owner);
			living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TICKS, 0), owner);
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (this.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.ITEM_SLIME, this.getX(), this.getY(), this.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
			this.discard();
		}
	}
}
