package net.vsh33.dinosaurs.test;

import java.nio.file.Path;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

/**
 * Screenshots of the placeable T-Rex Skull: floor (several rotations), wall, powered jaw, held item and inventory.
 * Written to /workspace/dino-skull-place/.
 */
public class SkullPlacementScreenshotTest implements FabricClientGameTest {
	static final boolean ONLY = Boolean.getBoolean("dinosaurs.skullPlaceOnly");
	private static final Path OUT = Path.of(System.getProperty("dinosaurs.skullPlaceShots", "/workspace/dino-skull-place"));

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
			server.runCommand("forceload add -8 -8 8 8");
			server.runCommand("fill -6 200 -6 6 200 6 minecraft:grass_block");
			server.runCommand("fill -6 201 -6 6 206 6 minecraft:air");
			server.runCommand("gamemode creative @a");
			context.runOnClient(mc -> {
				mc.getWindow().setWindowed(1280, 720);
				mc.options.setCameraType(CameraType.FIRST_PERSON);
			});

			server.runCommand("setblock 0 201 3 dinosaurs:t_rex_skull[rotation=0]");
			server.runCommand("setblock 2 201 3 dinosaurs:t_rex_skull[rotation=4]");
			server.runCommand("setblock -2 201 3 dinosaurs:t_rex_skull[rotation=8]");
			server.runCommand("setblock 0 201 5 minecraft:stone");
			server.runCommand("setblock 0 202 5 minecraft:stone");
			server.runCommand("setblock 0 202 4 dinosaurs:t_rex_wall_skull[facing=north]");
			server.runCommand("setblock 3 201 5 dinosaurs:t_rex_skull[rotation=0,powered=true]");
			server.runCommand("setblock 3 202 5 minecraft:redstone_block");

			server.runCommand("tp @p 0.5 201 0.4 facing 0.5 201.6 3.5");
			context.waitTicks(40);
			context.getInput().pressKey(options -> options.keyToggleGui);
			shot(context, "floor-and-wall");

			server.runCommand("tp @p 0.5 201.2 2.2 facing 0.5 201.5 3.5");
			shot(context, "floor-close");

			server.runCommand("tp @p 0.5 202 2.4 facing 0.5 202.4 4.2");
			shot(context, "wall-close");

			server.runCommand("tp @p 3.5 201.2 3.2 facing 3.5 201.6 5.0");
			context.waitTicks(20);
			shot(context, "powered-jaw");

			server.runCommand("item replace entity @p weapon.mainhand with dinosaurs:t_rex_skull");
			server.runCommand("tp @p 0.5 201 0.5 0 10");
			shot(context, "held-item");

			server.runCommand("gamemode survival @a");
			server.runCommand("item replace entity @p hotbar.0 with dinosaurs:t_rex_skull");
			server.runCommand("item replace entity @p hotbar.1 with dinosaurs:t_rex_skull_helmet");
			context.runOnClient(mc -> mc.gui.setScreen(new InventoryScreen(mc.player)));
			context.waitForScreen(InventoryScreen.class);
			shot(context, "inventory");
			context.runOnClient(mc -> mc.gui.setScreen(null));
		}
	}
}
