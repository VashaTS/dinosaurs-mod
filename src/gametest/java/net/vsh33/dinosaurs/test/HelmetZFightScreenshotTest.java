package net.vsh33.dinosaurs.test;

import java.nio.file.Path;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.EquipmentSlot;
import net.vsh33.dinosaurs.item.ModItems;

/**
 * Close-ups of the T-Rex Skull Helmet and Dragon Skull Helmet to check for z-fighting on the sides:
 * first person (held), inventory, worn third-person side, and a large item_display of the same models.
 * Written to /workspace/dino-174/ (system property dinosaurs.helmetZfShots).
 */
public class HelmetZFightScreenshotTest implements FabricClientGameTest {
	static final boolean ONLY = Boolean.getBoolean("dinosaurs.helmetZfOnly");
	private static final Path OUT = Path.of(System.getProperty("dinosaurs.helmetZfShots", "/workspace/dino-174"));

	private static void shot(ClientGameTestContext context, String name) {
		context.waitTicks(10);
		context.runOnClient(mc -> {
			mc.gui.toastManager().clear();
			mc.gui.hud.getChat().clearMessages(false);
		});
		context.waitTicks(2);
		context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix().withSize(1280, 720).withDestinationDir(OUT));
	}

	private static void camera(ClientGameTestContext context, CameraType type) {
		context.runOnClient(mc -> mc.options.setCameraType(type));
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!ONLY) {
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
			server.runCommand("gamemode creative @a");
			context.runOnClient(mc -> mc.getWindow().setWindowed(1280, 720));
			context.waitTicks(20);
			context.getInput().pressKey(options -> options.keyToggleGui); // hide HUD for close-ups
			context.waitTicks(5);

			for (String id : new String[]{"t_rex_skull_helmet", "dragon_skull_helmet"}) {
				server.runCommand("kill @e[type=!player]");
				context.waitTicks(5);

				// Worn on an armor stand, close side profile (stand faces south; camera looks from the west).
				server.runCommand("summon minecraft:armor_stand 0.5 201 4.5 {ShowArms:1b,NoGravity:1b,Silent:1b,equipment:{head:{id:\"dinosaurs:" + id + "\",count:1}},Rotation:[0f,0f]}");
				server.runCommand("tp @p -1.15 202.15 4.5 facing 0.5 202.55 4.5");
				context.waitTicks(20);
				shot(context, id + "-worn-stand-side");

				// Slightly three-quarter so both the cheek and the snout side are visible.
				server.runCommand("tp @p -0.9 202.35 3.2 facing 0.5 202.5 4.5");
				context.waitTicks(10);
				shot(context, id + "-worn-stand-three-quarter");

				server.runCommand("kill @e[type=!player]");

				// Player wearing it, third person from the side, close.
				server.runCommand("item replace entity @p armor.head with dinosaurs:" + id);
				server.runCommand("item replace entity @p weapon.mainhand with minecraft:air");
				camera(context, CameraType.THIRD_PERSON_BACK);
				server.runCommand("tp @p 0.5 201 0.5 90 8");
				context.waitTicks(15);
				shot(context, id + "-worn-player-side");
				server.runCommand("item replace entity @p armor.head with minecraft:air");

				// First person, holding in the right hand (this is where the z-fighting is most visible).
				camera(context, CameraType.FIRST_PERSON);
				server.runCommand("item replace entity @p weapon.mainhand with dinosaurs:" + id);
				server.runCommand("tp @p 0.5 201 0.5 0 8");
				context.waitTicks(15);
				shot(context, id + "-first-person-hand");
				// Same, with the HUD so the hotbar icon is in the shot too.
				context.getInput().pressKey(options -> options.keyToggleGui);
				context.waitTicks(5);
				shot(context, id + "-first-person-hand-hud");
				context.getInput().pressKey(options -> options.keyToggleGui);
				context.waitTicks(2);

				// Large item_display of the held/head model, camera on the side.
				server.runCommand("item replace entity @p weapon.mainhand with minecraft:air");
				server.runCommand("summon minecraft:item_display 0.5 202.4 4.5 {item_display:\"head\",item:{id:\"dinosaurs:" + id + "\",count:1},transformation:{translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[2.2f,2.2f,2.2f]}}");
				server.runCommand("tp @p -2.4 202.5 4.5 facing 0.5 202.5 4.5");
				context.waitTicks(15);
				shot(context, id + "-display-head-side");
				server.runCommand("kill @e[type=minecraft:item_display]");
				server.runCommand("summon minecraft:item_display 0.5 202.4 4.5 {item_display:\"firstperson_righthand\",item:{id:\"dinosaurs:" + id + "\",count:1},transformation:{translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[4f,4f,4f]}}");
				server.runCommand("tp @p -1.8 202.5 4.5 facing 0.5 202.5 4.5");
				context.waitTicks(15);
				shot(context, id + "-display-hand-side");
				server.runCommand("kill @e[type=minecraft:item_display]");
			}

			context.getInput().pressKey(options -> options.keyToggleGui); // show HUD for the inventory shots
			camera(context, CameraType.FIRST_PERSON);
			context.waitTicks(2);

			// Inventory: both helmets in the hotbar, player preview wearing the T-Rex skull helmet, then the dragon one.
			server.runCommand("gamemode survival @a");
			server.runCommand("item replace entity @p armor.head with dinosaurs:t_rex_skull_helmet");
			server.runCommand("item replace entity @p weapon.mainhand with dinosaurs:t_rex_skull_helmet");
			server.runCommand("item replace entity @p hotbar.1 with dinosaurs:dragon_skull_helmet");
			context.runOnClient(mc -> mc.gui.setScreen(new InventoryScreen(mc.player)));
			context.waitForScreen(InventoryScreen.class);
			shot(context, "inventory-trex-worn");
			context.runOnClient(mc -> mc.gui.setScreen(null));
			server.runCommand("item replace entity @p armor.head with dinosaurs:dragon_skull_helmet");
			server.runCommand("item replace entity @p weapon.mainhand with dinosaurs:dragon_skull_helmet");
			context.waitTicks(5);
			context.runOnClient(mc -> mc.gui.setScreen(new InventoryScreen(mc.player)));
			context.waitForScreen(InventoryScreen.class);
			shot(context, "inventory-dragon-worn");
			context.runOnClient(mc -> mc.gui.setScreen(null));
			context.waitTicks(5);

			boolean dragonOn = context.computeOnClient(mc -> mc.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.DRAGON_SKULL_HELMET));
			if (!dragonOn) {
				throw new AssertionError("player should wear the dragon skull helmet");
			}
		}
	}
}
