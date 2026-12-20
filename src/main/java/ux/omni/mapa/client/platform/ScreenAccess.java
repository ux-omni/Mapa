package ux.omni.mapa.client.platform;

import ux.omni.mapa.client.ui.elements.UIScreen;

public abstract class ScreenAccess {

    public abstract void openNacScreen(UIScreen screen);

    public abstract void playSound(String sound, float volume, float pitch);
}
