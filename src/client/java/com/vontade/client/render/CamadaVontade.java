package com.vontade.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import com.vontade.config.VontadeConfig;
import com.vontade.equipamento.Equipamento;

/**
 * Fase 1B: desenha o anel no dedo e a bateria orbitando o jogador.
 *
 * - Terceira pessoa e outros jogadores: esta camada roda junto com o modelo do jogador.
 *   Os dados vêm do Equipamento, que o Fabric já sincroniza com todos os clientes,
 *   então no multiplayer todo mundo vê o anel e a bateria dos outros.
 * - Primeira pessoa: o anel é desenhado no braço visível (mão vazia), via mixin no AvatarRenderer.
 *
 * Leve para PCs fracos: só reaproveita modelos de item (nada de entidades extras, nada por tick).
 */
public class CamadaVontade extends RenderLayer<AvatarRenderState, PlayerModel> {
	/** Luz máxima: a bateria brilha mesmo no escuro. */
	private static final int LUZ_TOTAL = 15728880;

	private final ItemModelResolver itemModelResolver;
	/** Reaproveitado a cada quadro na primeira pessoa. */
	private final ItemStackRenderState anelPrimeiraPessoa = new ItemStackRenderState();

	public CamadaVontade(RenderLayerParent<AvatarRenderState, PlayerModel> pai, ItemModelResolver itemModelResolver) {
		super(pai);
		this.itemModelResolver = itemModelResolver;
	}

	// ---------- Coleta de dados (uma vez por quadro, por jogador) ----------

	public void extrair(LivingEntity entidade, EstadoRenderVontade estado) {
		VontadeConfig config = VontadeConfig.get();
		Equipamento equipamento = Equipamento.de(entidade);

		atualizar(estado.vontade$anel(), config.mostrarAnelNoDedo ? equipamento.anel() : ItemStack.EMPTY,
				ItemDisplayContext.NONE, entidade);
		atualizar(estado.vontade$bateria(), config.mostrarBateriaOrbitando ? equipamento.bateria() : ItemStack.EMPTY,
				ItemDisplayContext.GROUND, entidade);
	}

	private void atualizar(ItemStackRenderState alvo, ItemStack stack, ItemDisplayContext contexto, LivingEntity dono) {
		if (stack.isEmpty()) {
			alvo.clear();
		} else {
			this.itemModelResolver.updateForLiving(alvo, stack, contexto, dono);
		}
	}

	// ---------- Desenho em terceira pessoa ----------

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector coletor, int luz, AvatarRenderState estado, float yRot, float xRot) {
		if (estado.isInvisible || !(estado instanceof EstadoRenderVontade dados)) {
			return;
		}

		PlayerModel modelo = this.getParentModel();

		ItemStackRenderState anel = dados.vontade$anel();
		if (!anel.isEmpty()) {
			poseStack.pushPose();
			modelo.root().translateAndRotate(poseStack);
			modelo.rightArm.translateAndRotate(poseStack);
			irParaODedo(poseStack);
			anel.submit(poseStack, coletor, luz, OverlayTexture.NO_OVERLAY, estado.outlineColor);
			poseStack.popPose();
		}

		ItemStackRenderState bateria = dados.vontade$bateria();
		if (!bateria.isEmpty()) {
			float t = estado.ageInTicks;
			boolean leve = VontadeConfig.get().modoLeve;
			// Uma volta a cada ~4,5 s; no modo leve não balança para cima e para baixo.
			float angulo = t * 4.0F * Mth.DEG_TO_RAD;
			float balanco = leve ? 0.0F : Mth.sin(t * 0.12F) * 0.08F;

			poseStack.pushPose();
			// No espaço do modelo o Y cresce para baixo e 0 fica na altura dos ombros.
			poseStack.translate(Mth.cos(angulo) * 0.9F, 0.25F + balanco, Mth.sin(angulo) * 0.9F);
			poseStack.scale(1.0F, -1.0F, -1.0F);
			poseStack.mulPose(Axis.YP.rotationDegrees(t * 6.0F));
			poseStack.scale(0.8F, 0.8F, 0.8F);
			bateria.submit(poseStack, coletor, LUZ_TOTAL, OverlayTexture.NO_OVERLAY, estado.outlineColor);
			poseStack.popPose();
		}
	}

	// ---------- Desenho em primeira pessoa ----------

	/** Chamado depois que o Minecraft desenha o braço direito na primeira pessoa (mão vazia). */
	public void submitPrimeiraPessoa(PoseStack poseStack, SubmitNodeCollector coletor, int luz, ModelPart braco, LocalPlayer jogador) {
		if (!VontadeConfig.get().mostrarAnelNoDedo) {
			return;
		}
		ItemStack anel = Equipamento.de(jogador).anel();
		if (anel.isEmpty()) {
			return;
		}

		this.itemModelResolver.updateForLiving(this.anelPrimeiraPessoa, anel, ItemDisplayContext.NONE, jogador);
		poseStack.pushPose();
		braco.translateAndRotate(poseStack);
		irParaODedo(poseStack);
		this.anelPrimeiraPessoa.submit(poseStack, coletor, luz, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	/**
	 * Do ombro (pivô do braço) até a base dos dedos.
	 * O braço tem 12 pixels; a mão termina em 10/16 de bloco abaixo do pivô.
	 */
	private static void irParaODedo(PoseStack poseStack) {
		poseStack.translate(-1.0F / 16.0F, 8.5F / 16.0F, 0.0F);
		poseStack.scale(1.0F, -1.0F, -1.0F);
	}
}
