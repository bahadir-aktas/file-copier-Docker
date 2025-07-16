package com.bahadir;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class FileCopierTest {

    @Test
    public void testCopyFile(@TempDir Path tempDir) {
        System.out.println("Temp dir: " + tempDir.toAbsolutePath());

        Path sourcePath = tempDir.resolve("source_file.txt");
        Path destPath = tempDir.resolve("dest_file.txt");

        try {
            Files.writeString(sourcePath, "This is a test file.");

            FileCopier.copyFile(sourcePath.toString(), destPath.toString());

            assertEquals(
                    Files.readString(sourcePath),
                    Files.readString(destPath),
                    "Source and destination file contents should match."
            );
            System.out.println("File copied successfully from " + sourcePath + " to " + destPath);


        } catch (IOException e) {
            e.printStackTrace();
            fail("Exception occurred during file copy test.");
        }
    }
}
