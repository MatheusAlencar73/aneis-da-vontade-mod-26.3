package com.vontade.mixin.client;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.vontade.client.render.EstadoRenderVontade;

/** Guarda no estado de renderização do jogador os modelos do anel e da bateria. */
@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements EstadoRenderVontade {
	@Unique
	private final ItemStackRenderState vontade$anel = new ItemStackRenderState();
	@Unique
	private final ItemStackRenderState vontade$bateria = new ItemStackRenderState();

	@Override
	public ItemStackRenderState vontade$anel() {
		return this.vontade$anel;
	}

	@Override
	public ItemStackRenderState vontade$bateria() {
		return this.vontade$bateria;
	}
}
