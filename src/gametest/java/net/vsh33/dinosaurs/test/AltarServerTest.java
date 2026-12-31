package net.vsh33.dinosaurs.test;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.vsh33.dinosaurs.Dinosaurs;
import net.vsh33.dinosaurs.block.ModBlocks;
import net.vsh33.dinosaurs.block.QuetzalcoatlusAltarBlock;
import net.vsh33.dinosaurs.block.QuetzalcoatlusAltarBlockEntity;
import net.vsh33.dinosaurs.entity.ModEntities;
import net.vsh33.dinosaurs.entity.Quetzalcoatlus;
import net.vsh33.dinosaurs.item.ModItems;

/** 1.9.0: Quetzalcoatlus Altar recipe, multiblock check, summon, cooldown and loot. */
public class AltarServerTest {
	@GameTest
	public void recipesAndDrops(GameTestHelper helper) {
		helper.assertTrue(helper.getLevel().recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, Dinosaurs.id("quetzalcoatlus_altar"))).isPresent(),
				"missing altar recipe");
		helper.assertTrue(helper.getLevel().recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, Dinosaurs.id("sky_offering"))).isPresent(),
				"missing sky offering recipe");
		CraftingRecipe altar = (CraftingRecipe) helper.getLevel().getServer().getRecipeManager()
				.byKey(ResourceKey.create(Registries.RECIPE, Dinosaurs.id("quetzalcoatlus_altar"))).orElseThrow().value();
		CraftingInput input = CraftingInput.of(3, 3, List.of(
				new ItemStack(ModItems.DINOSAUR_BONES), new ItemStack(Items.GOLD_INGOT), new ItemStack(ModItems.DINOSAUR_BONES),
				new ItemStack(ModItems.PARASAUROLOPHUS_CREST), new ItemStack(Items.BONE_BLOCK), new ItemStack(ModItems.PARASAUROLOPHUS_CREST),
				new ItemStack(ModItems.DINOSAUR_BONES), new ItemStack(Items.GOLD_BLOCK), new ItemStack(ModItems.DINOSAUR_BONES)));
		helper.assertTrue(altar.matches(input, helper.getLevel()), "altar recipe matches");
		helper.assertTrue(altar.assemble(input).is(ModItems.QUETZALCOATLUS_ALTAR), "altar recipe result");

		BlockPos pos = new BlockPos(2, 2, 2);
		helper.setBlock(pos, ModBlocks.QUETZALCOATLUS_ALTAR);
		helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
		helper.assertItemEntityPresent(ModItems.QUETZALCOATLUS_ALTAR, pos, 2.0);
		helper.succeed();
	}

	@GameTest
	public void incompleteAltarDoesNotSummon(GameTestHelper helper) {
		BlockPos core = new BlockPos(3, 2, 3);
		helper.setBlock(core, ModBlocks.QUETZALCOATLUS_ALTAR);
		helper.assertTrue(QuetzalcoatlusAltarBlock.structureProblem(helper.getLevel(), helper.absolutePos(core)) != null,
				"bare core is incomplete");
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack offering = new ItemStack(ModItems.SKY_OFFERING);
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, offering);
		((QuetzalcoatlusAltarBlock) ModBlocks.QUETZALCOATLUS_ALTAR).trySummon(offering, helper.getLevel(), helper.absolutePos(core), player);
		helper.assertTrue(helper.getEntities(ModEntities.QUETZALCOATLUS, core, 8.0).isEmpty(), "incomplete altar must not summon");
		helper.assertTrue(offering.getCount() == 1, "offering is not consumed");
		helper.succeed();
	}

	@GameTest
	public void completeAltarSummonsThenCoolsDown(GameTestHelper helper) {
		BlockPos core = new BlockPos(3, 2, 3);
		buildAltar(helper, core);
		for (int y = 3; y <= 6; y++) {
			helper.setBlock(new BlockPos(3, y, 3), Blocks.AIR);
		}
		helper.assertTrue(QuetzalcoatlusAltarBlock.structureProblem(helper.getLevel(), helper.absolutePos(core)) == null,
				"complete structure");
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.getAbilities().instabuild = false;
		ItemStack offering = new ItemStack(ModItems.SKY_OFFERING, 2);
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, offering);
		QuetzalcoatlusAltarBlock altarBlock = (QuetzalcoatlusAltarBlock) ModBlocks.QUETZALCOATLUS_ALTAR;
		altarBlock.trySummon(offering, helper.getLevel(), helper.absolutePos(core), player);
		List<Quetzalcoatlus> spawned = helper.getEntities(ModEntities.QUETZALCOATLUS, core, 8.0);
		helper.assertTrue(spawned.size() == 1, "one Quetzalcoatlus summoned, got " + spawned.size()
				+ " offering left=" + offering);
		helper.assertTrue(!spawned.getFirst().isTamed(), "summoned Quetzalcoatlus is untamed");
		helper.assertTrue(offering.getCount() == 1, "one offering consumed, left " + offering);

		altarBlock.trySummon(offering, helper.getLevel(), helper.absolutePos(core), player);
		helper.assertTrue(helper.getEntities(ModEntities.QUETZALCOATLUS, core, 8.0).size() == 1, "cooldown blocks a second summon");
		QuetzalcoatlusAltarBlockEntity altar = helper.getBlockEntity(core, QuetzalcoatlusAltarBlockEntity.class);
		helper.assertTrue(altar.isOnCooldown(helper.getLevel().getGameTime()), "altar is on cooldown");
		helper.succeed();
	}

	private static void buildAltar(GameTestHelper helper, BlockPos core) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				helper.setBlock(core.offset(dx, 0, dz), dx == 0 && dz == 0 ? ModBlocks.QUETZALCOATLUS_ALTAR : Blocks.BONE_BLOCK);
			}
		}
		for (int dx : new int[] {-1, 1}) {
			for (int dz : new int[] {-1, 1}) {
				helper.setBlock(core.offset(dx, 1, dz), Blocks.BONE_BLOCK);
			}
		}
	}
}
