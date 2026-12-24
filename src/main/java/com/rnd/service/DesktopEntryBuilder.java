package com.rnd.service;

import com.rnd.model.Shortcut;

import java.nio.file.Path;

public class DesktopEntryBuilder {
    public static String build(Shortcut shortcut) {
        Path programPath = shortcut.programPath().toAbsolutePath();

        String prefix = (shortcut.launchPrefix() != null && !shortcut.launchPrefix().isBlank()) ? shortcut.launchPrefix().strip() : "";
        String args = (shortcut.appArguments() != null && !shortcut.appArguments().isBlank()) ? shortcut.appArguments().strip() : "";

        String exec = getExec(programPath, prefix, args);

        StringBuilder content = new StringBuilder();
        content.append("[Desktop Entry]\n");
        content.append("Version=1.0\n");
        content.append("Type=Application\n");
        content.append("Name=").append(shortcut.name()).append("\n");
        content.append("Exec=").append(exec).append("\n");
        if (shortcut.imagePath() != null) {
            content.append("Icon=").append(shortcut.imagePath()).append("\n");
        } else {
            content.append("Icon=application-x-executable\n");
        }
        if (shortcut.category() != null && shortcut.category().getDesktopValue() != null) {
            content.append("Categories=").append(shortcut.category().getDesktopValue()).append(";\n");
        }
        content.append("Path=").append(programPath.getParent()).append("\n");
        content.append("Terminal=false\n");
        content.append("StartupNotify=true\n");
        content.append("PrefersNonDefaultGPU=false\n");
        content.append("X-RLSC-Managed=true\n");
        if (!prefix.isEmpty()) {
            content.append("X-RLSC-Prefix=").append(prefix).append("\n");
        }
        if (!args.isEmpty()) {
            content.append("X-RLSC-Args=").append(args).append("\n");
        }

        return  content.toString();
    }

    private static String getExec(Path programPath, String prefix, String args) {
        String exec = "\"" + programPath + "\"";

        if (!prefix.isEmpty()){
            String checkEnv = prefix.split("\\s+")[0];
            if(checkEnv.contains("=") && !checkEnv.startsWith("-")){
                prefix = "env" + " " + prefix;
            }
            exec = prefix + " " + exec;
        }

        if (!args.isEmpty()){
            exec = exec + " " + args;
        }
        return exec;
    }
}
