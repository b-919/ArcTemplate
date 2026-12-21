package com.example.arctemplate;

import arc.ApplicationListener;
import arc.Core;
import arc.graphics.Color;
import arc.graphics.Texture;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.util.Time;

/**
 * Small sprite and input example:
 * <ul>
 *   <li>the big box rotates slowly in the background,</li>
 *   <li>clicking the doto tilts her by 30 degrees with an ease-in-out animation
 *       (left half tilts left, right half tilts right, limited to -60..60 degrees),</li>
 *   <li>clicking the Arc logo makes it respawn randomly.</li>
 * </ul>
 * WASD / arrow keys move the camera, Space pauses(only background box), Escape exits.
 */
public class DemoRenderer implements ApplicationListener{
    private static final Color background = Color.valueOf("10141f");
    private static final Color panel = Color.valueOf("1c2638");
    private static final float cameraSpeed = 420f, backgroundSpeed = 10f, tiltStep = 30f,
        tiltLimit = 60f, tiltDuration = 0.6f, logoHideTime = 0.18f, logoPopTime = 0.2f;
    private Texture dotoTexture, arcTexture;
    private TextureRegion dotoSprite, arcSprite;
    private float backgroundRotation = 45f;
    private boolean paused;
    private float tiltAngle, tiltFrom, tiltTarget, tiltTime;
    private boolean tilting;
    private float logoNX = 0f, logoNY = 0.2f;
    private boolean logoVisible = true;
    private float logoHideTimer, logoPop = 1f;

    @Override
    public void init(){
        dotoTexture = new Texture(Core.files.internal("doto.png"));
        dotoTexture.setFilter(Texture.TextureFilter.linear);
        arcTexture = new Texture(Core.files.internal("arc.png"));
        arcTexture.setFilter(Texture.TextureFilter.linear);

        dotoSprite = new TextureRegion(dotoTexture);
        arcSprite = new TextureRegion(arcTexture);
    }

    @Override
    public void update(){
        //time.delta is measured in 60 Hz ticks, so divide by 60 to get seconds.
        float seconds = Math.min(Time.delta, 3f) / 60f;
        Time.update();

        if(Core.input.keyTap(KeyCode.space)){
            paused = !paused;
        }
        if(Core.input.keyTap(KeyCode.escape)){
            Core.app.exit();
            return;
        }

        if(!paused){
            backgroundRotation += backgroundSpeed * seconds;
        }

        moveCamera(seconds);
        Core.camera.update();

        updateTilt(seconds);
        updateLogo(seconds);
        handleClicks();

        render();
    }

    private void moveCamera(float seconds){
        float dx = 0f, dy = 0f;

        if(Core.input.keyDown(KeyCode.a) || Core.input.keyDown(KeyCode.left)) dx -= 1f;
        if(Core.input.keyDown(KeyCode.d) || Core.input.keyDown(KeyCode.right)) dx += 1f;
        if(Core.input.keyDown(KeyCode.w) || Core.input.keyDown(KeyCode.up)) dy += 1f;
        if(Core.input.keyDown(KeyCode.s) || Core.input.keyDown(KeyCode.down)) dy -= 1f;

        if(dx != 0f || dy != 0f){
            //normalize so diagonal movement is not faster than moving along one axis.
            float length = (float)Math.sqrt(dx * dx + dy * dy);
            Core.camera.position.add(dx / length * cameraSpeed * seconds, dy / length * cameraSpeed * seconds);
        }
    }

    private void updateTilt(float seconds){
        if(!tilting) return;

        tiltTime += seconds;
        float t = Mathf.clamp(tiltTime / tiltDuration);
        //smoothstep easing
        float eased = t * t * (3f - 2f * t);
        tiltAngle = Mathf.lerp(tiltFrom, tiltTarget, eased);

        if(t >= 1f){
            tiltAngle = tiltTarget;
            tilting = false;
        }
    }

    private void updateLogo(float seconds){
        if(!logoVisible){
            logoHideTimer -= seconds;
            if(logoHideTimer <= 0f){
                float angle = Mathf.random(360f);
                float distance = Mathf.random(0.08f, 0.24f);
                logoNX = Mathf.cosDeg(angle) * distance;
                logoNY = Mathf.sinDeg(angle) * distance;
                logoVisible = true;
                logoPop = 0f;
            }
        }else if(logoPop < 1f){
            logoPop = Math.min(1f, logoPop + seconds / logoPopTime);
        }
    }

    private void handleClicks(){
        if(!Core.input.keyTap(KeyCode.mouseLeft)) return;

        float mx = Core.input.mouseWorldX();
        float my = Core.input.mouseWorldY();

        //the Arc is drawn on top
        if(logoVisible && Math.abs(mx - logoWorldX()) <= arcWidth() / 2f && Math.abs(my - logoWorldY()) <= arcHeight() / 2f){
            logoVisible = false;
            logoHideTimer = logoHideTime;
            logoPop = 0f;
            return;
        }

        //circular hit area around the doto.
        float radius = dotoSize() * 0.39f;
        if(mx * mx + my * my <= radius * radius){
            //clicking the left half tilts left, the right half tilts right.
            float direction = mx < 0f ? 1f : -1f;
            float next = Mathf.clamp(tiltTarget + direction * tiltStep, -tiltLimit, tiltLimit);

            if(next != tiltTarget){
                tiltFrom = tiltAngle;
                tiltTarget = next;
                tiltTime = 0f;
                tilting = true;
            }
        }
    }

    private void render(){
        Core.graphics.clear(background);

        Draw.proj(Core.camera);

        //big rotating box in the background
        Draw.color(panel);
        Fill.square(0f, 0f, minDimension() * 0.36f, backgroundRotation);

        //doto!
        Draw.color();
        Draw.rect(dotoSprite, 0f, 0f, dotoSize(), dotoSize(), tiltAngle);

        //arc logo
        if(logoVisible){
            float eased = logoPop * logoPop * (3f - 2f * logoPop);
            float scale = 0.6f + 0.4f * eased;
            Draw.rect(arcSprite, logoWorldX(), logoWorldY(), arcWidth() * scale, arcHeight() * scale);
        }

        Draw.color();
        Draw.flush();
    }

    private float minDimension(){
        return Math.min(Core.graphics.getWidth(), Core.graphics.getHeight());
    }

    private float dotoSize(){
        return minDimension() * 0.46f;
    }

    private float arcWidth(){
        return minDimension() * 0.19f;
    }

    private float arcHeight(){
        return arcWidth() * arcTexture.height / arcTexture.width;
    }

    private float logoWorldX(){
        return logoNX * minDimension();
    }

    private float logoWorldY(){
        return logoNY * minDimension();
    }

    @Override
    public void dispose(){
        if(dotoTexture != null) dotoTexture.dispose();
        if(arcTexture != null) arcTexture.dispose();
    }
}
