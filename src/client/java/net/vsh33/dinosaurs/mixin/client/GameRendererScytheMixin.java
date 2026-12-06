package net.vsh33.dinosaurs.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.vsh33.dinosaurs.item.ClawScytheItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * 1.20.1 has no entity interaction range attribute: the client only targets entities within 3 blocks (squared: 9.0) in
 * survival. With the Claw Scythe in the main hand that limit becomes 4.25 blocks. The server accepts attacks up to 6 blocks.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererScytheMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@ModifyConstant(method = "pick", constant = @Constant(doubleValue = 9.0))
	private double dinosaurs$scytheReach(double original) {
		if (this.minecraft.player != null && this.minecraft.player.getMainHandItem().getItem() instanceof ClawScytheItem) {
			return ClawScytheItem.REACH * ClawScytheItem.REACH;
		}
		return original;
	}
}
