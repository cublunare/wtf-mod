package ru.chtozdes.wtf.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.util.Fx;

public class AirBucketItem extends Item {
	public AirBucketItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player user, InteractionHand hand) {
		if (user instanceof ServerPlayer player) {
			player.setAirSupply(player.getMaxAirSupply());
			Fx.particles(player, ParticleTypes.CLOUD, 15, 0.4);
			Fx.sound(player, "item.bucket.empty", 1.0F, 1.7F);
			Fx.actionBar(player, Fx.line("wtf.air", 5));
			Achievements.grant(player, "why_did_you");
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 20 * 8);
		}
		return InteractionResult.SUCCESS;
	}
}
