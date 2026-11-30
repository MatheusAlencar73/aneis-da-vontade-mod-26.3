package com.vontade.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.vontade.VontadeMod;
import com.vontade.client.gui.HudVontade;
import com.vontade.client.gui.RodaHabilidadesScreen;
import com.vontade.portador.EstadoPortador;
import com.vontade.rede.AcaoAnelPayload;
import com.vontade.rede.SelecionarHabilidadePayload;

/**
 * Lado do cliente: teclas do anel, HUD e roda de habilidades (Z).
 *
 * Todas as teclas ficam em Opções → Controles → Atalhos → "Anéis da Vontade".
 */
public class VontadeClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORIA = KeyMapping.Category.register(VontadeMod.id("aneis"));

	private static final KeyMapping PROXIMA = registrar("key.vontade.proxima", InputConstants.KEY_R);
	private static final KeyMapping ANTERIOR = registrar("key.vontade.anterior", InputConstants.KEY_G);
	private static final KeyMapping USAR = registrar("key.vontade.usar", InputConstants.KEY_V);
	private static final KeyMapping RECARREGAR = registrar("key.vontade.recarregar", InputConstants.KEY_B);
	private static final KeyMapping RODA = registrar("key.vontade.roda", InputConstants.KEY_Z);

	private static KeyMapping registrar(String nome, int tecla) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping(nome, InputConstants.Type.KEYBOARD, tecla, CATEGORIA));
	}

	@Override
	public void onInitializeClient() {
		HudVontade.register();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			LocalPlayer player = client.player;

			while (PROXIMA.consumeClick()) {
				if (player != null) {
					pedirHabilidade(player, +1);
				}
			}
			while (ANTERIOR.consumeClick()) {
				if (player != null) {
					pedirHabilidade(player, -1);
				}
			}
			while (USAR.consumeClick()) {
				if (player != null) {
					ClientPlayNetworking.send(new AcaoAnelPayload(AcaoAnelPayload.USAR));
				}
			}
			while (RODA.consumeClick()) {
				if (player != null && client.gui.screen() == null) {
					client.gui.setScreen(new RodaHabilidadesScreen(RODA));
				}
			}
			while (RECARREGAR.consumeClick()) {
				if (player != null) {
					ClientPlayNetworking.send(new AcaoAnelPayload(AcaoAnelPayload.RECARREGAR));
				}
			}
		});
	}

	/** O índice atual vem do estado sincronizado; o servidor confere nível e faixa. */
	private static void pedirHabilidade(LocalPlayer player, int passo) {
		int atual = EstadoPortador.de(player).habilidade();
		ClientPlayNetworking.send(new SelecionarHabilidadePayload(atual + passo, passo));
	}
}
