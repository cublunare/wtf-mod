package ru.chtozdes.wtf.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.event.Effects;
import ru.chtozdes.wtf.util.Fx;

import java.util.List;

public class AuthorityStickItem extends Item {
	public AuthorityStickItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player user, InteractionHand hand) {
		if (user instanceof ServerPlayer player) {
			List<Mob> mobs = Fx.mobsNear(player, 10);
			Effects.forPlayer("respect", player, 6 * 20, (owner, age) -> {
				for (Mob mob : mobs) {
					if (!mob.isAlive()) continue;
					mob.setTarget(null);
					mob.getNavigation().stop();
					Fx.stareAt(mob, owner);
				}
				return true;
			}, () -> {
			});
			mobs.forEach(mob -> Fx.particles(mob, ParticleTypes.HAPPY_VILLAGER, 4, 0.3));
			Fx.actionBar(player, Component.translatable("wtf.stick.use", mobs.size()));
			Fx.sound(player, "block.note_block.bell", 1.0F, 0.6F);
			if (mobs.size() >= 4) Achievements.grant(player, "respect");
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 20 * 12);
		}
		return InteractionResult.SUCCESS;
	}
}
