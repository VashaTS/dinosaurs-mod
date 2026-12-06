package net.vsh33.dinosaurs.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.vsh33.dinosaurs.Dinosaurs;

/**
 * Recipe ingredient (1.8.0) {@code {"fabric:type": "dinosaurs:firework_rocket", "flight_duration": N}}: a Firework Rocket
 * whose flight duration is at least N (explosions do not matter). Used by the Flying Saddle recipes.
 */
public record RocketIngredient(int minFlightDuration) implements CustomIngredient {
	public static final Identifier ID = Dinosaurs.id("firework_rocket");
	private static final MapCodec<RocketIngredient> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Codec.intRange(1, 3).fieldOf("flight_duration").forGetter(RocketIngredient::minFlightDuration)).apply(i, RocketIngredient::new));
	private static final StreamCodec<RegistryFriendlyByteBuf, RocketIngredient> STREAM_CODEC =
			ByteBufCodecs.VAR_INT.map(RocketIngredient::new, RocketIngredient::minFlightDuration).cast();
	public static final CustomIngredientSerializer<RocketIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
		@Override
		public Identifier getIdentifier() {
			return ID;
		}

		@Override
		public MapCodec<RocketIngredient> getCodec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, RocketIngredient> getStreamCodec() {
			return STREAM_CODEC;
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
		Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
		return fireworks == null ? 0 : fireworks.flightDuration();
	}

	/** A plain rocket with the given flight duration (guide book, tests). */
	public static ItemStack rocket(int flightDuration) {
		ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
		stack.set(DataComponents.FIREWORKS, new Fireworks(flightDuration, List.of()));
		return stack;
	}

	@Override
	public boolean test(ItemStack stack) {
		return flightDuration(stack) >= this.minFlightDuration;
	}

	@Override
	public Stream<Holder<Item>> items() {
		return Stream.of(Items.FIREWORK_ROCKET.builtInRegistryHolder());
	}

	@Override
	public boolean requiresTesting() {
		return true;
	}

	@Override
	public SlotDisplay display() {
		return new SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(rocket(this.minFlightDuration)));
	}

	@Override
	public CustomIngredientSerializer<?> getSerializer() {
		return SERIALIZER;
	}
}
