package ru.chtozdes.wtf.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.chtozdes.wtf.WtfMod;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.event.EventDirector;
import ru.chtozdes.wtf.event.PlayerEvents;
import ru.chtozdes.wtf.util.Fx;

/** «Фальшивый крипер»: по другу — шипение у него за спиной, по воздуху — у вас. */
public class PocketCreeperItem extends Item {
	public PocketCreeperItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity target, InteractionHand hand) {
		if (!(target instanceof Player)) return InteractionResult.PASS;
		if (user instanceof ServerPlayer prankster && target instanceof ServerPlayer victim) {
			if (!WtfMod.config().allowPranks || !EventDirector.isFairGame(victim)) {
				Fx.actionBar(prankster, Component.translatable("wtf.prank.refused"));
			} else {
				PlayerEvents.hissBehind(victim);
				Fx.actionBar(prankster, Component.translatable("wtf.prank.done", victim.getDisplayName()));
				Achievements.grant(prankster, "prank");
				prankster.getCooldowns().addCooldown(stack, 20 * 30);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult use(Level level, Player user, InteractionHand hand) {
		if (user instanceof ServerPlayer player) {
			PlayerEvents.hissBehind(player);
			Fx.actionBar(player, Component.translatable("wtf.prank.self"));
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 20 * 10);
		}
		return InteractionResult.SUCCESS;
	}
}
