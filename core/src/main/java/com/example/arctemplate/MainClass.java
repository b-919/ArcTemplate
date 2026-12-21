package com.example.arctemplate;

import arc.ApplicationCore;
import arc.ApplicationListener;
import arc.Core;
import arc.graphics.Camera;
import arc.graphics.g2d.SpriteBatch;
import arc.graphics.g2d.TextureAtlas;

/**
 * Shared application entry point used by every platform launcher.
 *
 * <p>Extends {@link ApplicationCore}, Arc's module container: {@link #setup()} runs once on the
 * main thread, then every module added with {@link #add(ApplicationListener)} receives the usual
 * init/update/resize/dispose callbacks.</p>
 */
public class MainClass extends ApplicationCore{
    @Override
    public void setup(){
        Core.settings.setAppName("ArcTemplate");
        Core.settings.load();

        Core.camera = new Camera();
        Core.camera.resize(Core.graphics.getWidth(), Core.graphics.getHeight());

        Core.batch = new SpriteBatch();
        //empty atlas that still provides a built-in white region for Fill.* and Draw helpers.
        Core.atlas = TextureAtlas.blankAtlas();

        add(new DemoRenderer());
    }

    @Override
    public void resize(int width, int height){
        super.resize(width, height);
        if(Core.camera != null){
            Core.camera.resize(width, height);
        }
    }

    @Override
    public void dispose(){
        super.dispose();
        if(Core.batch != null){
            Core.batch.dispose();
        }
    }
}
