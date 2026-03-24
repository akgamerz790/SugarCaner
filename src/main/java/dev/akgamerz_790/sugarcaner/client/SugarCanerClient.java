package dev.akgamerz_790.sugarcaner.client;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import dev.akgamerz_790.sugarcaner.SugarCaner;

public class SugarCanerClient implements ClientModInitializer {

    private static final int RADIUS = 6;
    private int delay = 0;

    @Override
    public void onInitializeClient() {

        // 🧾 Register command /sg
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal("sg").executes(ctx -> {

                SugarCaner.ENABLED = !SugarCaner.ENABLED;

                MinecraftClient client = MinecraftClient.getInstance();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("SugarCaner: " + (SugarCaner.ENABLED ? "§aON" : "§cOFF")),
                            false
                    );
                }

                return Command.SINGLE_SUCCESS;
            }));
        });

        // 🔄 Tick scanner
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!SugarCaner.ENABLED) return;
            if (client.player == null || client.world == null) return;

            // ⏱️ small delay
            if (delay++ < 2) return;
            delay = 0;

            BlockPos playerPos = client.player.getBlockPos();

            for (BlockPos pos : BlockPos.iterate(
                    playerPos.add(-RADIUS, -2, -RADIUS),
                    playerPos.add(RADIUS, 3, RADIUS))) {

                if (client.world.getBlockState(pos).isOf(Blocks.SUGAR_CANE)) {

                    // only top block of 2+ stack
                    if (!client.world.getBlockState(pos.up()).isOf(Blocks.SUGAR_CANE)
                            && client.world.getBlockState(pos.down()).isOf(Blocks.SUGAR_CANE)) {

                        client.interactionManager.attackBlock(pos, client.player.getHorizontalFacing());
                        client.player.swingHand(client.player.getActiveHand());

                        return; // one per tick cycle
                    }
                }
            }
        });
    }
}