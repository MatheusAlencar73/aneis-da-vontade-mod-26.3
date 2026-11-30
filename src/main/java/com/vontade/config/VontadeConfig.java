package com.vontade.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

import com.vontade.VontadeMod;

/**
 * Configuração em config/vontade.json. Criada com os valores padrão na primeira execução.
 * Energia do anel vai de 0 a 1000 (fixo); os custos abaixo são nessa escala.
 */
public final class VontadeConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static VontadeConfig instance = new VontadeConfig();

	public String _leiaMe = "modoLeve=true reduz partículas, desliga a luz dos construtos e diminui escudos. "
			+ "densidadeParticulas vai de 0.0 (nenhuma) a 2.0. Custos usam a escala de energia 0-1000.";

	// ---- Desempenho ----
	public boolean modoLeve = false;
	public double densidadeParticulas = 1.0;
	public boolean luzNosConstrutos = true;
	public int maxBlocosPorConstruto = 150;

	// ---- Regras do anel ----
	public boolean vooAtivo = true;
	public int custoVooPorSegundo = 2;
	public boolean suporteVital = true;
	public int custoSuporteVitalPorSegundo = 1;
	public boolean fraquezaAmarela = true;
	/** Multiplica o XP ganho. Use 20 ou 50 para testar os níveis rapidamente. */
	public double multiplicadorXp = 1.0;
	/** Quanto a bateria equipada se reabastece sozinha, por segundo. */
	public int regeneracaoBateriaPorSegundo = 2;

	// ---- Visual (Fase 1B, só no cliente) ----
	/** Mostra o anel no dedo do jogador (1ª e 3ª pessoa). */
	public boolean mostrarAnelNoDedo = true;
	/** Mostra a bateria equipada girando em volta do jogador. */
	public boolean mostrarBateriaOrbitando = true;

	// ---- HUD (Fase 5, só no cliente) ----
	/** Mostra o painel do anel na tela. */
	public boolean hudAtivo = true;
	/** Canto do painel: superior_esquerdo, superior_direito, inferior_esquerdo ou inferior_direito. */
	public String hudCanto = "superior_esquerdo";

	// ---- Construtos ----
	public int custoRajada = 15;
	public int recargaRajadaTicks = 8;
	public double danoRajada = 6.0;
	public double alcanceRajada = 32.0;

	public int custoEscudo = 60;
	public int recargaEscudoTicks = 60;
	public int raioEscudo = 3;
	public int duracaoEscudoTicks = 160;

	public int custoMarreta = 40;
	public int recargaMarretaTicks = 30;
	public double danoMarreta = 8.0;

	public int custoJaula = 50;
	public int recargaJaulaTicks = 60;
	public double alcanceJaula = 24.0;
	public int duracaoJaulaTicks = 200;

	public int custoPonte = 30;
	public int recargaPonteTicks = 20;
	public int comprimentoPonte = 16;
	public int duracaoPonteTicks = 300;

	public int custoTrator = 20;
	public int recargaTratorTicks = 15;
	public double alcanceTrator = 24.0;
	public double forcaTrator = 1.3;

	public static VontadeConfig get() {
		return instance;
	}

	public static void load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve(VontadeMod.MOD_ID + ".json");
		VontadeConfig loaded = null;

		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				loaded = GSON.fromJson(reader, VontadeConfig.class);
			} catch (Exception e) {
				VontadeMod.LOGGER.warn("Não consegui ler {}, usando valores padrão: {}", file, e.getMessage());
			}
		}

		instance = loaded != null ? loaded : new VontadeConfig();
		instance.sanitize();

		try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			GSON.toJson(instance, writer);
		} catch (IOException e) {
			VontadeMod.LOGGER.warn("Não consegui salvar {}: {}", file, e.getMessage());
		}
	}

	/** Garante valores seguros mesmo se o arquivo for editado com números absurdos. */
	private void sanitize() {
		densidadeParticulas = clamp(densidadeParticulas, 0.0, 2.0);
		maxBlocosPorConstruto = clamp(maxBlocosPorConstruto, 8, 400);
		custoVooPorSegundo = clamp(custoVooPorSegundo, 0, 100);
		custoSuporteVitalPorSegundo = clamp(custoSuporteVitalPorSegundo, 0, 100);

		custoRajada = clamp(custoRajada, 0, 1000);
		custoEscudo = clamp(custoEscudo, 0, 1000);
		custoMarreta = clamp(custoMarreta, 0, 1000);
		custoJaula = clamp(custoJaula, 0, 1000);
		custoPonte = clamp(custoPonte, 0, 1000);
		custoTrator = clamp(custoTrator, 0, 1000);

		recargaRajadaTicks = clamp(recargaRajadaTicks, 0, 1200);
		recargaEscudoTicks = clamp(recargaEscudoTicks, 0, 1200);
		recargaMarretaTicks = clamp(recargaMarretaTicks, 0, 1200);
		recargaJaulaTicks = clamp(recargaJaulaTicks, 0, 1200);
		recargaPonteTicks = clamp(recargaPonteTicks, 0, 1200);
		recargaTratorTicks = clamp(recargaTratorTicks, 0, 1200);

		multiplicadorXp = clamp(multiplicadorXp, 0.0, 1000.0);
		if (hudCanto == null || !java.util.List.of("superior_esquerdo", "superior_direito", "inferior_esquerdo", "inferior_direito").contains(hudCanto)) {
			hudCanto = "superior_esquerdo";
		}
		regeneracaoBateriaPorSegundo = clamp(regeneracaoBateriaPorSegundo, 0, 1000);
		danoRajada = clamp(danoRajada, 0.0, 100.0);
		danoMarreta = clamp(danoMarreta, 0.0, 100.0);
		alcanceRajada = clamp(alcanceRajada, 4.0, 96.0);
		alcanceJaula = clamp(alcanceJaula, 4.0, 64.0);
		alcanceTrator = clamp(alcanceTrator, 4.0, 64.0);
		forcaTrator = clamp(forcaTrator, 0.1, 4.0);

		raioEscudo = clamp(raioEscudo, 2, 6);
		comprimentoPonte = clamp(comprimentoPonte, 2, 48);
		duracaoEscudoTicks = clamp(duracaoEscudoTicks, 20, 2400);
		duracaoJaulaTicks = clamp(duracaoJaulaTicks, 20, 2400);
		duracaoPonteTicks = clamp(duracaoPonteTicks, 20, 6000);
	}

	// ---- Valores efetivos (aplicam o modo leve) ----

	public double particulas() {
		return modoLeve ? Math.min(densidadeParticulas, 0.35) : densidadeParticulas;
	}

	public boolean luzEfetiva() {
		return luzNosConstrutos && !modoLeve;
	}

	public int raioEscudoEfetivo() {
		return modoLeve ? Math.min(raioEscudo, 2) : raioEscudo;
	}

	public int maxBlocosEfetivo() {
		return modoLeve ? Math.min(maxBlocosPorConstruto, 80) : maxBlocosPorConstruto;
	}

	private static int clamp(int v, int min, int max) {
		return Math.max(min, Math.min(max, v));
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}
