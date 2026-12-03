
package net.meowsers.peach.rendering;

import static org.lwjgl.opengl.GL41.*;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

import org.lwjgl.BufferUtils;

import net.meowsers.peach.core.Resource;
import net.meowsers.peach.core.ResourceManager;

public class Renderer {
	private static Shader shader;
	private static Resource vertexShader;
	private static Resource fragmentShader;

	public static final int MAX_VERTICES = 40000;
	public static final int MAX_INDICES = 10000;
	private static final int FLOATS_PER_VERTEX = Vertex.sizeBytes() / Float.BYTES;
	private static final FloatBuffer vertices = BufferUtils.createFloatBuffer(MAX_VERTICES * FLOATS_PER_VERTEX);
	private static final IntBuffer indices = BufferUtils.createIntBuffer(MAX_INDICES);
	private static final TreeMap<Integer, List<Shape>> layers = new TreeMap<>();
	
	public static final Resource whiteTexRes = ResourceManager.asset("defaultTexture", "textures/default.png");

	private record Shape(Texture texture, Vertex a, Vertex b, Vertex c, Vertex d) {}

	private static int vao, vbo, ebo;

	public static void init() {
		vertexShader = ResourceManager.asset("vertexShader", "shaders/default.vert");
		fragmentShader = ResourceManager.asset("fragmentShader", "shaders/default.frag");
		shader = new Shader(vertexShader, fragmentShader);

		glEnable(GL_BLEND);
		glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
		
		vao = glGenVertexArrays();
		vbo = glGenBuffers();
		ebo = glGenBuffers();

		glBindVertexArray(vao);
		glBindBuffer(GL_ARRAY_BUFFER, vbo);
		glBufferData(GL_ARRAY_BUFFER, (long) vertices.capacity() * Float.BYTES, GL_DYNAMIC_DRAW);

		glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
		glBufferData(GL_ELEMENT_ARRAY_BUFFER, (long) indices.capacity() * Integer.BYTES, GL_DYNAMIC_DRAW);

		int stride = Vertex.sizeBytes();
		glVertexAttribPointer(0, 3, GL_FLOAT, false, stride, 0L);
		glVertexAttribPointer(1, 4, GL_FLOAT, false, stride, 3L * Float.BYTES);
		glVertexAttribPointer(2, 2, GL_FLOAT, false, stride, 7L * Float.BYTES);

		glEnableVertexAttribArray(0);
		glEnableVertexAttribArray(1);
		glEnableVertexAttribArray(2);
		glBindVertexArray(0);
	}

	// Run before adding geometry in the beginning of each frame
	public static void beginBatch() {
		layers.clear();
		clearBuffers();
	}

	private static void clearBuffers() {
		vertices.clear();
		indices.clear();
	}

	static void submit(int layer, Texture texture, Vertex a, Vertex b, Vertex c, Vertex d) {
		layers.computeIfAbsent(layer, key -> new ArrayList<>()).add(new Shape(texture, a, b, c, d));
	}

	/** Adds a vertex in window coordinates, with the origin at the top left. */
	public static int addVertex(Vertex vertex) {
		if(vertices.remaining() < FLOATS_PER_VERTEX) throw new IllegalStateException("Batch vertex capacity exceeded");

		int index = vertices.position() / FLOATS_PER_VERTEX;
		vertices.put(vertex.x()).put(vertex.y()).put(vertex.z());
		vertices.put(vertex.r()).put(vertex.g()).put(vertex.b()).put(vertex.a());
		vertices.put(vertex.u()).put(vertex.v());
		return index;
	}

	public static void addTriangle(int a, int b, int c) {
		if(indices.remaining() < 3) throw new IllegalStateException("Batch index capacity exceeded");
		indices.put(a).put(b).put(c);
	}

	public static Shader getShader() { return shader; }

	// Make sure the shader is bound
	public static void drawBatch() {
		flush();

		for(List<Shape> shapes : layers.values()) {
			Texture batchTexture = null;
			for(Shape shape : shapes) {
				boolean quad = shape.d() != null;
				int vertexCount = quad ? 4 : 3;
				int indexCount = quad ? 6 : 3;
				if(batchTexture != shape.texture()
						|| vertices.remaining() < vertexCount * FLOATS_PER_VERTEX
						|| indices.remaining() < indexCount) {
					flush();
					batchTexture = shape.texture();
					batchTexture.bind(0);
				}

				int a = addVertex(shape.a());
				int b = addVertex(shape.b());
				int c = addVertex(shape.c());
				addTriangle(a, b, c);
				if(quad) {
					int d = addVertex(shape.d());
					addTriangle(b, d, c);
				}
			}
			flush();
		}
		layers.clear();
	}

	private static void flush() {
		int indexCount = indices.position();
		if(indexCount == 0) {
			clearBuffers();
			return;
		}

		vertices.flip();
		indices.flip();

		glBindVertexArray(vao);

		glBindBuffer(GL_ARRAY_BUFFER, vbo);
		glBufferSubData(GL_ARRAY_BUFFER, 0L, vertices);
		glBufferSubData(GL_ELEMENT_ARRAY_BUFFER, 0L, indices);

		glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0L);
		glBindVertexArray(0);
		clearBuffers();
	}
}
