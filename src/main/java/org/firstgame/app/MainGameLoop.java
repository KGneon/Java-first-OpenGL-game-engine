package org.firstgame.app;

import org.firstgame.engine.DisplayManager;
import org.firstgame.engine.Loader;
import org.firstgame.engine.RawModel;
import org.firstgame.engine.Renderer;

public class MainGameLoop {

    public static void main(String[] args) {

        DisplayManager.createDisplay();

        Loader loader = new Loader();
        Renderer renderer = new Renderer();

        float[] vertices = {
                //left bottom triangle
                -0.5f, 0.5f, 0f, //V1
                -0.5f, -0.5f, 0f, //V2
                0.5f, -0.5f, 0f, //V3
                0.5f, 0.5f, 0f, //V4
        };

        int[] indices = {
                0,1,3, //Top left triangle
                3,1,2 // Bottom right triangle
        };

        RawModel model = loader.loadToVAO(vertices, indices);

        while (!DisplayManager.isCloseRequested()) {
            renderer.prepare();
            //game logic
            //render
            renderer.render(model);
            DisplayManager.updateDisplay();
        }
        renderer.cleanUp();
        loader.cleanUP();
        DisplayManager.closeDisplay();
    }
}
