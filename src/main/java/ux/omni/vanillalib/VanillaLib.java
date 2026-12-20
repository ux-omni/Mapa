package ux.omni.vanillalib;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.net.command.CommandSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ux.omni.vanillalib.api.commands.VanillaCommands;
import ux.omni.vanillalib.api.commands.defaults.DamageCommand;
import ux.omni.vanillalib.api.commands.defaults.DebugCommands;
import ux.omni.vanillalib.api.commands.defaults.TestReachCommand;
import ux.omni.vanillalib.api.core.VanillaRegistries;

public class VanillaLib implements ModInitializer {
	public static final String MOD_ID = "vanillalib";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// Добавляем публичный статический CommandDispatcher для клиентских команд
	public static final CommandDispatcher<CommandSource> CLIENT_COMMAND_DISPATCHER = new CommandDispatcher<>();

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Vanilla Lib...");

		// 1. Run all registry callbacks
		VanillaRegistries.init();

		// 2. Register modern commands
		VanillaCommands.register(DamageCommand::register);

		// 3. Register client-only commands (work on any server)
		VanillaCommands.registerClient(TestReachCommand::register);
		VanillaCommands.registerClient(DebugCommands::register);

		// Инициализируем клиентский диспетчер после регистрации всех клиентских команд
		VanillaCommands.registerClientToDispatcher(CLIENT_COMMAND_DISPATCHER);
	}
}
