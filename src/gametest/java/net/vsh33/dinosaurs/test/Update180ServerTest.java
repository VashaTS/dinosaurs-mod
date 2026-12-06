package net.vsh33.dinosaurs.test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.vsh33.dinosaurs.Dinosaurs;
import net.vsh33.dinosaurs.entity.Dilophosaurus;
import net.vsh33.dinosaurs.entity.ModEntities;
import net.vsh33.dinosaurs.entity.Pachycephalosaurus;
import net.vsh33.dinosaurs.entity.Quetzalcoatlus;
import net.vsh33.dinosaurs.item.ClawScytheItem;
import net.vsh33.dinosaurs.item.ModItems;
import net.vsh33.dinosaurs.recipe.RocketIngredient;

/** 1.8.0 server game tests: new mobs' spawning and drops, recipes, the Claw Scythe sweep, venom and the Quetzalcoatlus mount. */
public class Update180ServerTest implements FabricGameTest {
	static Player survivalPlayer(GameTestHelper helper) {
		helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
		return helper.makeMockPlayer(GameType.SURVIVAL);
	}

	// ---- spawning

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void newMobsSpawnInTheirBiomes(GameTestHelper helper) {
		var biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
		check(helper, biomes, Biomes.JUNGLE, MobCategory.MONSTER, ModEntities.DILOPHOSAURUS, 8);
		check(helper, biomes, Biomes.SWAMP, MobCategory.MONSTER, ModEntities.DILOPHOSAURUS, 8);
		check(helper, biomes, Biomes.SAVANNA, MobCategory.CREATURE, ModEntities.PACHYCEPHALOSAURUS, 6);
		check(helper, biomes, Biomes.CHERRY_GROVE, MobCategory.CREATURE, ModEntities.PACHYCEPHALOSAURUS, 6);
		check(helper, biomes, Biomes.FLOWER_FOREST, MobCategory.CREATURE, ModEntities.THERIZINOSAURUS, 4);
		check(helper, biomes, Biomes.BAMBOO_JUNGLE, MobCategory.CREATURE, ModEntities.THERIZINOSAURUS, 4);
		check(helper, biomes, Biomes.SAVANNA_PLATEAU, MobCategory.CREATURE, ModEntities.QUETZALCOATLUS, 3);
		check(helper, biomes, Biomes.ERODED_BADLANDS, MobCategory.CREATURE, ModEntities.QUETZALCOATLUS, 3);
		helper.assertFalse(spawns(biomes, Biomes.PLAINS, MobCategory.MONSTER, ModEntities.DILOPHOSAURUS) > 0, "no Dilophosaurus in plains");
		helper.assertTrue(ModEntities.isHostile(ModEntities.DILOPHOSAURUS), "Dilophosaurus follows the hostile daylight option");
		helper.assertTrue(ModEntities.ALL.size() == 14 && !ModEntities.ALL.contains(ModEntities.VENOM_SPIT), "14 species, venom spit not a species");
		helper.succeed();
	}

	private static int spawns(net.minecraft.core.HolderLookup.RegistryLookup<Biome> biomes, ResourceKey<Biome> biome, MobCategory category, EntityType<?> type) {
		int weight = 0;
		for (MobSpawnSettings.SpawnerData entry : biomes.getOrThrow(biome).value().getMobSettings().getMobs(category).unwrap()) {
			if (entry.type == type) {
				weight += entry.getWeight().asInt();
			}
		}
		return weight;
	}

	private static void check(GameTestHelper helper, net.minecraft.core.HolderLookup.RegistryLookup<Biome> biomes, ResourceKey<Biome> biome,
			MobCategory category, EntityType<?> type, int weight) {
		int w = spawns(biomes, biome, category, type);
		Dinosaurs.LOGGER.info("[test] 1.8.0 spawn {} in {}: weight {}", BuiltInRegistries.ENTITY_TYPE.getKey(type), biome.location(), w);
		helper.assertTrue(w == weight, type + " in " + biome.location() + ": weight " + w + ", expected " + weight);
	}

	// ---- drops

	private static LootParams params(ServerLevel level, Mob mob, Player killer) {
		LootParams.Builder b = new LootParams.Builder(level)
				.withParameter(LootContextParams.THIS_ENTITY, mob)
				.withParameter(LootContextParams.ORIGIN, mob.position());
		if (killer != null) {
			b.withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(killer))
					.withOptionalParameter(LootContextParams.ATTACKING_ENTITY, killer)
					.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer);
		} else {
			b.withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic());
		}
		return b.create(LootContextParamSets.ENTITY);
	}

	private static double rate(GameTestHelper helper, EntityType<? extends Mob> type, Item item, Player killer, int rolls) {
		ServerLevel level = helper.getLevel();
		var table = level.getServer().reloadableRegistries().getLootTable(type.getDefaultLootTable());
		Mob mob = helper.spawn(type, new BlockPos(2, 1, 2));
		int hits = 0;
		for (int i = 0; i < rolls; i++) {
			for (ItemStack stack : table.getRandomItems(params(level, mob, killer))) {
				if (stack.is(item)) {
					hits++;
				}
			}
		}
		mob.discard();
		return hits / (double) rolls;
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
	public void trophyDrops(GameTestHelper helper) {
		Player player = survivalPlayer(helper);
		double venom = rate(helper, ModEntities.DILOPHOSAURUS, ModItems.VENOM_SAC, player, 4000);
		double claw = rate(helper, ModEntities.THERIZINOSAURUS, ModItems.THERIZINOSAURUS_CLAW, player, 4000);
		double venomNoPlayer = rate(helper, ModEntities.DILOPHOSAURUS, ModItems.VENOM_SAC, null, 500);
		double clawNoPlayer = rate(helper, ModEntities.THERIZINOSAURUS, ModItems.THERIZINOSAURUS_CLAW, null, 500);
		double pachyBones = rate(helper, ModEntities.PACHYCEPHALOSAURUS, ModItems.DINOSAUR_BONES, player, 300);
		double quetzBones = rate(helper, ModEntities.QUETZALCOATLUS, Items.BONE, player, 300);
		Dinosaurs.LOGGER.info("[test] 1.8.0 drops: venom sac {} (no player {}), therizinosaurus claw {} (no player {}), pachy bones {}, quetz bones {}",
				venom, venomNoPlayer, claw, clawNoPlayer, pachyBones, quetzBones);
		helper.assertTrue(Math.abs(venom - 0.35) < 0.035, "venom sac rate " + venom + " (expected 35%)");
		helper.assertTrue(Math.abs(claw - 0.25) < 0.03, "claw rate " + claw + " (expected 25%)");
		helper.assertTrue(venomNoPlayer == 0 && clawNoPlayer == 0, "trophies need a player kill");
		helper.assertTrue(pachyBones == 1.0 && quetzBones == 1.0, "pachy drops Dinosaur Bones, quetz drops bones every time");
		helper.succeed();
	}

	// ---- recipes

	private static List<ItemStack> craft(GameTestHelper helper, int w, int h, List<ItemStack> grid) {
		var level = helper.getLevel();
		CraftingInput input = CraftingInput.of(w, h, grid);
		List<ItemStack> out = new ArrayList<>();
		for (RecipeHolder<?> holder : level.getServer().getRecipeManager().getRecipes()) {
			if (holder.value().getType() != RecipeType.CRAFTING) {
				continue;
			}
			@SuppressWarnings("unchecked")
			Recipe<CraftingInput> recipe = (Recipe<CraftingInput>) holder.value();
			if (recipe.matches(input, level)) {
				out.add(recipe.assemble(input, level.registryAccess()));
			}
		}
		return out;
	}

	private static boolean makes(List<ItemStack> results, Item item) {
		return results.size() == 1 && results.getFirst().is(item);
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void recipes180(GameTestHelper helper) {
		ItemStack c = new ItemStack(ModItems.THERIZINOSAURUS_CLAW), d = new ItemStack(Items.DIAMOND), s = new ItemStack(Items.STICK), e = ItemStack.EMPTY;
		helper.assertTrue(makes(craft(helper, 3, 3, List.of(c, c, d, e, s, e, e, s, e)), ModItems.CLAW_SCYTHE), "claw scythe recipe");
		ItemStack m = new ItemStack(Items.PHANTOM_MEMBRANE), saddle = new ItemStack(ModItems.DINOSAUR_SADDLE);
		for (int dur = 0; dur <= 3; dur++) {
			ItemStack r = dur == 0 ? new ItemStack(Items.FIREWORK_ROCKET) : RocketIngredient.rocket(dur);
			List<ItemStack> t1 = craft(helper, 3, 3, List.of(r, m, r, m, saddle, m, r, m, r));
			List<ItemStack> t2 = craft(helper, 3, 3, List.of(e, r, e, r, ModItems.flyingSaddle(1), r, e, r, e));
			List<ItemStack> t3 = craft(helper, 3, 3, List.of(e, r, e, r, ModItems.flyingSaddle(2), r, e, r, e));
			int duration = RocketIngredient.flightDuration(r);
			Dinosaurs.LOGGER.info("[test] 1.8.0 rockets with flight duration {}: tier I {}, tier II {}, tier III {}", duration, t1, t2, t3);
			helper.assertTrue(makes(t1, ModItems.FLYING_SADDLE) == (duration >= 1), "tier I with duration " + duration + ": " + t1);
			helper.assertTrue(makes(t2, ModItems.FLYING_SADDLE_II) == (duration >= 2), "tier II with duration " + duration + ": " + t2);
			helper.assertTrue(makes(t3, ModItems.FLYING_SADDLE_III) == (duration >= 3), "tier III with duration " + duration + ": " + t3);
		}
		// Explosions do not matter, only the flight duration.
		ItemStack star = RocketIngredient.rocket(3);
		star.set(DataComponents.FIREWORKS, new net.minecraft.world.item.component.Fireworks(3, List.of(
				new net.minecraft.world.item.component.FireworkExplosion(net.minecraft.world.item.component.FireworkExplosion.Shape.STAR,
						it.unimi.dsi.fastutil.ints.IntList.of(0xFF0000), it.unimi.dsi.fastutil.ints.IntList.of(), true, false))));
		helper.assertTrue(makes(craft(helper, 3, 3, List.of(e, star, e, star, ModItems.flyingSaddle(2), star, e, star, e)), ModItems.FLYING_SADDLE_III),
				"duration-3 rockets with a star explosion also work");
		ItemStack a = new ItemStack(Items.ARROW), v = new ItemStack(ModItems.VENOM_SAC);
		List<ItemStack> arrows = craft(helper, 3, 3, List.of(a, a, a, a, v, a, a, a, a));
		helper.assertTrue(arrows.size() == 1 && ItemStack.isSameItemSameComponents(arrows.getFirst(), ModItems.venomArrows(8))
				&& arrows.getFirst().getCount() == 8, "8 venom arrows (same as the guide book), got " + arrows);
		for (String id : new String[]{"claw_scythe", "flying_saddle", "flying_saddle_ii", "flying_saddle_iii", "venom_arrow"}) {
			helper.assertTrue(helper.getLevel().getServer().getRecipeManager().byKey(Dinosaurs.id(id)).isPresent(), "missing recipe " + id);
		}
		for (String id : new String[]{"recipes/equipment/claw_scythe", "recipes/misc/flying_saddle", "recipes/misc/flying_saddle_ii",
				"recipes/misc/flying_saddle_iii", "recipes/equipment/venom_arrow"}) {
			helper.assertTrue(helper.getLevel().getServer().getAdvancements().get(Dinosaurs.id(id)) != null, "missing advancement " + id);
		}
		helper.succeed();
	}

	// ---- Claw Scythe

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 40)
	public void clawScytheStats(GameTestHelper helper) {
		Player player = survivalPlayer(helper);
		ItemStack scythe = new ItemStack(ModItems.CLAW_SCYTHE);
		player.setItemInHand(InteractionHand.MAIN_HAND, scythe.copy());
		player.moveTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
		player.tick();
		helper.runAfterDelay(1, () -> {
			double damage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
			double speed = player.getAttributeValue(Attributes.ATTACK_SPEED);
			double reach = player.entityInteractionRange();
			Dinosaurs.LOGGER.info("[test] claw scythe: damage {} speed {} reach {} durability {}", damage, speed, reach, scythe.getMaxDamage());
			helper.assertTrue(damage == 8.0 && Math.abs(speed - 1.2) < 1e-6 && Math.abs(reach - 4.25) < 1e-6, "damage/speed/reach " + damage + "/" + speed + "/" + reach);
			helper.assertTrue(scythe.getMaxDamage() == 1900, "durability " + scythe.getMaxDamage());
			helper.assertTrue(scythe.is(ItemTags.SWORDS), "in #minecraft:swords");
			helper.assertTrue(scythe.getItem().isValidRepairItem(scythe, new ItemStack(ModItems.THERIZINOSAURUS_CLAW)), "repaired with the claw");
			var enchants = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
			for (ResourceKey<Enchantment> key : List.of(Enchantments.SHARPNESS, Enchantments.SWEEPING_EDGE, Enchantments.LOOTING, Enchantments.FIRE_ASPECT,
					Enchantments.UNBREAKING, Enchantments.MENDING)) {
				Holder<Enchantment> holder = enchants.getOrThrow(key);
				helper.assertTrue(holder.value().canEnchant(scythe), "claw scythe takes " + key.location());
			}
			helper.assertTrue(scythe.getItem().getEnchantmentValue() == 15, "enchantability 15");
			helper.succeed();
		});
	}

	/** Every hit sweeps: an uncharged hit (no vanilla sweep) still damages the cows around the target, not the far one. */
	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 60)
	public void clawScytheSweep(GameTestHelper helper) {
		Player player = survivalPlayer(helper);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CLAW_SCYTHE));
		player.moveTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)), 0.0F, 0.0F);
		player.tick();
		Cow target = helper.spawn(EntityType.COW, new BlockPos(1, 1, 4));
		Cow left = helper.spawn(EntityType.COW, new BlockPos(0, 1, 4));
		Cow right = helper.spawn(EntityType.COW, new BlockPos(2, 1, 5));
		Cow far = helper.spawn(EntityType.COW, new BlockPos(6, 1, 7));
		for (Cow cow : List.of(target, left, right, far)) {
			cow.setNoAi(true);
		}
		helper.runAfterDelay(2, () -> {
			player.resetAttackStrengthTicker(); // uncharged: vanilla sword sweep would not trigger
			float hp = left.getHealth();
			player.attack(target);
			Dinosaurs.LOGGER.info("[test] claw scythe uncharged hit: target {} left {} right {} far {} (max {})", target.getHealth(), left.getHealth(),
					right.getHealth(), far.getHealth(), hp);
			helper.assertTrue(target.getHealth() < hp, "target hurt");
			helper.assertTrue(left.getHealth() < hp && right.getHealth() < hp, "neighbours swept");
			helper.assertTrue(far.getHealth() == far.getMaxHealth(), "far cow untouched");
			float ratio = ClawScytheItem.sweepRatio(player);
			helper.assertTrue(Math.abs(ratio - 0.5F) < 1e-6, "base sweep ratio 50% without Sweeping Edge, got " + ratio);
			helper.succeed();
		});
	}

	// ---- Dilophosaurus / Pachycephalosaurus

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
	public void dilophosaurusSpitsVenom(GameTestHelper helper) {
		survivalPlayer(helper);
		Dilophosaurus dilo = helper.spawn(ModEntities.DILOPHOSAURUS, new BlockPos(1, 1, 1));
		Pig pig = helper.spawn(EntityType.PIG, new BlockPos(6, 1, 6)); // the default test area is 8x8, walled by barriers
		pig.setNoAi(true);
		dilo.setTarget(pig);
		helper.succeedWhen(() -> {
			helper.assertTrue(pig.hasEffect(MobEffects.POISON) && pig.hasEffect(MobEffects.BLINDNESS), "pig should be poisoned and blinded by the spit");
			Dinosaurs.LOGGER.info("[test] dilophosaurus spit hit at {} blocks: poison {} blindness {}", dilo.distanceTo(pig),
					pig.getEffect(MobEffects.POISON).getDuration(), pig.getEffect(MobEffects.BLINDNESS).getDuration());
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 60)
	public void dilophosaurusAmulet(GameTestHelper helper) {
		Player player = survivalPlayer(helper);
		Dilophosaurus dilo = helper.spawn(ModEntities.DILOPHOSAURUS, new BlockPos(4, 1, 4));
		player.moveTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
		helper.assertTrue(dilo.canAttack(player), "hunts players without the amulet");
		player.getInventory().add(new ItemStack(ModItems.AMULET_OF_DINO_PROTECTION));
		helper.assertFalse(dilo.canAttack(player), "leaves amulet wearers alone");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 40)
	public void pachycephalosaurusHeadbutt(GameTestHelper helper) {
		Player player = survivalPlayer(helper);
		Pachycephalosaurus pachy = helper.spawn(ModEntities.PACHYCEPHALOSAURUS, new BlockPos(1, 1, 1));
		Cow cow = helper.spawn(EntityType.COW, new BlockPos(1, 1, 3));
		cow.setNoAi(true);
		helper.runAfterDelay(2, () -> {
			pachy.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, cow.getEyePosition());
			cow.setDeltaMovement(Vec3.ZERO);
			boolean hit = pachy.doHurtTarget(cow);
			Vec3 v = cow.getDeltaMovement();
			Dinosaurs.LOGGER.info("[test] pachycephalosaurus headbutt: hit {} velocity {} (horizontal {})", hit, v, v.horizontalDistance());
			helper.assertTrue(hit && v.y > 0.4 && v.horizontalDistance() > 0.8, "strong knockback, got " + v);
			helper.assertTrue(pachy.getAttributeValue(Attributes.ATTACK_KNOCKBACK) == 2.5, "knockback attribute");
			helper.succeed();
		});
		player.discard();
	}

	// ---- Quetzalcoatlus

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 60)
	public void quetzalcoatlusTameAndSaddle(GameTestHelper helper) {
		Player player = survivalPlayer(helper);
		player.moveTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
		Quetzalcoatlus q = helper.spawn(ModEntities.QUETZALCOATLUS, new BlockPos(4, 1, 4));
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COD, 64));
		InteractionResult noAmulet = q.interact(player, InteractionHand.MAIN_HAND);
		helper.assertTrue(!q.isTamed() && player.getMainHandItem().getCount() == 64, "no taming without the amulet: " + noAmulet);
		player.getInventory().add(new ItemStack(ModItems.AMULET_OF_DINO_PROTECTION));
		int fish = 0;
		while (!q.isTamed() && fish < 60) {
			q.interact(player, InteractionHand.MAIN_HAND);
			fish++;
		}
		helper.assertTrue(q.isOwnedBy(player), "tamed after " + fish + " fish");
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		q.interact(player, InteractionHand.MAIN_HAND);
		helper.assertTrue(player.getVehicle() == null, "no riding without a flying saddle");
		player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.flyingSaddle(2));
		q.interact(player, InteractionHand.MAIN_HAND);
		helper.assertTrue(q.getSaddleTier() == 2 && player.getMainHandItem().isEmpty(), "tier II saddle on");
		player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.flyingSaddle(3));
		q.interact(player, InteractionHand.MAIN_HAND);
		helper.assertTrue(q.getSaddleTier() == 3 && player.getInventory().countItem(ModItems.FLYING_SADDLE_II) == 1, "swapped to III, II returned");
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		q.interact(player, InteractionHand.MAIN_HAND);
		helper.assertTrue(player.getVehicle() == q && q.getControllingPassenger() == player, "owner rides and controls it");
		Player stranger = survivalPlayer(helper);
		helper.assertTrue(!q.isOwnedBy(stranger), "stranger is not the owner");
		Dinosaurs.LOGGER.info("[test] quetzalcoatlus tamed after {} fish; saddle tier {}", fish, q.getSaddleTier());
		helper.succeed();
	}

	/**
	 * Speed per saddle tier: the velocity eases to TIER_SPEED (0.45 / 0.65 / 0.85 blocks per tick); W while looking up climbs;
	 * no input = hover (velocity decays to 0, no gravity); no fall damage.
	 */
	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
	public void quetzalcoatlusSpeedTiers(GameTestHelper helper) {
		Player player = survivalPlayer(helper);
		Quetzalcoatlus q = helper.spawn(ModEntities.QUETZALCOATLUS, new BlockPos(3, 3, 3));
		q.setNoAi(true);
		q.tame(player);
		Vec3 start = q.position();
		StringBuilder log = new StringBuilder();
		for (int tier = 1; tier <= 3; tier++) {
			q.setSaddleTier(tier);
			if (player.getVehicle() != q) {
				player.startRiding(q, true);
			}
			helper.assertTrue(q.getControllingPassenger() == player, "rider controls");
			q.setDeltaMovement(Vec3.ZERO);
			q.setYRot(0.0F);
			player.setXRot(0.0F);
			player.zza = 1.0F;
			player.xxa = 0.0F;
			int ticksTo90 = -1;
			for (int t = 0; t < 120; t++) {
				q.moveTo(start.x, start.y, start.z, 0.0F, 0.0F);
				q.travel(q.getRiddenInput(player, Vec3.ZERO));
				if (ticksTo90 < 0 && q.getDeltaMovement().length() >= 0.9 * Quetzalcoatlus.flightSpeed(tier)) {
					ticksTo90 = t + 1;
				}
			}
			double speed = q.getDeltaMovement().length();
			log.append(String.format(" tier%d=%.3f b/t (%.1f b/s, 90%% after %d ticks)", tier, speed, speed * 20, ticksTo90));
			helper.assertTrue(Math.abs(speed - Quetzalcoatlus.flightSpeed(tier)) < 0.01, "tier " + tier + " speed " + speed);
			helper.assertTrue(Math.abs(q.getDeltaMovement().y) < 1e-6 && q.getDeltaMovement().z > 0, "level flight goes forward (+z at yaw 0): " + q.getDeltaMovement());
		}
		helper.assertTrue(Quetzalcoatlus.flightSpeed(1) > 0.18 * 2 && Quetzalcoatlus.flightSpeed(3) < 1.6, "between the happy ghast and elytra");
		// Looking straight up with W: climbs.
		player.setXRot(-90.0F);
		q.setDeltaMovement(Vec3.ZERO);
		for (int t = 0; t < 120; t++) {
			q.moveTo(start.x, start.y, start.z, 0.0F, 0.0F);
			q.travel(q.getRiddenInput(player, Vec3.ZERO));
		}
		helper.assertTrue(q.getDeltaMovement().y > 0.8, "climbs looking up: " + q.getDeltaMovement());
		// No input: hovers.
		player.zza = 0.0F;
		player.setXRot(0.0F);
		for (int t = 0; t < 120; t++) {
			q.moveTo(start.x, start.y, start.z, 0.0F, 0.0F);
			q.travel(q.getRiddenInput(player, Vec3.ZERO));
		}
		helper.assertTrue(q.getDeltaMovement().length() < 0.001, "hovers without input: " + q.getDeltaMovement());
		Dinosaurs.LOGGER.info("[test] quetzalcoatlus flight speeds:{}", log);
		player.stopRiding();
		// No fall damage: drop an unridden one from 12 blocks.
		Quetzalcoatlus faller = helper.spawn(ModEntities.QUETZALCOATLUS, new BlockPos(6, 13, 6));
		faller.tame(player); // tamed: no wandering flight, so it simply drops
		helper.succeedWhen(() -> {
			helper.assertTrue(faller.onGround(), "landed");
			helper.assertTrue(faller.getHealth() == faller.getMaxHealth(), "no fall damage, health " + faller.getHealth());
		});
	}
}
