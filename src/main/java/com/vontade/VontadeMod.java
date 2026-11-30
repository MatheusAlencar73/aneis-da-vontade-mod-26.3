package com.vontade;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

import com.vontade.comando.ComandoVontade;
import com.vontade.config.VontadeConfig;
import com.vontade.habilidade.Habilidades;
import com.vontade.power.PassivasAnel;
import com.vontade.rede.ModRede;
import com.vontade.registry.ModAttachments;
import com.vontade.registry.ModBlocks;
import com.vontade.registry.ModComponents;
import com.vontade.registry.ModCreativeTab;
import com.vontade.registry.ModItems;

/**
 * Ponto de entrada do mod "Anéis da Vontade".
 *
 * Princípios de desempenho seguidos em todo o código:
 *  - nenhum mixin, nenhuma entidade nova, nenhum block entity, nenhum renderizador próprio;
 *  - lógica passiva roda a cada 10 ticks (não a cada tick);
 *  - rajadas são "hitscan" (sem projéteis para simular);
 *  - construtos somem por tick agendado (custo zero enquanto existem);
 *  - partículas com teto fixo e multiplicador configurável.
 */
public class VontadeMod implements ModInitializer {
	public static final String MOD_ID = "vontade";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		VontadeConfig.load();
		ModComponents.initialize();
		ModAttachments.initialize();
		Habilidades.initialize();
		ModBlocks.initialize();
		ModItems.initialize();
		ModCreativeTab.initialize();
		PassivasAnel.register();
		ModRede.initialize();
		ComandoVontade.register();

		LOGGER.info("Anéis da Vontade carregado (modo leve: {}).", VontadeConfig.get().modoLeve);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
