package net.meowsers.peach.rendering;

import static org.lwjgl.opengl.GL41.*;

import org.joml.Matrix4f;

import net.meowsers.peach.core.Resource;
import net.meowsers.peach.utils.FileManager;

public class Shader {

	private final int program;
	
	public Shader(Resource vertexShader, Resource fragmentShader) {
		int vertex = glCreateShader(GL_VERTEX_SHADER);
		int fragment = glCreateShader(GL_FRAGMENT_SHADER);
		
		glShaderSource(vertex, FileManager.readResource(vertexShader.data()));
		glShaderSource(fragment, FileManager.readResource(fragmentShader.data()));
		glCompileShader(vertex);
		glCompileShader(fragment);
		
		this.program = glCreateProgram();
		glAttachShader(program, vertex);
		glAttachShader(program, fragment);
		glLinkProgram(program);
		glDeleteShader(vertex);
		glDeleteShader(fragment);
		
		// I refuse to add error handling
	}
	
	
	public void bind() {
		glUseProgram(program);
	}
	
	public void unbind() {
		glUseProgram(0);
	}
	
	public void destroy() {
		glDeleteProgram(program);
	}
	
	
	public void sendFloat(String name, float value) { glUniform1f(glGetUniformLocation(program, name), value); }
	public void send2f(String name, float x, float y) { glUniform2f(glGetUniformLocation(program, name), x, y); }
	public void sendInt(String name, int value) { glUniform1i(glGetUniformLocation(program, name), value); }
	public void send4x4f(String name, Matrix4f mat) {
		float[] floatMat = new float[16];
		mat.get(floatMat);
		glUniformMatrix4fv(glGetUniformLocation(program, name), false, floatMat);
	}
	
	public void send3x3f(String name, Matrix4f mat) {
		float[] floatMat = new float[9];
		mat.get(floatMat);
		glUniformMatrix3fv(glGetUniformLocation(program, name), false, floatMat);
	}
}
