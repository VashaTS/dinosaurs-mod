package net.vsh33.dinosaurs.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.vsh33.dinosaurs.Dinosaurs;
import net.vsh33.dinosaurs.item.ModItems;

/**
 * 1.20.1 only: recipe type {@code dinosaurs:venom_arrow}, a normal shaped recipe whose result is replaced by
 * {@link ModItems#venomArrows} (8 tipped arrows with Poison + Blindness). Vanilla recipe JSON results cannot carry NBT in
 * 1.20.1. The loaded recipe is a plain {@code minecraft:crafting_shaped}, so it syncs and shows in the recipe book normally.
 */
public final class VenomArrowRecipe {
	public static final RecipeSerializer<ShapedRecipe> SERIALIZER = new RecipeSerializer<>() {
		@Override
		public ShapedRecipe fromJson(ResourceLocation id, JsonObject json) {
			ShapedRecipe shaped = RecipeSerializer.SHAPED_RECIPE.fromJson(id, json);
			return new ShapedRecipe(id, shaped.getGroup(), shaped.category(), shaped.getWidth(), shaped.getHeight(), shaped.getIngredients(),
					ModItems.venomArrows(8), true);
		}

		@Override
		public ShapedRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
			return RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, buf);
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, ShapedRecipe recipe) {
			RecipeSerializer.SHAPED_RECIPE.toNetwork(buf, recipe);
		}
	};

	private VenomArrowRecipe() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Dinosaurs.id("venom_arrow"), SERIALIZER);
	}
}
