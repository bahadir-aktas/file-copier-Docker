package com.bahadir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class FileCopier {

    public static void copyFile(String source, String destination) throws IOException{
        File sourceFile = new File(source);
        File destinationFile = new File(destination);

        if(!sourceFile.exists()) {
            throw new IOException("Source file doesn't exist!");
        }

        Files.copy(sourceFile.toPath(), destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        if (destinationFile.exists()) {
            System.out.println("✅ Copy successful: " + destinationFile.getPath());
        } else {
            System.out.println("❌ Copy failed: Destination file does not exist.");
        }

    }

    public static void main(String[] args) {
        try {
            copyFile("src/test/resources/source_file.txt", "src/test/resources/dest_file.txt");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
