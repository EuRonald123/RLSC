package com.rnd.model;

import java.nio.file.Files;
import java.nio.file.Path;

public record Shortcut(
    String name,
    Path programPath,
    Path imagePath,
    Category category,
    String launchPrefix,
    String appArguments,
    Path desktopFilePath
) {
    public Shortcut(
            String name,
            Path programPath,
            Path imagePath,
            Category category,
            String launchPrefix,
            String appArguments
    ){
        this(name, programPath, imagePath, category, launchPrefix, appArguments, null);
    }

    // Methods

    public boolean isEditingExisting(){
        return desktopFilePath() != null;
    }

    public boolean isExecutablePresent(){
        return programPath() != null && Files.isRegularFile(programPath());
    }

}

