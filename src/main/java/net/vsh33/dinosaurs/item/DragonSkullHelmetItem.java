package net.vsh33.dinosaurs.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Dragon Skull Helmet (1.7.3): the T-Rex Skull Helmet upgraded on the smithing table with the Dinosaur Upgrade template and
 * a Dragon Head. Worn the same way (its 3D item model on the head), one step stronger: 5 armor, 5 toughness, 0.3 knockback
 * resistance, 52 x 11 = 572 durability, enchantability 22. Repaired with a Netherite Ingot or a Triceratops Horn.
 */
public class DragonSkullHelmetItem extends TRexSkullHelmetItem {
	public static final int ARMOR = 5;
	public static final float TOUGHNESS = 5.0F;
	public static final float KNOCKBACK_RESISTANCE = 0.3F;
	public static final int ENCHANTABILITY = 22;

	public DragonSkullHelmetItem(Properties properties) {
		super(properties);
	}

	public static ItemAttributeModifiers createAttributes() {
		ResourceLocation id = ResourceLocation.withDefaultNamespace("armor.helmet");
		return ItemAttributeModifiers.builder()
				.add(Attributes.ARMOR, new AttributeModifier(id, ARMOR, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
				.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, TOUGHNESS, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
				.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, KNOCKBACK_RESISTANCE, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
				.build();
	}

	@Override
	public int getEnchantmentValue() {
		return ENCHANTABILITY;
	}

	@Override
	public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
		return repair.is(ModItems.REPAIRS_DRAGON_SKULL_HELMET);
	}
}
