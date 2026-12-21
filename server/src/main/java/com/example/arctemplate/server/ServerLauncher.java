package com.example.arctemplate.server;

import arc.ApplicationListener;
import arc.Core;
import arc.backend.headless.HeadlessApplication;
import arc.util.Log;
import arc.util.Strings;
import arc.util.Time;

/**
 * Dedicated-server entry point. Runs without a window, OpenGL or audio through Arc's headless
 * backend. Pass {@code --ticks <n>} to stop after n updates (handy for smoke tests).
 */
public class ServerLauncher implements ApplicationListener{
    private final int maxTicks;
    private int ticks;
    private float elapsedSeconds;
    private boolean exitRequested;

    public ServerLauncher(int maxTicks){
        this.maxTicks = maxTicks;
    }

    public static void main(String[] args){
        int maxTicks = -1;
        for(int i = 0; i < args.length - 1; i++){
            if(args[i].equals("--ticks")){
                maxTicks = Strings.parseInt(args[i + 1], -1);
            }
        }

        new HeadlessApplication(new ServerLauncher(maxTicks), error -> {
            Log.err("Server crashed.", error);
            System.exit(1);
        });
    }

    @Override
    public void init(){
        Log.info("ArcTemplate headless server started.");
    }

    @Override
    public void update(){
        Time.update();
        ticks++;
        elapsedSeconds += Math.min(Time.delta, 3f) / 60f;

        if(ticks % 60 == 0){
            Log.info("Tick @ | elapsed @s", ticks, Strings.fixed(elapsedSeconds, 1));
        }

        if(maxTicks > 0 && ticks >= maxTicks && !exitRequested){
            exitRequested = true;
            Log.info("Reached @ ticks, shutting down.", ticks);
            Core.app.exit();
        }
    }
}
