package com.vontade.client.gui;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

import com.vontade.VontadeMod;
import com.vontade.habilidade.Habilidade;
import com.vontade.portador.Niveis;

/** Pequenos cálculos que a HUD e a roda compartilham. Só no cliente. */
final class InfoHabilidade {
	private InfoHabilidade() {
	}

	static Identifier icone(Habilidade habilidade) {
		return VontadeMod.id("habilidade/" + habilidade.id());
	}

	static boolean liberada(LocalPlayer jogador, Habilidade habilidade, int nivel) {
		return jogador.getAbilities().instabuild || nivel >= habilidade.nivelMinimo();
	}

	static int custo(Habilidade habilidade, int nivel) {
		return Niveis.custoComDesconto(habilidade.custo().getAsInt(), nivel);
	}

	/** Recarga em segundos, com uma casa decimal ("1,5"). */
	static String recargaSegundos(Habilidade habilidade) {
		return String.format(java.util.Locale.ROOT, "%.1f", habilidade.recarga().getAsInt() / 20.0F).replace('.', ',');
	}

	/** Progresso (0 a 1) do XP até o próximo nível; 1 no nível máximo. */
	static float progressoXp(int nivel, int xpMostrado) {
		if (nivel >= Niveis.NIVEL_MAXIMO) {
			return 1.0F;
		}
		int inicio = Niveis.xpParaNivel(nivel);
		int fim = Niveis.xpParaNivel(nivel + 1);
		return Math.max(0.0F, Math.min(1.0F, (xpMostrado - inicio) / (float) Math.max(1, fim - inicio)));
	}
}
