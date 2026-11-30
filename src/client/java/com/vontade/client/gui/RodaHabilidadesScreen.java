package com.vontade.client.gui;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.vontade.VontadeMod;
import com.vontade.habilidade.Habilidade;
import com.vontade.habilidade.Habilidades;
import com.vontade.portador.EstadoPortador;
import com.vontade.portador.Niveis;
import com.vontade.rede.SelecionarHabilidadePayload;

/**
 * Roda de habilidades.
 *
 * Dois jeitos de usar:
 *  - Segurar: aperte e segure a tecla (Z), aponte o mouse para a habilidade e solte.
 *  - Clicar: toque a tecla, aponte e clique. Esc fecha sem mudar nada.
 *
 * O jogo não pausa. Habilidades bloqueadas aparecem escurecidas com o nível necessário.
 * Quem confere nível e faixa é o servidor; a roda só pede.
 */
public class RodaHabilidadesScreen extends Screen {
	private static final Identifier FUNDO = VontadeMod.id("roda/fundo");
	private static final Identifier DESTAQUE = VontadeMod.id("roda/destaque");
	private static final int RAIO = 62;
	private static final int ICONE = 24;
	private static final int ZONA_MORTA = 20;

	private final KeyMapping tecla;
	private int apontada = -1;

	public RodaHabilidadesScreen(KeyMapping tecla) {
		super(Component.translatable("screen.vontade.roda"));
		this.tecla = tecla;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/** Sem desfoque: só escurece um pouco o mundo. */
	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float parcial) {
		g.fill(0, 0, this.width, this.height, 0x50000000);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float parcial) {
		super.extractRenderState(g, mouseX, mouseY, parcial);
		LocalPlayer jogador = this.minecraft.player;
		if (jogador == null) {
			return;
		}

		int cx = this.width / 2;
		int cy = this.height / 2;
		this.apontada = indiceNaPosicao(mouseX, mouseY);

		EstadoPortador estado = EstadoPortador.de(jogador);
		int nivel = estado.nivel();
		List<Habilidade> todas = Habilidades.todas();
		int total = todas.size();
		int atual = Math.floorMod(estado.habilidade(), total);

		g.blitSprite(RenderPipelines.GUI_TEXTURED, FUNDO, cx - 88, cy - 88, 176, 176);

		for (int i = 0; i < total; i++) {
			Habilidade h = todas.get(i);
			double angulo = Math.toRadians(-90.0 + i * 360.0 / total);
			int x = cx + (int) Math.round(Math.cos(angulo) * RAIO) - ICONE / 2;
			int y = cy + (int) Math.round(Math.sin(angulo) * RAIO) - ICONE / 2;
			boolean liberada = InfoHabilidade.liberada(jogador, h, nivel);

			if (i == this.apontada) {
				g.blitSprite(RenderPipelines.GUI_TEXTURED, DESTAQUE, x - 8, y - 8, ICONE + 16, ICONE + 16);
			}
			g.blitSprite(RenderPipelines.GUI_TEXTURED, InfoHabilidade.icone(h), x, y, ICONE, ICONE);
			if (!liberada) {
				g.fill(x, y, x + ICONE, y + ICONE, 0xB0000000);
				g.centeredText(this.font, Component.translatable("hud.vontade.nivel", h.nivelMinimo()),
						x + ICONE / 2, y + ICONE / 2 - 4, 0xFFFFB347);
			}
			if (i == atual) {
				g.outline(x - 2, y - 2, ICONE + 4, ICONE + 4, 0xFF7DFF9A);
			}
		}

		// Centro: detalhes da habilidade apontada (ou da atual)
		Habilidade foco = todas.get(this.apontada >= 0 ? this.apontada : atual);
		g.centeredText(this.font, foco.nome(), cx, cy - 13, 0xFFFFFFFF);
		if (InfoHabilidade.liberada(jogador, foco, nivel)) {
			g.centeredText(this.font, Component.translatable("roda.vontade.custo", InfoHabilidade.custo(foco, nivel)), cx, cy - 2, 0xFFB8FFC8);
			g.centeredText(this.font, Component.translatable("roda.vontade.recarga", InfoHabilidade.recargaSegundos(foco)), cx, cy + 9, 0xFFB8FFC8);
		} else {
			g.centeredText(this.font, Component.translatable("roda.vontade.requer", foco.nivelMinimo()), cx, cy + 3, 0xFFFFB347);
		}

		// Rodapé: nível e XP
		int xp = estado.xp() / 10;
		Component linhaNivel = nivel >= Niveis.NIVEL_MAXIMO
				? Component.translatable("roda.vontade.nivel_max", nivel)
				: Component.translatable("roda.vontade.nivel", nivel, xp, Niveis.xpParaNivel(nivel + 1));
		g.centeredText(this.font, linhaNivel, cx, cy + 96, 0xFFFFFFFF);
		g.centeredText(this.font, Component.translatable("roda.vontade.dica").withStyle(ChatFormatting.GRAY), cx, cy + 108, 0xFFAAAAAA);
	}

	/** Qual habilidade está na direção do mouse (-1 = no centro, nenhuma). */
	private int indiceNaPosicao(double mouseX, double mouseY) {
		double dx = mouseX - this.width / 2.0;
		double dy = mouseY - this.height / 2.0;
		if (dx * dx + dy * dy < ZONA_MORTA * ZONA_MORTA) {
			return -1;
		}
		int total = Habilidades.quantidade();
		double graus = Math.toDegrees(Math.atan2(dy, dx)) + 90.0;
		return Math.floorMod((int) Math.round(graus / (360.0 / total)), total);
	}

	private void escolher(int indice) {
		LocalPlayer jogador = this.minecraft.player;
		if (jogador == null) {
			return;
		}
		Habilidade h = Habilidades.porIndice(indice);
		if (!InfoHabilidade.liberada(jogador, h, EstadoPortador.de(jogador).nivel())) {
			jogador.playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6F, 0.6F);
			return;
		}
		ClientPlayNetworking.send(new SelecionarHabilidadePayload(indice, 1));
		this.onClose();
	}

	/** Soltou a tecla da roda apontando para uma habilidade: escolhe. No centro: a roda fica aberta (modo clique). */
	@Override
	public boolean keyReleased(KeyEvent evento) {
		if (this.tecla.matches(evento)) {
			if (this.apontada >= 0) {
				this.escolher(this.apontada);
			}
			return true;
		}
		return super.keyReleased(evento);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent evento, boolean duploClique) {
		if (this.apontada >= 0) {
			this.escolher(this.apontada);
			return true;
		}
		return super.mouseClicked(evento, duploClique);
	}
}
