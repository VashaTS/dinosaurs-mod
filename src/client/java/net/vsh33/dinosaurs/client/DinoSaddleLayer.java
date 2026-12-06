package net.vsh33.dinosaurs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

/** Draws the saddle (a transparent overlay texture on the same model): Triceratops saddle, Quetzalcoatlus Flying Saddle I-III. */
public class DinoSaddleLayer extends RenderLayer<DinoRenderState, DinoModel> {
	private final Identifier[] textures;

	public DinoSaddleLayer(RenderLayerParent<DinoRenderState, DinoModel> renderer, Identifier... textures) {
		super(renderer);
		this.textures = textures;
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, DinoRenderState state, float yRot, float xRot) {
		if (state.saddleTier > 0) {
			Identifier texture = this.textures[Math.min(state.saddleTier, this.textures.length) - 1];
			coloredCutoutModelCopyLayerRender(this.getParentModel(), texture, poseStack, submitNodeCollector, lightCoords, state, -1, 1);
		}
	}
}
