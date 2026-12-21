package ux.omni.mapa.client.ui.screens.map;

import net.minecraft.core.lang.I18n;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.DrawMode;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.cache.NARegionPixelCache;
import ux.omni.mapa.client.io.MapExporter;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.client.platform.NAPainter;
import ux.omni.mapa.client.ui.elements.UIElementIconButton;
import ux.omni.mapa.client.ui.elements.UIScaleInfo;
import ux.omni.mapa.client.ui.elements.UIScreen;
import ux.omni.mapa.client.ui.layout.UIHorizontalLayout;
import ux.omni.mapa.client.ui.layout.UILayout;
import ux.omni.mapa.client.ui.screens.help.HelpScreen;
import ux.omni.mapa.client.ui.screens.settings.Settings;
import ux.omni.mapa.client.ui.screens.settings.SettingsOption;
import ux.omni.mapa.client.ui.screens.settings.SettingsScreen;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoint;
import ux.omni.mapa.client.ui.screens.waypoint.WaypointCreateScreen;
import ux.omni.mapa.client.ui.screens.waypoint.WaypointListScreen;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoints;
import ux.omni.mapa.client.ui.themes.UITheme;
import ux.omni.mapa.core.MPConstants;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.chunk.ChunkWrapper;
import ux.omni.mapa.core.data.MPBiome;
import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPEntity;
import org.lwjgl.input.Keyboard;

import java.util.Set;

import static ux.omni.mapa.client.texture.TextureProvider.*;

public class MapScreen extends UIScreen {

    private final MapViewport viewport = new MapViewport();
    private final NAPainter painter = MPClient.get().getPlatform().painter;
    private final MapStageRegions regionPainter = new MapStageRegions();
    private final MapStageSlime slimePainter = new MapStageSlime();
    private final MapStageGrid gridPainter = new MapStageGrid();
    private final MapStageEntities entitiesPainter = new MapStageEntities();
    private final MapStageWaypoints waypointsPainter = new MapStageWaypoints();

    private int activeLayer = 0;
    private long lastLeftClickTime = 0;
    private long lastRightClickTime = 0;

    private static final long DOUBLE_CLICK_TIME_THRESHOLD = 250;

    private boolean firstInit = false;

    public MapScreen(UIScreen parent) {
        super(parent);
        Waypoints.load();
        viewport.setZoom(Settings.defaultZoom);

    }

    @Override
    public void init(int width, int height) {
        super.init(width, height);
        viewport.initViewport(0, 0, width, height);

        if (!firstInit) {
            firstInit = true;
            MPEntity player = ClientWorldAccess.get().getPlayer();
            if (player != null) {
                viewport.centerOn((float) player.x * MPConstants.PIXELS_PER_CANVAS_UNIT, (float) player.z * MPConstants.PIXELS_PER_CANVAS_UNIT);
            }
        }

        UILayout leftLayout = new UIHorizontalLayout(5, 15, 5, false);

        I18n i18n = I18n.getInstance();

        UIElementIconButton closeButton = new UIElementIconButton(101, leftLayout, 20, 20, ICON_CROSS);
        closeButton.setHandler(btn -> MPClient.get().getPlatform().screen.openNacScreen(parent));
        closeButton.setTooltip(i18n.translateKey("mapa.ui.close"));
        addButton(closeButton);

        UIElementIconButton optionsButton = new UIElementIconButton(102, leftLayout, 20, 20, ICON_COG);
        optionsButton.setHandler(btn -> MPClient.get().getPlatform().screen.openNacScreen(new SettingsScreen(this)));
        optionsButton.setTooltip(i18n.translateKey("mapa.ui.options"));

        addButton(optionsButton);

        UIElementIconButton helpButton = new UIElementIconButton(106, leftLayout, 20, 20, ICON_HELP);
        helpButton.setHandler(btn -> MPClient.get().getPlatform().screen.openNacScreen(new HelpScreen(this)));
        helpButton.setTooltip(i18n.translateKey("mapa.ui.help"));
        addButton(helpButton);


        UILayout rightLayout = new UIHorizontalLayout(width - 25, 15, 5, true);


        UIElementIconButton waypointsButton = new UIElementIconButton(103, rightLayout, 20, 20, ICON_WAYPOINTS);
        waypointsButton.setHandler(btn -> MPClient.get().getPlatform().screen.openNacScreen(new WaypointListScreen(this)));
        waypointsButton.setTooltip(i18n.translateKey("mapa.ui.waypoints"));
        addButton(waypointsButton);

        UIElementIconButton slimeChunksButton = new UIElementIconButton(104, rightLayout, 20, 20, ICON_SLIME_ENABLED);
        if (!Settings.showSlimeChunks) {
            slimeChunksButton.setIcon(ICON_SLIME_DISABLED);
        }
        slimeChunksButton.setHandler(btn -> {
            Settings.showSlimeChunks = !Settings.showSlimeChunks;
            if (Settings.showSlimeChunks) {
                ((UIElementIconButton) btn).setIcon(ICON_SLIME_ENABLED);
            } else {
                ((UIElementIconButton) btn).setIcon(ICON_SLIME_DISABLED);
            }
            Settings.save();
        });
        slimeChunksButton.setTooltip(i18n.translateKey("mapa.ui.slimes"));
        addButton(slimeChunksButton);

        UIElementIconButton gridButton = new UIElementIconButton(107, rightLayout, 20, 20, ICON_GRID_ENABLED);
        gridButton.setTooltip(i18n.translateKey("mapa.ui.grid"));

        if (!Settings.mapGrid) {
            gridButton.setIcon(ICON_GRID_DISABLED);
        }

        gridButton.setHandler(btn -> {
            Settings.mapGrid = !Settings.mapGrid;
            if (Settings.mapGrid) {
                ((UIElementIconButton) btn).setIcon(ICON_GRID_ENABLED);
            } else {
                ((UIElementIconButton) btn).setIcon(ICON_GRID_DISABLED);
            }
            Settings.save();
        });
        addButton(gridButton);


        UIElementIconButton entityButton = new UIElementIconButton(105, rightLayout, 20, 20, 5);

        entityButton.setTooltip(i18n.translateKey("mapa.ui.entities") + ": " + i18n.translateKey("mapa.entity_mode." + Settings.entityDisplayMode.name().toLowerCase()));
        switch (Settings.entityDisplayMode) {
            case Player:
                entityButton.setIcon(ICON_ENTITY_PLAYER);
                break;
            case All:
                entityButton.setIcon(ICON_ENTITY_ALL);
                break;
            case Nothing:
                entityButton.setIcon(ICON_ENTITY_NONE);
                break;
        }

        entityButton.setHandler(btn -> {
            SettingsOption.ENTITY_DISPLAY.cycle();
            entityButton.setTooltip(i18n.translateKey("mapa.ui.entities") + ": " + i18n.translateKey("mapa.entity_mode." + Settings.entityDisplayMode.name().toLowerCase()));
            switch (Settings.entityDisplayMode) {
                case Player:
                    entityButton.setIcon(ICON_ENTITY_PLAYER);
                    break;
                case All:
                    entityButton.setIcon(ICON_ENTITY_ALL);
                    break;
                case Nothing:
                    entityButton.setIcon(ICON_ENTITY_NONE);
                    break;
            }
            Settings.save();
        });
        addButton(entityButton);


        if (!ClientWorldAccess.get().getWorldInfo().hasCeiling()) {
            UIElementIconButton modeButton = new UIElementIconButton(105, rightLayout, 20, 20, 5);
            modeButton.setTooltip(i18n.translateKey("mapa.ui.mode") + ": " + i18n.translateKey("mapa.mode." + Settings.mapRenderMode.name().toLowerCase()));

            switch (Settings.mapRenderMode) {
                case Day:
                    modeButton.setIcon(ICON_DAY);
                    break;
                case Night:
                    modeButton.setIcon(ICON_NIGHT);
                    break;
                case Cave:
                    modeButton.setIcon(ICON_CAVE);
                    break;
                case Auto:
                    modeButton.setIcon(ICON_AUTO);
                    break;
            }

            modeButton.setHandler(btn -> {
                if (!ClientWorldAccess.get().getWorldInfo().hasCeiling()) {
                    SettingsOption.MAP_RENDER_MODE.cycle();
                    modeButton.setTooltip(i18n.translateKey("mapa.ui.mode") + ": " + i18n.translateKey("mapa.mode." + Settings.mapRenderMode.name().toLowerCase()));

                    switch (Settings.mapRenderMode) {
                        case Day:
                            modeButton.setIcon(ICON_DAY);
                            break;
                        case Night:
                            modeButton.setIcon(ICON_NIGHT);
                            break;
                        case Cave:
                            modeButton.setIcon(ICON_CAVE);
                            break;
                        case Auto:
                            modeButton.setIcon(ICON_AUTO);
                            break;
                    }
                    Settings.save();
                }
            });
            addButton(modeButton);
        }


    }


    @Override
    public void tick() {
        super.tick();

        if (ClientWorldAccess.get().getWorldInfo().hasCeiling()) {
            activeLayer = 2;
            return;
        }

        switch (Settings.mapRenderMode) {
            case Day:
                activeLayer = 0;
                break;
            case Night:
                activeLayer = 1;
                break;
            case Cave:
                activeLayer = 2;
                break;
            case Auto: {
                long time = ClientWorldAccess.get().getWorldInfo().getTime() % 24000L;
                boolean day = time < 12000L;

                MPEntity player = ClientWorldAccess.get().getPlayer();
                ChunkWrapper chunk = ClientWorldAccess.get().getChunk(
                        MPCoord.from(player.chunkX, player.chunkZ)
                );

                int skyLight = chunk != null ? chunk.getSkyLight(
                        player.localX,
                        (int) Math.floor(player.y),
                        player.localZ
                ) : 0;

                if (skyLight == 0) {
                    activeLayer = 2;
                } else {
                    activeLayer = day ? 0 : 1;
                }
            }
            break;
            default:
                break;
        }

    }

    @Override
    public void render(int mouseX, int mouseY, float delta, UIScaleInfo scaleInfo) {
        painter.drawRect(0, 0, width, height, UITheme.PANEL_BG);

        MPClient client = MPClient.get();
        if (client == null || !client.isInWorld() || MPPaths.getWorldDataPath() == null) {
            super.render(mouseX, mouseY, delta, scaleInfo);
            return;
        }


        viewport.updateMouse(mouseX, mouseY);
        viewport.begin(scaleInfo);

        MapContext ctx = viewport.getContext();
        Set<Long> visible = viewport.computeVisibleRegions();


        regionPainter.draw(ctx, visible, activeLayer);
        slimePainter.draw(ctx, visible, activeLayer);
        gridPainter.draw(ctx, visible, activeLayer);
        entitiesPainter.setDisplayMode(Settings.entityDisplayMode);
        entitiesPainter.showLabels = true;
        waypointsPainter.draw(ctx, visible, activeLayer);
        entitiesPainter.draw(ctx, visible, activeLayer);
        renderMouseBlockHighlight(ctx);
        viewport.end();


        renderDebugInfo(ctx);
        renderMouseBlockInfo(ctx);
        super.render(mouseX, mouseY, delta, scaleInfo);
    }

    public void renderMouseBlockHighlight(MapContext ctx) {
        MPCoord bc = getMouseBlock(ctx);

        double px = (bc.x - 1) * MPConstants.PIXELS_PER_CANVAS_UNIT;
        double pz = (bc.z - 1) * MPConstants.PIXELS_PER_CANVAS_UNIT;

        double size = MPConstants.PIXELS_PER_CANVAS_UNIT;

        TessellatorGeneral t = GLRenderer.getTessellator();
        t.startDrawing(DrawMode.LINE_LOOP);
        t.setColor4f(1f, 1f, 0f, 0.5f);
        t.addVertex(px, pz, 0);
        t.addVertex(px + size, pz, 0);
        t.addVertex(px + size, pz + size, 0);
        t.addVertex(px, pz + size, 0);
        t.draw();
    }


    private void renderMouseBlockInfo(MapContext ctx) {
        MPCoord bc = getMouseBlock(ctx);
        MPBiome biome = ClientWorldAccess.get().getBiome(bc);
        String text = "(" + bc.x + ", " + bc.z + ") | " + biome.name + " |";

        NAPainter p = MPClient.get().getPlatform().painter;

        int padding = 4;
        int textW = p.getStringWidth(text);
        int textH = 8;

        int tx = (width - textW) / 2;
        int ty = height - textH - padding - 6;

        p.drawRect(tx - padding, ty - padding, tx + textW + padding, ty + textH + padding, 0xF0100010);
        p.drawRect(tx - padding, ty - padding, tx + textW + padding, ty - padding + 1, 0x505000FF);
        p.drawRect(tx - padding, ty + textH + padding - 1, tx + textW + padding, ty + textH + padding, 0x505000FF);

        p.drawStringWithShadow(text, tx, ty, 0xFFFFFFFF);
    }


    public MPCoord getMouseBlock(MapContext ctx) {

        float pivotX = ctx.canvasW / 2f;
        float pivotY = ctx.canvasH / 2f;

        float x = ctx.mouseX - ctx.canvasX;
        float y = ctx.mouseY - ctx.canvasY;

        x -= pivotX;
        y -= pivotY;

        float cos = (float) Math.cos(-ctx.rotation);
        float sin = (float) Math.sin(-ctx.rotation);

        float rx = x * cos - y * sin;
        float ry = x * sin + y * cos;

        rx /= ctx.zoom;
        ry /= ctx.zoom;

        rx += pivotX;
        ry += pivotY;

        float worldX = ctx.scrollX + rx;
        float worldZ = ctx.scrollY + ry;

        int blockX = (int) Math.floor(worldX / MPConstants.PIXELS_PER_CANVAS_UNIT) + 1;
        int blockZ = (int) Math.floor(worldZ / MPConstants.PIXELS_PER_CANVAS_UNIT) + 1;

        return new MPCoord(blockX, blockZ);
    }


    @Override
    public void mouseDown(int x, int y, int button) {
        super.mouseDown(x, y, button);

        long now = System.currentTimeMillis();

        if (button == 0) {
            if (now - lastLeftClickTime <= DOUBLE_CLICK_TIME_THRESHOLD) {
                MapContext ctx = viewport.getContext();
                MPCoord blockCoord = getMouseBlock(ctx);
                MPClient.get().getPlatform().screen.openNacScreen(
                        new WaypointCreateScreen(this, blockCoord.x, blockCoord.z)
                );
                return;
            }

            lastLeftClickTime = now;
            viewport.dragStart(x, y);
            return;
        }

        if (button == 1) {
            if (now - lastRightClickTime <= DOUBLE_CLICK_TIME_THRESHOLD) {
                long tempCount = Waypoints.getAll().stream()
                        .filter(w -> w.temp).count();

                String name = I18n.getInstance().translateKey("mapa.ui.waypoint.prefix") + (tempCount + 1);

                MapContext ctx = viewport.getContext();
                MPCoord blockCoord = getMouseBlock(ctx);

                Waypoint wp = new Waypoint(name, blockCoord.x, 0, blockCoord.z, WaypointCreateScreen.getRandomDistinctColor(), true);
                wp.iconIndex = 1;
                Waypoints.add(wp);
                return;
            }


            lastRightClickTime = now;
            viewport.rotateStart(x, y);
        }
    }


    @Override
    public void mouseDrag(int x, int y, int button) {
        super.mouseDrag(x, y, button);
        if (button == 0) viewport.dragMove(x, y);
        if (button == 1) viewport.rotateMove(x, y);
    }

    @Override
    public void mouseUp(int x, int y, int button) {
        super.mouseUp(x, y, button);
        if (button == 0) viewport.dragEnd();
        if (button == 1) viewport.rotateEnd();
    }

    @Override
    public void mouseScroll(int amount) {
        viewport.zoom(amount);
    }

    @Override
    public void keyPressed(char character, int keyCode) {
        super.keyPressed(character, keyCode);

        if (keyCode == Keyboard.KEY_SPACE) {
            viewport.setRotation(0);
            MPEntity player = ClientWorldAccess.get().getPlayer();
            if (player != null) {
                viewport.centerOn((float) player.x * 8f, (float) player.z * 8f);
            }
        }

        if (keyCode == Keyboard.KEY_P) {
            MapExporter.exportMapLayer(activeLayer);
        }
    }

    private void renderDebugInfo(MapContext ctx) {
        if (!Settings.debugInfo) return;

        I18n i18n = I18n.getInstance();
        int y = 30;
        painter.drawString(i18n.translateKey("mapa.debug.canvas"), 5, y, 0xFFFFFF);
        y += 10;
        painter.drawString(String.format(i18n.translateKey("mapa.debug.size") + ": %d x %d", ctx.canvasW, ctx.canvasH), 5, y, 0xFFFFFF);
        y += 10;
        painter.drawString(String.format(i18n.translateKey("mapa.debug.scroll") + ": %.2f, %.2f", ctx.scrollX, ctx.scrollY), 5, y, 0xFFFFFF);
        y += 10;
        painter.drawString(String.format(i18n.translateKey("mapa.debug.zoom") + ": %.2f", ctx.zoom), 5, y, 0xFFFFFF);

        y += 15;
        painter.drawString(i18n.translateKey("mapa.debug.cache"), 5, y, 0xFFFFFF);
        y += 10;
        painter.drawString(String.format(i18n.translateKey("mapa.debug.cache_size") + ": r=%d, t=%d", NARegionPixelCache.get().getRegionCount(), NARegionPixelCache.get().getTotalCount()), 5, y, 0xFFFFFF);
        y += 10;
        painter.drawString(String.format(i18n.translateKey("mapa.debug.queue") + ": %d", NARegionPixelCache.get().getDirtyQueueSize()), 5, y, 0xFFFFFF);
        y += 10;
    }
}
