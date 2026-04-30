package com.vlee.build;

import com.vlee.constant.UpdatePackConstants;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Component
public class PackageZipper {

    public void zip(File baseDir, File zipFile, String rootEntry) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            zipDir(baseDir, baseDir, zos, rootEntry);
        }
    }

    private void zipDir(File root, File dir, ZipOutputStream zos, String prefix) throws IOException {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            String entry = prefix + "/" + root.toPath().relativize(f.toPath()).toString().replace('\\', '/');
            if (f.isDirectory()) {
                zipDir(root, f, zos, prefix);
            } else {
                zos.putNextEntry(new ZipEntry(entry));
                try (FileInputStream fis = new FileInputStream(f)) {
                    byte[] buf = new byte[UpdatePackConstants.BUFFER_SIZE];
                    int len;
                    while ((len = fis.read(buf)) != -1) zos.write(buf, 0, len);
                }
                zos.closeEntry();
            }
        }
    }
}
