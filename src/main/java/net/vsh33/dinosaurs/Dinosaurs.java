package net.vsh33.dinosaurs;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import net.vsh33.dinosaurs.block.ModBlocks;
import net.vsh33.dinosaurs.config.DinoConfig;
import net.vsh33.dinosaurs.entity.ModEntities;
import net.vsh33.dinosaurs.item.ModItems;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Dinosaurs implements ModInitializer {
	public static final String MOD_ID = "dinosaurs";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModEntities.initialize();
		ModBlocks.initialize();
		ModItems.initialize();
		net.vsh33.dinosaurs.recipe.KeepComponentsShapedRecipe.register();
		net.vsh33.dinosaurs.recipe.RocketIngredient.register();
		net.vsh33.dinosaurs.recipe.VenomArrowRecipe.register();
		net.vsh33.dinosaurs.item.ClawScytheItem.register();
		DinoConfig.load();
		LOGGER.info("Dinosaurs loaded: {} species", ModEntities.ALL.size());
	}
}
