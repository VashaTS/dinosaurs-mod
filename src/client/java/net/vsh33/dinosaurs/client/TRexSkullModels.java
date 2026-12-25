package net.vsh33.dinosaurs.client;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.resources.ResourceLocation;
import net.vsh33.dinosaurs.Dinosaurs;

/**
 * Extra baked models of the placed T-Rex Skull (head and jaw), using the same cuboids as the item.
 * The JSON models must reference {@code dinosaurs:block/} textures: block models may only use the blocks atlas.
 */
public final class TRexSkullModels {
	public static final ResourceLocation HEAD = Dinosaurs.id("block/t_rex_skull_head");
	public static final ResourceLocation JAW = Dinosaurs.id("block/t_rex_skull_jaw");

	public static void register() {
		ModelLoadingPlugin.register(context -> context.addModels(HEAD, JAW));
	}

	private TRexSkullModels() {
	}
}
