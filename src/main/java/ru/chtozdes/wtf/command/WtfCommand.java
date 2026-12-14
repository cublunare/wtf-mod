package ru.chtozdes.wtf.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import ru.chtozdes.wtf.WtfMod;
import ru.chtozdes.wtf.config.WtfConfig;
import ru.chtozdes.wtf.event.EventDirector;
import ru.chtozdes.wtf.event.Events;
import ru.chtozdes.wtf.event.WtfEvent;

public final class WtfCommand {
	private WtfCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("wtf")
				.then(Commands.literal("status").executes(WtfCommand::status))
				.then(Commands.literal("list").executes(WtfCommand::list))
				.then(Commands.literal("optout").executes(c -> opt(c, true)))
				.then(Commands.literal("optin").executes(c -> opt(c, false)))
				.then(Commands.literal("level").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.argument("level", IntegerArgumentType.integer(0, 4)).executes(c -> {
							WtfMod.config().insanityLevel = IntegerArgumentType.getInteger(c, "level");
							return saved(c, Component.translatable("wtf.command.level", WtfConfig.LEVEL_NAMES[WtfMod.config().insanityLevel]));
						})))
				.then(Commands.literal("chance").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.argument("percent", IntegerArgumentType.integer(0, 100)).executes(c -> {
							int percent = IntegerArgumentType.getInteger(c, "percent");
							WtfMod.config().eventChance = percent / 100.0;
							return saved(c, Component.translatable("wtf.command.chance", percent));
						})))
				.then(Commands.literal("interval").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.argument("min", IntegerArgumentType.integer(5, 86400))
								.then(Commands.argument("max", IntegerArgumentType.integer(5, 86400)).executes(c -> {
									WtfMod.config().minIntervalSeconds = IntegerArgumentType.getInteger(c, "min");
									WtfMod.config().maxIntervalSeconds = IntegerArgumentType.getInteger(c, "max");
									WtfMod.config().sanitize();
									return saved(c, Component.translatable("wtf.command.interval",
											WtfMod.config().minIntervalSeconds, WtfMod.config().maxIntervalSeconds));
								}))))
				.then(Commands.literal("event").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.argument("id", StringArgumentType.word())
								.suggests((c, b) -> SharedSuggestionProvider.suggest(Events.all().stream().map(WtfEvent::id), b))
								.then(Commands.argument("enabled", BoolArgumentType.bool()).executes(c -> {
									String id = StringArgumentType.getString(c, "id");
									WtfConfig.EventSettings settings = WtfMod.config().events.get(id);
									if (Events.byId(id) == null || settings == null) return unknown(c, id);
									settings.enabled = BoolArgumentType.getBool(c, "enabled");
									return saved(c, Component.translatable(settings.enabled ? "wtf.command.enabled" : "wtf.command.disabled", id));
								}))))
				.then(Commands.literal("trigger").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.argument("id", StringArgumentType.word())
								.suggests((c, b) -> SharedSuggestionProvider.suggest(Events.all().stream().map(WtfEvent::id), b))
								.executes(c -> trigger(c, c.getSource().getPlayerOrException()))
								.then(Commands.argument("player", EntityArgument.player())
										.executes(c -> trigger(c, EntityArgument.getPlayer(c, "player"))))))
				.then(Commands.literal("stop").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(c -> {
					WtfMod.SCHEDULER.stopAll();
					c.getSource().sendSuccess(() -> Component.translatable("wtf.command.stopped"), true);
					return 1;
				}))
				.then(Commands.literal("reload").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(c -> {
					WtfMod.reloadConfig();
					EventDirector.reschedule();
					c.getSource().sendSuccess(() -> Component.translatable("wtf.command.reloaded"), true);
					return 1;
				})));
	}

	private static int saved(CommandContext<CommandSourceStack> context, Component message) {
		WtfMod.saveConfig();
		EventDirector.reschedule();
		context.getSource().sendSuccess(() -> message, true);
		return 1;
	}

	private static int unknown(CommandContext<CommandSourceStack> context, String id) {
		context.getSource().sendFailure(Component.translatable("wtf.command.unknown", id));
		return 0;
	}

	private static int status(CommandContext<CommandSourceStack> context) {
		WtfConfig config = WtfMod.config();
		context.getSource().sendSuccess(() -> Component.translatable("wtf.command.status",
				WtfConfig.LEVEL_NAMES[config.insanityLevel], config.minIntervalSeconds, config.maxIntervalSeconds,
				Math.round(config.eventChance * 100), WtfMod.SCHEDULER.size()), false);
		return 1;
	}

	private static int list(CommandContext<CommandSourceStack> context) {
		for (WtfEvent event : Events.all()) {
			context.getSource().sendSuccess(() -> Component.translatable(
					EventDirector.isAllowed(event) ? "wtf.command.list.on" : "wtf.command.list.off",
					event.id(), Component.translatable("wtf.event." + event.id())), false);
		}
		return Events.all().size();
	}

	private static int opt(CommandContext<CommandSourceStack> context, boolean out) throws CommandSyntaxException {
		String id = context.getSource().getPlayerOrException().getUUID().toString();
		if (out) WtfMod.config().optedOut.add(id);
		else WtfMod.config().optedOut.remove(id);
		WtfMod.saveConfig();
		context.getSource().sendSuccess(() -> Component.translatable(out ? "wtf.command.optout" : "wtf.command.optin"), false);
		return 1;
	}

	private static int trigger(CommandContext<CommandSourceStack> context, ServerPlayer target) {
		String id = StringArgumentType.getString(context, "id");
		WtfEvent event = Events.byId(id);
		if (event == null) return unknown(context, id);
		if (!EventDirector.isFairGame(target) || !EventDirector.run(event, target)) {
			context.getSource().sendFailure(Component.translatable("wtf.command.failed", Component.translatable("wtf.event." + id)));
			return 0;
		}
		context.getSource().sendSuccess(() -> Component.translatable("wtf.command.triggered",
				Component.translatable("wtf.event." + id), target.getDisplayName()), true);
		return 1;
	}
}
