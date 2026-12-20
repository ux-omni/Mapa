package ux.omni.mapa.core.storage;

import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPRegionPixelData;
import ux.omni.mapa.core.util.LogUtil;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;

import static ux.omni.mapa.core.MPConstants.BLOCKS_PER_CANVAS_REGION;

public class MPRegionStorage {

    private final BufferedImage reusableImage;
    private final ImageWriter pngWriter;
    private final ImageWriteParam pngParams;
    private final Set<MPCoord> failedToLoadRegions = Collections.synchronizedSet(new HashSet<>());

    private static MPRegionStorage instance;

    public static MPRegionStorage get() {
        if (instance == null) {
            instance = new MPRegionStorage();
        }

        return instance;
    }

    private MPRegionStorage() {
        this.reusableImage = new BufferedImage(BLOCKS_PER_CANVAS_REGION, BLOCKS_PER_CANVAS_REGION, BufferedImage.TYPE_INT_ARGB);
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("png");
        this.pngWriter = writers.hasNext() ? writers.next() : null;
        if (pngWriter == null) {
            throw new IllegalStateException("No PNG writer available");
        }
        this.pngParams = pngWriter.getDefaultWriteParam();
        if (pngParams.canWriteCompressed()) {
            pngParams.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            pngParams.setCompressionQuality(1.0f);
        }
    }


    public Optional<MPRegionPixelData> loadRegion(MPCoord coord, File file) {

        if (!file.exists()) {
            return Optional.empty();
        }

        try {
            BufferedImage img = ImageIO.read(file);
            if (img == null) {
                LogUtil.warn("Invalid PNG file for region {} at {}", coord, file);
                return Optional.empty();
            }

            MPRegionPixelData region = new MPRegionPixelData();
            img.getRGB(
                    0, 0,
                    BLOCKS_PER_CANVAS_REGION,
                    BLOCKS_PER_CANVAS_REGION,
                    region.getPixels(),
                    0,
                    BLOCKS_PER_CANVAS_REGION
            );
            failedToLoadRegions.remove(coord); // Если успешно загружено, удаляем из списка неудачных
            return Optional.of(region);

        } catch (IOException e) {
            if (failedToLoadRegions.add(coord)) { // Логируем только если это новая ошибка для этой координаты
                LogUtil.error("Failed to load region {} from {}", coord, file);
            }
            return Optional.empty();
        }
    }


    public synchronized void saveRegionBlocking(MPCoord regionCoord, MPRegionPixelData region, File file) {
        if (region == null) return;
        saveRegionBlocking(regionCoord, region.getPixels(), file);
    }

    public synchronized void saveRegionBlocking(MPCoord regionCoord, int[] pixels, File file) {
        if (pixels == null) return;
        File tempFile = null;
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            tempFile = new File(file.getParentFile(), file.getName() + ".tmp");

            reusableImage.setRGB(
                    0, 0,
                    BLOCKS_PER_CANVAS_REGION,
                    BLOCKS_PER_CANVAS_REGION,
                    pixels,
                    0,
                    BLOCKS_PER_CANVAS_REGION
            );

            try (ImageOutputStream out = ImageIO.createImageOutputStream(tempFile)) {
                pngWriter.setOutput(out);
                pngWriter.write(null, new IIOImage(reusableImage, null, null), pngParams);
            } finally {
                pngWriter.reset();
            }

            Path tempPath = tempFile.toPath();
            Path targetPath = file.toPath();
            try {
                Files.move(tempPath, targetPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempPath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            LogUtil.error("Failed to save region {} to {}: {}", regionCoord, file, e.getMessage());
            if (tempFile != null && tempFile.exists()) {
                try {
                    tempFile.delete();
                } catch (Exception ignored) {}
            }
        }
    }
}
