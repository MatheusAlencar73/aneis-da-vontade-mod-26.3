package com.vontade.client.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import com.vontade.VontadeMod;
import com.vontade.config.VontadeConfig;
import com.vontade.equipamento.Equipamento;
import com.vontade.habilidade.Habilidade;
import com.vontade.habilidade.Habilidades;
import com.vontade.item.BateriaItem;
import com.vontade.portador.EstadoPortador;
import com.vontade.power.EnergiaAnel;

/**
 * HUD compacta do anel (só aparece com um anel equipado ou na mão):
 *
 *  [ícone] Nome da habilidade        Nv 3
 *          [======== energia ========]
 *          780 / 1100
 *     [b]  [==== bateria ====]
 *  [------------- XP -----------------]
 *
 * Tudo com fill/sprites simples: custa quase nada por quadro.
 * O canto da tela é escolhido em config/vontade.json ("hudCanto").
 */
public final class HudVontade {
	private static final Identifier ICONE_BATERIA = VontadeMod.id("hud/bateria");
	private static final int LARGURA = 112;
	private static final int ALTURA = 46;

	private HudVontade() {
	}

	public static void register() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, VontadeMod.id("hud"), HudVontade::extrair);
	}

	private static void extrair(GuiGraphicsExtractor g, DeltaTracker tempo) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer jogador = mc.player;
		VontadeConfig config = VontadeConfig.get();
		if (jogador == null || !config.hudAtivo || jogador.isSpectator() || mc.gui.hud.isHidden()) {
			return;
		}

		Equipamento equipamento = Equipamento.de(jogador);
		ItemStack anel = equipamento.anel();
		if (!EnergiaAnel.isAnel(anel)) {
			anel = EnergiaAnel.isAnel(jogador.getMainHandItem()) ? jogador.getMainHandItem() : jogador.getOffhandItem();
		}
		if (!EnergiaAnel.isAnel(anel)) {
			return;
		}

		Font fonte = mc.font;
		EstadoPortador estado = EstadoPortador.de(jogador);
		Habilidade habilidade = Habilidades.porIndice(estado.habilidade());
		int nivel = estado.nivel();

		String canto = config.hudCanto;
		int x = canto.endsWith("direito") ? g.guiWidth() - LARGURA - 4 : 4;
		int y = canto.startsWith("inferior") ? g.guiHeight() - ALTURA - 4 : 4;

		// Fundo
		g.fill(x, y, x + LARGURA, y + ALTURA, 0x80000000);
		g.outline(x, y, LARGURA, ALTURA, 0xFF2E7D45);

		// Ícone da habilidade + recarga (escurece de cima para baixo)
		g.blitSprite(RenderPipelines.GUI_TEXTURED, InfoHabilidade.icone(habilidade), x + 4, y + 4, 16, 16);
		float recarga = jogador.getCooldowns().getCooldownPercent(anel, tempo.getGameTimeDeltaPartialTick(false));
		if (recarga > 0.0F) {
			int alturaRecarga = Math.round(16 * recarga);
			g.fill(x + 4, y + 4 + 16 - alturaRecarga, x + 20, y + 20, 0xA0000000);
		}
		if (!InfoHabilidade.liberada(jogador, habilidade, nivel)) {
			g.fill(x + 4, y + 4, x + 20, y + 20, 0xA0000000);
		}

		// Nome e nível
		String textoNivel = Component.translatable("hud.vontade.nivel", nivel).getString();
		int larguraNivel = fonte.width(textoNivel);
		g.text(fonte, cortar(fonte, habilidade.nome().getString(), LARGURA - 30 - larguraNivel), x + 24, y + 4, 0xFFFFFFFF, true);
		g.text(fonte, textoNivel, x + LARGURA - 4 - larguraNivel, y + 4, 0xFFB8FFC8, true);

		// Energia do anel
		int energia = EnergiaAnel.get(anel);
		int maximo = Math.max(1, EnergiaAnel.max(anel));
		float fracao = Math.min(1.0F, energia / (float) maximo);
		int corEnergia = fracao <= 0.10F ? 0xFFFF4D4D : fracao <= 0.25F ? 0xFFFFD24D : 0xFF4DFF7A;
		barra(g, x + 24, y + 15, LARGURA - 28, 5, fracao, corEnergia);
		g.text(fonte, energia + " / " + maximo, x + 24, y + 22, 0xFFDDDDDD, true);

		// Bateria equipada
		ItemStack bateria = equipamento.bateria();
		if (bateria.getItem() instanceof BateriaItem) {
			float fracaoBateria = Math.min(1.0F, EnergiaAnel.get(bateria) / (float) Math.max(1, EnergiaAnel.max(bateria)));
			g.blitSprite(RenderPipelines.GUI_TEXTURED, ICONE_BATERIA, x + 12, y + 32, 8, 8);
			barra(g, x + 24, y + 34, LARGURA - 28, 3, fracaoBateria, 0xFF7DFFA0);
		}

		// XP até o próximo nível (dourado no nível máximo)
		float progresso = InfoHabilidade.progressoXp(nivel, estado.xp() / 10);
		barra(g, x + 4, y + ALTURA - 4, LARGURA - 8, 2, progresso, nivel >= 10 ? 0xFFFFC94D : 0xFF9AE6FF);
	}

	private static void barra(GuiGraphicsExtractor g, int x, int y, int largura, int altura, float fracao, int cor) {
		g.fill(x, y, x + largura, y + altura, 0xFF14281A);
		int cheio = Math.round(largura * fracao);
		if (cheio > 0) {
			g.fill(x, y, x + cheio, y + altura, cor);
		}
	}

	private static String cortar(Font fonte, String texto, int larguraMax) {
		if (fonte.width(texto) <= larguraMax) {
			return texto;
		}
		while (!texto.isEmpty() && fonte.width(texto + "…") > larguraMax) {
			texto = texto.substring(0, texto.length() - 1);
		}
		return texto + "…";
	}
}
