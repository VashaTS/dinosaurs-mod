package net.vsh33.dinosaurs.block;

import java.util.function.Function;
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
	public static final Block T_REX_SKULL = register("t_rex_skull", TRexSkullBlock::new, skullProperties());
	public static final Block T_REX_WALL_SKULL = register("t_rex_wall_skull", TRexWallSkullBlock::new,
			skullProperties().dropsLike(T_REX_SKULL));
	public static final BlockEntityType<TRexSkullBlockEntity> T_REX_SKULL_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Dinosaurs.id("t_rex_skull"),
			BlockEntityType.Builder.of(TRexSkullBlockEntity::new, T_REX_SKULL, T_REX_WALL_SKULL).build(null));
	/** 1.9.0: core of the Quetzalcoatlus summoning altar. */
	public static final Block QUETZALCOATLUS_ALTAR = register("quetzalcoatlus_altar", QuetzalcoatlusAltarBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.SAND)
					.strength(2.5F, 6.0F)
					.requiresCorrectToolForDrops()
					.sound(SoundType.STONE));
	public static final BlockEntityType<QuetzalcoatlusAltarBlockEntity> QUETZALCOATLUS_ALTAR_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Dinosaurs.id("quetzalcoatlus_altar"),
			BlockEntityType.Builder.of(QuetzalcoatlusAltarBlockEntity::new, QUETZALCOATLUS_ALTAR).build(null));

	private static BlockBehaviour.Properties skullProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND)
				.strength(1.0F)
				.noOcclusion()
				.pushReaction(PushReaction.DESTROY)
				.sound(SoundType.BONE_BLOCK);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		return Registry.register(BuiltInRegistries.BLOCK, Dinosaurs.id(name), factory.apply(properties));
	}

	public static void initialize() {
		// Touching the class registers the blocks and the block entity type.
	}

	private ModBlocks() {
	}
}
