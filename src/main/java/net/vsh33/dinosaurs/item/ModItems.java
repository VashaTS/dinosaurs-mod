package net.vsh33.dinosaurs.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.vsh33.dinosaurs.block.ModBlocks;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.vsh33.dinosaurs.Dinosaurs;
import net.vsh33.dinosaurs.entity.ModEntities;

/**
 * Spawn eggs for every mob plus the dinosaur drops and the items crafted from them,
 * shown in a "Dinosaurs" creative tab (spawn eggs also in the vanilla Spawn Eggs tab).
 */
public final class ModItems {
	public static final List<Item> SPAWN_EGGS = new ArrayList<>();
	/** Drops and crafted items, in creative-tab order. */
	public static final List<Item> ITEMS = new ArrayList<>();

	// Unique drops of the hostile dinosaurs -> Amulet of Dino Protection
	public static final Item T_REX_TOOTH = register("t_rex_tooth", Item::new, new Item.Properties());
	public static final Item RAPTOR_CLAW = register("raptor_claw", Item::new, new Item.Properties());
	public static final Item MEGALODON_TOOTH = register("megalodon_tooth", Item::new, new Item.Properties());
	public static final Item AMULET_OF_DINO_PROTECTION = register("amulet_of_dino_protection", Item::new,
			new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

	// Unique drops of the passive dinosaurs -> Dinosaur Saddle
	public static final Item BRACHIOSAURUS_HIDE = register("brachiosaurus_hide", Item::new, new Item.Properties());
	public static final Item PARASAUROLOPHUS_CREST = register("parasaurolophus_crest", Item::new, new Item.Properties());
	/** Triceratops Horn (1.7.3): unique Triceratops drop (killed by a player: 20%, +5% per Looting level). Repairs the Dragon Skull Helmet. */
	public static final Item TRICERATOPS_HORN = register("triceratops_horn", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item DINOSAUR_SADDLE = register("dinosaur_saddle", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

	// ---- 1.8.0 drops
	/** Venom Sac: Dilophosaurus drop (killed by a player: 35%, +10% per Looting level). 8 arrows + 1 sac = 8 Venom Arrows. */
	public static final Item VENOM_SAC = register("venom_sac", Item::new, new Item.Properties());
	/** Venom Arrow tint (also in the recipe JSON). */
	public static final int VENOM_ARROW_COLOR = 0x7FBF3F;
	/** Name suffix: item.minecraft.tipped_arrow.effect.dinosaurs_venom = "Venom Arrow". */
	public static final String VENOM_ARROW_NAME = "dinosaurs_venom";

	/**
	 * Venom Arrows: tipped arrows with Poison I and Blindness. Arrow effects last 1/8 of the stored duration,
	 * so 800 / 480 ticks give 5 s of Poison and 3 s of Blindness on hit (the same as the Dilophosaurus spit).
	 */
	public static ItemStack venomArrows(int count) {
		ItemStack stack = new ItemStack(Items.TIPPED_ARROW, count);
		stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(VENOM_ARROW_COLOR),
				List.of(new MobEffectInstance(MobEffects.POISON, 800), new MobEffectInstance(MobEffects.BLINDNESS, 480)),
				Optional.of(VENOM_ARROW_NAME)));
		return stack;
	}

	/** Therizinosaurus Claw: unique drop (killed by a player: 25%, +10% per Looting level) -> Claw Scythe. */
	public static final Item THERIZINOSAURUS_CLAW = register("therizinosaurus_claw", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));

	/**
	 * Flying Saddles (1.8.0) for a tamed Quetzalcoatlus; the tier sets its flight speed (see Quetzalcoatlus.TIER_SPEED).
	 * I: Dinosaur Saddle + 4 Phantom Membranes + 4 Firework Rockets (flight duration 1 or more);
	 * II: Flying Saddle I + 4 rockets of duration 2+; III: Flying Saddle II + 4 rockets of duration 3.
	 */
	public static final Item FLYING_SADDLE = register("flying_saddle", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final Item FLYING_SADDLE_II = register("flying_saddle_ii", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
	public static final Item FLYING_SADDLE_III = register("flying_saddle_iii", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

	/** Flying Saddle tier of the stack: 1-3, or 0 if it is not a Flying Saddle. */
	public static int flyingSaddleTier(ItemStack stack) {
		if (stack.is(FLYING_SADDLE)) return 1;
		if (stack.is(FLYING_SADDLE_II)) return 2;
		if (stack.is(FLYING_SADDLE_III)) return 3;
		return 0;
	}

	public static ItemStack flyingSaddle(int tier) {
		return new ItemStack(tier >= 3 ? FLYING_SADDLE_III : tier == 2 ? FLYING_SADDLE_II : FLYING_SADDLE);
	}

	/**
	 * Dino Collar (1.7.0): used on a T. rex by a player carrying the Amulet of Dino Protection, it makes the T. rex theirs
	 * (follows, fights for them, never despawns; see HostileDino). 3 T-Rex Teeth / Leather, Dinosaur Bones, Leather / Iron Chain.
	 */
	public static final Item DINO_COLLAR = register("dino_collar", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

	// Rare T. rex drop (killed by a player: 20%, +10% per Looting level, up to 50%) -> T-Rex Skull Helmet.
	// 1.8.2: same item id, now a floor-and-wall block item like the Dragon Head. The crafted helmet stays the wearable.
	public static final Item T_REX_SKULL = register("t_rex_skull",
			properties -> new StandingAndWallBlockItem(ModBlocks.T_REX_SKULL, ModBlocks.T_REX_WALL_SKULL, Direction.DOWN, properties),
			new Item.Properties().stacksTo(16).rarity(Rarity.RARE));
	/** Netherite ingot or another skull repair the helmet (#dinosaurs:repairs_t_rex_skull_helmet). */
	public static final TagKey<Item> REPAIRS_T_REX_SKULL_HELMET = TagKey.create(Registries.ITEM, Dinosaurs.id("repairs_t_rex_skull_helmet"));
	/**
	 * Helmet stats, above netherite (3 armor, 3 toughness, 0.1 knockback resistance, 37 x 11 = 407 durability,
	 * enchantability 15) and at least the Dinosaur Armor tier it completes (1.5.0: toughness 4, knockback resistance 0.2,
	 * enchantability 20 like the armor; it keeps its 4 armor and 46 x 11 = 506 durability). Only the helmet exists;
	 * the asset id is never rendered.
	 */
	public static final ArmorMaterial T_REX_SKULL_MATERIAL = new ArmorMaterial(46, Map.of(ArmorType.HELMET, 4), 20,
			SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.2F, REPAIRS_T_REX_SKULL_HELMET,
			ResourceKey.create(EquipmentAssets.ROOT_ID, Dinosaurs.id("t_rex_skull")));
	/**
	 * Worn helmet. Its Equippable has no equipment asset, so instead of a flat armor layer the game draws the
	 * 3D item model on the head (CustomHeadLayer, like a carved pumpkin): players, armor stands, zombies...
	 */
	public static final Item T_REX_SKULL_HELMET = register("t_rex_skull_helmet", Item::new, new Item.Properties()
			.durability(ArmorType.HELMET.getDurability(T_REX_SKULL_MATERIAL.durability()))
			.attributes(T_REX_SKULL_MATERIAL.createAttributes(ArmorType.HELMET))
			.enchantable(T_REX_SKULL_MATERIAL.enchantmentValue())
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(T_REX_SKULL_MATERIAL.equipSound()).build())
			.repairable(REPAIRS_T_REX_SKULL_HELMET)
			.fireResistant()
			.rarity(Rarity.EPIC));

	// Dragon Skull Helmet (1.7.3): the T-Rex Skull Helmet upgraded on the smithing table with the Dinosaur Upgrade template
	// and a Dragon Head (smithing transform, so enchantments, name and damage carry over).
	/** Netherite ingot or a Triceratops Horn repair the Dragon Skull Helmet (#dinosaurs:repairs_dragon_skull_helmet). */
	public static final TagKey<Item> REPAIRS_DRAGON_SKULL_HELMET = TagKey.create(Registries.ITEM, Dinosaurs.id("repairs_dragon_skull_helmet"));
	/**
	 * One step above the T-Rex Skull Helmet (4 armor, 4 toughness, 0.2 knockback resistance, 506 durability, enchantability 20):
	 * 5 armor, 5 toughness, 0.3 knockback resistance, 52 x 11 = 572 durability, enchantability 22. Only the helmet exists.
	 */
	public static final ArmorMaterial DRAGON_SKULL_MATERIAL = new ArmorMaterial(52, Map.of(ArmorType.HELMET, 5), 22,
			SoundEvents.ARMOR_EQUIP_NETHERITE, 5.0F, 0.3F, REPAIRS_DRAGON_SKULL_HELMET,
			ResourceKey.create(EquipmentAssets.ROOT_ID, Dinosaurs.id("dragon_skull")));
	/** Worn like the T-Rex Skull Helmet: its 3D item model is drawn on the head (no equipment asset). */
	public static final Item DRAGON_SKULL_HELMET = register("dragon_skull_helmet", Item::new, new Item.Properties()
			.durability(ArmorType.HELMET.getDurability(DRAGON_SKULL_MATERIAL.durability()))
			.attributes(DRAGON_SKULL_MATERIAL.createAttributes(ArmorType.HELMET))
			.enchantable(DRAGON_SKULL_MATERIAL.enchantmentValue())
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(DRAGON_SKULL_MATERIAL.equipSound()).build())
			.repairable(REPAIRS_DRAGON_SKULL_HELMET)
			.fireResistant()
			.rarity(Rarity.EPIC));

	// Large dinosaurs drop Dinosaur Bones instead of vanilla bones -> Dinosaur Bone Bow (also 1 -> 4 bone meal)
	public static final Item DINOSAUR_BONES = register("dinosaur_bones", Item::new, new Item.Properties());
	/** Faster draw, 1.5x arrow speed and damage, 3x durability; Infinity + Mending allowed together (see BoneBowEnchantments). */
	public static final Item DINOSAUR_BONE_BOW = register("dinosaur_bone_bow", DinosaurBoneBowItem::new, new Item.Properties()
			.durability(DinosaurBoneBowItem.DURABILITY)
			.enchantable(DinosaurBoneBowItem.ENCHANTABILITY)
			.repairable(DINOSAUR_BONES)
			.fireResistant()
			.rarity(Rarity.EPIC));

	// Dinosaur Claw (1.6.0): a clawed netherite gauntlet worn on the fist, a melee weapon one step above the netherite
	// sword. Raptor Claw, T-Rex Tooth, Raptor Claw / Netherite Ingot, Dinosaur Bones, Netherite Ingot / stick.
	/** Repair ingredient of the Dinosaur Claw (#dinosaurs:repairs_dinosaur_claw: Dinosaur Bones). */
	public static final TagKey<Item> REPAIRS_DINOSAUR_CLAW = TagKey.create(Registries.ITEM, Dinosaurs.id("repairs_dinosaur_claw"));
	/**
	 * Above netherite by what netherite is above diamond (diamond 1561 / 3 / 10, netherite 2031 / 4 / 15):
	 * durability 2501, attack damage bonus 6, enchantability 20. Mines like netherite.
	 */
	public static final ToolMaterial DINOSAUR_TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2501, 9.0F, 6.0F, 20,
			REPAIRS_DINOSAUR_CLAW);
	/** Attack damage of the claw (player base 1 + modifier 10); the netherite sword does 8. */
	public static final double DINOSAUR_CLAW_DAMAGE = 11.0;
	/** Reach change while the claw is in the main hand: a fist weapon, so 0.5 blocks shorter than a sword (3 -> 2.5). */
	public static final double DINOSAUR_CLAW_REACH = -0.5;
	public static final Identifier DINOSAUR_CLAW_REACH_ID = Dinosaurs.id("dinosaur_claw_reach");
	/**
	 * Sword components (sweeping via #minecraft:swords, sword enchantments, cobwebs) with its own attributes:
	 * 11 attack damage, speed 1.6 like swords, and entity interaction range -0.5 in the main hand. Vanilla uses the
	 * entity interaction range as the attack reach of any weapon without an attack_range component.
	 */
	public static final Item DINOSAUR_CLAW = register("dinosaur_claw", Item::new, new Item.Properties()
			.sword(DINOSAUR_TOOL_MATERIAL, 3.0F, -2.4F)
			.attributes(ItemAttributeModifiers.builder()
					.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, DINOSAUR_CLAW_DAMAGE - 1.0,
							AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
					.add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4,
							AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
					.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(DINOSAUR_CLAW_REACH_ID, DINOSAUR_CLAW_REACH,
							AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
					.build())
			.fireResistant().rarity(Rarity.EPIC));

	// Claw Scythe (1.8.0): 2 Therizinosaurus Claws + a Diamond + 2 Sticks. Longer reach than a sword and an innate sweep
	// on every hit (see ClawScytheItem), balanced between the diamond and the netherite sword.
	/** Repair ingredient of the Claw Scythe (#dinosaurs:repairs_claw_scythe: Therizinosaurus Claw). */
	public static final TagKey<Item> REPAIRS_CLAW_SCYTHE = TagKey.create(Registries.ITEM, Dinosaurs.id("repairs_claw_scythe"));
	/** Durability 1900 (diamond 1561, netherite 2031), mines like diamond, enchantability 15 like netherite. */
	public static final ToolMaterial CLAW_SCYTHE_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1900, 8.0F, 3.0F, 15,
			REPAIRS_CLAW_SCYTHE);
	/** Attack damage (player base 1 + modifier 7): the netherite sword's 8; slower (1.2 attacks/s, swords 1.6). */
	public static final double CLAW_SCYTHE_DAMAGE = 8.0;
	public static final double CLAW_SCYTHE_SPEED = -2.8;
	/** Reach bonus in the main hand: 3 -> 4.25 blocks. */
	public static final double CLAW_SCYTHE_REACH = 1.25;
	public static final Identifier CLAW_SCYTHE_REACH_ID = Dinosaurs.id("claw_scythe_reach");
	public static final Item CLAW_SCYTHE = register("claw_scythe", ClawScytheItem::new, new Item.Properties()
			.sword(CLAW_SCYTHE_MATERIAL, 3.0F, -2.8F)
			.attributes(ItemAttributeModifiers.builder()
					.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, CLAW_SCYTHE_DAMAGE - 1.0,
							AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
					.add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, CLAW_SCYTHE_SPEED,
							AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
					.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(CLAW_SCYTHE_REACH_ID, CLAW_SCYTHE_REACH,
							AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
					.build())
			.rarity(Rarity.RARE));

	// Dinosaur Armor: netherite chestplate / leggings / boots upgraded on the smithing table with the Dinosaur Upgrade
	// template and a trophy (Megalodon Tooth / Parasaurolophus Crest / Raptor Claw). The T-Rex Skull Helmet is the set's helmet.
	/** Repair ingredient of the Dinosaur Armor (#dinosaurs:repairs_dinosaur_armor: Dinosaur Bones). */
	public static final TagKey<Item> REPAIRS_DINOSAUR_ARMOR = TagKey.create(Registries.ITEM, Dinosaurs.id("repairs_dinosaur_armor"));
	/**
	 * One step above netherite by the same amount netherite is above diamond (26.x values):
	 * durability multiplier 33 -> 37 -> 41, toughness 2 -> 3 -> 4, knockback resistance 0 -> 0.1 -> 0.2,
	 * enchantability 10 -> 15 -> 20. Armor points are equal for diamond and netherite; by request they are raised to
	 * boots 4 / leggings 8 / chestplate 10 (netherite 3 / 6 / 8). Helmet value unused (the T-Rex Skull Helmet is the set's helmet).
	 */
	public static final ArmorMaterial DINOSAUR_ARMOR_MATERIAL = new ArmorMaterial(41,
			Map.of(ArmorType.BOOTS, 4, ArmorType.LEGGINGS, 8, ArmorType.CHESTPLATE, 10, ArmorType.HELMET, 3, ArmorType.BODY, 19), 20,
			SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.2F, REPAIRS_DINOSAUR_ARMOR,
			ResourceKey.create(EquipmentAssets.ROOT_ID, Dinosaurs.id("dinosaur")));
	/** Smithing template: Netherite Upgrade surrounded by 8 Dinosaur Bones (or duplicated with 7 bones + a bone block). */
	public static final Item DINOSAUR_UPGRADE_SMITHING_TEMPLATE = register("dinosaur_upgrade_smithing_template",
			DinosaurUpgradeTemplate::create, new Item.Properties().rarity(Rarity.RARE));
	public static final Item DINOSAUR_CHESTPLATE = register("dinosaur_chestplate", Item::new, new Item.Properties()
			.humanoidArmor(DINOSAUR_ARMOR_MATERIAL, ArmorType.CHESTPLATE).fireResistant().rarity(Rarity.EPIC));
	public static final Item DINOSAUR_LEGGINGS = register("dinosaur_leggings", Item::new, new Item.Properties()
			.humanoidArmor(DINOSAUR_ARMOR_MATERIAL, ArmorType.LEGGINGS).fireResistant().rarity(Rarity.EPIC));
	public static final Item DINOSAUR_BOOTS = register("dinosaur_boots", Item::new, new Item.Properties()
			.humanoidArmor(DINOSAUR_ARMOR_MATERIAL, ArmorType.BOOTS).fireResistant().rarity(Rarity.EPIC));

	/** Illustrated field guide (Book + Leather + any dinosaur trophy). */
	public static final Item GUIDE_BOOK = register("guide_book", GuideBookItem::new, new Item.Properties().stacksTo(16));

	/** 1.9.0: offering consumed by a complete Quetzalcoatlus Altar. */
	public static final Item SKY_OFFERING = register("sky_offering", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	/** 1.9.0: core block of the summoning altar. */
	public static final Item QUETZALCOATLUS_ALTAR = register("quetzalcoatlus_altar",
			properties -> new BlockItem(ModBlocks.QUETZALCOATLUS_ALTAR, properties),
			new Item.Properties().rarity(Rarity.RARE).useBlockDescriptionPrefix());

	/** Creative tab icon only (Spinosaurus head); not listed in any tab. */
	public static final Item TAB_ICON = registerHidden("tab_icon");
	/** The flying Dilophosaurus venom blob (rendered as a thrown item); not listed in any tab. */
	public static final Item VENOM_SPIT = registerHidden("venom_spit");

	public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Dinosaurs.id("dinosaurs"));

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Dinosaurs.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		if (item instanceof StandingAndWallBlockItem skull) {
			skull.registerBlocks(Item.BY_BLOCK, item);
		} else if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, item);
		}
		ITEMS.add(item);
		return item;
	}

	private static Item registerHidden(String name) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Dinosaurs.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
	}

	public static void initialize() {
		for (EntityType<? extends Mob> type : ModEntities.ALL) {
			String name = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath() + "_spawn_egg";
			ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Dinosaurs.id(name));
			Item egg = new SpawnEggItem(new Item.Properties().spawnEgg(type).setId(key));
			SPAWN_EGGS.add(Registry.register(BuiltInRegistries.ITEM, key, egg));
		}

		CreativeModeTab tab = FabricCreativeModeTab.builder()
				.icon(() -> new ItemStack(TAB_ICON))
				.title(Component.translatable("itemGroup.dinosaurs.dinosaurs"))
				.displayItems((params, output) -> {
					SPAWN_EGGS.forEach(output::accept);
					ITEMS.forEach(output::accept);
				})
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB_KEY, tab);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> SPAWN_EGGS.forEach(output::accept));
	}

	/** Spawn egg of a species (registered in {@link #initialize()}, same order as {@link ModEntities#ALL}). */
	public static Item spawnEgg(EntityType<?> type) {
		return SPAWN_EGGS.get(ModEntities.ALL.indexOf(type));
	}

	private ModItems() {
	}
}
