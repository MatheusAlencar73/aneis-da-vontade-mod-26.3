package com.vontade.habilidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.vontade.config.VontadeConfig;
import com.vontade.power.Construtos;

/**
 * Lista ordenada de todas as habilidades do anel verde.
 * A ordem aqui (do nível mais baixo ao mais alto) é a ordem em que a tecla de troca percorre as habilidades
 * (e, na Fase 5, a ordem na roda radial).
 *
 * Para adicionar uma habilidade nova: crie o método do efeito em Construtos
 * (ou numa classe nova) e registre uma linha aqui. Nada mais precisa mudar.
 */
public final class Habilidades {
	private static final List<Habilidade> LISTA = new ArrayList<>();

	public static final Habilidade RAJADA = registrar(new Habilidade("rajada",
			() -> VontadeConfig.get().custoRajada, () -> VontadeConfig.get().recargaRajadaTicks, 1, Construtos::rajada));

	public static final Habilidade ESCUDO = registrar(new Habilidade("escudo",
			() -> VontadeConfig.get().custoEscudo, () -> VontadeConfig.get().recargaEscudoTicks, 1, Construtos::escudo));

	public static final Habilidade PONTE = registrar(new Habilidade("ponte",
			() -> VontadeConfig.get().custoPonte, () -> VontadeConfig.get().recargaPonteTicks, 1, Construtos::ponte));

	public static final Habilidade TRATOR = registrar(new Habilidade("trator",
			() -> VontadeConfig.get().custoTrator, () -> VontadeConfig.get().recargaTratorTicks, 2, Construtos::trator));

	public static final Habilidade JAULA = registrar(new Habilidade("jaula",
			() -> VontadeConfig.get().custoJaula, () -> VontadeConfig.get().recargaJaulaTicks, 3, Construtos::jaula));

	public static final Habilidade MARRETA = registrar(new Habilidade("marreta",
			() -> VontadeConfig.get().custoMarreta, () -> VontadeConfig.get().recargaMarretaTicks, 5, Construtos::marreta));

	private Habilidades() {
	}

	private static Habilidade registrar(Habilidade habilidade) {
		LISTA.add(habilidade);
		return habilidade;
	}

	public static List<Habilidade> todas() {
		return Collections.unmodifiableList(LISTA);
	}

	public static int quantidade() {
		return LISTA.size();
	}

	/** Índice fora da faixa dá a volta (ex.: -1 vira a última habilidade). */
	public static Habilidade porIndice(int indice) {
		return LISTA.get(Math.floorMod(indice, LISTA.size()));
	}

	public static void initialize() {
		// Carrega a classe (os campos estáticos registram as habilidades).
	}
}
