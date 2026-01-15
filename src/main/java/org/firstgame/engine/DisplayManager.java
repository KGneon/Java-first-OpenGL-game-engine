package org.firstgame.engine;

import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.nio.IntBuffer;

public class DisplayManager {

    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int FPS_CAP = 120;

    private static long window; //GLFW window as a 64-bit ID address

    public static long getWindow() {
        return window;
    }

    public static void createDisplay() {

        //===INITIALIZING GLFW ERROR CALLBACKS===

        GLFWErrorCallback.createPrint(System.err).set();

        if(!GLFW.glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        //===PREPARING THE WINDOW ATTRIBUTES===
        GLFW.glfwDefaultWindowHints(); //replacement for ContestAttribs - clearing previous configs
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE); //window hidden, prevents flicker while setting up OpenGL
        GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE); //allows resizing, later attach resize callback
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 2); //replace ContextAttribs(3,2 - version)
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE); //replace .withProfileCore(true) - no deprecated OpenGL (still valid but we should not use it, Forces modern OpenGL usage (VAOs, shaders)
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE); //replace .withForwardCompatible(true) - Required on macOSRemoves, deprecated features entirely

        //===CREATING THE WINDOW===
        window = GLFW.glfwCreateWindow(
                WIDTH,
                HEIGHT,
                "First Game",
                MemoryUtil.NULL,
                MemoryUtil.NULL
        ); //replaces Display.setDisplayMode(...) Display.create(...) Display.setTitle(...)

        GLFW.glfwSetWindowTitle(window, "Game");

        if(window == MemoryUtil.NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        } //NULL means creation failed, Native code - must check manually

        //===CENTER THE WINDOW===
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer pWidth = stack.mallocInt(1);
            IntBuffer pHeight = stack.mallocInt(1);

            //=HINT=
            //MemoryStack gives you temporary native memory,
            //ByteBuffer / IntBuffer let Java pretend it has pointers,
            //and LWJGL uses them to safely talk to C libraries.

            GLFW.glfwGetWindowSize(window, pWidth, pHeight); // <-- required: fills buffers with window size
            long primaryMonitor = GLFW.glfwGetPrimaryMonitor(); //gets main monitor
            var vidMode = GLFW.glfwGetVideoMode(primaryMonitor); //gets screen resolution and refresh rate

            if (vidMode != null) {
                GLFW.glfwSetWindowPos(
                        window,
                        (vidMode.width() - pWidth.get(0)) / 2,
                        (vidMode.height() - pHeight.get(0)) / 2
                );
            } //center window on screen, pure convenience no OpenGL involved
        }

        //===OPENGL CONTEXT ACTIVATION===
        GLFW.glfwMakeContextCurrent(window); //CRUCIAL CONCEPT! - works on current context; this tells OpenGL "All GL calls now refer to THIS window, without this all OpenGL calls fail
            //Enables VSync
            //1 = sync to monitor refresh rate
            //0 = uncapped
        if (FPS_CAP > 0) {
            GLFW.glfwSwapInterval(1); // vsync (approx FPS_CAP 60) -> replaces Display.sync(FPS_CAP) with different behaviour
        } else {
            GLFW.glfwSwapInterval(0);
        }
        GLFW.glfwShowWindow(window); // Finally show the window to the user.

        // ===> Loads OpenGL function pointers
        // Must be called after context is current
        // Without it: gl* methods crash

        //LWJGL 2 did this internally.
        //LWJGL 3 makes it explicit.
        GL.createCapabilities();


        //Defines rendering area in pixels
        //(0,0) = bottom left corner
        //required at least once
        //TODO !!! later UPDATE ON WINDOW RESIZE
        GL11.glViewport(0, 0, WIDTH, HEIGHT);

    }

    public static void updateDisplay() {
        //Swaps front/back buffers
        //Shows the rendered frame
        GLFW.glfwSwapBuffers(window); //replace Display.update();
        GLFW.glfwPollEvents(); //processes: keyboard, mouse, window close, resize events (when forgot - window freezes!!!)
    }

    public static boolean isCloseRequested() {
        return GLFW.glfwWindowShouldClose(window);
    } // return true if user click ❌ - used in game loop: while (!DisplayManager.shouldClose()) {...}

    public static void closeDisplay() {
        Callbacks.glfwFreeCallbacks(window);
        GLFW.glfwDestroyWindow(window); //replace Display.destroyWidow; - Frees native window & context.
        GLFW.glfwTerminate(); //Shuts down GLFW entirely.
        GLFWErrorCallback cb = GLFW.glfwSetErrorCallback(null);
        if (cb != null) cb.free(); //release error callback memory, prevents memory leaks
    }

}
