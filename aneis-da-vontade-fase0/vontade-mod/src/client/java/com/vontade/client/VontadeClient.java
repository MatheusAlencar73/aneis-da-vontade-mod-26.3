package com.vontade.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.vontade.VontadeMod;
import com.vontade.portador.EstadoPortador;
import com.vontade.rede.SelecionarHabilidadePayload;

/**
 * Lado do cliente. Na Fase 0 cuida só das teclas; nas próximas fases recebe
 * a renderização do anel e da lanterna, a aura, a HUD e a roda de habilidades.
 *
 * As teclas aparecem em Opções → Controles → Atalhos, na categoria "Anéis da Vontade",
 * e podem ser trocadas pelo jogador.
 */
public class VontadeClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORIA = KeyMapping.Category.register(VontadeMod.id("aneis"));

	private static final KeyMapping PROXIMA = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.vontade.proxima", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, CATEGORIA));

	private static final KeyMapping ANTERIOR = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.vontade.anterior", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, CATEGORIA));

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			LocalPlayer player = client.player;

			while (PROXIMA.consumeClick()) {
				if (player != null) {
					pedir(player, +1);
				}
			}
			while (ANTERIOR.consumeClick()) {
				if (player != null) {
					pedir(player, -1);
				}
			}
		});
	}

	/** O índice atual vem do estado sincronizado pelo servidor; o servidor confere o pedido. */
	private static void pedir(LocalPlayer player, int passo) {
		int atual = EstadoPortador.de(player).habilidade();
		ClientPlayNetworking.send(new SelecionarHabilidadePayload(atual + passo));
	}
}
