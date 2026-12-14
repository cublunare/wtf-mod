package ru.chtozdes.wtf.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.util.Fx;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LegendaryStoneItem extends Item {
	private final Map<UUID, Integer> uses = new HashMap<>();

	public LegendaryStoneItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player user, InteractionHand hand) {
		if (user instanceof ServerPlayer player) {
			Fx.actionBar(player, Fx.line("wtf.stone", 6));
			if (uses.merge(player.getUUID(), 1, Integer::sum) >= 10) Achievements.grant(player, "stone");
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 20);
		}
		return InteractionResult.SUCCESS;
	}
}
