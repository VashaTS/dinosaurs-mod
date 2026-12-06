package net.vsh33.dinosaurs.item;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Claw Scythe (1.8.0): a sword-class weapon (sword enchantments, #minecraft:swords) with 1.25 blocks more reach and an
 * innate sweep: <b>every</b> hit also damages all other mobs within {@link #SWEEP_RADIUS} blocks of the target
 * (not only full-strength ground hits like a sword). Sweep damage = 1 + (50% + half the Sweeping Edge ratio) x attack
 * damage, scaled by the attack charge; Sweeping Edge raises it. When the vanilla sword sweep also triggers, the
 * stronger of the two applies (damage cooldown), so they never double up.
 */
public class ClawScytheItem extends SwordItem {
	public static final double SWEEP_RADIUS = 1.25;
	public static final float BASE_SWEEP_RATIO = 0.5F;
	/** Attack charge at the moment the attack started (the vanilla code resets it before the hit lands). */
	private static final Map<UUID, Float> CHARGE = new ConcurrentHashMap<>();

	/** Entity reach with the scythe in the main hand (sword: 3). 1.20.1 has no reach attribute: see GameRendererScytheMixin. */
	public static final double REACH = 4.25;

	public ClawScytheItem(Tier tier, int damage, float speed, Item.Properties properties) {
		super(tier, damage, speed, properties);
	}

	/** Entity reach of the player: 4.25 with the Claw Scythe in the main hand, else the vanilla 3. */
	public static double reach(Player player) {
		return player.getMainHandItem().getItem() instanceof ClawScytheItem ? REACH : 3.0;
	}

	public static void register() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (!level.isClientSide() && player.getMainHandItem().getItem() instanceof ClawScytheItem) {
				CHARGE.put(player.getUUID(), player.getAttackStrengthScale(0.5F));
			}
			return InteractionResult.PASS;
		});
	}

	/** Fraction of the attack damage dealt to every swept mob (before the charge): 0.5 + 0.5 x the Sweeping Edge ratio. */
	public static float sweepRatio(Player player) {
		return BASE_SWEEP_RATIO + 0.5F * EnchantmentHelper.getSweepingDamageRatio(player);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		boolean result = super.hurtEnemy(stack, target, attacker);
		if (attacker instanceof Player player && player.level() instanceof ServerLevel level) {
			Float charge = CHARGE.remove(player.getUUID());
			sweep(level, player, stack, target, charge != null ? charge : 1.0F);
		}
		return result;
	}

	/** Damages everything around the target; returns how many mobs were hit. */
	public static int sweep(ServerLevel level, Player player, ItemStack stack, LivingEntity target, float charge) {
		float base = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
		float damage = (1.0F + sweepRatio(player) * base) * charge;
		DamageSource source = player.damageSources().playerAttack(player);
		double reach = reach(player) + SWEEP_RADIUS + 1.0;
		int hit = 0;
		for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(SWEEP_RADIUS, 0.25, SWEEP_RADIUS))) {
			if (nearby == player || nearby == target || player.isAlliedTo(nearby) || nearby == player.getVehicle()
					|| nearby instanceof ArmorStand stand && stand.isMarker()
					|| nearby instanceof OwnableEntity pet && player.getUUID().equals(pet.getOwnerUUID())
					|| player.distanceToSqr(nearby) > reach * reach) {
				continue;
			}
			float dealt = damage + EnchantmentHelper.getDamageBonus(stack, nearby.getMobType()) * charge;
			if (nearby.hurt(source, dealt)) {
				nearby.knockback(0.4F, Mth.sin(player.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
				EnchantmentHelper.doPostHurtEffects(nearby, player);
				EnchantmentHelper.doPostDamageEffects(player, nearby);
				hit++;
			}
		}
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, player.getSoundSource(), 1.0F, 0.8F);
		double dx = -Mth.sin(player.getYRot() * Mth.DEG_TO_RAD);
		double dz = Mth.cos(player.getYRot() * Mth.DEG_TO_RAD);
		level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5), target.getZ(), 0, dx, 0.0, dz, 0.0);
		return hit;
	}
}
