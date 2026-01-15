package org.firstgame.engine;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public class Renderer {

    private SimpleShader shader;

    public Renderer(){
        shader = new SimpleShader();
    }

    public void prepare(){
        //set background color and clear buffor color
        GL11.glClearColor(1f, 0f, 0f, 1f);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT); //fixes underfined framebuffer contents and blackscreen
    }

    public void render(RawModel model) {
        shader.start();

        GL30.glBindVertexArray(model.getVaoID());
        GL20.glEnableVertexAttribArray(0);

        GL11.glDrawElements(GL11.GL_TRIANGLES, model.getVertexCount(), GL11.GL_UNSIGNED_INT, 0);

        GL20.glDisableVertexAttribArray(0);
        GL30.glBindVertexArray(0);

        shader.stop();
    }

    public void cleanUp(){
        shader.cleanUp();
    }
}
