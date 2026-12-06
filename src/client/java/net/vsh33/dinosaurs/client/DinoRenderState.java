package net.vsh33.dinosaurs.client;

/** Per-frame animation state of a dinosaur (the 26.x LivingEntityRenderState fields this mod uses). */
public class DinoRenderState {
	public float walkAnimationPos;
	public float walkAnimationSpeed;
	public float ageInTicks;
	/** Head yaw relative to the body, degrees. */
	public float yRot;
	/** Head pitch, degrees. */
	public float xRot;
	public boolean flying;
	public float attackProgress;
	public boolean saddled;
	/** 1.8.0: saddle tier (Triceratops 1; Quetzalcoatlus Flying Saddle 1-3). */
	public int saddleTier;
	/** 1.8.0: Dilophosaurus frill spread (0 folded - 1 spread). */
	public float frill;
	/** 1.8.0: Pachycephalosaurus charging (head lowered). */
	public boolean charging;
	/** 1.8.0: Quetzalcoatlus with a rider: neck stretched forward, out of the rider's view. */
	public boolean ridden;
	/** T. rex wearing a Dino Collar (1.7.0). */
	public boolean collared;
	/** Collared T. rex ordered to sit. */
	public boolean sitting;
}
