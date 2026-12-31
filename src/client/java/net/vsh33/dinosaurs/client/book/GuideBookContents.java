package net.vsh33.dinosaurs.client.book;

import net.vsh33.dinosaurs.recipe.RocketIngredient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.vsh33.dinosaurs.entity.ModEntities;
import net.vsh33.dinosaurs.item.DinosaurBoneBowItem;
import net.vsh33.dinosaurs.item.ModItems;

/**
 * Chapters, entries and embedded recipe layouts of the dinosaur field guide.
 * <p>
 * Minecraft 26.x does not sync the full {@code RecipeManager} to the client (only
 * recipe-book displays), so the grids are embedded here. They match the recipe JSON
 * in the data pack exactly (checked by the server game test).
 */
public final class GuideBookContents {
	public enum Section {
		INDEX,
		DINO_LIST,
		ITEM_LIST,
		DROP_LIST,
		SETTINGS,
		ENTRY
	}

	public record Location(Section section, String entryId) {
		public static Location index() {
			return new Location(Section.INDEX, null);
		}

		public static Location dinoList() {
			return new Location(Section.DINO_LIST, null);
		}

		public static Location itemList() {
			return new Location(Section.ITEM_LIST, null);
		}

		/** 1.7.3: second list spread, the drops and materials (the item list no longer fits two pages). */
		public static Location dropList() {
			return new Location(Section.DROP_LIST, null);
		}

		public static Location settings() {
			return new Location(Section.SETTINGS, null);
		}

		public static Location entry(String id) {
			return new Location(Section.ENTRY, id);
		}
	}

	/**
	 * 3×3 grid; each slot lists alternatives that the book cycles through (tag ingredients).
	 * Smithing recipes have three slots (template, base, addition) drawn in one row.
	 */
	public record RecipeGrid(boolean shaped, List<List<ItemStack>> slots, ItemStack result, boolean smithing) {
		public RecipeGrid(boolean shaped, List<List<ItemStack>> slots, ItemStack result) {
			this(shaped, slots, result, false);
		}
	}

	/**
	 * One page spread. Dinosaur entries have an {@code entity} (rendered as a picture) and
	 * a habitat text; item entries have recipes and "dropped by" links.
	 */
	public record Entry(String id, ItemStack icon, Component title, Component body, EntityType<? extends Mob> entity,
			Component habitat, List<ItemStack> drops, List<RecipeGrid> recipes, List<EntityType<? extends Mob>> droppedBy,
			List<StatRow> stats, List<Item> covers) {
		public boolean isDino() {
			return entity != null;
		}

		/** Items whose slots open this entry: its icon, plus e.g. all three Dinosaur Armor pieces. */
		public boolean covers(ItemStack stack) {
			return !stack.isEmpty() && (icon.getItem() == stack.getItem() || covers.contains(stack.getItem()));
		}
	}

	/** One line of an armor stats table: this item's value next to the netherite helmet's. */
	public record StatRow(Component label, String value, String netherite) {
	}

	/** Item the helmet stats table compares against. */
	public static final ItemStack STATS_REFERENCE = new ItemStack(Items.NETHERITE_HELMET);
	/** Item the bow stats table compares against. */
	public static final ItemStack BOW_REFERENCE = new ItemStack(Items.BOW);

	/** Item the Dinosaur Armor stats table compares against. */
	public static final ItemStack ARMOR_REFERENCE = new ItemStack(Items.NETHERITE_CHESTPLATE);

	/** Item the Dinosaur Claw stats table compares against. */
	public static final ItemStack CLAW_REFERENCE = new ItemStack(Items.NETHERITE_SWORD);

	/** The vanilla item an entry's stats table is compared against (second value column). */
	public static ItemStack statsReference(Entry entry) {
		if (entry.icon().is(ModItems.DINOSAUR_BONE_BOW)) {
			return BOW_REFERENCE;
		}
		if (entry.icon().is(ModItems.DINOSAUR_CLAW) || entry.icon().is(ModItems.CLAW_SCYTHE)) {
			return CLAW_REFERENCE;
		}
		return entry.icon().is(ModItems.DINOSAUR_CHESTPLATE) ? ARMOR_REFERENCE : STATS_REFERENCE;
	}

	public record Category(String id, Location target, ItemStack icon, Component title) {
	}

	/** Picture framing per species: pixels per block and vertical nudge (blocks), tuned on screenshots. */
	public record Framing(float size, float offsetX, boolean grounded) {
	}

	private final List<Category> categories;
	private final List<Entry> dinoEntries;
	private final List<Entry> itemEntries;
	private final List<Location> readingOrder;

	private GuideBookContents(List<Category> categories, List<Entry> dinos, List<Entry> items, List<Location> readingOrder) {
		this.categories = categories;
		this.dinoEntries = dinos;
		this.itemEntries = items;
		this.readingOrder = readingOrder;
	}

	/** Items any of which can be the third ingredient of the guide book (tag {@code #dinosaurs:guide_book_trophies}). */
	public static List<ItemStack> trophies() {
		return List.of(new ItemStack(ModItems.PARASAUROLOPHUS_CREST), new ItemStack(ModItems.BRACHIOSAURUS_HIDE),
				new ItemStack(ModItems.RAPTOR_CLAW), new ItemStack(ModItems.T_REX_TOOTH), new ItemStack(ModItems.MEGALODON_TOOTH),
				new ItemStack(ModItems.TRICERATOPS_HORN));
	}

	public static GuideBookContents create() {
		ItemStack bone = new ItemStack(Items.BONE);
		ItemStack dinoBones = new ItemStack(ModItems.DINOSAUR_BONES);
		ItemStack meal = new ItemStack(Items.BONE_MEAL);
		List<Entry> dinos = List.of(
				dino("t_rex", ModEntities.T_REX, dinoBones, meal, new ItemStack(ModItems.T_REX_TOOTH), new ItemStack(ModItems.T_REX_SKULL)),
				dino("velociraptor", ModEntities.VELOCIRAPTOR, bone, new ItemStack(ModItems.RAPTOR_CLAW)),
				dino("spinosaurus", ModEntities.SPINOSAURUS, dinoBones, meal),
				dino("megalodon", ModEntities.MEGALODON, bone, meal, new ItemStack(ModItems.MEGALODON_TOOTH)),
				dino("dilophosaurus", ModEntities.DILOPHOSAURUS, bone, new ItemStack(ModItems.VENOM_SAC)),
				dino("triceratops", ModEntities.TRICERATOPS, dinoBones, meal, new ItemStack(ModItems.TRICERATOPS_HORN)),
				dino("stegosaurus", ModEntities.STEGOSAURUS, dinoBones, meal),
				dino("ankylosaurus", ModEntities.ANKYLOSAURUS, dinoBones, meal),
				dino("brachiosaurus", ModEntities.BRACHIOSAURUS, dinoBones, meal, new ItemStack(ModItems.BRACHIOSAURUS_HIDE)),
				dino("parasaurolophus", ModEntities.PARASAUROLOPHUS, dinoBones, new ItemStack(ModItems.PARASAUROLOPHUS_CREST)),
				dino("pachycephalosaurus", ModEntities.PACHYCEPHALOSAURUS, dinoBones, meal),
				dino("therizinosaurus", ModEntities.THERIZINOSAURUS, dinoBones, meal, new ItemStack(ModItems.THERIZINOSAURUS_CLAW)),
				dino("pteranodon", ModEntities.PTERANODON, bone),
				dino("quetzalcoatlus", ModEntities.QUETZALCOATLUS, bone));

		RecipeGrid amulet = shaped(new ItemStack(ModItems.AMULET_OF_DINO_PROTECTION),
				Items.STRING, Items.GOLD_INGOT, Items.STRING,
				ModItems.RAPTOR_CLAW, ModItems.T_REX_TOOTH, ModItems.RAPTOR_CLAW,
				null, ModItems.MEGALODON_TOOTH, null);
		RecipeGrid saddle = shaped(new ItemStack(ModItems.DINOSAUR_SADDLE),
				ModItems.BRACHIOSAURUS_HIDE, ModItems.PARASAUROLOPHUS_CREST, ModItems.BRACHIOSAURUS_HIDE,
				Items.STRING, Items.SADDLE, Items.STRING,
				null, Items.IRON_INGOT, null);
		RecipeGrid collar = shaped(new ItemStack(ModItems.DINO_COLLAR),
				ModItems.T_REX_TOOTH, ModItems.T_REX_TOOTH, ModItems.T_REX_TOOTH,
				Items.LEATHER, ModItems.DINOSAUR_BONES, Items.LEATHER,
				null, Items.IRON_CHAIN, null);
		RecipeGrid helmet = shapeless(new ItemStack(ModItems.T_REX_SKULL_HELMET), List.of(new ItemStack(ModItems.T_REX_SKULL)),
				List.of(new ItemStack(Items.LEATHER)), List.of(new ItemStack(Items.NETHERITE_INGOT)));
		RecipeGrid boneBow = shaped(new ItemStack(ModItems.DINOSAUR_BONE_BOW),
				null, ModItems.DINOSAUR_BONES, null,
				ModItems.DINOSAUR_BONES, Items.BOW, ModItems.DINOSAUR_BONES,
				null, Items.NETHERITE_INGOT, null);
		RecipeGrid claw = shaped(new ItemStack(ModItems.DINOSAUR_CLAW),
				ModItems.RAPTOR_CLAW, ModItems.T_REX_TOOTH, ModItems.RAPTOR_CLAW,
				Items.NETHERITE_INGOT, ModItems.DINOSAUR_BONES, Items.NETHERITE_INGOT,
				null, Items.STICK, null);
		RecipeGrid boneMeal = shapeless(new ItemStack(Items.BONE_MEAL, 4), List.of(new ItemStack(ModItems.DINOSAUR_BONES)));
		Item b = ModItems.DINOSAUR_BONES;
		Item t = ModItems.DINOSAUR_UPGRADE_SMITHING_TEMPLATE;
		RecipeGrid upgrade = shaped(new ItemStack(t), b, b, b, b, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, b, b, b, b);
		RecipeGrid upgradeCopy = shaped(new ItemStack(t, 2), b, t, b, b, Items.BONE_BLOCK, b, b, b, b);
		RecipeGrid chestplate = smithing(ModItems.DINOSAUR_CHESTPLATE, Items.NETHERITE_CHESTPLATE, ModItems.MEGALODON_TOOTH);
		RecipeGrid leggings = smithing(ModItems.DINOSAUR_LEGGINGS, Items.NETHERITE_LEGGINGS, ModItems.PARASAUROLOPHUS_CREST);
		RecipeGrid boots = smithing(ModItems.DINOSAUR_BOOTS, Items.NETHERITE_BOOTS, ModItems.RAPTOR_CLAW);
		RecipeGrid dragonHelmet = smithing(ModItems.DRAGON_SKULL_HELMET, ModItems.T_REX_SKULL_HELMET, Items.DRAGON_HEAD);
		ItemStack armorIcon = new ItemStack(ModItems.DINOSAUR_CHESTPLATE);
		Entry armor = new Entry("dinosaur_armor", armorIcon, Component.translatable("book.dinosaurs.title.dinosaur_armor"),
				Component.translatable("book.dinosaurs.item.dinosaur_armor"), null, null, List.of(), List.of(chestplate, leggings, boots),
				List.of(), armorStats(), List.of(ModItems.DINOSAUR_LEGGINGS, ModItems.DINOSAUR_BOOTS));
		// 1.8.0
		RecipeGrid scythe = shaped(new ItemStack(ModItems.CLAW_SCYTHE),
				ModItems.THERIZINOSAURUS_CLAW, ModItems.THERIZINOSAURUS_CLAW, Items.DIAMOND,
				null, Items.STICK, null,
				null, Items.STICK, null);
		RecipeGrid flying1 = flyingSaddleRecipe(1);
		RecipeGrid flying2 = flyingSaddleRecipe(2);
		RecipeGrid venomArrows = shapedStacks(ModItems.venomArrows(8), arrowsAround(new ItemStack(ModItems.VENOM_SAC)));
		RecipeGrid altar = shaped(new ItemStack(ModItems.QUETZALCOATLUS_ALTAR),
				ModItems.DINOSAUR_BONES, Items.GOLD_INGOT, ModItems.DINOSAUR_BONES,
				ModItems.PARASAUROLOPHUS_CREST, Items.BONE_BLOCK, ModItems.PARASAUROLOPHUS_CREST,
				ModItems.DINOSAUR_BONES, Items.GOLD_BLOCK, ModItems.DINOSAUR_BONES);
		RecipeGrid offering = shapeless(new ItemStack(ModItems.SKY_OFFERING),
				List.of(new ItemStack(Items.SALMON)), List.of(new ItemStack(Items.GOLD_INGOT)),
				List.of(new ItemStack(ModItems.DINOSAUR_BONES)), List.of(new ItemStack(Items.FEATHER)));
		Entry flyingSaddle = new Entry("flying_saddle", new ItemStack(ModItems.FLYING_SADDLE), Component.translatable("book.dinosaurs.title.flying_saddle"),
				Component.translatable("book.dinosaurs.item.flying_saddle"), null, null, List.of(), List.of(flying1, flying2),
				List.of(), List.of(), List.of(ModItems.FLYING_SADDLE_II, ModItems.FLYING_SADDLE_III));
		RecipeGrid leather = shapeless(new ItemStack(Items.LEATHER, 2), List.of(new ItemStack(ModItems.BRACHIOSAURUS_HIDE)));

		List<Entry> items = List.of(
				item("guide_book", ModItems.GUIDE_BOOK, List.of(guideBookRecipe()), List.of()),
				item("amulet_of_dino_protection", ModItems.AMULET_OF_DINO_PROTECTION, List.of(amulet), List.of()),
				item("dinosaur_saddle", ModItems.DINOSAUR_SADDLE, List.of(saddle), List.of()),
				item("dino_collar", ModItems.DINO_COLLAR, List.of(collar), List.of()),
				item("t_rex_skull_helmet", ModItems.T_REX_SKULL_HELMET, List.of(helmet), List.of(), helmetStats()),
				item("dragon_skull_helmet", ModItems.DRAGON_SKULL_HELMET, List.of(dragonHelmet), List.of(), dragonHelmetStats()),
				armor,
				item("dinosaur_upgrade_smithing_template", t, List.of(upgrade, upgradeCopy), List.of()),
				item("dinosaur_bone_bow", ModItems.DINOSAUR_BONE_BOW, List.of(boneBow), List.of(), bowStats()),
				item("dinosaur_claw", ModItems.DINOSAUR_CLAW, List.of(claw), List.of(), clawStats()),
				item("claw_scythe", ModItems.CLAW_SCYTHE, List.of(scythe), List.of(), scytheStats()),
				flyingSaddle,
				item("quetzalcoatlus_altar", ModItems.QUETZALCOATLUS_ALTAR, List.of(altar), List.of()),
				item("sky_offering", ModItems.SKY_OFFERING, List.of(offering), List.of()),
				// Bone meal (1 -> 4) is named in the text; three grids do not fit on one page.
				item("dinosaur_bones", ModItems.DINOSAUR_BONES, List.of(boneBow, upgrade), BONE_DROPPERS),
				item("t_rex_tooth", ModItems.T_REX_TOOTH, List.of(amulet, claw), List.of(ModEntities.T_REX)),
				item("t_rex_skull", ModItems.T_REX_SKULL, List.of(helmet), List.of(ModEntities.T_REX)),
				// Three grids do not fit; the Dinosaur Boots (smithing) are named in the text.
				item("raptor_claw", ModItems.RAPTOR_CLAW, List.of(amulet, claw), List.of(ModEntities.VELOCIRAPTOR)),
				item("megalodon_tooth", ModItems.MEGALODON_TOOTH, List.of(amulet, chestplate), List.of(ModEntities.MEGALODON)),
				item("brachiosaurus_hide", ModItems.BRACHIOSAURUS_HIDE, List.of(saddle, leather), List.of(ModEntities.BRACHIOSAURUS)),
				item("triceratops_horn", ModItems.TRICERATOPS_HORN, List.of(guideBookRecipe()), List.of(ModEntities.TRICERATOPS)),
				item("parasaurolophus_crest", ModItems.PARASAUROLOPHUS_CREST, List.of(saddle, leggings), List.of(ModEntities.PARASAUROLOPHUS)),
				item("venom_sac", ModItems.VENOM_SAC, List.of(venomArrows), List.of(ModEntities.DILOPHOSAURUS)),
				item("therizinosaurus_claw", ModItems.THERIZINOSAURUS_CLAW, List.of(scythe), List.of(ModEntities.THERIZINOSAURUS)));

		List<Category> categories = List.of(
				new Category("dinosaurs", Location.dinoList(), new ItemStack(ModItems.TAB_ICON),
						Component.translatable("book.dinosaurs.category.dinosaurs")),
				new Category("items", Location.itemList(), new ItemStack(ModItems.AMULET_OF_DINO_PROTECTION),
						Component.translatable("book.dinosaurs.category.items")),
				new Category("drops", Location.dropList(), new ItemStack(ModItems.T_REX_TOOTH),
						Component.translatable("book.dinosaurs.category.drops")),
				new Category("settings", Location.settings(), new ItemStack(Items.REDSTONE),
						Component.translatable("book.dinosaurs.category.settings")));

		List<Location> order = new ArrayList<>();
		order.add(Location.index());
		order.add(Location.dinoList());
		for (Entry entry : dinos) {
			order.add(Location.entry(entry.id()));
		}
		order.add(Location.itemList());
		for (Entry entry : items) {
			if (entry.id().equals(FIRST_DROP)) {
				order.add(Location.dropList());
			}
			order.add(Location.entry(entry.id()));
		}
		order.add(Location.settings());
		return new GuideBookContents(categories, dinos, items, List.copyOf(order));
	}

	/** Picture framing per species, tuned on screenshots. Ground dwellers stand on the grass strip; flyers and swimmers float. */
	public static Framing framing(EntityType<?> type) {
		if (type == ModEntities.T_REX) return new Framing(14.5F, 0.0F, true);
		if (type == ModEntities.SPINOSAURUS) return new Framing(15.0F, 0.0F, true);
		if (type == ModEntities.VELOCIRAPTOR) return new Framing(48.0F, 0.0F, true);
		if (type == ModEntities.TRICERATOPS) return new Framing(20.0F, 0.0F, true);
		if (type == ModEntities.STEGOSAURUS) return new Framing(17.0F, 0.0F, true);
		if (type == ModEntities.ANKYLOSAURUS) return new Framing(23.0F, 0.0F, true);
		if (type == ModEntities.BRACHIOSAURUS) return new Framing(11.0F, 0.0F, true);
		if (type == ModEntities.PARASAUROLOPHUS) return new Framing(19.0F, 0.0F, true);
		if (type == ModEntities.MEGALODON) return new Framing(7.5F, 0.5F, false); // 1.7.0: the shark is twice as big
		if (type == ModEntities.DILOPHOSAURUS) return new Framing(26.0F, 0.0F, true);
		if (type == ModEntities.PACHYCEPHALOSAURUS) return new Framing(27.0F, 0.0F, true);
		if (type == ModEntities.THERIZINOSAURUS) return new Framing(13.0F, 0.0F, true);
		if (type == ModEntities.QUETZALCOATLUS) return new Framing(17.0F, 0.0F, true);
		return new Framing(24.0F, 0.0F, false);
	}

	public List<Category> categories() {
		return categories;
	}

	public List<Entry> dinoEntries() {
		return dinoEntries;
	}

	public List<Entry> itemEntries() {
		return itemEntries;
	}

	/** First entry of the "Trophies & Materials" list; the entries before it are the crafted items. */
	public static final String FIRST_DROP = "dinosaur_bones";

	private int dropStart() {
		for (int i = 0; i < itemEntries.size(); i++) {
			if (itemEntries.get(i).id().equals(FIRST_DROP)) {
				return i;
			}
		}
		return itemEntries.size();
	}

	/** Crafted items (Items list). */
	public List<Entry> craftedEntries() {
		return itemEntries.subList(0, dropStart());
	}

	/** Drops and materials (Trophies & Materials list). */
	public List<Entry> dropEntries() {
		return itemEntries.subList(dropStart(), itemEntries.size());
	}

	public List<Location> readingOrder() {
		return readingOrder;
	}

	public static RecipeGrid guideBookRecipe() {
		return shapeless(new ItemStack(ModItems.GUIDE_BOOK), List.of(new ItemStack(Items.BOOK)), List.of(new ItemStack(Items.LEATHER)), trophies());
	}

	public Entry entry(String id) {
		for (Entry entry : dinoEntries) {
			if (entry.id().equals(id)) {
				return entry;
			}
		}
		for (Entry entry : itemEntries) {
			if (entry.id().equals(id)) {
				return entry;
			}
		}
		return null;
	}

	/** Entry describing this item or species (for clickable slots and drop icons), or null. */
	public Entry entryFor(ItemStack stack) {
		for (Entry entry : itemEntries) {
			if (entry.covers(stack)) {
				return entry;
			}
		}
		for (Entry entry : dinoEntries) {
			if (!stack.isEmpty() && entry.icon().getItem() == stack.getItem()) {
				return entry;
			}
		}
		return null;
	}

	public Entry entryFor(EntityType<?> type) {
		for (Entry entry : dinoEntries) {
			if (entry.entity() == type) {
				return entry;
			}
		}
		return null;
	}

	public int indexOf(Location location) {
		for (int i = 0; i < readingOrder.size(); i++) {
			if (same(readingOrder.get(i), location)) {
				return i;
			}
		}
		return 0;
	}

	public static boolean same(Location a, Location b) {
		if (a.section() != b.section()) {
			return false;
		}
		if (a.entryId() == null) {
			return b.entryId() == null;
		}
		return a.entryId().equals(b.entryId());
	}

	private static Entry dino(String id, EntityType<? extends Mob> type, ItemStack... drops) {
		return new Entry(id, new ItemStack(ModItems.spawnEgg(type)), type.getDescription(),
				Component.translatable("book.dinosaurs.dino." + id), type,
				Component.translatable("book.dinosaurs.habitat." + id), List.of(drops), List.of(), List.of(), List.of(), List.of());
	}

	private static Entry item(String id, Item item, List<RecipeGrid> recipes, List<EntityType<? extends Mob>> droppedBy) {
		return item(id, item, recipes, droppedBy, List.of());
	}

	private static Entry item(String id, Item item, List<RecipeGrid> recipes, List<EntityType<? extends Mob>> droppedBy, List<StatRow> stats) {
		ItemStack icon = new ItemStack(item);
		return new Entry(id, icon, icon.getHoverName(), Component.translatable("book.dinosaurs.item." + id), null, null,
				List.of(), recipes, droppedBy, stats, List.of());
	}

	/**
	 * Helmet vs. netherite helmet, read from the real items so the book can never disagree with the game.
	 * Knockback resistance is shown x10, as in the vanilla tooltip (netherite: +1).
	 */
	public static List<StatRow> helmetStats() {
		return armorTable(new ItemStack(ModItems.T_REX_SKULL_HELMET), STATS_REFERENCE, EquipmentSlot.HEAD);
	}

	/** Dragon Skull Helmet (1.7.3) vs. netherite helmet. */
	public static List<StatRow> dragonHelmetStats() {
		return armorTable(new ItemStack(ModItems.DRAGON_SKULL_HELMET), STATS_REFERENCE, EquipmentSlot.HEAD);
	}

	/** Dinosaur Chestplate vs. netherite chestplate (the other pieces differ the same way, see the entry text). */
	public static List<StatRow> armorStats() {
		return armorTable(new ItemStack(ModItems.DINOSAUR_CHESTPLATE), ARMOR_REFERENCE, EquipmentSlot.CHEST);
	}

	private static List<StatRow> armorTable(ItemStack ours, ItemStack reference, EquipmentSlot slot) {
		return List.of(
				new StatRow(Component.translatable("book.dinosaurs.stats.armor"), num(attr(ours, Attributes.ARMOR, slot)), num(attr(reference, Attributes.ARMOR, slot))),
				new StatRow(Component.translatable("book.dinosaurs.stats.toughness"), num(attr(ours, Attributes.ARMOR_TOUGHNESS, slot)),
						num(attr(reference, Attributes.ARMOR_TOUGHNESS, slot))),
				new StatRow(Component.translatable("book.dinosaurs.stats.knockback"), num(10 * attr(ours, Attributes.KNOCKBACK_RESISTANCE, slot)),
						num(10 * attr(reference, Attributes.KNOCKBACK_RESISTANCE, slot))),
				new StatRow(Component.translatable("book.dinosaurs.stats.durability"), Integer.toString(ours.getMaxDamage()),
						Integer.toString(reference.getMaxDamage())),
				new StatRow(Component.translatable("book.dinosaurs.stats.enchanting"), Integer.toString(enchantability(ours)),
						Integer.toString(enchantability(reference))));
	}

	private static int enchantability(ItemStack stack) {
		var enchantable = stack.get(net.minecraft.core.component.DataComponents.ENCHANTABLE);
		return enchantable == null ? 0 : enchantable.value();
	}

	/** Large dinosaurs whose bones are Dinosaur Bones (must match DINO_BONES in tools/gen_data.py and tools/gen_180.py). */
	public static final List<EntityType<? extends Mob>> BONE_DROPPERS = List.of(ModEntities.T_REX, ModEntities.SPINOSAURUS,
			ModEntities.BRACHIOSAURUS, ModEntities.TRICERATOPS, ModEntities.STEGOSAURUS, ModEntities.ANKYLOSAURUS,
			ModEntities.PARASAUROLOPHUS, ModEntities.PACHYCEPHALOSAURUS, ModEntities.THERIZINOSAURUS);

	/**
	 * Flying Saddle recipes (1.8.0): tier 1 = Dinosaur Saddle, 4 Phantom Membranes (edges) and 4 duration-1 rockets (corners);
	 * tier 2/3 = the previous saddle with 4 rockets of duration 2/3 around it (plus shape).
	 */
	public static RecipeGrid flyingSaddleRecipe(int tier) {
		ItemStack rocket = RocketIngredient.rocket(tier);
		ItemStack none = ItemStack.EMPTY;
		if (tier == 1) {
			ItemStack m = new ItemStack(Items.PHANTOM_MEMBRANE);
			return shapedStacks(ModItems.flyingSaddle(1), rocket, m, rocket, m, new ItemStack(ModItems.DINOSAUR_SADDLE), m, rocket, m, rocket);
		}
		return shapedStacks(ModItems.flyingSaddle(tier), none, rocket, none, rocket, ModItems.flyingSaddle(tier - 1), rocket, none, rocket, none);
	}

	private static ItemStack[] arrowsAround(ItemStack center) {
		ItemStack a = new ItemStack(Items.ARROW);
		return new ItemStack[] {a, a, a, a, center, a, a, a, a};
	}

	private static RecipeGrid shapedStacks(ItemStack result, ItemStack... pattern) {
		List<List<ItemStack>> slots = new ArrayList<>(9);
		for (int i = 0; i < 9; i++) {
			ItemStack stack = i < pattern.length ? pattern[i] : ItemStack.EMPTY;
			slots.add(stack.isEmpty() ? List.of() : List.of(stack));
		}
		return new RecipeGrid(true, List.copyOf(slots), result);
	}

	/** Bone bow vs. vanilla bow, from the bow's own constants. Damage is a full-charge arrow without Power. */
	public static List<StatRow> bowStats() {
		ItemStack ours = new ItemStack(ModItems.DINOSAUR_BONE_BOW);
		return List.of(
				new StatRow(Component.translatable("book.dinosaurs.stats.arrow_damage"),
						Integer.toString((int) Math.ceil(DinosaurBoneBowItem.VELOCITY * 2.0)), Integer.toString((int) Math.ceil(3.0F * 2.0))),
				new StatRow(Component.translatable("book.dinosaurs.stats.arrow_speed"), num(DinosaurBoneBowItem.VELOCITY), num(3.0)),
				new StatRow(Component.translatable("book.dinosaurs.stats.draw_ticks"), Integer.toString(DinosaurBoneBowItem.DRAW_TICKS), "20"),
				new StatRow(Component.translatable("book.dinosaurs.stats.durability"), Integer.toString(ours.getMaxDamage()),
						Integer.toString(BOW_REFERENCE.getMaxDamage())));
	}

	/**
	 * Dinosaur Claw vs. netherite sword, from the items' attribute modifiers: damage and speed as the tooltip shows them
	 * (player base 1 damage and 4 attacks per second plus the item's modifiers), and reach (entity interaction range,
	 * base 3 blocks, plus the item's modifier: the claw is a fist weapon, 0.5 shorter).
	 */
	public static List<StatRow> clawStats() {
		return weaponStats(new ItemStack(ModItems.DINOSAUR_CLAW));
	}

	/** Claw Scythe (1.8.0) vs. netherite sword: same table as the claw (its sweep is explained in the text). */
	public static List<StatRow> scytheStats() {
		return weaponStats(new ItemStack(ModItems.CLAW_SCYTHE));
	}

	private static List<StatRow> weaponStats(ItemStack ours) {
		EquipmentSlot hand = EquipmentSlot.MAINHAND;
		return List.of(
				new StatRow(Component.translatable("book.dinosaurs.stats.attack_damage"), num(1 + attr(ours, Attributes.ATTACK_DAMAGE, hand)),
						num(1 + attr(CLAW_REFERENCE, Attributes.ATTACK_DAMAGE, hand))),
				new StatRow(Component.translatable("book.dinosaurs.stats.attack_speed"), num(4 + attr(ours, Attributes.ATTACK_SPEED, hand)),
						num(4 + attr(CLAW_REFERENCE, Attributes.ATTACK_SPEED, hand))),
				new StatRow(Component.translatable("book.dinosaurs.stats.reach"), num(3 + attr(ours, Attributes.ENTITY_INTERACTION_RANGE, hand)),
						num(3 + attr(CLAW_REFERENCE, Attributes.ENTITY_INTERACTION_RANGE, hand))),
				new StatRow(Component.translatable("book.dinosaurs.stats.durability"), Integer.toString(ours.getMaxDamage()),
						Integer.toString(CLAW_REFERENCE.getMaxDamage())),
				new StatRow(Component.translatable("book.dinosaurs.stats.enchanting"), Integer.toString(enchantability(ours)),
						Integer.toString(enchantability(CLAW_REFERENCE))));
	}

	private static double attr(ItemStack stack, Holder<Attribute> attribute, EquipmentSlot slot) {
		double[] total = {0};
		stack.forEachModifier(slot, (holder, modifier) -> {
			if (holder.equals(attribute) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
				total[0] += modifier.amount();
			}
		});
		return total[0];
	}

	private static String num(double value) {
		double rounded = Math.round(value * 100.0) / 100.0;
		return rounded == Math.rint(rounded) ? Long.toString(Math.round(rounded)) : Double.toString(rounded);
	}

	private static RecipeGrid shaped(ItemStack result, Item... pattern) {
		List<List<ItemStack>> slots = new ArrayList<>(9);
		for (int i = 0; i < 9; i++) {
			Item item = i < pattern.length ? pattern[i] : null;
			slots.add(item == null ? List.of() : List.of(new ItemStack(item)));
		}
		return new RecipeGrid(true, List.copyOf(slots), result);
	}

	/** Smithing table: template, base, addition -> result. */
	private static RecipeGrid smithing(Item result, Item base, Item addition) {
		return new RecipeGrid(true, List.of(List.of(new ItemStack(ModItems.DINOSAUR_UPGRADE_SMITHING_TEMPLATE)), List.of(new ItemStack(base)),
				List.of(new ItemStack(addition))), new ItemStack(result), true);
	}

	@SafeVarargs
	private static RecipeGrid shapeless(ItemStack result, List<ItemStack>... ingredients) {
		List<List<ItemStack>> slots = new ArrayList<>(9);
		for (int i = 0; i < 9; i++) {
			slots.add(i < ingredients.length ? ingredients[i] : List.of());
		}
		return new RecipeGrid(false, List.copyOf(slots), result);
	}

}
