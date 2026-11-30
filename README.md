# Anéis da Vontade — mod para Minecraft Java 26.3 (Fabric)

Um anel movido a força de vontade: cria construtos de luz sólida, dispara rajadas, ergue escudos, prende criaturas em jaulas, estende pontes, puxa coisas com um raio trator e deixa o portador voar. Tudo pensado para rodar bem em PCs fracos.

## Requisitos

| Para | Versão |
|---|---|
| Minecraft Java | 26.3 |
| Fabric Loader | 0.20.1 ou mais novo |
| Fabric API | 0.167.0+26.3 ou mais nova |
| Java (só para compilar) | 25 |

O mod precisa estar no cliente **e** no servidor (tem itens e blocos novos).

## Como jogar

1. Faça um **Núcleo de Vontade**: pó de glowstone em cima e embaixo, esmeralda dos lados, olho do ender no centro.
2. Faça o **Anel da Vontade** (núcleo em cima, lingotes de ferro em volta, formato de anel) e a **Lanterna da Vontade** (ferro, vidro, núcleo e bloco de esmeralda).
3. O anel nasce descarregado. Coloque a lanterna e clique nela com o anel: 100% de carga.
4. **Clique direito** usa a habilidade escolhida. **R** vai para a próxima e **G** volta para a anterior (troque as teclas em Opções → Controles → Atalhos). Agachar + clique direito também troca.

| Construto | O que faz | Custo (de 1000) |
|---|---|---|
| Rajada | Feixe instantâneo de 32 blocos; dano 6 (escala com o seu nível de XP) | 15 |
| Escudo | Bolha de luz sólida ao seu redor + Resistência II por 8 s | 60 |
| Marreta | Golpe em área à sua frente, dano 8 e empurrão forte | 40 |
| Jaula | Prende a criatura mirada numa caixa de luz por 10 s | 50 |
| Ponte | Passarela de 3 de largura; olhando para cima vira rampa | 30 |
| Raio Trator | Puxa a entidade mirada (mobs, itens, barcos) até você | 20 |

**Passivas** (com o anel em qualquer lugar do inventário e carga acima de 0):

- **Voo** (pulo duplo, como no criativo). Gasta 2 de energia por segundo voando. Se a carga acabar no ar, o anel ativa Queda Lenta.
- **Suporte vital**: respiração aquática debaixo d'água (1 por segundo).
- **Avisos de energia** em 25%, 10% e 0%.
- **Impureza amarela**: abelhas e blazes são imunes ao anel. A lista é uma tag editável por datapack: `data/vontade/tags/entity_type/impureza_amarela.json`.

## Desempenho (PCs fracos)

- Nenhum mixin, nenhuma entidade nova, nenhum block entity e nenhum shader ou renderizador próprio.
- As passivas rodam 2 vezes por segundo, não 20.
- Rajadas são hitscan: não existe projétil para simular.
- Construtos somem por tick agendado (custo zero enquanto existem), não emitem atualizações de vizinhos e escondem as faces entre si.
- Partículas com teto fixo por efeito e densidade configurável.
- Texturas 16×16. Combina com Sodium, Lithium e FerriteCore.

Arquivo `config/vontade.json` (criado na primeira execução):

- `modoLeve: true` corta as partículas para 35%, desliga a luz dos construtos, limita o escudo a raio 2 e cada construto a 80 blocos.
- `densidadeParticulas` vai de `0.0` (nenhuma) a `2.0`.
- `luzNosConstrutos`, `maxBlocosPorConstruto`, `vooAtivo`, `suporteVital`, `fraquezaAmarela` e `vontadeEscalaComXp` ligam e desligam recursos.
- Custos, danos, alcances, durações e recargas de cada construto também ficam ali.

## Compilar

```bash
./gradlew build
```

O `.jar` sai em `build/libs/aneis-da-vontade-1.2.0+26.3.jar`. Precisa de JDK 25.

Se você subir este projeto num repositório do GitHub, o workflow em `.github/workflows/build.yml` compila sozinho a cada push e deixa o `.jar` em **Actions → build → Artifacts**, sem precisar instalar Java no seu PC.

Para testar no jogo: `./gradlew runClient`.

## Estrutura

```
src/main/java/com/vontade/
  VontadeMod.java            entrada do mod
  config/VontadeConfig.java  config JSON
  registry/                  itens, blocos, componentes, tags, aba criativa
  item/AnelItem.java         uso, recarga, barra de energia
  habilidade/                registro de habilidades (adicionar uma = uma linha)
  portador/                  estado do jogador (habilidade, nível, XP), sincronizado
  rede/                      pacotes cliente → servidor
  power/Construtos.java      os poderes ativos
  power/PassivasAnel.java    voo e suporte vital
  power/EnergiaAnel.java     energia guardada no item
  block/                     construto (luz sólida) e lanterna
src/client/java/com/vontade/client/
  VontadeClient.java         teclas (e, nas próximas fases, render, HUD e roda)
src/main/resources/          modelos, texturas, traduções (pt_br, en_us), receitas, tags
```

## Licença

Código sob MIT. Texturas e ícone são originais deste projeto, sob a mesma licença.
