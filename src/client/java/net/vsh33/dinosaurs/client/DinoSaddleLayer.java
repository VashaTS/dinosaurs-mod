package net.vsh33.dinosaurs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.vsh33.dinosaurs.entity.Triceratops;
import net.vsh33.dinosaurs.entity.Quetzalcoatlus;

/** Draws the saddle (a transparent overlay texture on the same model): Triceratops saddle, Quetzalcoatlus Flying Saddle I-III. */
public class DinoSaddleLayer extends RenderLayer<Mob, DinoModel> {
	private final ResourceLocation[] textures;

	public DinoSaddleLayer(RenderLayerParent<Mob, DinoModel> renderer, ResourceLocation... textures) {
		super(renderer);
		this.textures = textures;
	}

	@Override
	public void render(PoseStack poseStack, MultiBufferSource buffers, int light, Mob entity, float limbSwing, float limbSwingAmount,
			float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
		int tier = entity instanceof Triceratops t && t.isSaddled() ? 1 : entity instanceof Quetzalcoatlus q ? q.getSaddleTier() : 0;
		if (tier > 0 && !entity.isInvisible()) {
			ResourceLocation texture = this.textures[Math.min(tier, this.textures.length) - 1];
			renderColoredCutoutModel(this.getParentModel(), texture, poseStack, buffers, light, entity, 1.0F, 1.0F, 1.0F);
		}
	}
}
