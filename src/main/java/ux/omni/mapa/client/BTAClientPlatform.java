package ux.omni.mapa.client;

import net.minecraft.client.option.GameSettings;
import ux.omni.mapa.client.platform.ClientPlatform;
import ux.omni.mapa.client.platform.ScreenAccess;
import ux.omni.mapa.client.ui.elements.UIScaleInfo;
import ux.omni.mapa.client.ui.elements.UIScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ScaledResolution;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.util.debug.DebugRender;
import net.minecraft.core.sound.SoundCategory;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class BTAClientPlatform extends ClientPlatform {
    public BTAClientPlatform() {
        super(new BTAPainter(), new ScreenAccess() {
            @Override
            public void openNacScreen(UIScreen screen) {
                Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
                if (screen == null) {
                    mc.displayScreen(null);
                } else {
                    mc.displayScreen(new Screen() {
                        @Override
                        public void init() {
                            super.init();
                            screen.init(width, height);
                            Keyboard.enableRepeatEvents(true);
                        }

                        @Override
                        public void removed() {
                            Keyboard.enableRepeatEvents(false);
                            screen.onClose();
                        }

                        @Override
                        public void tick() {
                            screen.tick();
                        }

                        @Override
                        public void render(int mouseX, int mouseY, float delta) {
                            ScaledResolution ss = mc.resolution;
                            UIScaleInfo info = new UIScaleInfo(ss.getScale(), ss.getScaledWidthScreenCoords(), ss.getScaledHeightScreenCoords());
                            screen.render(mouseX, mouseY, delta, info);
                        }

                        @Override
                        public void updateEvents() {
                            int x = Mouse.getX() * width / mc.gameWindow.getWidthPixels();
                            int y = height - Mouse.getY() * height / mc.gameWindow.getHeightPixels() - 1;
                            while (Mouse.next()) {
                                x = Mouse.getEventX() * width / mc.gameWindow.getWidthPixels();
                                y = height - Mouse.getEventY() * height / mc.gameWindow.getHeightPixels() - 1;
                                screen.handleRawMouseEvent(x, y, Mouse.getEventButton(), Mouse.getEventButtonState(), Mouse.getEventDWheel());
                            }

                            while (Keyboard.next()) {
                                if (!Keyboard.getEventKeyState() || !GameSettings.SHOW_FRAME_TIMES.isTrue() || !DebugRender.keyPressed(Keyboard.getEventKey())) {
                                    int eventKey = Keyboard.getEventKey();
                                    char eventChar = Keyboard.getEventCharacter();
                                    if (eventKey == 0 && Character.isDefined(eventChar)) {
                                        this.keyPressed(eventChar, eventKey, x, y);
                                        continue;
                                    }

                                    if (Keyboard.getEventKeyState()) {
                                        this.keyPressed(eventChar, eventKey, x, y);
                                    }
                                }
                            }
                        }

                        @Override
                        public void keyPressed(char eventCharacter, int eventKey, int mx, int my) {
                            screen.keyPressed(eventCharacter, eventKey);
                        }


                        @Override
                        public void selectNextField() {
                            screen.handleTab();
                        }

                        @Override
                        public boolean isPauseScreen() {
                            return false;
                        }
                    });
                }
            }

            @Override
            public void playSound(String sound, float volume, float pitch) {
                Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
                mc.sndManager.playSound(sound, SoundCategory.GUI_SOUNDS, volume, pitch);
            }
        });
    }
}
