package net.vsh33.dinosaurs.client;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.vsh33.dinosaurs.Dinosaurs;

/**
 * Extra baked models of the placed T-Rex Skull (head and jaw), using the same cuboids as the item.
 * The JSON models must reference {@code dinosaurs:block/} textures: block models may only use the blocks atlas.
 */
public final class TRexSkullModels {
	public static final ExtraModelKey<BlockStateModel> HEAD = ExtraModelKey.create(() -> "dinosaurs:t_rex_skull_head");
	public static final ExtraModelKey<BlockStateModel> JAW = ExtraModelKey.create(() -> "dinosaurs:t_rex_skull_jaw");

	public static void register() {
		ModelLoadingPlugin.register(context -> {
			context.addModel(HEAD, SimpleUnbakedExtraModel.blockStateModel(Dinosaurs.id("block/t_rex_skull_head")));
			context.addModel(JAW, SimpleUnbakedExtraModel.blockStateModel(Dinosaurs.id("block/t_rex_skull_jaw")));
		});
	}

	private TRexSkullModels() {
	}
}
