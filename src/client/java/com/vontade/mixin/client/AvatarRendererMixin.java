package com.vontade.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.vontade.client.render.CamadaVontade;
import com.vontade.client.render.PortadorDaCamada;

/** Primeira pessoa: desenha o anel no braço direito quando a mão está vazia. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin extends LivingEntityRenderer<Avatar, AvatarRenderState, PlayerModel> {
	public AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadow) {
		super(context, model, shadow);
	}

	@Inject(method = "renderHand", at = @At("TAIL"))
	private void vontade$anelNaMao(PoseStack poseStack, SubmitNodeCollector coletor, int luz, Identifier pele, ModelPart braco, boolean manga, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || braco != this.model.rightArm) {
			return;
		}
		CamadaVontade camada = ((PortadorDaCamada) this).vontade$camada();
		if (camada != null) {
			camada.submitPrimeiraPessoa(poseStack, coletor, luz, braco, mc.player);
		}
	}
}
