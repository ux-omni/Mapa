package ux.omni.mapa;

import net.fabricmc.api.ClientModInitializer;
import turniplabs.halplibe.util.ClientStartEntrypoint;
import turniplabs.halplibe.util.OptionsInitEntrypoint;
import ux.omni.mapa.client.BTAClient;

public class mapaClient implements ClientModInitializer, ClientStartEntrypoint, OptionsInitEntrypoint {

    @Override
    public void onInitializeClient() {
        BTAClient.setup();
    }

    @Override
    public void initOptions() {
        // Trigger BTAClient and Settings class loading so all keys and options register in GameSettings
        if (BTAClient.KEY_MAP == null) return;
    }

    @Override
    public void beforeClientStart() {
    }

    @Override
    public void afterClientStart() {
        BTAClient.registerOptions();
    }
}
