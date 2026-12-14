package ru.chtozdes.wtf.secret;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.chtozdes.wtf.adv.Achievements;
import ru.chtozdes.wtf.event.ChickenBoss;
import ru.chtozdes.wtf.item.ModItems;
import ru.chtozdes.wtf.util.Fx;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Секретные взаимодействия. Не пересказывайте их друзьям. */
public final class Secrets {
	private static final class State {
		boolean sneaking;
		int sneaks;
		int sneakWindow;
		boolean grounded;
		double groundX, groundY, groundZ;
		int jumps;
		int jumpWindow;
		long cowReady;
		long ufoReady;
	}

	private static final Map<UUID, State> STATES = new HashMap<>();

	private Secrets() {
	}

	public static void reset() {
		STATES.clear();
	}

	public static void register() {
		// Камень + курица = ошибка, о которой вы пожалеете.
		UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (player instanceof ServerPlayer user && !user.isSpectator() && hand == InteractionHand.MAIN_HAND
					&& entity instanceof Chicken && user.getMainHandItem().is(ModItems.LEGENDARY_STONE)) {
				if (ChickenBoss.start(user)) {
					Fx.say(user, Component.translatable("wtf.secret.stone_chicken"));
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
		// Свинья + рыба = авиация.
		ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, dealt, taken, blocked) -> {
			if (victim instanceof Pig pig && source.getDirectEntity() instanceof ServerPlayer player
					&& player.getMainHandItem().is(Items.COD)) {
				pig.push(0, 1.2, 0);
				pig.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200));
				Fx.sound(pig, "entity.firework_rocket.launch", 1.5F, 1.0F);
				Fx.say(player, Component.translatable("wtf.secret.pig"));
				Achievements.grant(player, "pig");
			}
		});
		// Курица всё видела.
		ServerLivingEntityEvents.AFTER_DEATH.register((victim, source) -> {
			if (victim instanceof Animal && !(victim instanceof Chicken) && source.getEntity() instanceof ServerPlayer player
					&& !Fx.nearby(player, Chicken.class, 8).isEmpty()) {
				Achievements.grant(player, "chicken_saw");
				Fx.say(player, Component.translatable("wtf.secret.witness"));
			}
		});
	}

	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || !player.isAlive()) continue;
			State state = STATES.computeIfAbsent(player.getUUID(), id -> new State());
			cow(player, state, server.getTickCount());
			ufo(player, state, server.getTickCount());
		}
	}

	/** Пять быстрых приседаний перед коровой. */
	private static void cow(ServerPlayer player, State state, long now) {
		if (state.sneakWindow > 0 && --state.sneakWindow == 0) state.sneaks = 0;
		boolean sneaking = player.isShiftKeyDown();
		if (sneaking && !state.sneaking) {
			if (state.sneaks == 0) state.sneakWindow = 100;
			if (++state.sneaks >= 5) {
				state.sneaks = 0;
				List<Cow> cows = Fx.nearby(player, Cow.class, 4);
				if (!cows.isEmpty() && now >= state.cowReady) {
					state.cowReady = now + 20 * 60;
					Cow cow = cows.get(0);
					Fx.stareAt(cow, player);
					Fx.particles(cow, ParticleTypes.END_ROD, 25, 0.5);
					Fx.sound(cow, "block.amethyst_block.chime", 2.0F, 0.6F);
					Fx.say(player, Component.translatable("wtf.secret.cow.format", Fx.line("wtf.secret.cow", 6)));
					Achievements.grant(player, "cow_wisdom");
				}
			}
		}
		state.sneaking = sneaking;
	}

	/** Семь прыжков на месте ночью под открытым небом. */
	private static void ufo(ServerPlayer player, State state, long now) {
		if (state.jumpWindow > 0 && --state.jumpWindow == 0) state.jumps = 0;
		boolean grounded = player.onGround();
		if (grounded) {
			state.groundX = player.getX();
			state.groundY = player.getY();
			state.groundZ = player.getZ();
		} else if (state.grounded && player.getY() > state.groundY + 0.1) {
			double dx = player.getX() - state.groundX;
			double dz = player.getZ() - state.groundZ;
			if (dx * dx + dz * dz > 0.25) state.jumps = 0;
			else {
				state.jumps++;
				state.jumpWindow = 40;
				long time = player.level().getDayTime() % 24000L;
				if (state.jumps >= 7 && now >= state.ufoReady && time > 13000 && time < 23000
						&& player.level().canSeeSky(player.blockPosition().above())) {
					state.jumps = 0;
					state.ufoReady = now + 20 * 60 * 10;
					abduct(player);
				}
			}
		}
		state.grounded = grounded;
	}

	private static void abduct(ServerPlayer player) {
		player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 2));
		player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300));
		Fx.particles(player, ParticleTypes.END_ROD, 60, 1.0);
		Fx.sound(player, "block.amethyst_block.chime", 2.0F, 1.8F);
		Fx.title(player, Component.translatable("wtf.secret.ufo.title"), Component.translatable("wtf.secret.ufo.subtitle"));
		Fx.give(player, new ItemStack(Items.EMERALD, 3));
		Achievements.grant(player, "ufo");
	}
}
