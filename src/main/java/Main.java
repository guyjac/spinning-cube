import org.lwjgl.*;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.*;
import org.joml.*;

import java.lang.Math;
import java.nio.*;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL33.*;
import static org.lwjgl.system.MemoryUtil.*;

public class Main {

    private long window;
    private int shaderProgram;
    private int vao;
    private int texture;

    public static void main(String[] args) {
        new Main().run();
    }

    void run() {
        init();
        loop();
        glfwTerminate();
    }

    void init() {
        if (!glfwInit())
            throw new IllegalStateException("GLFW init failed");

        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);

        window = glfwCreateWindow(800, 600, "Cobblestone Block", NULL, NULL);
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);

        GL.createCapabilities();
        glEnable(GL_DEPTH_TEST);

        shaderProgram = createShader();
        vao = createCube();
        texture = loadTexture("src/main/resources/textures/cobblestone.png");
    }

    void loop() {
        Matrix4f projection = new Matrix4f()
                .perspective((float) Math.toRadians(70), 800f/600f, 0.1f, 100f);

        Matrix4f view = new Matrix4f()
                .lookAt(new Vector3f(2,2,2),
                        new Vector3f(0,0,0),
                        new Vector3f(0,1,0));

        int locProj = glGetUniformLocation(shaderProgram, "projection");
        int locView = glGetUniformLocation(shaderProgram, "view");
        int locModel = glGetUniformLocation(shaderProgram, "model");

        FloatBuffer fb = BufferUtils.createFloatBuffer(16);

        while (!glfwWindowShouldClose(window)) {
            glClearColor(0.6f, 0.8f, 1.0f, 1.0f);
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            glUseProgram(shaderProgram);

            glUniformMatrix4fv(locProj, false, projection.get(fb));
            glUniformMatrix4fv(locView, false, view.get(fb));

            Matrix4f model = new Matrix4f()
                    .rotate((float)glfwGetTime(), 0, 1, 0);
            glUniformMatrix4fv(locModel, false, model.get(fb));

            glActiveTexture(GL_TEXTURE0);
            glBindTexture(GL_TEXTURE_2D, texture);

            glBindVertexArray(vao);
            glDrawArrays(GL_TRIANGLES, 0, 36);

            glfwSwapBuffers(window);
            glfwPollEvents();
        }
    }

    int createCube() {
        float[] vertices = {
                // positions            // UVs
                // front
                -0.5f,-0.5f, 0.5f, 0,0,  0.5f,-0.5f, 0.5f, 1,0,  0.5f,0.5f,0.5f, 1,1,
                0.5f,0.5f,0.5f, 1,1, -0.5f,0.5f,0.5f, 0,1, -0.5f,-0.5f,0.5f, 0,0,
                // back
                -0.5f,-0.5f,-0.5f,1,0, -0.5f,0.5f,-0.5f,1,1, 0.5f,0.5f,-0.5f,0,1,
                0.5f,0.5f,-0.5f,0,1, 0.5f,-0.5f,-0.5f,0,0,-0.5f,-0.5f,-0.5f,1,0,
                // left
                -0.5f,0.5f,0.5f,1,1, -0.5f,0.5f,-0.5f,0,1, -0.5f,-0.5f,-0.5f,0,0,
                -0.5f,-0.5f,-0.5f,0,0,-0.5f,-0.5f,0.5f,1,0,-0.5f,0.5f,0.5f,1,1,
                // right
                0.5f,0.5f,0.5f,0,1, 0.5f,-0.5f,-0.5f,1,0, 0.5f,0.5f,-0.5f,1,1,
                0.5f,-0.5f,-0.5f,1,0, 0.5f,0.5f,0.5f,0,1, 0.5f,-0.5f,0.5f,0,0,
                // top
                -0.5f,0.5f,-0.5f,0,1, -0.5f,0.5f,0.5f,0,0, 0.5f,0.5f,0.5f,1,0,
                0.5f,0.5f,0.5f,1,0, 0.5f,0.5f,-0.5f,1,1,-0.5f,0.5f,-0.5f,0,1,
                // bottom
                -0.5f,-0.5f,-0.5f,0,1, 0.5f,-0.5f,0.5f,1,0,-0.5f,-0.5f,0.5f,0,0,
                0.5f,-0.5f,0.5f,1,0,-0.5f,-0.5f,-0.5f,0,1,0.5f,-0.5f,-0.5f,1,1
        };

        int vao = glGenVertexArrays();
        int vbo = glGenBuffers();

        glBindVertexArray(vao);
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 3, GL_FLOAT, false, 5 * 4, 0);
        glEnableVertexAttribArray(0);

        glVertexAttribPointer(1, 2, GL_FLOAT, false, 5 * 4, 3 * 4);
        glEnableVertexAttribArray(1);

        return vao;
    }

    int createShader() {
        String vs =
                "#version 330 core\n" +
                        "layout (location=0) in vec3 pos;\n" +
                        "layout (location=1) in vec2 uv;\n" +
                        "out vec2 vUV;\n" +
                        "uniform mat4 model, view, projection;\n" +
                        "void main(){ vUV = uv; gl_Position = projection * view * model * vec4(pos,1.0); }";

        String fs =
                "#version 330 core\n" +
                        "in vec2 vUV;\n" +
                        "out vec4 color;\n" +
                        "uniform sampler2D tex;\n" +
                        "void main(){ color = texture(tex, vUV); }";

        int v = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(v, vs);
        glCompileShader(v);

        int f = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(f, fs);
        glCompileShader(f);

        int p = glCreateProgram();
        glAttachShader(p, v);
        glAttachShader(p, f);
        glLinkProgram(p);

        glDeleteShader(v);
        glDeleteShader(f);

        glUseProgram(p);
        glUniform1i(glGetUniformLocation(p, "tex"), 0);

        return p;
    }

    int loadTexture(String path) {
        int tex = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, tex);

        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer w = stack.mallocInt(1);
            IntBuffer h = stack.mallocInt(1);
            IntBuffer c = stack.mallocInt(1);

            ByteBuffer img = STBImage.stbi_load(path, w, h, c, 4);
            if (img == null) throw new RuntimeException("Texture load failed");

            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA, w.get(), h.get(), 0,
                    GL_RGBA, GL_UNSIGNED_BYTE, img);

            STBImage.stbi_image_free(img);
        }
        return tex;
    }
}