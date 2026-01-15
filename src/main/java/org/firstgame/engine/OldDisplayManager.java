package org.firstgame.engine;

import org.lwjgl.opengl.GL11;

import java.awt.*;

public class OldDisplayManager {

    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;

    public static void createDisplay() {

        ContextAttribs attribs = new ContextAttribs(3, 2)
                .withForwardCompatible(true)
                .withProfileCore(true);

        try{
            Display.setDisplayMode(new DisplayMode(WIDTH, HEIGHT));
            Display.create(new PixelFormat(), attribs);
        } catch (LWJGLException e){
            e.printStackTrace();
        }

            GL11.glViewport(x, y, WIDTH, HEIGHT);
    }

    public static void updateDisplay() {
        Display.sync(FPS_CAP);
        Display.update();
    }

    public static void closeDisplay() {
        Display.destroy();
    }

}
