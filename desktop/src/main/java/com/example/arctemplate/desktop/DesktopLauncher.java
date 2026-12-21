package com.example.arctemplate.desktop;

import arc.Files.FileType;
import arc.backend.sdl.SdlApplication;
import arc.backend.sdl.SdlConfig;
import com.example.arctemplate.MainClass;

/** Desktop entry point. Keeps platform configuration separate from shared game code. */
public class DesktopLauncher{
    public static void main(String[] args){
        SdlConfig config = new SdlConfig();
        config.title = "ArcTemplate";
        config.width = 1280;
        config.height = 720;
        config.resizable = true;
        config.vSyncEnabled = true;
        //internal paths resolve from the working directory (assets/) or from the classpath (dist jar).
        config.setWindowIcon(FileType.internal, "icon.png");

        new SdlApplication(new MainClass(), config);
    }
}
