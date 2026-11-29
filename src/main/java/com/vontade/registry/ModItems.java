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

public final class ModItems {
	/** O anel: começa descarregado; recarregue na Lanterna da Vontade. */
	public static final Item ANEL = register(
			"anel",
			AnelItem::new,
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.EPIC)
					.fireResistant()
					.component(ModComponents.ENERGIA, 0)
					.component(ModComponents.MODO, 0)
	);

	/** Ingrediente intermediário: o "foco" que transforma vontade em luz sólida. */
	public static final Item NUCLEO_VONTADE = register(
			"nucleo_vontade",
			Item::new,
			new Item.Properties().rarity(Rarity.UNCOMMON)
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
