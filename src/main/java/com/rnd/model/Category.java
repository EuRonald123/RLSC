package com.rnd.model;

public enum Category {
    NONE(null),
    AUDIO("Audio"),
    AUDIO_VIDEO("AudioVideo"),
    DEVELOPMENT("Development"),
    EDUCATION("Education"),
    GAME("Game"),
    GRAPHICS("Graphics"),
    NETWORK("Network"),
    OFFICE("Office"),
    SCIENCE("Science"),
    SETTINGS("Settings"),
    SYSTEM("System"),
    UTILITY("Utility"),
    VIDEO("Video");

    private final String desktopValue;
    Category(String desktopValue){
        this.desktopValue = desktopValue;
    }
    public String getDesktopValue(){
        return desktopValue;
    }

    public static Category fromDesktopValue(String value){
        if (value == null || value.isBlank()) return NONE;

        String cleanValue = value.split(";", -1)[0].strip();
        for(Category c : values()){
           if(cleanValue.equalsIgnoreCase(c.desktopValue)){
               return c;
           }
        }
        return NONE;
    }

}


