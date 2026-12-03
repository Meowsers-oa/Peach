package net.meowsers;

import net.meowsers.peach.core.Application;
import net.meowsers.peach.core.Peach;
import net.meowsers.peach.core.Resource;
import net.meowsers.peach.core.ResourceManager;
import net.meowsers.peach.rendering.Renderer;
import net.meowsers.peach.rendering.Texture;
import net.meowsers.peach.rendering.Vertex;

public class Main extends Application{
	public static void main(String[] args) { Peach.run(new Main(), 800, 600, "Peach"); }
	
	private Texture texture;
	
    @Override
    public void init() {
    	Resource texRes = ResourceManager.asset("quadTex", "textures/Grrr.png");
    	texture = new Texture(texRes);
    }

    @Override
    public void update(float dt) {
    	texture.bind(0);

    	float height = 300;
    	float width = height * texture.getWidth() / texture.getHeight();
    	float left = (window().getWidth() - width) / 2;
    	float top = (window().getHeight() - height) / 2;
    	float right = left + width;
    	float bottom = top + height;

    	int a = Renderer.addVertex(new Vertex(left, bottom, 0, 1, 1, 1, 1, 0, 0));
    	int b = Renderer.addVertex(new Vertex(right, bottom, 0, 1, 1, 1, 1, 1, 0));
    	int c = Renderer.addVertex(new Vertex(right, top, 0, 1, 1, 1, 1, 1, 1));
    	int d = Renderer.addVertex(new Vertex(left, top, 0, 1, 1, 1, 1, 0, 1));

    	Renderer.addTriangle(a, b, c);
    	Renderer.addTriangle(a, c, d);
    }

    @Override
    public void exit() {
    	if(texture != null) texture.destroy();
    }
    
}
 
