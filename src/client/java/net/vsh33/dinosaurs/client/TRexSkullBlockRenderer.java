package net.vsh33.dinosaurs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.vsh33.dinosaurs.block.TRexSkullBlock;
import net.vsh33.dinosaurs.block.TRexSkullBlockEntity;
import net.vsh33.dinosaurs.block.TRexWallSkullBlock;

/**
 * Draws a placed T-Rex Skull with the same 3D cuboids and textures as the item / helmet.
 * Floor skulls rotate in 16 directions; wall skulls face out. Redstone opens the jaw.
 */
public class TRexSkullBlockRenderer implements BlockEntityRenderer<TRexSkullBlockEntity> {
	/** Helmet-sized cuboids scaled down so the trophy sits on one block, snout still readable. */
	private static final float SCALE = 0.62F;
	/** Model-space centre of the skull (item cuboids, 16 units = 1 block). */
	private static final float CENTER_X = 8.0F / 16.0F;
	private static final float MIN_Y = 1.0F / 16.0F;
	private static final float CENTER_Z = 2.75F / 16.0F;
	/** Jaw hinge: back of the mandible, in model space. */
	private static final float HINGE_Y = 4.6F / 16.0F;
	private static final float HINGE_Z = 2.6F / 16.0F;

	public TRexSkullBlockRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(TRexSkullBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource,
			int packedLight, int packedOverlay) {
		BakedModel head = Minecraft.getInstance().getModelManager().getModel(TRexSkullModels.HEAD);
		BakedModel jaw = Minecraft.getInstance().getModelManager().getModel(TRexSkullModels.JAW);
		BakedModel missing = Minecraft.getInstance().getModelManager().getMissingModel();
		if (head == null || jaw == null || head == missing || jaw == missing) {
			return;
		}

		boolean wall = blockEntity.getBlockState().getBlock() instanceof TRexWallSkullBlock;
		poseStack.pushPose();
		if (wall) {
			Direction facing = blockEntity.getBlockState().getValue(TRexWallSkullBlock.FACING);
			poseStack.translate(0.5F - facing.getStepX() * 0.22F, 0.18F, 0.5F - facing.getStepZ() * 0.22F);
			poseStack.mulPose(Axis.YP.rotationDegrees(-facing.getOpposite().toYRot()));
		} else {
			poseStack.translate(0.5F, 0.0F, 0.5F);
			poseStack.mulPose(Axis.YP.rotationDegrees(-RotationSegment.convertToDegrees(blockEntity.getBlockState().getValue(TRexSkullBlock.ROTATION))));
		}
		poseStack.scale(SCALE, SCALE, SCALE);
		poseStack.translate(-CENTER_X, -MIN_Y, -CENTER_Z);

		renderModel(head, poseStack, bufferSource, packedLight, packedOverlay);
		poseStack.pushPose();
		float open = jawOpen(blockEntity.getAnimation(partialTick));
		if (open != 0.0F) {
			poseStack.translate(CENTER_X, HINGE_Y, HINGE_Z);
			// Block models are not Y-flipped like entity skulls, so a negative pitch opens the jaw downward.
			poseStack.mulPose(Axis.XP.rotation(-open));
			poseStack.translate(-CENTER_X, -HINGE_Y, -HINGE_Z);
		}
		renderModel(jaw, poseStack, bufferSource, packedLight, packedOverlay);
		poseStack.popPose();
		poseStack.popPose();
	}

	private static void renderModel(BakedModel model, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		ModelBlockRenderer renderer = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
		VertexConsumer buffer = bufferSource.getBuffer(RenderType.cutout());
		renderer.renderModel(poseStack.last(), buffer, null, model, 1.0F, 1.0F, 1.0F, packedLight, packedOverlay);
	}

	/** Same chatter as the Dragon Head: closed at rest, opens while powered. */
	static float jawOpen(float animation) {
		if (animation == 0.0F) {
			return 0.0F;
		}
		return (float) (Math.sin(animation * Math.PI * 0.2F) + 1.0) * 0.2F;
	}

	@Override
	public boolean shouldRenderOffScreen(TRexSkullBlockEntity blockEntity) {
		return true;
	}
}
