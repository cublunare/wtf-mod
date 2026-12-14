package ru.chtozdes.wtf.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import ru.chtozdes.wtf.util.Fx;

public class BossFeatherItem extends Item {
	public BossFeatherItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player user, InteractionHand hand) {
		if (user instanceof ServerPlayer player) {
			player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30 * 20));
			player.addEffect(new MobEffectInstance(MobEffects.SPEED, 30 * 20, 1));
			Fx.sound(player, "entity.chicken.ambient", 1.0F, 0.6F);
			Fx.actionBar(player, Component.translatable("wtf.feather"));
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 20 * 90);
		}
		return InteractionResult.SUCCESS;
	}
}
