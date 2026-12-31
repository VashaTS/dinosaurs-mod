package net.vsh33.dinosaurs.test;

import java.nio.file.Path;
import java.util.List;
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
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.vsh33.dinosaurs.Dinosaurs;
import net.vsh33.dinosaurs.client.book.GuideBookScreen;
import net.vsh33.dinosaurs.entity.ModEntities;
import net.vsh33.dinosaurs.entity.Quetzalcoatlus;
import net.vsh33.dinosaurs.item.ModItems;
import net.vsh33.dinosaurs.recipe.RocketIngredient;

/**
 * 1.8.0: the four new dinosaurs (Dilophosaurus with its frill spread, Pachycephalosaurus charging, Therizinosaurus,
 * Quetzalcoatlus), the Claw Scythe in hand and sweeping a group, riding a tier III Quetzalcoatlus in flight (speed measured on the
 * client), the new tooltips, recipes and guide book pages in English, Polish, Simplified Chinese, German and French.
 * Screenshots go to /workspace/dino-180 (-Pupdate180Shots=dir); -Pupdate180Only=true runs only this test.
 */
public class Update180ScreenshotTest implements FabricClientGameTest {
	static final boolean ONLY = Boolean.getBoolean("dinosaurs.update180Only");
	private static final Path OUT = Path.of(System.getProperty("dinosaurs.update180Shots", "/workspace/dino-180"));

	private static void shot(ClientGameTestContext context, String name) {
		context.waitTicks(10);
		context.runOnClient(mc -> {
			mc.gui.toastManager().clear();
			mc.gui.hud.getChat().clearMessages(false);
		});
		context.waitTicks(2);
		shotNow(context, name);
	}

	private static void shotNow(ClientGameTestContext context, String name) {
		context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix().withSize(1280, 720).withDestinationDir(OUT));
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!ONLY && (TrimScreenshotTest.ONLY || XaeroRadarScreenshotTest.ONLY || ClawScreenshotTest.ONLY || CollarScreenshotTest.ONLY
				|| MegalodonScreenshotTest.ONLY || HelmetZFightScreenshotTest.ONLY || TriceratopsUpdateScreenshotTest.ONLY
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
			server.runCommand("forceload add -48 -48 48 220");
			server.runCommand("fill -24 200 -24 24 200 24 minecraft:grass_block");
			server.runCommand("fill -24 201 -24 24 240 24 minecraft:air");
			server.runCommand("fill -24 200 25 24 200 200 minecraft:grass_block");
			server.runCommand("fill -24 201 25 24 240 200 minecraft:air");
			server.runCommand("gamemode survival @a");
			server.runCommand("effect give @a minecraft:resistance infinite 4 true");
			context.runOnClient(mc -> mc.getWindow().setWindowed(1280, 720));
			server.runCommand("tp @p 0.5 201 0.5 0 0");
			server.runCommand("advancement grant @a everything");
			context.waitTicks(40);
			context.runOnClient(mc -> GuideBookScreen.assertContentsFit(mc.font, "en_us"));

			mobs(context, server);
			scythe(context, server);
			riding(context, server);
			items(context, server);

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

	/** Each new dinosaur on its own, then all four together. */
	private static void mobs(ClientGameTestContext context, TestServerContext server) {
		String nbt = "{NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[%sf,0f]}";
		context.getInput().pressKey(options -> options.keyToggleGui);
		record Pose(String id, double dist, double eye, String yaw, boolean aggressive) {
		}
		for (Pose pose : List.of(new Pose("dilophosaurus", 3.6, 1.4, "150", true), new Pose("dilophosaurus", 3.6, 1.4, "215", false),
				new Pose("pachycephalosaurus", 4.4, 1.3, "115", true), new Pose("pachycephalosaurus", 3.8, 1.3, "215", false),
				new Pose("therizinosaurus", 6.0, 2.6, "145", false), new Pose("quetzalcoatlus", 5.6, 1.6, "150", false))) {
			server.runCommand("summon dinosaurs:" + pose.id() + " 0.5 201 " + (0.5 + pose.dist()) + " " + String.format(nbt, pose.yaw()));
			server.runOnServer(s -> {
				for (Mob mob : s.overworld().getEntitiesOfClass(Mob.class, new AABB(-20, 195, -20, 20, 240, 20))) {
					mob.setAggressive(pose.aggressive());
				}
			});
			server.runCommand("tp @p 0.5 " + Math.max(201.0, 201 + pose.eye() - 1.62 + 0.2) + " 0.5 facing 0.5 " + (201 + pose.eye() * 0.4) + " " + (0.5 + pose.dist()));
			context.waitTicks(30);
			shot(context, "mob-" + pose.id() + (pose.aggressive() ? "-angry" : "-" + pose.yaw()));
			server.runCommand("tp @e[type=!player] 0 -200 0");
		}
		server.runCommand("summon dinosaurs:dilophosaurus -3.5 201 7.5 " + String.format(nbt, "200"));
		server.runCommand("summon dinosaurs:pachycephalosaurus -0.5 201 6.5 " + String.format(nbt, "170"));
		server.runCommand("summon dinosaurs:therizinosaurus 3.5 201 10.5 " + String.format(nbt, "160"));
		server.runCommand("summon dinosaurs:quetzalcoatlus 6.5 201 6.0 " + String.format(nbt, "130"));
		server.runCommand("summon dinosaurs:pteranodon 9.5 201 8.0 " + String.format(nbt, "130"));
		server.runCommand("tp @p 1.5 201.8 0.5 facing 2.0 202.0 8.0");
		context.waitTicks(30);
		shot(context, "mobs-1.8.0-lineup");
		server.runCommand("tp @e[type=!player] 0 -200 0");
		context.getInput().pressKey(options -> options.keyToggleGui);
		context.waitTicks(5);
	}

	/** The scythe held (first and third person), then one charged hit into a row of zombies. */
	private static void scythe(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("clear @p");
		server.runCommand("item replace entity @p weapon.mainhand with dinosaurs:claw_scythe");
		server.runCommand("tp @p 0.5 201 0.5 0 10");
		context.waitTicks(20);
		shot(context, "scythe-first-person");
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
		server.runCommand("tp @p 0.5 201 0.5 150 10");
		shot(context, "scythe-third-person");
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));

		String zombie = "{NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[180f,0f]}";
		double[][] spots = {{0.5, 3.0}, {-0.9, 3.3}, {1.9, 3.3}, {0.5, 4.3}, {-2.0, 4.0}, {0.5, 8.5}};
		for (double[] spot : spots) {
			server.runCommand("summon minecraft:husk " + spot[0] + " 201 " + spot[1] + " " + zombie);
		}
		server.runCommand("effect give @e[type=minecraft:husk] minecraft:fire_resistance infinite 0 true");
		server.runCommand("tp @p 0.5 201 0.5 0 12");
		context.waitTicks(40); // full attack charge
		context.getInput().pressKey(options -> options.keyAttack);
		context.waitTicks(1);
		shotNow(context, "scythe-sweep-group");
		context.waitTicks(2);
		shotNow(context, "scythe-sweep-group-2");
		String hurt = server.computeOnServer(s -> {
			StringBuilder sb = new StringBuilder();
			int count = 0;
			for (Zombie z : s.overworld().getEntitiesOfClass(Zombie.class, new AABB(-20, 195, -20, 20, 240, 20))) {
				sb.append(String.format(" (%.1f,%.1f)=%.1f", z.getX(), z.getZ(), z.getHealth()));
				if (z.getHealth() < z.getMaxHealth()) {
					count++;
				}
			}
			return count + " hurt:" + sb;
		});
		Dinosaurs.LOGGER.info("[test] claw scythe sweep in game: {}", hurt);
		if (hurt.startsWith("0 ") || hurt.startsWith("1 ")) {
			throw new AssertionError("the scythe should hurt the group: " + hurt);
		}
		context.waitTicks(10);
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
		server.runCommand("tp @p 0.5 201 -2.0 facing 0.5 201.5 3.5");
		server.runCommand("kill @e[type=minecraft:husk]");
		for (double[] spot : spots) {
			server.runCommand("summon minecraft:husk " + spot[0] + " 201 " + (spot[1] - 2.5) + " " + zombie);
		}
		server.runCommand("effect give @e[type=minecraft:husk] minecraft:fire_resistance infinite 0 true");
		server.runCommand("tp @p 0.5 201 -2.0 0 12");
		context.waitTicks(40);
		context.getInput().pressKey(options -> options.keyAttack);
		context.waitTicks(2);
		shotNow(context, "scythe-sweep-group-third-person");
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
		server.runCommand("kill @e[type=minecraft:husk]");
		server.runCommand("kill @e[type=minecraft:item]");
		context.waitTicks(5);
	}

	/** A tamed Quetzalcoatlus with a tier III saddle, flown with W held; the speed is measured on the client. */
	private static void riding(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("clear @p");
		server.runCommand("tp @p 0.5 201 -20.5 0 0");
		server.runCommand("summon dinosaurs:quetzalcoatlus 0.5 201 -18.5 {PersistenceRequired:1b,Rotation:[0f,0f]}");
		context.waitTicks(5);
		server.runOnServer(s -> {
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			Quetzalcoatlus q = s.overworld().getEntitiesOfClass(Quetzalcoatlus.class, new AABB(-20, 195, -20, 20, 240, 20)).getFirst();
			q.tame(player);
			q.setSaddleTier(3);
			player.startRiding(q, true, false);
		});
		context.waitTicks(10);
		boolean riding = context.computeOnClient(mc -> mc.player.getVehicle() instanceof Quetzalcoatlus);
		if (!riding) {
			throw new AssertionError("player should ride the Quetzalcoatlus");
		}
		shot(context, "quetz-saddled-landed");
		// climb: look up and hold W
		setLook(context, 0.0F, -35.0F);
		context.getInput().holdKey(options -> options.keyUp);
		context.waitTicks(25);
		setLook(context, 0.0F, 0.0F);
		context.waitTicks(40);
		double[] a = context.computeOnClient(mc -> new double[]{mc.player.getVehicle().getX(), mc.player.getVehicle().getY(), mc.player.getVehicle().getZ()});
		context.waitTicks(20);
		double[] b = context.computeOnClient(mc -> new double[]{mc.player.getVehicle().getX(), mc.player.getVehicle().getY(), mc.player.getVehicle().getZ()});
		double speed = Math.sqrt((b[0] - a[0]) * (b[0] - a[0]) + (b[1] - a[1]) * (b[1] - a[1]) + (b[2] - a[2]) * (b[2] - a[2])) / 20.0;
		Dinosaurs.LOGGER.info("[test] quetzalcoatlus tier III in game: {} b/t ({} b/s), altitude {}", String.format("%.3f", speed),
				String.format("%.1f", speed * 20), String.format("%.1f", b[1]));
		if (Math.abs(speed - Quetzalcoatlus.flightSpeed(3)) > 0.05) {
			throw new AssertionError("tier III in-game speed " + speed);
		}
		context.getInput().pressKey(options -> options.keyToggleGui);
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
		setLook(context, 15.0F, 20.0F);
		context.waitTicks(10);
		shotNow(context, "quetz-riding-flight-third-person");
		setLook(context, 165.0F, 12.0F);
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
		context.waitTicks(10);
		shotNow(context, "quetz-riding-flight-front");
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
		setLook(context, 0.0F, 10.0F);
		context.waitTicks(4);
		shotNow(context, "quetz-riding-flight-first-person");
		context.getInput().releaseKey(options -> options.keyUp);
		context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
		setLook(context, 0.0F, 25.0F);
		context.getInput().pressKey(options -> options.keyToggleGui);
		context.waitTicks(30);
		double[] hover1 = context.computeOnClient(mc -> new double[]{mc.player.getVehicle().getY(), mc.player.getVehicle().getDeltaMovement().length()});
		context.waitTicks(20);
		double[] hover2 = context.computeOnClient(mc -> new double[]{mc.player.getVehicle().getY(), mc.player.getVehicle().getDeltaMovement().length()});
		Dinosaurs.LOGGER.info("[test] quetzalcoatlus hover: y {} -> {} speed {}", String.format("%.2f", hover1[0]), String.format("%.2f", hover2[0]),
				String.format("%.4f", hover2[1]));
		if (Math.abs(hover2[0] - hover1[0]) > 0.1) {
			throw new AssertionError("should hover when idle");
		}
		shot(context, "quetz-riding-hover-first-person");
		server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().stopRiding());
		server.runCommand("tp @e[type=dinosaurs:quetzalcoatlus] 0 -200 0");
		server.runCommand("tp @p 0.5 201 0.5 0 0");
		context.waitTicks(10);
	}

	private static void setLook(ClientGameTestContext context, float yaw, float pitch) {
		context.runOnClient(mc -> {
			mc.player.setYRot(yaw);
			mc.player.setXRot(pitch);
			mc.player.yRotO = yaw;
			mc.player.xRotO = pitch;
		});
	}

	/** Tooltips (inventory) and the Flying Saddle III / Claw Scythe / venom arrow recipes. */
	private static void items(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("clear @p");
		server.runCommand("item replace entity @p hotbar.0 with dinosaurs:claw_scythe");
		server.runCommand("item replace entity @p hotbar.1 with dinosaurs:flying_saddle");
		server.runCommand("item replace entity @p hotbar.2 with dinosaurs:flying_saddle_ii");
		server.runCommand("item replace entity @p hotbar.3 with dinosaurs:flying_saddle_iii");
		server.runCommand("item replace entity @p hotbar.4 with dinosaurs:venom_sac 4");
		server.runCommand("item replace entity @p hotbar.5 with dinosaurs:therizinosaurus_claw 2");
		server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().setItem(6, ModItems.venomArrows(8)));
		server.runCommand("item replace entity @p hotbar.7 with dinosaurs:dilophosaurus_spawn_egg");
		server.runCommand("item replace entity @p hotbar.8 with dinosaurs:quetzalcoatlus_spawn_egg");
		context.runOnClient(mc -> mc.gui.setScreen(new InventoryScreen(mc.player)));
		context.waitForScreen(InventoryScreen.class);
		String[] names = {"claw_scythe", "flying_saddle", "flying_saddle_ii", "flying_saddle_iii", "venom_sac", "therizinosaurus_claw", "venom_arrow"};
		for (int i = 0; i < names.length; i++) {
			hover(context, 176, 166, 8 + i * 18 + 9, 142 + 9);
			shot(context, "tooltip-" + names[i]);
		}
		context.runOnClient(mc -> mc.gui.setScreen(null));
		context.waitTicks(5);
		server.runCommand("clear @p");

		recipe(context, server, "recipe-flying-saddle-iii", ModItems.FLYING_SADDLE_III, new ItemStack[]{
				ItemStack.EMPTY, RocketIngredient.rocket(3), ItemStack.EMPTY,
				RocketIngredient.rocket(3), new ItemStack(ModItems.FLYING_SADDLE_II), RocketIngredient.rocket(3),
				ItemStack.EMPTY, RocketIngredient.rocket(3), ItemStack.EMPTY});
		recipe(context, server, "recipe-flying-saddle-iii-rejects-duration-2", null, new ItemStack[]{
				ItemStack.EMPTY, RocketIngredient.rocket(3), ItemStack.EMPTY,
				RocketIngredient.rocket(2), new ItemStack(ModItems.FLYING_SADDLE_II), RocketIngredient.rocket(3),
				ItemStack.EMPTY, RocketIngredient.rocket(3), ItemStack.EMPTY});
		recipe(context, server, "recipe-claw-scythe", ModItems.CLAW_SCYTHE, new ItemStack[]{
				new ItemStack(ModItems.THERIZINOSAURUS_CLAW), new ItemStack(ModItems.THERIZINOSAURUS_CLAW), new ItemStack(Items.DIAMOND),
				ItemStack.EMPTY, new ItemStack(Items.STICK), ItemStack.EMPTY,
				ItemStack.EMPTY, new ItemStack(Items.STICK), ItemStack.EMPTY});
		recipe(context, server, "recipe-venom-arrows", Items.TIPPED_ARROW, new ItemStack[]{
				new ItemStack(Items.ARROW), new ItemStack(Items.ARROW), new ItemStack(Items.ARROW),
				new ItemStack(Items.ARROW), new ItemStack(ModItems.VENOM_SAC), new ItemStack(Items.ARROW),
				new ItemStack(Items.ARROW), new ItemStack(Items.ARROW), new ItemStack(Items.ARROW)});
		server.runCommand("setblock 0 201 2 minecraft:air");
		context.waitTicks(10);
	}

	private static void recipe(ClientGameTestContext context, TestServerContext server, String name, net.minecraft.world.item.Item expected, ItemStack[] grid) {
		server.runCommand("setblock 0 201 2 minecraft:crafting_table");
		server.runOnServer(s -> {
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			BlockPos pos = new BlockPos(0, 201, 2);
			player.openMenu(new SimpleMenuProvider((id, inv, p) -> new CraftingMenu(id, inv, ContainerLevelAccess.create(player.level(), pos)),
					Component.translatable("container.crafting")));
			for (int i = 0; i < 9; i++) {
				player.containerMenu.getSlot(1 + i).set(grid[i].copy());
			}
			player.containerMenu.broadcastChanges();
		});
		context.waitForScreen(CraftingScreen.class);
		context.waitTicks(5);
		boolean ok = context.computeOnClient(mc -> {
			ItemStack result = mc.player.containerMenu.getSlot(0).getItem();
			return expected == null ? result.isEmpty() : result.is(expected);
		});
		if (!ok) {
			throw new AssertionError(name + ": unexpected crafting result");
		}
		hover(context, 176, 166, 124 + 8, 35 + 8);
		shot(context, name);
		clearMenu(server, 10);
		context.runOnClient(mc -> mc.player.closeContainer()); // tells the server too, so it cannot close the guide book later
		context.waitTicks(5);
	}

	private static void book(ClientGameTestContext context, String lang) {
		context.runOnClient(mc -> mc.gui.setScreen(new GuideBookScreen()));
		context.waitForScreen(GuideBookScreen.class);
		context.waitTicks(5);
		for (String id : new String[]{"dilophosaurus", "pachycephalosaurus", "therizinosaurus", "quetzalcoatlus", "claw_scythe", "flying_saddle",
				"venom_sac", "therizinosaurus_claw"}) {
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
				screen.openDinoList();
			}
		});
		context.waitTicks(5);
		shot(context, "book-dinos-" + lang);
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
		context.runOnClient(mc -> {
			if (mc.gui.screen() instanceof GuideBookScreen screen) {
				screen.openSettings();
			}
		});
		context.waitTicks(5);
		shot(context, "book-settings-" + lang);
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
