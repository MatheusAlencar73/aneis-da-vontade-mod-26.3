package com.vontade.registry;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import com.vontade.VontadeMod;
import com.vontade.item.AnelItem;
import com.vontade.item.BateriaItem;
import com.vontade.power.EnergiaAnel;

public final class ModItems {
	/** Reserva da bateria. Fixa no item (a config pode mudar a regeneração, não a capacidade). */
	public static final int CAPACIDADE_BATERIA = 5000;

	/** O anel: começa descarregado; recarregue na Lanterna da Vontade. */
	public static final Item ANEL = register(
			"anel",
			AnelItem::new,
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.EPIC)
					.fireResistant()
					.component(ModComponents.ENERGIA, 0)
					.component(ModComponents.CAPACIDADE, EnergiaAnel.CAPACIDADE_PADRAO)
	);

	/** Ingrediente intermediário: o "foco" que transforma vontade em luz sólida. */
	public static final Item NUCLEO_VONTADE = register(
			"nucleo_vontade",
			Item::new,
			new Item.Properties().rarity(Rarity.UNCOMMON)
	);

	/** Bateria portátil: equipa no slot próprio e recarrega o anel com a tecla B. */
	public static final Item BATERIA = register(
			"bateria",
			BateriaItem::new,
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.RARE)
					.fireResistant()
					.component(ModComponents.ENERGIA, 0)
					.component(ModComponents.CAPACIDADE, CAPACIDADE_BATERIA)
	);

	private ModItems() {
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, VontadeMod.id(name));
		Item item = factory.apply(properties.setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}

	public static void initialize() {
		// Carrega a classe.
	}
}
