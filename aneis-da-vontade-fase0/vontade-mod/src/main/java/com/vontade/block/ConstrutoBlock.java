package com.vontade.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Luz sólida. Herda de HalfTransparentBlock para que faces entre dois construtos
 * vizinhos não sejam desenhadas (menos geometria = mais FPS em PC fraco).
 * A translucidez vem da própria textura (o 26.x escolhe a camada de render sozinho).
 *
 * O bloco não tem block entity nem random tick: ele só "acorda" uma vez,
 * no tick agendado em que deve sumir.
 */
public class ConstrutoBlock extends HalfTransparentBlock {
	public ConstrutoBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(BlockStateProperties.LIT, Boolean.TRUE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BlockStateProperties.LIT);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
	}
}
