package net.vsh33.dinosaurs.block;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.vsh33.dinosaurs.Dinosaurs;

/**
 * Placeable T-Rex Skull (1.8.2): a floor block with 16-direction rotation and a wall block facing out,
 * like the vanilla Dragon Head. The item id stays {@code dinosaurs:t_rex_skull}.
 */
public final class ModBlocks {
	public static final Block T_REX_SKULL = register("t_rex_skull", new TRexSkullBlock(skullProperties()));
	public static final Block T_REX_WALL_SKULL = register("t_rex_wall_skull",
			new TRexWallSkullBlock(skullProperties().dropsLike(T_REX_SKULL)));
	public static final BlockEntityType<TRexSkullBlockEntity> T_REX_SKULL_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Dinosaurs.id("t_rex_skull"),
			FabricBlockEntityTypeBuilder.create(TRexSkullBlockEntity::new, T_REX_SKULL, T_REX_WALL_SKULL).build());
	/** 1.9.0: core of the Quetzalcoatlus summoning altar. */
	public static final Block QUETZALCOATLUS_ALTAR = register("quetzalcoatlus_altar",
			new QuetzalcoatlusAltarBlock(BlockBehaviour.Properties.of()
					.mapColor(MapColor.SAND)
					.strength(2.5F, 6.0F)
					.requiresCorrectToolForDrops()
					.sound(SoundType.STONE)));
	public static final BlockEntityType<QuetzalcoatlusAltarBlockEntity> QUETZALCOATLUS_ALTAR_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Dinosaurs.id("quetzalcoatlus_altar"),
			FabricBlockEntityTypeBuilder.create(QuetzalcoatlusAltarBlockEntity::new, QUETZALCOATLUS_ALTAR).build());

	private static BlockBehaviour.Properties skullProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND)
				.strength(1.0F)
				.noOcclusion()
				.pushReaction(PushReaction.DESTROY)
				.sound(SoundType.BONE_BLOCK);
	}

	private static Block register(String name, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, Dinosaurs.id(name), block);
	}

	public static void initialize() {
		// Touching the class registers the blocks and the block entity type.
	}

	private ModBlocks() {
	}
}
