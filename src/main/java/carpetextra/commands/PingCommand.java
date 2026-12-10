package carpetextra.commands;

import carpet.utils.CommandHelper;
import carpetextra.CarpetExtraSettings;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.literal;

public class PingCommand
{
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher)
    {
        LiteralArgumentBuilder<ServerCommandSource> command = literal("ping").
                // since 26.4 command requirements must be permission checks, so the player check is done on execution
                requires(CommandHelper.requireCondition(() -> CarpetExtraSettings.commandPing)).
                        executes( c ->
                        {
                            ServerPlayerEntity player = c.getSource().getPlayerOrThrow();
                            int ping = player.networkHandler.getLatency();
                            c.getSource().sendFeedback(() -> Text.literal("Your ping is: " + ping + " ms"), false);
                            return 1;
                        });
        
        dispatcher.register(command);
    }
}
