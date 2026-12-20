package ux.omni.vanillalib.api.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Callback for registering objects into modern-style registries.
 */
@FunctionalInterface
public interface RegistryRegistrationCallback {
    List<RegistryRegistrationCallback> LISTENERS = new ArrayList<>();

    void onRegister();

    static void register(RegistryRegistrationCallback callback) {
        LISTENERS.add(callback);
    }

    static void runAll() {
        for (RegistryRegistrationCallback listener : LISTENERS) {
            listener.onRegister();
        }
    }
}
