package com.greendrop.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;

@Service
public class ScanService {

    public static enum BottleSize { SMALL, MEDIUM, LARGE }
    public static enum Material { PLASTIC, METAL }

    public static class ScanResult {
        public BottleSize size;
        public Material material;
        public int points;
    }

    public ScanResult analyzeAndScore(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        long sizeBytes = file.getSize();
        BottleSize size = estimateSize(filename, sizeBytes);
        Material material = estimateMaterial(filename);
        int points = mapPoints(size, material);
        ScanResult result = new ScanResult();
        result.size = size;
        result.material = material;
        result.points = points;
        return result;
    }

    private BottleSize estimateSize(String filename, long sizeBytes) {
        String fn = filename.toLowerCase(Locale.ROOT);
        if (fn.contains("large") || sizeBytes > (2 * 1024 * 1024)) return BottleSize.LARGE;
        if (fn.contains("medium") || sizeBytes > (512 * 1024)) return BottleSize.MEDIUM;
        return BottleSize.SMALL;
    }

    private Material estimateMaterial(String filename) {
        String fn = filename.toLowerCase(Locale.ROOT);
        if (fn.contains("metal") || fn.endsWith(".png")) return Material.METAL; // mock rule
        return Material.PLASTIC;
    }

    private int mapPoints(BottleSize size, Material material) {
        int base = switch (size) {
            case SMALL -> 5;
            case MEDIUM -> 10;
            case LARGE -> 20;
        };
        int bonus = material == Material.METAL ? 5 : 0;
        return base + bonus;
    }
}
