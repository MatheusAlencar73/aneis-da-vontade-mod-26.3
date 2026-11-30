package com.vontade.mixin.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.vontade.client.render.CamadaVontade;
import com.vontade.client.render.EstadoRenderVontade;
import com.vontade.client.render.PortadorDaCamada;

/**
 * Coloca a CamadaVontade nos renderizadores de jogador (AvatarRenderer)
 * e copia o equipamento para o estado de renderização a cada quadro.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin implements PortadorDaCamada {
	@Unique
	private CamadaVontade vontade$camada;

	@Shadow
	protected abstract boolean addLayer(RenderLayer<?, ?> layer);

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Inject(method = "<init>", at = @At("RETURN"))
	private void vontade$criarCamada(EntityRendererProvider.Context ctx, EntityModel<?> model, float shadowRadius, CallbackInfo ci) {
		if ((Object) this instanceof AvatarRenderer) {
			this.vontade$camada = new CamadaVontade((RenderLayerParent) (Object) this, ctx.getItemModelResolver());
			this.addLayer(this.vontade$camada);
		}
	}

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
	private void vontade$extrair(LivingEntity entidade, LivingEntityRenderState estado, float parcial, CallbackInfo ci) {
		if (this.vontade$camada != null && estado instanceof EstadoRenderVontade dados) {
			this.vontade$camada.extrair(entidade, dados);
		}
	}

	@Override
	public CamadaVontade vontade$camada() {
		return this.vontade$camada;
	}
}
