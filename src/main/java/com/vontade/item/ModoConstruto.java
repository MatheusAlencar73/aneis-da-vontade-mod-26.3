package com.vontade.item;

import net.minecraft.network.chat.Component;

import com.vontade.config.VontadeConfig;

/** Os construtos que o anel sabe formar. A ordem aqui é a ordem do ciclo (agachar + clique direito). */
public enum ModoConstruto {
	RAJADA("rajada"),
	ESCUDO("escudo"),
	MARRETA("marreta"),
	JAULA("jaula"),
	PONTE("ponte"),
	TRATOR("trator");

	private static final ModoConstruto[] VALORES = values();
	private final String id;

	ModoConstruto(String id) {
		this.id = id;
	}

	public String id() {
		return id;
	}

	public Component nome() {
		return Component.translatable("modo.vontade." + id);
	}

	public int custo() {
		VontadeConfig c = VontadeConfig.get();
		return switch (this) {
			case RAJADA -> c.custoRajada;
			case ESCUDO -> c.custoEscudo;
			case MARRETA -> c.custoMarreta;
			case JAULA -> c.custoJaula;
			case PONTE -> c.custoPonte;
			case TRATOR -> c.custoTrator;
		};
	}

	public int recargaTicks() {
		VontadeConfig c = VontadeConfig.get();
		return switch (this) {
			case RAJADA -> c.recargaRajadaTicks;
			case ESCUDO -> c.recargaEscudoTicks;
			case MARRETA -> c.recargaMarretaTicks;
			case JAULA -> c.recargaJaulaTicks;
			case PONTE -> c.recargaPonteTicks;
			case TRATOR -> c.recargaTratorTicks;
		};
	}

	public ModoConstruto proximo() {
		return VALORES[(ordinal() + 1) % VALORES.length];
	}

	public static ModoConstruto porIndice(int index) {
		return VALORES[Math.floorMod(index, VALORES.length)];
	}
}
