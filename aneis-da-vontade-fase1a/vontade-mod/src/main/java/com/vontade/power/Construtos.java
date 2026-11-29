package com.vontade.power;

import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.vontade.config.VontadeConfig;
import com.vontade.equipamento.Equipamento;
import com.vontade.item.BateriaItem;
import com.vontade.portador.Niveis;
import com.vontade.registry.ModBlocks;
import com.vontade.registry.ModTags;

/**
 * Os poderes ativos do anel. Tudo roda no servidor e só quando o jogador clica,
 * então o custo por tick do mod é zero enquanto ninguém usa o anel.
 */
public final class Construtos {
	private static final DustParticleOptions LUZ_VERDE = new DustParticleOptions(0x3DFF6E, 1.3F);
	private static final DustParticleOptions LUZ_CLARA = new DustParticleOptions(0xB8FFC8, 0.9F);
	private static final DustParticleOptions LUZ_TRATOR = new DustParticleOptions(0x1FBF8F, 1.0F);

	/** Teto absoluto de pontos de partícula numa linha, mesmo com densidade 2.0. */
	private static final int MAX_PONTOS_LINHA = 48;

	private Construtos() {
	}

	// ------------------------------------------------------------------
	// Rajada: feixe instantâneo (hitscan). Sem projétil = nada para simular por tick.
	// ------------------------------------------------------------------
	public static boolean rajada(ServerLevel level, Player player) {
		VontadeConfig c = VontadeConfig.get();
		Mira mira = mirar(level, player, c.alcanceRajada, true);

		linha(level, origemDaMao(player), mira.ponto(), LUZ_VERDE);
		som(level, player, SoundEvents.BEACON_POWER_SELECT, 0.7F, 1.8F);

		if (mira.entidade() instanceof LivingEntity alvo) {
			if (imuneAoAnel(alvo)) {
				avisarImpureza(level, player, alvo);
			} else {
				float dano = (float) c.danoRajada * EnergiaAnel.forcaDeVontade(player);
				alvo.hurtServer(level, level.damageSources().playerAttack(player), dano);
				empurrar(alvo, player.getLookAngle().scale(0.5), 0.15);
				explosaoDeLuz(level, mira.ponto(), 10, 0.3);
			}
		} else {
			explosaoDeLuz(level, mira.ponto(), 6, 0.2);
		}
		return true;
	}

	// ------------------------------------------------------------------
	// Escudo: bolha de luz sólida ao redor do portador + Resistência II.
	// ------------------------------------------------------------------
	public static boolean escudo(ServerLevel level, Player player) {
		VontadeConfig c = VontadeConfig.get();
		int raio = c.raioEscudoEfetivo();
		BlockPos centro = player.blockPosition().above();
		Orcamento orcamento = new Orcamento(c.maxBlocosEfetivo());

		double min = raio - 0.5;
		double max = raio + 0.5;
		for (int dx = -raio; dx <= raio; dx++) {
			for (int dy = -raio; dy <= raio; dy++) {
				for (int dz = -raio; dz <= raio; dz++) {
					double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
					if (d >= min && d < max) {
						colocar(level, centro.offset(dx, dy, dz), c.duracaoEscudoTicks, orcamento);
					}
				}
			}
		}

		player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, c.duracaoEscudoTicks, 1, false, false, true));
		som(level, player, SoundEvents.BEACON_ACTIVATE, 0.8F, 1.4F);
		return true;
	}

	// ------------------------------------------------------------------
	// Marreta: golpe em área à frente, com empurrão forte.
	// ------------------------------------------------------------------
	public static boolean marreta(ServerLevel level, Player player) {
		VontadeConfig c = VontadeConfig.get();
		Vec3 olhar = player.getLookAngle();
		Vec3 impacto = player.getEyePosition().add(olhar.scale(3.0));
		AABB area = AABB.ofSize(impacto, 5.0, 4.0, 5.0);
		float dano = (float) c.danoMarreta * EnergiaAnel.forcaDeVontade(player);

		for (LivingEntity alvo : level.getEntitiesOfClass(LivingEntity.class, area,
				cand -> cand != player && cand.isAlive() && !cand.isSpectator())) {
			if (imuneAoAnel(alvo)) {
				avisarImpureza(level, player, alvo);
				continue;
			}
			alvo.hurtServer(level, level.damageSources().playerAttack(player), dano);
			empurrar(alvo, olhar.scale(1.4), 0.45);
		}

		explosaoDeLuz(level, impacto, 28, 1.1);
		som(level, player, SoundEvents.ANVIL_LAND, 0.6F, 0.7F);
		som(level, player, SoundEvents.AMETHYST_CLUSTER_HIT, 1.0F, 0.6F);
		return true;
	}

	// ------------------------------------------------------------------
	// Jaula: prende a criatura mirada numa caixa oca de luz sólida.
	// ------------------------------------------------------------------
	public static boolean jaula(ServerLevel level, Player player) {
		VontadeConfig c = VontadeConfig.get();
		Mira mira = mirar(level, player, c.alcanceJaula, true);

		if (!(mira.entidade() instanceof LivingEntity alvo)) {
			player.sendOverlayMessage(Component.translatable("message.vontade.sem_alvo").withStyle(ChatFormatting.GRAY));
			return false;
		}
		if (imuneAoAnel(alvo)) {
			avisarImpureza(level, player, alvo);
			return false;
		}

		AABB caixa = alvo.getBoundingBox();
		int x0 = Mth.floor(caixa.minX) - 1;
		int y0 = Mth.floor(caixa.minY) - 1;
		int z0 = Mth.floor(caixa.minZ) - 1;
		int x1 = Mth.floor(caixa.maxX) + 1;
		int y1 = Mth.floor(caixa.maxY) + 1;
		int z1 = Mth.floor(caixa.maxZ) + 1;

		if (x1 - x0 > 8 || y1 - y0 > 8 || z1 - z0 > 8) {
			player.sendOverlayMessage(Component.translatable("message.vontade.grande_demais").withStyle(ChatFormatting.GRAY));
			return false;
		}

		Orcamento orcamento = new Orcamento(c.maxBlocosEfetivo());
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					boolean borda = x == x0 || x == x1 || y == y0 || y == y1 || z == z0 || z == z1;
					if (borda) {
						colocar(level, new BlockPos(x, y, z), c.duracaoJaulaTicks, orcamento);
					}
				}
			}
		}

		alvo.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, c.duracaoJaulaTicks, 3));
		linha(level, origemDaMao(player), alvo.position().add(0, alvo.getBbHeight() / 2.0, 0), LUZ_CLARA);
		som(level, player, SoundEvents.BEACON_ACTIVATE, 0.7F, 1.9F);
		return true;
	}

	// ------------------------------------------------------------------
	// Ponte: passarela 3 de largura. Olhando para cima vira rampa; para baixo, descida.
	// ------------------------------------------------------------------
	public static boolean ponte(ServerLevel level, Player player) {
		VontadeConfig c = VontadeConfig.get();
		Direction frente = player.getDirection();
		Direction lado = frente.getClockWise();
		BlockPos base = player.blockPosition().below();

		float pitch = player.getXRot();
		int subida = pitch < -30.0F ? 1 : (pitch > 30.0F ? -1 : 0);

		Orcamento orcamento = new Orcamento(c.maxBlocosEfetivo());
		for (int i = 0; i <= c.comprimentoPonte; i++) {
			BlockPos passo = base.relative(frente, i).above(subida * i);
			for (int w = -1; w <= 1; w++) {
				colocar(level, passo.relative(lado, w), c.duracaoPonteTicks, orcamento);
			}
		}

		som(level, player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 0.8F);
		return orcamento.usados() > 0;
	}

	// ------------------------------------------------------------------
	// Trator: puxa a entidade mirada (criaturas, itens, barcos...) para perto.
	// ------------------------------------------------------------------
	public static boolean trator(ServerLevel level, Player player) {
		VontadeConfig c = VontadeConfig.get();
		Mira mira = mirar(level, player, c.alcanceTrator, false);
		Entity alvo = mira.entidade();

		if (alvo == null) {
			player.sendOverlayMessage(Component.translatable("message.vontade.sem_alvo").withStyle(ChatFormatting.GRAY));
			return false;
		}
		if (imuneAoAnel(alvo)) {
			avisarImpureza(level, player, alvo);
			return false;
		}

		Vec3 puxao = player.position().subtract(alvo.position()).normalize().scale(c.forcaTrator).add(0.0, 0.25, 0.0);
		alvo.setDeltaMovement(puxao);
		alvo.syncVelocity = true;

		linha(level, origemDaMao(player), mira.ponto(), LUZ_TRATOR);
		som(level, player, SoundEvents.BEACON_POWER_SELECT, 0.6F, 0.6F);
		return true;
	}

	// ------------------------------------------------------------------
	// Recarga na Lanterna.
	// ------------------------------------------------------------------
	/**
	 * Recarga completa numa Lanterna da Vontade: o anel informado (ou o equipado, se for vazio)
	 * vai a 100% da capacidade do nível atual, e a bateria equipada também enche.
	 */
	public static void recarregar(ServerLevel level, Player player, ItemStack anel, BlockPos lanterna) {
		if (!EnergiaAnel.isAnel(anel)) {
			anel = Equipamento.de(player).anel();
		}

		boolean mudou = false;
		if (EnergiaAnel.isAnel(anel)) {
			EnergiaAnel.definirCapacidade(anel, Niveis.capacidade(Niveis.nivelDe(player)));
			if (EnergiaAnel.get(anel) < EnergiaAnel.max(anel)) {
				EnergiaAnel.set(anel, EnergiaAnel.max(anel));
				mudou = true;
			}
		}

		ItemStack bateria = Equipamento.de(player).bateria();
		if (bateria.getItem() instanceof BateriaItem && EnergiaAnel.get(bateria) < EnergiaAnel.max(bateria)) {
			EnergiaAnel.set(bateria, EnergiaAnel.max(bateria));
			Equipamento.definirSlot(player, Equipamento.SLOT_BATERIA, bateria.copy());
			mudou = true;
		}

		if (!mudou) {
			player.sendOverlayMessage(Component.translatable("message.vontade.ja_cheio").withStyle(ChatFormatting.GREEN));
			return;
		}

		player.sendOverlayMessage(Component.translatable("message.vontade.recarregado").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));

		Vec3 topo = Vec3.atCenterOf(lanterna).add(0.0, 0.4, 0.0);
		linha(level, topo, player.position().add(0.0, 1.0, 0.0), LUZ_CLARA);
		explosaoDeLuz(level, topo, 16, 0.35);
		level.playSound(null, lanterna, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.2F);
	}

	// ------------------------------------------------------------------
	// Utilitários
	// ------------------------------------------------------------------

	/** Resultado da mira: entidade atingida (ou null) e o ponto onde o feixe parou. */
	private record Mira(Entity entidade, Vec3 ponto) {
	}

	/** Pequeno contador para limitar quantos blocos um construto pode criar. */
	private static final class Orcamento {
		private final int limite;
		private int usados;

		Orcamento(int limite) {
			this.limite = limite;
		}

		boolean podeUsar() {
			return usados < limite;
		}

		void usar() {
			usados++;
		}

		int usados() {
			return usados;
		}
	}

	/**
	 * Raio do olho do jogador até o primeiro bloco sólido; entre esses pontos, a entidade mais próxima.
	 * Só consulta entidades dentro da caixa do feixe (barato).
	 */
	private static Mira mirar(ServerLevel level, Player player, double alcance, boolean apenasVivos) {
		Vec3 inicio = player.getEyePosition();
		Vec3 fim = inicio.add(player.getLookAngle().scale(alcance));

		BlockHitResult bloco = level.clip(new ClipContext(inicio, fim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (bloco.getType() != HitResult.Type.MISS) {
			fim = bloco.getLocation();
		}

		AABB area = new AABB(
				Math.min(inicio.x, fim.x), Math.min(inicio.y, fim.y), Math.min(inicio.z, fim.z),
				Math.max(inicio.x, fim.x), Math.max(inicio.y, fim.y), Math.max(inicio.z, fim.z)
		).inflate(1.0);
		Entity melhor = null;
		Vec3 ponto = fim;
		double melhorDist = Double.MAX_VALUE;

		for (Entity e : level.getEntitiesOfClass(Entity.class, area,
				cand -> cand != player && cand.isAlive() && !cand.isSpectator() && (!apenasVivos || cand instanceof LivingEntity))) {
			Optional<Vec3> acerto = e.getBoundingBox().inflate(0.3).clip(inicio, fim);
			if (acerto.isPresent()) {
				double d = inicio.distanceToSqr(acerto.get());
				if (d < melhorDist) {
					melhorDist = d;
					melhor = e;
					ponto = acerto.get();
				}
			}
		}
		return new Mira(melhor, ponto);
	}

	/** Coloca um bloco de construto se o espaço estiver livre (nunca substitui blocos do mundo). */
	private static void colocar(ServerLevel level, BlockPos pos, int duracaoTicks, Orcamento orcamento) {
		if (!orcamento.podeUsar()) {
			return;
		}
		if (!level.getBlockState(pos).isAir()) {
			return;
		}

		BlockState estado = ModBlocks.CONSTRUTO.defaultBlockState()
				.setValue(BlockStateProperties.LIT, VontadeConfig.get().luzEfetiva());

		// UPDATE_CLIENTS: avisa os clientes, mas não dispara atualizações de vizinhos (mais barato).
		if (level.setBlock(pos, estado, Block.UPDATE_CLIENTS)) {
			level.scheduleTick(pos, ModBlocks.CONSTRUTO, duracaoTicks);
			orcamento.usar();
		}
	}

	private static boolean imuneAoAnel(Entity entity) {
		return VontadeConfig.get().fraquezaAmarela && entity.is(ModTags.IMPUREZA_AMARELA);
	}

	private static void avisarImpureza(ServerLevel level, Player player, Entity alvo) {
		player.sendOverlayMessage(Component.translatable("message.vontade.impureza").withStyle(ChatFormatting.YELLOW));
		int qtd = qtd(8);
		if (qtd > 0) {
			level.sendParticles(ParticleTypes.SMOKE, alvo.getX(), alvo.getY() + alvo.getBbHeight() / 2.0, alvo.getZ(), qtd, 0.3, 0.3, 0.3, 0.01);
		}
	}

	private static void empurrar(Entity alvo, Vec3 horizontal, double vertical) {
		alvo.setDeltaMovement(alvo.getDeltaMovement().add(horizontal.x, vertical, horizontal.z));
		alvo.syncVelocity = true;
	}

	private static Vec3 origemDaMao(Player player) {
		return player.getEyePosition().add(0.0, -0.25, 0.0).add(player.getLookAngle().scale(0.6));
	}

	private static void som(ServerLevel level, Player player, net.minecraft.sounds.SoundEvent som, float volume, float tom) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(), som, SoundSource.PLAYERS, volume, tom);
	}

	/** Quantidade de partículas ajustada pela densidade da config (0 = desligado). */
	private static int qtd(int base) {
		double dens = VontadeConfig.get().particulas();
		if (dens <= 0.0) {
			return 0;
		}
		return Math.max(1, (int) Math.round(base * dens));
	}

	private static void explosaoDeLuz(ServerLevel level, Vec3 em, int base, double espalhar) {
		int qtd = qtd(base);
		if (qtd > 0) {
			level.sendParticles(LUZ_VERDE, em.x, em.y, em.z, qtd, espalhar, espalhar, espalhar, 0.0);
			level.sendParticles(ParticleTypes.END_ROD, em.x, em.y, em.z, Math.max(1, qtd / 4), espalhar, espalhar, espalhar, 0.02);
		}
	}

	/** Desenha um feixe com pontos espaçados; o número de pacotes enviados tem teto fixo. */
	private static void linha(ServerLevel level, Vec3 de, Vec3 ate, ParticleOptions particula) {
		double dens = VontadeConfig.get().particulas();
		if (dens <= 0.0) {
			return;
		}
		double distancia = de.distanceTo(ate);
		int pontos = Math.min(MAX_PONTOS_LINHA, Math.max(2, (int) Math.ceil(distancia / 0.8 * dens)));
		Vec3 passo = ate.subtract(de).scale(1.0 / pontos);
		for (int i = 0; i <= pontos; i++) {
			Vec3 p = de.add(passo.scale(i));
			level.sendParticles(particula, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
		}
	}
}
