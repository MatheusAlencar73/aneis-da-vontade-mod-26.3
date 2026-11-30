package com.vontade.client.render;

import net.minecraft.client.renderer.item.ItemStackRenderState;

/**
 * Dados extras guardados no "estado de renderização" de cada jogador
 * (o Minecraft copia o que vai desenhar para esse estado a cada quadro).
 *
 * A interface é colada no AvatarRenderState por um mixin.
 */
public interface EstadoRenderVontade {
	/** Modelo do anel no dedo (vazio = sem anel equipado). */
	ItemStackRenderState vontade$anel();

	/** Modelo da bateria orbitando (vazio = sem bateria equipada). */
	ItemStackRenderState vontade$bateria();
}
