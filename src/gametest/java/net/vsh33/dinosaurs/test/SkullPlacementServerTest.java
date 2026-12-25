package net.vsh33.dinosaurs.test;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.vsh33.dinosaurs.Dinosaurs;
import net.vsh33.dinosaurs.block.ModBlocks;
import net.vsh33.dinosaurs.block.TRexSkullBlock;
import net.vsh33.dinosaurs.block.TRexWallSkullBlock;
import net.vsh33.dinosaurs.item.ModItems;

/** 1.8.2: the T-Rex Skull keeps its item id and can be placed on the floor or a wall like a Dragon Head. */
public class SkullPlacementServerTest implements FabricGameTest {
	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void placedSkullModelsUseBlockAtlasTextures(GameTestHelper helper) throws Exception {
		for (String path : new String[] {
				"/assets/dinosaurs/models/block/t_rex_skull.json",
				"/assets/dinosaurs/models/block/t_rex_skull_head.json",
				"/assets/dinosaurs/models/block/t_rex_skull_jaw.json"}) {
			try (var in = Dinosaurs.class.getResourceAsStream(path)) {
				helper.assertTrue(in != null, "missing " + path);
				String json = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
				helper.assertTrue(!json.contains("dinosaurs:item/t_rex_skull"),
						path + " must not use item-atlas textures (block models would bake as the missing cube)");
				helper.assertTrue(json.contains("dinosaurs:block/t_rex_skull"), path + " must reference block-atlas textures");
			}
		}
		for (String tex : new String[] {"bone", "jaw", "dark", "tooth"}) {
			String path = "/assets/dinosaurs/textures/block/t_rex_skull_" + tex + ".png";
			try (var in = Dinosaurs.class.getResourceAsStream(path)) {
				helper.assertTrue(in != null, "missing block atlas texture " + path);
			}
		}
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void skullItemIdAndHelmetStayIntact(GameTestHelper helper) {
		helper.assertTrue(BuiltInRegistries.ITEM.getKey(ModItems.T_REX_SKULL).equals(Dinosaurs.id("t_rex_skull")),
				"item id must stay dinosaurs:t_rex_skull");
		helper.assertTrue(ModItems.T_REX_SKULL instanceof StandingAndWallBlockItem, "skull is a floor-and-wall block item");
		helper.assertTrue(ModBlocks.T_REX_SKULL.asItem() == ModItems.T_REX_SKULL, "floor block maps back to the skull item");
		helper.assertTrue(ModBlocks.T_REX_WALL_SKULL.asItem() == ModItems.T_REX_SKULL, "wall block maps back to the skull item");
		ItemStack skull = new ItemStack(ModItems.T_REX_SKULL);
		helper.assertTrue(skull.getMaxStackSize() == 16, "skull still stacks to 16");
		helper.assertTrue(!(ModItems.T_REX_SKULL instanceof net.minecraft.world.item.Equipable), "raw skull is not wearable; the helmet is");
		helper.assertTrue(skull.get(DataComponents.ATTRIBUTE_MODIFIERS) == null
						|| skull.get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().isEmpty(),
				"raw skull has no armor stats");
		ItemStack helmet = new ItemStack(ModItems.T_REX_SKULL_HELMET);
		helper.assertTrue(helmet.getItem() instanceof net.minecraft.world.item.Equipable e && e.getEquipmentSlot() == EquipmentSlot.HEAD,
				"helmet is still the head wearable");

		CraftingRecipe recipe = (CraftingRecipe) helper.getLevel().getRecipeManager()
				.byKey(Dinosaurs.id("t_rex_skull_helmet")).orElseThrow().value();
		CraftingInput input = CraftingInput.of(3, 1, List.of(
				new ItemStack(ModItems.T_REX_SKULL), new ItemStack(Items.LEATHER), new ItemStack(Items.NETHERITE_INGOT)));
		helper.assertTrue(recipe.matches(input, helper.getLevel()), "helmet recipe still accepts the skull");
		ItemStack out = recipe.assemble(input, helper.getLevel().registryAccess());
		helper.assertTrue(out.is(ModItems.T_REX_SKULL_HELMET), "helmet recipe still yields the helmet");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void placeFloorAndWallSkull(GameTestHelper helper) {
		helper.setBlock(new BlockPos(3, 1, 3), Blocks.STONE);
		helper.setBlock(new BlockPos(5, 1, 3), Blocks.STONE);
		helper.setBlock(new BlockPos(5, 2, 3), Blocks.STONE);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);

		ItemStack floorStack = new ItemStack(ModItems.T_REX_SKULL);
		player.setItemInHand(InteractionHand.MAIN_HAND, floorStack);
		// 1.21.1 GameTestHelper.placeAt clicks blockPos.relative(direction), so (3,0,3)+UP hits the stone at (3,1,3).
		helper.placeAt(player, floorStack, new BlockPos(3, 0, 3), Direction.UP);
		helper.assertBlockPresent(ModBlocks.T_REX_SKULL, new BlockPos(3, 2, 3));
		var floor = helper.getBlockState(new BlockPos(3, 2, 3));
		helper.assertTrue(floor.hasProperty(TRexSkullBlock.ROTATION), "floor skull has 16-direction rotation");
		VoxelShape floorShape = floor.getShape(helper.getLevel(), helper.absolutePos(new BlockPos(3, 2, 3)));
		helper.assertTrue(!floorShape.isEmpty(), "floor skull has an outline shape");

		ItemStack wallStack = new ItemStack(ModItems.T_REX_SKULL);
		player.setItemInHand(InteractionHand.MAIN_HAND, wallStack);
		helper.placeAt(player, wallStack, new BlockPos(5, 2, 4), Direction.NORTH);
		helper.assertBlockPresent(ModBlocks.T_REX_WALL_SKULL, new BlockPos(5, 2, 2));
		var wall = helper.getBlockState(new BlockPos(5, 2, 2));
		helper.assertTrue(wall.getValue(TRexWallSkullBlock.FACING) == Direction.NORTH, "wall skull faces out, got " + wall.getValue(TRexWallSkullBlock.FACING));
		VoxelShape wallShape = wall.getShape(helper.getLevel(), helper.absolutePos(new BlockPos(5, 2, 2)));
		helper.assertTrue(!wallShape.isEmpty(), "wall skull has an outline shape");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void breakSkullDropsItem(GameTestHelper helper) {
		helper.setBlock(new BlockPos(2, 1, 2), ModBlocks.T_REX_SKULL.defaultBlockState().setValue(TRexSkullBlock.ROTATION, 4));
		helper.getLevel().destroyBlock(helper.absolutePos(new BlockPos(2, 1, 2)), true);
		helper.assertItemEntityPresent(ModItems.T_REX_SKULL, new BlockPos(2, 1, 2), 2.0);

		helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
		helper.setBlock(new BlockPos(4, 2, 4), Blocks.STONE);
		helper.setBlock(new BlockPos(4, 2, 3), ModBlocks.T_REX_WALL_SKULL.defaultBlockState().setValue(TRexWallSkullBlock.FACING, Direction.NORTH));
		helper.getLevel().destroyBlock(helper.absolutePos(new BlockPos(4, 2, 3)), true);
		helper.assertItemEntityPresent(ModItems.T_REX_SKULL, new BlockPos(4, 2, 3), 2.0);
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void poweredSkullUpdates(GameTestHelper helper) {
		BlockPos pos = new BlockPos(3, 2, 3);
		helper.setBlock(pos.below(), Blocks.STONE);
		helper.setBlock(pos, ModBlocks.T_REX_SKULL);
		helper.assertTrue(!helper.getBlockState(pos).getValue(TRexSkullBlock.POWERED), "unpowered by default");
		helper.setBlock(pos.above(), Blocks.REDSTONE_BLOCK);
		helper.runAfterDelay(2, () -> {
			helper.assertTrue(helper.getBlockState(pos).getValue(TRexSkullBlock.POWERED), "redstone powers the skull");
			helper.succeed();
		});
	}
}
