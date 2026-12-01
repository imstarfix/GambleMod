package dev.gamble;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;

public class GambleMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Client-side command: handled on your machine, never sent to the server.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("gamble").executes(ctx -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    // open on the next tick so the chat screen has finished closing
                    mc.send(() -> mc.setScreen(new HubScreen()));
                    return 1;
                })));
    }
}
