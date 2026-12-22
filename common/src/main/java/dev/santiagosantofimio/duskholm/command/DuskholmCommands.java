package dev.santiagosantofimio.duskholm.command;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.santiagosantofimio.duskholm.block.TelescopeBlock;
import dev.santiagosantofimio.duskholm.world.DuskholmDimensions;
import dev.santiagosantofimio.duskholm.world.SkyEvent;
import dev.santiagosantofimio.duskholm.world.StarMaps;
import dev.santiagosantofimio.duskholm.world.SkyShow;
import com.mojang.brigadier.CommandDispatcher;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.world.DuskholmSavedData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.network.chat.Component;

public final class DuskholmCommands {

	private DuskholmCommands() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("duskholm")
				.then(Commands.literal("reload")
						.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
						.executes(context -> {
							DuskholmConfig.reload();
							context.getSource().sendSuccess(() -> Component.translatable("command.duskholm.reload"), true);
							return 1;
						}))
				.then(Commands.literal("sky")
						.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
						.executes(context -> {
							context.getSource().sendSuccess(() -> TelescopeBlock.forecast(DuskholmSavedData.get(context.getSource().getServer()).sky()), false);
							return 1;
						})
						.then(Commands.literal("starfall").executes(context -> sky(context.getSource(), SkyEvent.STARFALL)))
						.then(Commands.literal("eclipse").executes(context -> sky(context.getSource(), SkyEvent.ECLIPSE)))
						.then(Commands.literal("clear").executes(context -> sky(context.getSource(), SkyEvent.NONE))))
				.then(places())
				.then(Commands.literal("status")
						.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
						.executes(context -> {
							int defeated = DuskholmSavedData.get(context.getSource().getServer()).bossDefeatedCount();
							context.getSource().sendSuccess(() -> Component.translatable("command.duskholm.status", defeated), false);
							return defeated;
						})));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> places() {
		LiteralArgumentBuilder<CommandSourceStack> places = Commands.literal("locate")
				.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)));
		for (String target : StarMaps.TARGETS) {
			places.then(Commands.literal(target).executes(context -> locate(context.getSource(), target)));
		}
		return places;
	}

	private static int locate(CommandSourceStack source, String target) {
		ServerLevel level = source.getServer().getLevel(DuskholmDimensions.DUSKHOLM);
		BlockPos place = level == null ? null
				: StarMaps.find(level, new BlockPos((int) source.getPosition().x, 64, (int) source.getPosition().z), target,
						DuskholmConfig.get().starMapRadius(), false);
		if (place == null) {
			source.sendFailure(Component.translatable("command.duskholm.locate_nothing", target));
			return 0;
		}
		source.sendSuccess(() -> Component.translatable("command.duskholm.locate", target, place.getX(), place.getZ()), false);
		return 1;
	}

	private static int sky(CommandSourceStack source, SkyEvent event) {
		ServerLevel level = source.getServer().getLevel(DuskholmDimensions.DUSKHOLM);
		if (level == null) {
			return 0;
		}
		SkyShow.force(level, event);
		source.sendSuccess(() -> Component.translatable("command.duskholm.sky_" + event.key()), true);
		return 1;
	}
}
