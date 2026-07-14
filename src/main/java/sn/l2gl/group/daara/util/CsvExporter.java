package sn.l2gl.group.daara.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class CsvExporter {
    public static void exporter(File fichier, String[] entetes, List<String[]> lignes) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(fichier.toPath(), StandardCharsets.UTF_8)) {
            w.write(String.join(",", entetes)); w.newLine();
            for (String[] l : lignes) {
                w.write(String.join(",", l)); w.newLine();
            }
        }
    }

}
