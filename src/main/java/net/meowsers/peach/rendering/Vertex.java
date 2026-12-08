package net.meowsers.peach.rendering;

public record Vertex(float x, float y, float z, float r, float g, float b, float a, float u, float v) {
	public static int sizeBytes() { return (3+4+2)*4; }
}
