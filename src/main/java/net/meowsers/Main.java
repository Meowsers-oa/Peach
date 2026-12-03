package net.meowsers;

import net.meowsers.peach.core.Application;
import net.meowsers.peach.core.Peach;
import net.meowsers.peach.rendering.Renderer;
import net.meowsers.peach.rendering.Vertex;

public class Main extends Application{
	private static final Vertex bottomLeft = new Vertex(-0.5f, -0.5f, 0, 1, 0, 0, 1, 0, 0);
	private static final Vertex bottomRight = new Vertex(0.5f, -0.5f, 0, 0, 1, 0, 1, 1, 0);
	private static final Vertex topRight = new Vertex(0.5f, 0.5f, 0, 0, 0, 1, 1, 1, 1);
	private static final Vertex topLeft = new Vertex(-0.5f, 0.5f, 0, 1, 1, 1, 1, 0, 1);
	
    public static void main(String[] args) {
    	Peach.run(new Main(), 800, 600, "Peach");
    }
    
    @Override
    public void update(float dt) {

		int a = Renderer.addVertex(bottomLeft);
		int b = Renderer.addVertex(bottomRight);
		int c = Renderer.addVertex(topRight);
		int d = Renderer.addVertex(topLeft);

		Renderer.addTriangle(a, b, c);
		Renderer.addTriangle(a, c, d);
    
    }
    
}
 