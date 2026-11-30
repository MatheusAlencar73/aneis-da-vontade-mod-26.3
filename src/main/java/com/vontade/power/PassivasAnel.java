package com.vontade.power;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import com.vontade.config.VontadeConfig;
import com.vontade.equipamento.Equipamento;
import com.vontade.item.BateriaItem;

/**
 * Poderes passivos: voo e suporte vital debaixo d'água.
 *
 * Roda a cada 10 ticks (2x por segundo), não a cada tick: é 10x menos trabalho e
 * imperceptível para o jogador. Quem concedeu o voo fica marcado numa tag de entidade
 * (salva com o jogador), então o mod nunca tira um voo que outro mod/modo de jogo deu,
 * e ninguém fica voando "de graça" depois de reiniciar o servidor.
 */
public final class PassivasAnel {
	private static final int INTERVALO = 10;
	private static final String TAG_VOO = "vontade_voo";

	private PassivasAnel() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % INTERVALO != 0) {
				return;
			}
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				tick(player);
			}
		});
	}

	private static void tick(ServerPlayer player) {
		if (player.isSpectator()) {
			return;
		}
		tickPassivas(player);
		sincronizarSeMudou(player);
	}

	private static void tickPassivas(ServerPlayer player) {

		VontadeConfig c = VontadeConfig.get();
		Abilities abilities = player.getAbilities();
		boolean criativo = player.isCreative();
		boolean marcado = player.entityTags().contains(TAG_VOO);

		if (criativo) {
			// O modo criativo cuida do próprio voo; só limpamos a nossa marca.
			if (marcado) {
				player.removeTag(TAG_VOO);
			}
			return;
		}

		ItemStack anel = EnergiaAnel.encontrar(player);
		boolean carregado = !anel.isEmpty() && EnergiaAnel.get(anel) > 0;

		// ---- Voo ----
		if (c.vooAtivo && carregado) {
			if (!abilities.mayfly) {
				abilities.mayfly = true;
				player.addTag(TAG_VOO);
				player.onUpdateAbilities();
				marcado = true;
			}

			if (abilities.flying && marcado) {
				// custo por segundo dividido pelas 2 execuções por segundo (arredonda para cima)
				int custo = (c.custoVooPorSegundo + 1) / 2;
				EnergiaAnel.gastar(anel, player, Math.min(custo, EnergiaAnel.get(anel)));
				rastro(player);
			}
		}

		boolean aindaCarregado = !anel.isEmpty() && EnergiaAnel.get(anel) > 0;
		if (marcado && (!c.vooAtivo || !aindaCarregado)) {
			boolean estavaVoando = abilities.flying;
			abilities.mayfly = false;
			abilities.flying = false;
			player.onUpdateAbilities();
			player.removeTag(TAG_VOO);

			if (estavaVoando) {
				// "Paraquedas" de emergência: o anel gasta o resto da luz para não deixar o portador cair.
				player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0));
				player.sendOverlayMessage(Component.translatable("message.vontade.paraquedas").withStyle(ChatFormatting.RED));
			}
		}

		// ---- Bateria equipada se reabastece sozinha ----
		ItemStack bateria = Equipamento.de(player).bateria();
		if (bateria.getItem() instanceof BateriaItem && c.regeneracaoBateriaPorSegundo > 0
				&& EnergiaAnel.get(bateria) < EnergiaAnel.max(bateria)) {
			int ganho = Math.max(1, c.regeneracaoBateriaPorSegundo / 2);
			EnergiaAnel.set(bateria, EnergiaAnel.get(bateria) + ganho);
		}

		// ---- Suporte vital (respirar debaixo d'água) ----
		if (c.suporteVital && aindaCarregado && player.isUnderWater()) {
			player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false, true));
			int custo = (c.custoSuporteVitalPorSegundo + 1) / 2;
			EnergiaAnel.gastar(anel, player, Math.min(custo, EnergiaAnel.get(anel)));
		}
	}

	/**
	 * Energia do anel/bateria equipados mudou desde o último envio? Reenvia (no máximo 2x por segundo).
	 * Assim a HUD fica em dia durante o voo e a regeneração da bateria, sem pacotes a cada tick.
	 */
	private static void sincronizarSeMudou(ServerPlayer player) {
		Equipamento equipamento = Equipamento.de(player);
		long assinatura = ((long) EnergiaAnel.get(equipamento.anel()) << 32) | (EnergiaAnel.get(equipamento.bateria()) & 0xFFFFFFFFL);
		Long anterior = ULTIMO_ENVIO.put(player, assinatura);
		if (anterior != null && anterior != assinatura) {
			Equipamento.sincronizar(player);
		}
	}

	private static final java.util.Map<ServerPlayer, Long> ULTIMO_ENVIO = new java.util.WeakHashMap<>();

	/** Rastro discreto enquanto voa: 2 partículas por meio segundo, só se a densidade permitir. */
	private static void rastro(ServerPlayer player) {
		double dens = VontadeConfig.get().particulas();
		if (dens < 0.25) {
			return;
		}
		ServerLevel level = (ServerLevel) player.level();
		int qtd = Math.max(1, (int) Math.round(2 * dens));
		level.sendParticles(ParticleCache.RASTRO, player.getX(), player.getY() + 0.1, player.getZ(), qtd, 0.2, 0.05, 0.2, 0.0);
	}

	private static final class ParticleCache {
		static final net.minecraft.core.particles.DustParticleOptions RASTRO =
				new net.minecraft.core.particles.DustParticleOptions(0x3DFF6E, 0.8F);
	}
}
