package net.vsh33.dinosaurs.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DinoRenderState extends LivingEntityRenderState {
	public boolean flying;
	public float attackProgress;
	public boolean saddled;
	/** T. rex wearing a Dino Collar (1.7.0). */
	public boolean collared;
	/** Collared T. rex ordered to sit. */
	public boolean sitting;
	/** 1.8.0: saddle overlay to draw: 0 = none, 1 = Triceratops saddle / Flying Saddle I, 2-3 = Flying Saddle II-III. */
	public int saddleTier;
	/** 1.8.0: Dilophosaurus neck frill spread (0 = folded, 1 = fully spread). */
	public float frill;
	/** 1.8.0: Pachycephalosaurus charging (head lowered). */
	public boolean charging;
	/** 1.8.0: Quetzalcoatlus with a rider: neck stretched forward, out of the rider's view. */
	public boolean ridden;
}
