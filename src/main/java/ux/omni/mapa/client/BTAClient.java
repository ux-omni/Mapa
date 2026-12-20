package ux.omni.mapa.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.options.components.*;
import net.minecraft.client.gui.options.data.OptionsPage;
import net.minecraft.client.gui.options.data.OptionsPages;
import net.minecraft.client.input.InputDevice;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import org.lwjgl.input.Keyboard;
import ux.omni.mapa.BTABlockAccess;
import ux.omni.mapa.client.platform.BlockAccess;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.client.ui.screens.settings.Settings;
import ux.omni.mapa.core.MPCore;

public class BTAClient {

    public static final KeyBinding KEY_MAP = GameSettings.register(
            new KeyBinding("mapa.key.map")
                    .setDefault(InputDevice.keyboard, Keyboard.KEY_M)
    );

    public static final KeyBinding KEY_WAYPOINTS = GameSettings.register(
            new KeyBinding("mapa.key.waypoints")
                    .setDefault(InputDevice.keyboard, Keyboard.KEY_J)
    );

    public static final KeyBinding KEY_ADD_WAYPOINT = GameSettings.register(
            new KeyBinding("mapa.key.add_waypoint")
                    .setDefault(InputDevice.keyboard, Keyboard.KEY_K)
    );

    public static final KeyBinding KEY_MINIMAP_ENLARGE = GameSettings.register(
            new KeyBinding("mapa.key.minimap_enlarge")
                    .setDefault(InputDevice.keyboard, Keyboard.KEY_X)
    );


    public static void setup() {
        BlockAccess.set(new BTABlockAccess());
        ClientWorldAccess.set(new BTAClientWorldAccess());
        MPCore.init(FabricLoader.getInstance().getGameDir());
        MPCore.startClient(new BTAClientPlatform());
        Settings.load();
    }

    private static boolean optionsRegistered = false;

    public static synchronized void registerOptions() {
        if (optionsRegistered) return;
        if (Items.MAP == null) return;
        optionsRegistered = true;

        OptionsPages.init();

        // 1. Add controls category to default CONTROLS page
        OptionsPages.CONTROLS.withComponent(
                new OptionsCategory("mapa.options.category.keybinds")
                        .withComponent(new KeyBindingComponent(KEY_MAP))
                        .withComponent(new KeyBindingComponent(KEY_WAYPOINTS))
                        .withComponent(new KeyBindingComponent(KEY_ADD_WAYPOINT))
                        .withComponent(new KeyBindingComponent(KEY_MINIMAP_ENLARGE))
        );

        // 2. Register dedicated Mapa OptionsPage
        OptionsPages.register(
                new OptionsPage("mapa.options.title", new ItemStack(Items.MAP))
                        .withComponent(
                                new OptionsCategory("mapa.options.category.map")
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_MAP_GRID, "mapa.ui.grid"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_SHOW_SLIME_CHUNKS, "mapa.ui.slimes"))
                                        .withComponent(new ToggleableOptionComponent<>(Settings.OPTION_MAP_RENDER_MODE, "mapa.ui.mode"))
                                        .withComponent(new ToggleableOptionComponent<>(Settings.OPTION_MAP_ENTITY_DISPLAY, "mapa.ui.entities"))
                                        .withComponent(new FloatOptionComponent(Settings.OPTION_DEFAULT_ZOOM, 0.05f, 2.0f, "mapa.ui.settings.zoom.default"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_SHOW_WAYPOINT_LABELS, "options.mapa.show_waypoint_labels"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_SHOW_PLAYER_NAMES, "options.mapa.show_player_names"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_DEATH_WAYPOINT, "options.mapa.death_waypoint"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_DEBUG_INFO, "mapa.option.debug_info"))
                        )
                        .withComponent(
                                new OptionsCategory("mapa.options.category.minimap")
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_MINIMAP_ENABLED, "mapa.option.minimap_enabled"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_MINIMAP_ROTATE, "mapa.option.minimap_rotate"))
                                        .withComponent(new ToggleableOptionComponent<>(Settings.OPTION_MINIMAP_POSITION, "mapa.option.minimap_position"))
                                        .withComponent(new ToggleableOptionComponent<>(Settings.OPTION_MINIMAP_FRAME, "mapa.option.minimap_frame"))
                                        .withComponent(new FloatOptionComponent(Settings.OPTION_MINIMAP_OPACITY, 0.2f, 1.0f, "options.mapa.minimap_opacity"))
                                        .withComponent(new ToggleableOptionComponent<>(Settings.OPTION_MINIMAP_RENDER_MODE, "mapa.ui.mode"))
                                        .withComponent(new ToggleableOptionComponent<>(Settings.OPTION_MINIMAP_ENTITY_DISPLAY, "mapa.ui.entities"))
                                        .withComponent(new FloatOptionComponent(Settings.OPTION_MINIMAP_ZOOM, 0.005f, 1.5f, "mapa.ui.settings.zoom.minimap"))
                                        .withComponent(new FloatOptionComponent(Settings.OPTION_MINIMAP_SCALE, 0.5f, 4.0f, "mapa.ui.settings.scale.minimap"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_MINIMAP_GRID, "options.mapa.minimap_grid"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_MINIMAP_SHOW_COORDINATES, "options.mapa.minimap_show_coords"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_MINIMAP_SHOW_BIOME, "options.mapa.minimap_show_biome"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_MINIMAP_SHOW_DIRECTION, "options.mapa.minimap_show_direction"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_MINIMAP_SHOW_WAYPOINTS, "options.mapa.minimap_show_waypoints"))
                                        .withComponent(new BooleanOptionComponent(Settings.OPTION_MINIMAP_WAYPOINT_EDGE, "options.mapa.minimap_waypoint_edge"))
                                        .withComponent(new FloatOptionComponent(Settings.OPTION_WAYPOINT_SCALE, 0.2f, 2.0f, "mapa.option.waypoint_scale"))
                                        .withComponent(new FloatOptionComponent(Settings.OPTION_PLAYER_SCALE, 0.2f, 2.0f, "mapa.option.player_scale"))
                                        .withComponent(new FloatOptionComponent(Settings.OPTION_ENLARGED_MINIMAP_ZOOM, 0.005f, 0.10f, "options.mapa.enlarged_minimap_zoom"))
                                        .withComponent(new FloatOptionComponent(Settings.OPTION_ENLARGED_MINIMAP_SCALE, 0.5f, 0.95f, "options.mapa.enlarged_minimap_scale"))
                        )
                        .withComponent(
                                new OptionsCategory("mapa.options.category.keybinds")
                                        .withComponent(new KeyBindingComponent(KEY_MAP))
                                        .withComponent(new KeyBindingComponent(KEY_WAYPOINTS))
                                        .withComponent(new KeyBindingComponent(KEY_ADD_WAYPOINT))
                                        .withComponent(new KeyBindingComponent(KEY_MINIMAP_ENLARGE))
                        )
        );
    }

}
