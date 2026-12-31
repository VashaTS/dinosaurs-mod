package net.vsh33.dinosaurs.test;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.vsh33.dinosaurs.client.book.GuideBookScreen;
import net.vsh33.dinosaurs.item.ModItems;

/**
 * 1.7.3: the Dinosaur Saddle recipe with a vanilla saddle (crafting table), the Triceratops Horn (inventory tooltip, dropped
 * next to a Triceratops, guide book page), the smithing table turning an enchanted T-Rex Skull Helmet + Dragon Head into the
 * Dragon Skull Helmet, and the Dragon Skull Helmet worn (player, armor stands, zombie).
 * Screenshots go to /workspace/dino-173 (-PtricShots=dir); -PtricOnly=true runs only this test.
 */
public class TriceratopsUpdateScreenshotTest implements FabricClientGameTest {
	static final boolean ONLY = Boolean.getBoolean("dinosaurs.tricOnly");
	private static final Path OUT = Path.of(System.getProperty("dinosaurs.tricShots", "/workspace/dino-173"));

	private static void shot(ClientGameTestContext context, String name) {
		context.waitTicks(10);
		context.runOnClient(mc -> {
			mc.gui.toastManager().clear();
			mc.gui.hud.getChat().clearMessages(false);
		});
		context.waitTicks(2);
		context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix().withSize(1280, 720).withDestinationDir(OUT));
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!ONLY && (TrimScreenshotTest.ONLY || XaeroRadarScreenshotTest.ONLY || ClawScreenshotTest.ONLY || CollarScreenshotTest.ONLY
				|| MegalodonScreenshotTest.ONLY || HelmetZFightScreenshotTest.ONLY || Update180ScreenshotTest.ONLY
				|| SkullPlacementScreenshotTest.ONLY)) {
			return;
		}
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule send_command_feedback false");
			server.runCommand("time set 6000");
			server.runCommand("weather clear");
			server.runCommand("forceload add -16 -16 16 16");
			server.runCommand("fill -12 200 -12 12 200 12 minecraft:grass_block");
			server.runCommand("fill -12 201 -12 12 210 12 minecraft:air");
			server.runCommand("gamemode survival @a");
			context.runOnClient(mc -> mc.getWindow().setWindowed(1280, 720));
			server.runCommand("tp @p 0.5 201 0.5 0 0");
			context.waitTicks(40);
			context.runOnClient(mc -> GuideBookScreen.assertContentsFit(mc.font, "en_us"));

			// 1. Crafting table: Hide, Crest, Hide / String, Saddle, String / -, Iron Ingot, - -> Dinosaur Saddle.
			server.runCommand("setblock 0 201 2 minecraft:crafting_table");
			server.runOnServer(s -> {
				ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
				BlockPos pos = new BlockPos(0, 201, 2);
				player.openMenu(new SimpleMenuProvider((id, inv, p) -> new CraftingMenu(id, inv, ContainerLevelAccess.create(player.level(), pos)),
						Component.translatable("container.crafting")));
				ItemStack[] grid = {new ItemStack(ModItems.BRACHIOSAURUS_HIDE), new ItemStack(ModItems.PARASAUROLOPHUS_CREST), new ItemStack(ModItems.BRACHIOSAURUS_HIDE),
						new ItemStack(Items.STRING), new ItemStack(Items.SADDLE), new ItemStack(Items.STRING),
						ItemStack.EMPTY, new ItemStack(Items.IRON_INGOT), ItemStack.EMPTY};
				for (int i = 0; i < 9; i++) {
					player.containerMenu.getSlot(1 + i).set(grid[i]);
				}
				player.containerMenu.broadcastChanges();
			});
			context.waitForScreen(CraftingScreen.class);
			context.waitTicks(5);
			boolean saddle = context.computeOnClient(mc -> mc.player.containerMenu.getSlot(0).getItem().is(ModItems.DINOSAUR_SADDLE));
			if (!saddle) {
				throw new AssertionError("crafting table should offer the Dinosaur Saddle");
			}
			hover(context, 176, 166, 176 + 40, 166 + 20);
			shot(context, "saddle-recipe");
			hover(context, 176, 166, 124 + 8, 35 + 8);
			shot(context, "saddle-recipe-tooltip");
			clearMenu(server, 10);
			context.runOnClient(mc -> mc.gui.setScreen(null));
			context.waitTicks(5);

			// 2. Triceratops Horn: inventory icon + tooltip, and horns dropped next to a Triceratops.
			server.runCommand("clear @p");
			server.runCommand("item replace entity @p hotbar.0 with dinosaurs:triceratops_horn 3");
			server.runCommand("item replace entity @p hotbar.1 with dinosaurs:t_rex_skull_helmet");
			server.runCommand("item replace entity @p hotbar.2 with dinosaurs:dragon_skull_helmet");
			server.runCommand("item replace entity @p hotbar.3 with minecraft:dragon_head");
			server.runCommand("item replace entity @p hotbar.4 with dinosaurs:dinosaur_upgrade_smithing_template");
			server.runCommand("item replace entity @p hotbar.5 with dinosaurs:dinosaur_saddle");
			context.runOnClient(mc -> mc.gui.setScreen(new InventoryScreen(mc.player)));
			context.waitForScreen(InventoryScreen.class);
			hover(context, 176, 166, 8 + 9, 142 + 9);
			shot(context, "horn-inventory-tooltip");
			hover(context, 176, 166, 8 + 2 * 18 + 9, 142 + 9);
			shot(context, "dragon-helmet-inventory-tooltip");
			context.runOnClient(mc -> mc.gui.setScreen(null));
			context.waitTicks(5);
			server.runCommand("setblock 0 201 2 minecraft:air");
			server.runCommand("summon dinosaurs:triceratops 0.5 201 6.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[150f,0f]}");
			for (int i = 0; i < 3; i++) {
				server.runCommand("summon minecraft:item " + (-0.6 + i * 1.0) + " 201 3.5 {Item:{id:\"dinosaurs:triceratops_horn\",count:1},PickupDelay:32767,Age:-32768}");
			}
			server.runCommand("tp @p 0.5 202.2 0.2 facing 0.5 201.3 4.8");
			context.getInput().pressKey(options -> options.keyToggleGui);
			context.waitTicks(30);
			shot(context, "horn-dropped-by-triceratops");
			context.getInput().pressKey(options -> options.keyToggleGui);
			server.runCommand("kill @e[type=minecraft:item]");
			server.runCommand("tp @e[type=dinosaurs:triceratops] 0 -200 0");

			// 3. Smithing table: Dinosaur Upgrade + enchanted T-Rex Skull Helmet + Dragon Head -> Dragon Skull Helmet (enchantments kept).
			server.runCommand("clear @p");
			server.runCommand("setblock 1 201 2 minecraft:smithing_table");
			server.runOnServer(s -> {
				ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
				BlockPos pos = new BlockPos(1, 201, 2);
				player.openMenu(new SimpleMenuProvider((id, inv, p) -> new SmithingMenu(id, inv, ContainerLevelAccess.create(player.level(), pos)),
						Component.translatable("container.upgrade")));
				ItemStack helmet = new ItemStack(ModItems.T_REX_SKULL_HELMET);
				var enchants = s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
				helmet.enchant(enchants.getOrThrow(Enchantments.PROTECTION), 4);
				helmet.enchant(enchants.getOrThrow(Enchantments.RESPIRATION), 3);
				helmet.enchant(enchants.getOrThrow(Enchantments.UNBREAKING), 3);
				player.containerMenu.getSlot(0).set(new ItemStack(ModItems.DINOSAUR_UPGRADE_SMITHING_TEMPLATE));
				player.containerMenu.getSlot(1).set(helmet);
				player.containerMenu.getSlot(2).set(new ItemStack(Items.DRAGON_HEAD));
				player.containerMenu.broadcastChanges();
			});
			context.waitForScreen(SmithingScreen.class);
			context.waitTicks(5);
			boolean offered = context.computeOnClient(mc -> {
				ItemStack result = mc.player.containerMenu.getSlot(3).getItem();
				return result.is(ModItems.DRAGON_SKULL_HELMET) && result.isEnchanted();
			});
			if (!offered) {
				throw new AssertionError("smithing table should offer an enchanted Dragon Skull Helmet");
			}
			hover(context, 176, 166, 176 + 40, 166 + 20);
			shot(context, "smithing-dragon-skull-helmet");
			hover(context, 176, 166, 98 + 9, 48 + 9);
			shot(context, "smithing-dragon-skull-helmet-tooltip");
			clearMenu(server, 3);
			context.runOnClient(mc -> mc.gui.setScreen(null));
			context.waitTicks(5);

			// 4. Worn: armor stands (T-Rex vs Dragon), a zombie, then the player in third person.
			String nbt = "{NoAI:1b,Silent:1b,PersistenceRequired:1b,ShowArms:1b,equipment:{head:{id:\"dinosaurs:%s\",count:1},"
					+ "chest:{id:\"dinosaurs:dinosaur_chestplate\",count:1},legs:{id:\"dinosaurs:dinosaur_leggings\",count:1},feet:{id:\"dinosaurs:dinosaur_boots\",count:1}},Rotation:[%sf,0f]}";
			server.runCommand("setblock 0 201 2 minecraft:air");
			server.runCommand("setblock 1 201 2 minecraft:air");
			server.runCommand("summon minecraft:armor_stand -1.5 201 4.5 " + String.format(nbt, "t_rex_skull_helmet", "200"));
			server.runCommand("summon minecraft:armor_stand 1.0 201 4.5 " + String.format(nbt, "dragon_skull_helmet", "180"));
			server.runCommand("summon minecraft:zombie 3.5 201 4.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,equipment:{head:{id:\"dinosaurs:dragon_skull_helmet\",count:1}},Rotation:[160f,0f]}");
			server.runCommand("tp @p 1.0 202.0 0.5 facing 1.0 202.2 4.5");
			context.getInput().pressKey(options -> options.keyToggleGui);
			context.waitTicks(30);
			shot(context, "worn-stands-trex-vs-dragon");
			server.runCommand("tp @p 1.0 202.2 2.6 facing 1.0 202.6 4.5");
			shot(context, "worn-stand-dragon-close");
			server.runCommand("tp @p 2.6 202.3 2.9 facing 1.0 202.6 4.5");
			shot(context, "worn-stand-dragon-three-quarter");
			server.runCommand("tp @p 1.0 202.2 6.7 facing 1.0 202.4 4.5");
			shot(context, "worn-stands-back");
			server.runCommand("tp @e[type=!player] 0 -200 0");
			server.runCommand("item replace entity @p armor.head with dinosaurs:dragon_skull_helmet");
			server.runCommand("item replace entity @p armor.chest with dinosaurs:dinosaur_chestplate");
			server.runCommand("item replace entity @p armor.legs with dinosaurs:dinosaur_leggings");
			server.runCommand("item replace entity @p armor.feet with dinosaurs:dinosaur_boots");
			server.runCommand("tp @p 0.5 201 0.5 180 -15");
			context.waitTicks(10);
			boolean worn = context.computeOnClient(mc -> mc.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.DRAGON_SKULL_HELMET));
			if (!worn) {
				throw new AssertionError("player should wear the Dragon Skull Helmet");
			}
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			shot(context, "worn-player-front");
			server.runCommand("tp @p 0.5 201 0.5 135 -10");
			shot(context, "worn-player-side");
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			server.runCommand("tp @p 0.5 201 0.5 0 15");
			shot(context, "worn-player-back");
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
			context.getInput().pressKey(options -> options.keyToggleGui);
			context.waitTicks(5);

			// 5. Guide book pages (English, Polish, Simplified Chinese, German, French).
			book(context, "en");
			setLanguage(context, "pl_pl");
			context.runOnClient(mc -> GuideBookScreen.assertContentsFit(mc.font, "pl_pl"));
			book(context, "pl");
			setLanguage(context, "zh_cn");
			context.runOnClient(mc -> GuideBookScreen.assertContentsFit(mc.font, "zh_cn"));
			book(context, "zh");
			setLanguage(context, "de_de");
			context.runOnClient(mc -> GuideBookScreen.assertContentsFit(mc.font, "de_de"));
			book(context, "de");
			setLanguage(context, "fr_fr");
			context.runOnClient(mc -> GuideBookScreen.assertContentsFit(mc.font, "fr_fr"));
			book(context, "fr");
			setLanguage(context, "en_us");
		}
	}

	private static void book(ClientGameTestContext context, String lang) {
		context.runOnClient(mc -> mc.gui.setScreen(new GuideBookScreen()));
		context.waitForScreen(GuideBookScreen.class);
		context.waitTicks(5);
		for (String id : new String[]{"dragon_skull_helmet", "triceratops_horn", "dinosaur_saddle", "t_rex_skull_helmet", "triceratops"}) {
			context.runOnClient(mc -> {
				if (mc.gui.screen() instanceof GuideBookScreen screen) {
					screen.openEntry(id);
				}
			});
			context.waitTicks(5);
			shot(context, "book-" + id + "-" + lang);
		}
		context.runOnClient(mc -> {
			if (mc.gui.screen() instanceof GuideBookScreen screen) {
				screen.openItemList();
			}
		});
		context.waitTicks(5);
		shot(context, "book-items-" + lang);
		context.runOnClient(mc -> {
			if (mc.gui.screen() instanceof GuideBookScreen screen) {
				screen.openDropList();
			}
		});
		context.waitTicks(5);
		shot(context, "book-drops-" + lang);
		context.runOnClient(mc -> mc.gui.setScreen(null));
		context.waitTicks(5);
	}

	private static void setLanguage(ClientGameTestContext context, String code) {
		context.runOnClient(mc -> {
			mc.getLanguageManager().setSelected(code);
			mc.options.languageCode = code;
		});
		CompletableFuture<Void> reload = context.computeOnClient(Minecraft::reloadResourcePacks);
		context.waitFor(mc -> reload.isDone(), 30 * 20);
		context.runOnClient(mc -> mc.gui.setScreen(null));
		context.waitFor(mc -> mc.gui.overlay() == null, 30 * 20);
		context.waitTicks(20);
	}

	private static void clearMenu(TestServerContext server, int slots) {
		server.runOnServer(s -> {
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			for (int i = 0; i < slots; i++) {
				player.containerMenu.getSlot(i).set(ItemStack.EMPTY);
			}
			player.containerMenu.broadcastChanges();
		});
	}

	/** Moves the cursor to (gx, gy) inside a centered container GUI of size w x h. */
	private static void hover(ClientGameTestContext context, int w, int h, int gx, int gy) {
		double[] pos = context.computeOnClient(mc -> {
			double scale = mc.getWindow().getGuiScale();
			int left = (mc.getWindow().getGuiScaledWidth() - w) / 2;
			int top = (mc.getWindow().getGuiScaledHeight() - h) / 2;
			return new double[]{(left + gx) * scale, (top + gy) * scale};
		});
		context.getInput().setCursorPos(pos[0], pos[1]);
		context.waitTicks(2);
	}
}
