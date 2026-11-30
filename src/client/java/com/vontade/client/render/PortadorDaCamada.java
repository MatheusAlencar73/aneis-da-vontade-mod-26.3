package com.vontade.client.render;

/** Dá acesso à CamadaVontade de um renderizador de jogador (colada por mixin). Pode ser null. */
public interface PortadorDaCamada {
	CamadaVontade vontade$camada();
}
