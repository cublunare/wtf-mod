package ru.chtozdes.wtf.item;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import ru.chtozdes.wtf.event.EventDirector;
import ru.chtozdes.wtf.util.Fx;

final class ItemHooks {
	private ItemHooks() {
	}

	static void register() {
		// Резиновая курица: много писка, ноль урона.
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim, source, amount) -> {
			if (!(source.getDirectEntity() instanceof ServerPlayer attacker)
					|| !attacker.getMainHandItem().is(ModItems.RUBBER_CHICKEN)) {
				return true;
			}
			if (victim instanceof ServerPlayer player && EventDirector.isOptedOut(player)) return false;
			Vec3 away = victim.position().subtract(attacker.position()).multiply(1, 0, 1).normalize();
			victim.push(away.x * 0.6, 0.4, away.z * 0.6);
			if (victim instanceof ServerPlayer player) {
				player.connection.send(new ClientboundSetEntityMotionPacket(player));
			}
			Fx.sound(victim, "entity.chicken.hurt", 1.5F, 1.8F);
			Fx.particles(victim, ParticleTypes.NOTE, 3, 0.3);
			return false;
		});
	}
}
