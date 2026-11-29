package com.vontade.portador;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.vontade.config.VontadeConfig;
import com.vontade.equipamento.Equipamento;
import com.vontade.power.EnergiaAnel;

/**
 * Níveis do anel (1 a 10).
 *
 * XP: cada 10 pontos de energia gasta valem 1 XP (multiplicado pela config "multiplicadorXp").
 * Internamente o estado guarda a ENERGIA gasta acumulada; o XP mostrado é esse valor / 10.
 *
 * | Nível | XP total | Carga máx. | Força | Libera                      |
 * |   1   |     0    |   1000     | 100%  | Rajada, Escudo, Ponte, voo  |
 * |   2   |   100    |   1100     | 105%  | Raio Trator                 |
 * |   3   |   250    |   1250     | 110%  | Jaula                       |
 * |   4   |   450    |   1400     | 115%  | (projéteis, Fase 4)         |
 * |   5   |   700    |   1600     | 120%  | Marreta                     |
 * |   6   |  1000    |   1800     | 130%  | (armadura, Fase 4)          |
 * |   7   |  1400    |   2000     | 140%  | (raio contínuo, Fase 4)     |
 * |   8   |  1900    |   2300     | 150%  | (cúpula para aliados)       |
 * |   9   |  2500    |   2600     | 160%  | (construtos +50% de vida)   |
 * |  10   |  3200    |   3000     | 175%  | todos os custos -25%        |
 */
public final class Niveis {
	public static final int NIVEL_MAXIMO = 10;

	private static final int[] XP_POR_NIVEL = {0, 100, 250, 450, 700, 1000, 1400, 1900, 2500, 3200};
	private static final int[] CAPACIDADE = {1000, 1100, 1250, 1400, 1600, 1800, 2000, 2300, 2600, 3000};
	private static final float[] FORCA = {1.00F, 1.05F, 1.10F, 1.15F, 1.20F, 1.30F, 1.40F, 1.50F, 1.60F, 1.75F};

	private Niveis() {
	}

	private static int idx(int nivel) {
		return Math.max(1, Math.min(NIVEL_MAXIMO, nivel)) - 1;
	}

	public static int xpParaNivel(int nivel) {
		return XP_POR_NIVEL[idx(nivel)];
	}

	public static int capacidade(int nivel) {
		return CAPACIDADE[idx(nivel)];
	}

	public static float forca(int nivel) {
		return FORCA[idx(nivel)];
	}

	/** No nível 10 todos os custos caem 25%. */
	public static int custoComDesconto(int custo, int nivel) {
		return nivel >= NIVEL_MAXIMO ? Math.round(custo * 0.75F) : custo;
	}

	public static int nivelPorXp(int xp) {
		int nivel = 1;
		for (int n = 2; n <= NIVEL_MAXIMO; n++) {
			if (xp >= XP_POR_NIVEL[n - 1]) {
				nivel = n;
			}
		}
		return nivel;
	}

	public static int nivelDe(Player player) {
		return EstadoPortador.de(player).nivel();
	}

	/** XP mostrado ao jogador. */
	public static int xpDe(Player player) {
		return EstadoPortador.de(player).xp() / 10;
	}

	/**
	 * Registra energia gasta e sobe de nível se for o caso. Só no servidor.
	 * Criativo não ganha XP (não gasta energia).
	 */
	public static void registrarGasto(Player player, int energiaGasta) {
		if (energiaGasta <= 0 || player.getAbilities().instabuild) {
			return;
		}

		EstadoPortador estado = EstadoPortador.de(player);
		double mult = VontadeConfig.get().multiplicadorXp;
		int ganho = (int) Math.max(1, Math.round(energiaGasta * mult));
		int novoTotal = (int) Math.min(Integer.MAX_VALUE / 2L, (long) estado.xp() + ganho);
		int novoNivel = nivelPorXp(novoTotal / 10);

		EstadoPortador.definir(player, new EstadoPortador(estado.habilidade(), novoNivel, novoTotal));

		if (novoNivel > estado.nivel()) {
			subiuDeNivel(player, novoNivel);
		}
	}

	private static void subiuDeNivel(Player player, int nivel) {
		player.sendOverlayMessage(Component.translatable("message.vontade.nivel", nivel).withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.3F);

		// A capacidade nova vale para o anel equipado na hora (a carga atual não muda).
		ItemStack anel = Equipamento.de(player).anel();
		if (EnergiaAnel.isAnel(anel)) {
			EnergiaAnel.definirCapacidade(anel, capacidade(nivel));
		}
	}
}
