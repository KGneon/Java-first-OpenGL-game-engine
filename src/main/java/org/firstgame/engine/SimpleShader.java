package org.firstgame.engine;

public class SimpleShader extends ShaderProgram {

    private static final String VERTEX_SRC =
            "#version 330 core\n" +
                    "layout(location = 0) in vec3 position;\n" +
                    "void main() {\n" +
                    "    gl_Position = vec4(position, 1.0);\n" +
                    "}\n";

    private static final String FRAGMENT_SRC =
            "#version 330 core\n" +
                    "out vec4 fragColor;\n" +
                    "void main() {\n" +
                    "    fragColor = vec4(1.0, 1.0, 1.0, 1.0);\n" +
                    "}\n";

    public SimpleShader() {
        super(VERTEX_SRC, FRAGMENT_SRC);
    }

    @Override
    protected void bindAttributes() {
        bindAttribute(0, "position");
    }
}
