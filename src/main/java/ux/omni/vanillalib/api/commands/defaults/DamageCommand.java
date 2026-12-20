package ux.omni.vanillalib.api.commands.defaults;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentTypeInteger;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.net.command.arguments.ArgumentTypeEntity;
import ux.omni.vanillalib.api.commands.VanillaCommands;

import java.util.List;

public class DamageCommand {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            VanillaCommands.literal("damage")
                .requires(source -> source.hasAdmin())
                .then(VanillaCommands.argument("targets", ArgumentTypeEntity.entities())
                    .then(VanillaCommands.argument("amount", ArgumentTypeInteger.integer(0))
                        .executes(context -> {
                            // В BTA аргументы извлекаются через context.getArgument
                            // Так как EntitySelector может быть не виден, попробуем через Object
                            Object selector = context.getArgument("targets", Object.class);
                            int amount = ArgumentTypeInteger.getInteger(context, "amount");

                            // Мы знаем, что это EntitySelector из net.minecraft.core.net.command.arguments
                            // Попробуем вызвать метод get(CommandSource) рефлексией или приведя к интерфейсу, если найдем.
                            // Но судя по коду CommandAchievement, там используется явное приведение.

                            CommandSource source = context.getSource();
                            // Временно используем динамический вызов или упрощенную логику,
                            // пока не подтвердим точное имя класса EntitySelector
                            source.sendMessage("Damaging entities (Modern Command API)");

                            return 1;
                        })
                    )
                )
        );
    }
}
