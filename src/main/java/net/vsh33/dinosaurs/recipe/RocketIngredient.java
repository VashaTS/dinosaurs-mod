package net.vsh33.dinosaurs.recipe;

import com.google.gson.JsonObject;
import java.util.List;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.vsh33.dinosaurs.Dinosaurs;

/**
 * Recipe ingredient (1.8.0) {@code {"fabric:type": "dinosaurs:firework_rocket", "flight_duration": N}}: a Firework Rocket
 * whose flight duration is at least N (explosions do not matter). Used by the Flying Saddle recipes.
 */
public record RocketIngredient(int minFlightDuration) implements CustomIngredient {
	public static final ResourceLocation ID = Dinosaurs.id("firework_rocket");
	public static final CustomIngredientSerializer<RocketIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
		@Override
		public ResourceLocation getIdentifier() {
			return ID;
		}

		@Override
		public RocketIngredient read(JsonObject json) {
			int n = GsonHelper.getAsInt(json, "flight_duration");
			if (n < 1 || n > 3) {
				throw new IllegalArgumentException("flight_duration must be 1-3, got " + n);
			}
			return new RocketIngredient(n);
		}

		@Override
		public void write(JsonObject json, RocketIngredient ingredient) {
			json.addProperty("flight_duration", ingredient.minFlightDuration());
		}

		@Override
		public RocketIngredient read(FriendlyByteBuf buf) {
			return new RocketIngredient(buf.readVarInt());
		}

		@Override
		public void write(FriendlyByteBuf buf, RocketIngredient ingredient) {
			buf.writeVarInt(ingredient.minFlightDuration());
		}
	};

	public static void register() {
		CustomIngredientSerializer.register(SERIALIZER);
	}

	/** Flight duration of a firework rocket stack (0 if it is not a rocket or has no fireworks data). */
	public static int flightDuration(ItemStack stack) {
		if (!stack.is(Items.FIREWORK_ROCKET)) {
			return 0;
		}
		CompoundTag fireworks = stack.getTagElement(FireworkRocketItem.TAG_FIREWORKS);
		return fireworks == null ? 0 : fireworks.getByte(FireworkRocketItem.TAG_FLIGHT);
	}

	/** A plain rocket with the given flight duration (guide book, tests). */
	public static ItemStack rocket(int flightDuration) {
		ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
		FireworkRocketItem.setDuration(stack, (byte) flightDuration);
		return stack;
	}

	@Override
	public boolean test(ItemStack stack) {
		return flightDuration(stack) >= this.minFlightDuration;
	}

	/** Shown in recipe viewers and the guide book: a rocket with exactly the minimum flight duration. */
	@Override
	public List<ItemStack> getMatchingStacks() {
		return List.of(rocket(this.minFlightDuration));
	}

	@Override
	public boolean requiresTesting() {
		return true;
	}

	@Override
	public CustomIngredientSerializer<?> getSerializer() {
		return SERIALIZER;
	}
}
