package com.vontade.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import com.vontade.VontadeMod;
import com.vontade.power.EnergiaAnel;

public final class ModCreativeTab {
	public static final ResourceKey<CreativeModeTab> KEY =
			ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), VontadeMod.id("aba"));

	public static final CreativeModeTab TAB = FabricCreativeModeTab.builder()
			.icon(() -> new ItemStack(ModItems.ANEL))
			.title(Component.translatable("itemGroup.vontade.aba"))
			.displayItems((parameters, output) -> {
				ItemStack carregado = new ItemStack(ModItems.ANEL);
				EnergiaAnel.set(carregado, EnergiaAnel.max(carregado));
				output.accept(carregado);
				ItemStack bateria = new ItemStack(ModItems.BATERIA);
				EnergiaAnel.set(bateria, EnergiaAnel.max(bateria));
				output.accept(bateria);
				output.accept(ModItems.NUCLEO_VONTADE);
				output.accept(ModBlocks.LANTERNA);
			})
			.build();

	private ModCreativeTab() {
	}

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, KEY, TAB);
	}
}
