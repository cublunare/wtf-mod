package ru.chtozdes.wtf.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;
import ru.chtozdes.wtf.WtfMod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ModItems {
	private static final List<Item> ALL = new ArrayList<>();

	public static final Item AUTHORITY_STICK = add("authority_stick", AuthorityStickItem::new, Rarity.RARE, 2);
	public static final Item AIR_BUCKET = add("air_bucket", AirBucketItem::new, Rarity.COMMON, 2);
	public static final Item LEGENDARY_STONE = add("legendary_stone", LegendaryStoneItem::new, Rarity.EPIC, 7);
	public static final Item RUBBER_CHICKEN = add("rubber_chicken", Item::new, Rarity.UNCOMMON, 2);
	public static final Item POCKET_CREEPER = add("pocket_creeper", PocketCreeperItem::new, Rarity.UNCOMMON, 2);
	public static final Item WHOOPEE_CUSHION = add("whoopee_cushion", WhoopeeCushionItem::new, Rarity.UNCOMMON, 2);
	public static final Item BOSS_FEATHER = add("boss_feather", BossFeatherItem::new, Rarity.EPIC, 3);

	private ModItems() {
	}

	private static Item add(String name, Function<Item.Properties, Item> factory, Rarity rarity, int loreLines) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, WtfMod.id(name));
		List<Component> lore = new ArrayList<>();
		for (int i = 0; i < loreLines; i++) {
			lore.add(Component.translatable("item.wtf." + name + ".lore." + i).withStyle(ChatFormatting.GRAY));
		}
		Item item = factory.apply(new Item.Properties().setId(key).stacksTo(1).rarity(rarity)
				.component(DataComponents.LORE, new ItemLore(lore)));
		ALL.add(item);
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void register() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, WtfMod.id("main"), FabricItemGroup.builder()
				.title(Component.translatable("itemGroup.wtf"))
				.icon(() -> new ItemStack(RUBBER_CHICKEN))
				.displayItems((context, entries) -> ALL.forEach(entries::accept))
				.build());
		ItemHooks.register();
	}
}
