package com.jeremykenedy.heartvoyage;

import static android.opengl.GLES20.*;

import android.content.Context;
import android.opengl.GLSurfaceView;
import java.io.*;
import java.nio.*;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class VoyageRenderer implements GLSurfaceView.Renderer {
  private final Context context;
  private final VoyageOptions options;
  volatile float seconds;
  private int program, timeLocation;
  private FloatBuffer vertices;

  VoyageRenderer(Context context, VoyageOptions options) {
    this.context = context;
    this.options = options;
  }

  private int shader(int type, String file) {
    try (InputStream stream = context.getAssets().open(file)) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      byte[] chunk = new byte[4096];
      for (int n; (n = stream.read(chunk)) != -1; ) bytes.write(chunk, 0, n);
      int shader = glCreateShader(type);
      glShaderSource(shader, bytes.toString("UTF-8"));
      glCompileShader(shader);
      int[] status = new int[1];
      glGetShaderiv(shader, GL_COMPILE_STATUS, status, 0);
      if (status[0] == 0) throw new IllegalStateException(file + " " + glGetShaderInfoLog(shader));
      return shader;
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  private int link(String fragment) {
    int p = glCreateProgram();
    int vs = shader(GL_VERTEX_SHADER, "scene.vert"), fs = shader(GL_FRAGMENT_SHADER, fragment);
    glAttachShader(p, vs);
    glAttachShader(p, fs);
    glBindAttribLocation(p, 0, "path");
    glBindAttribLocation(p, 1, "data");
    glLinkProgram(p);
    glDeleteShader(vs);
    glDeleteShader(fs);
    int[] status = new int[1];
    glGetProgramiv(p, GL_LINK_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(glGetProgramInfoLog(p));
    glUseProgram(p);
    glUniform1f(glGetUniformLocation(p, "brightness"), options.brightness);
    glUniform1f(glGetUniformLocation(p, "density"), options.density);
    glUniform1f(glGetUniformLocation(p, "palette"), options.palette);
    return p;
  }

  private static final int SEGMENTS = 192;
  private static final int RINGS = 24;
  private static final int PARTICLES = 2800;
  private static final int STRIP = (SEGMENTS + 1) * 2;
  private static final int RING_END = 6 + RINGS * STRIP;
  private ShortBuffer rings;
  private static final int[] QUAD = {0, 1, 2, 2, 1, 3};

  private void vertex(float x, float y, float z, float u, float v, float kind) {
    vertices.put(x).put(y).put(z).put(u).put(v).put(kind);
  }

  private void geometry() {
    vertices =
        ByteBuffer.allocateDirect((RING_END + 6 * PARTICLES) * 24)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer();
    for (int k : QUAD) vertex(k % 2 * 2 - 1, k / 2 * 2 - 1, 0, 0, 0, -1);
    rings =
        ByteBuffer.allocateDirect(RINGS * SEGMENTS * 12)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer();
    for (int frame = 0; frame < RINGS; frame++) {
      for (int segment = 0; segment < SEGMENTS; segment++) {
        int offset = 6 + frame * STRIP + segment * 2;
        for (int k : QUAD) rings.put((short) (offset + k));
      }
    }
    rings.position(0);
    for (int segment = 0; segment <= SEGMENTS; segment++) {
      for (int k = 0; k < 2; k++) {
        float u = segment / (float) SEGMENTS;
        double a = (.5 + u) * 2 * Math.PI;
        double sn = Math.sin(a), cs = Math.cos(a);
        double dx = (1.44 * sn * sn + .52) * cs;
        double dy =
            (-13 * sn + 10 * Math.sin(2 * a) + 6 * Math.sin(3 * a) + 4 * Math.sin(4 * a)) / 16;
        double d = Math.max(.0000001, Math.hypot(dx, dy));
        int side = k % 2 * 2 - 1;
        float x = (float) ((.48 * sn * sn + .52) * sn - .100 * side * dy / d);
        float y =
            (float)
                ((13 * cs - 5 * Math.cos(2 * a) - 2 * Math.cos(3 * a) - Math.cos(4 * a)) / 16
                    + .15
                    + .100 * side * dx / d);
        vertex(x, y, 0, side, u, 0);
      }
    }
    int start = QUAD.length * 6;
    for (int frame = 1; frame < RINGS; frame++) {
      for (int i = 0; i < STRIP; i++) {
        int j = start + i * 6;
        vertex(
            vertices.get(j),
            vertices.get(j + 1),
            frame,
            vertices.get(j + 3),
            vertices.get(j + 4),
            0);
      }
    }
    Random random = new Random(734818);
    for (int i = 0; i < PARTICLES; i++) {
      double angle = random.nextDouble() * Math.PI * 2;
      float r = .27f + random.nextFloat() * 2.15f;
      float z = random.nextFloat() * 24;
      float kind = 1 + random.nextFloat() * .80f;
      for (int k : QUAD)
        vertex(
            r * (float) Math.cos(angle),
            r * (float) Math.sin(angle),
            z,
            k % 2 * 2 - 1,
            k / 2 * 2 - 1,
            kind);
    }
    vertices.position(0);
  }

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig config) {
    program = link("scene.frag");
    geometry();
    glEnableVertexAttribArray(0);
    glEnableVertexAttribArray(1);
    glUniform1f(glGetUniformLocation(program, "course"), options.curved ? 1 : 0);
    timeLocation = glGetUniformLocation(program, "t");
    glBlendFunc(GL_ONE, GL_ONE);
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int width, int height) {
    glViewport(0, 0, width, height);
    glUniform2f(glGetUniformLocation(program, "resolution"), width, height);
  }

  @Override
  public void onDrawFrame(GL10 gl) {
    glUniform1f(timeLocation, seconds * options.speed);
    vertices.position(0);
    glVertexAttribPointer(0, 3, GL_FLOAT, false, 24, vertices);
    vertices.position(3);
    glVertexAttribPointer(1, 3, GL_FLOAT, false, 24, vertices);
    glDisable(GL_BLEND);
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glEnable(GL_BLEND);
    glDrawElements(GL_TRIANGLES, rings.limit(), GL_UNSIGNED_SHORT, rings);
    if (options.sparks) glDrawArrays(GL_TRIANGLES, RING_END, 6 * PARTICLES);
  }
}
