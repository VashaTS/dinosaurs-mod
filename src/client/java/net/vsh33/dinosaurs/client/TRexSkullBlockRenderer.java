package net.vsh33.dinosaurs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import net.vsh33.dinosaurs.block.TRexSkullBlock;
import net.vsh33.dinosaurs.block.TRexSkullBlockEntity;
import net.vsh33.dinosaurs.block.TRexWallSkullBlock;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.jspecify.annotations.Nullable;

/**
 * Draws a placed T-Rex Skull with the same 3D cuboids and textures as the item / helmet.
 * Floor skulls rotate in 16 directions; wall skulls face out. Redstone opens the jaw.
 */
public class TRexSkullBlockRenderer implements BlockEntityRenderer<TRexSkullBlockEntity, TRexSkullBlockRenderer.State> {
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
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(TRexSkullBlockEntity blockEntity, State state, float partialTicks, Vec3 cameraPosition,
			ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.animation = blockEntity.getAnimation(partialTicks);
		var blockState = blockEntity.getBlockState();
		if (blockState.getBlock() instanceof TRexWallSkullBlock) {
			state.wall = true;
			state.facing = blockState.getValue(TRexWallSkullBlock.FACING);
			state.rotation = 0;
		} else {
			state.wall = false;
			state.facing = Direction.NORTH;
			state.rotation = blockState.getValue(TRexSkullBlock.ROTATION);
		}
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		FabricModelManager models = (FabricModelManager) Minecraft.getInstance().getModelManager();
		BlockStateModel head = models.getModel(TRexSkullModels.HEAD);
		BlockStateModel jaw = models.getModel(TRexSkullModels.JAW);
		if (head == null || jaw == null) {
			return;
		}

		poseStack.pushPose();
		if (state.wall) {
			Direction facing = state.facing;
			poseStack.translate(0.5F - facing.getStepX() * 0.22F, 0.18F, 0.5F - facing.getStepZ() * 0.22F);
			poseStack.rotateDegrees(Axis.YP, -facing.getOpposite().toYRot());
		} else {
			poseStack.translate(0.5F, 0.0F, 0.5F);
			poseStack.rotateDegrees(Axis.YP, -RotationSegment.convertToDegrees(state.rotation));
		}
		poseStack.scale(SCALE, SCALE, SCALE);
		poseStack.translate(-CENTER_X, -MIN_Y, -CENTER_Z);

		submitModel(head, poseStack, collector, state);
		poseStack.pushPose();
		float open = jawOpen(state.animation);
		if (open != 0.0F) {
			poseStack.translate(CENTER_X, HINGE_Y, HINGE_Z);
			// Block-model +Y is up, so a negative X pitch opens the jaw downward. The Dragon Head uses
			// the same angle on an entity ModelPart, whose Y axis is flipped.
			poseStack.rotate(Axis.XP, -open);
			poseStack.translate(-CENTER_X, -HINGE_Y, -HINGE_Z);
		}
		submitModel(jaw, poseStack, collector, state);
		poseStack.popPose();
		poseStack.popPose();
	}

	private static void submitModel(BlockStateModel model, PoseStack poseStack, SubmitNodeCollector collector, State state) {
		List<BlockStateModelPart> parts = new ArrayList<>();
		model.collectParts(RandomSource.create(42L), parts);
		collector.submitBlockModel(poseStack, Sheets.cutoutBlockItemSheet(), parts, new int[0], state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
	}

	/** Same chatter as the Dragon Head: closed at rest, opens while powered. */
	static float jawOpen(float animation) {
		if (animation == 0.0F) {
			return 0.0F;
		}
		return (float) (Math.sin(animation * Math.PI * 0.2F) + 1.0) * 0.2F;
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	public static class State extends BlockEntityRenderState {
		public float animation;
		public boolean wall;
		public Direction facing = Direction.NORTH;
		public int rotation;
	}
}
