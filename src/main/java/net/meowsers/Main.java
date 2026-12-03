package net.meowsers;

import java.awt.Color;

import net.meowsers.peach.core.Application;
import net.meowsers.peach.core.Peach;
import net.meowsers.peach.core.Resource;
import net.meowsers.peach.core.ResourceManager;
import net.meowsers.peach.rendering.Render;
import net.meowsers.peach.rendering.Texture;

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
    	float height = 300;
    	float width = height * texture.getWidth() / texture.getHeight();
    	float left = (window().getWidth() - width) / 2;
    	float top = (window().getHeight() - height) / 2;
    	Render.rect(left, top, width, height, texture, Color.WHITE);
    }

    @Override
    public void exit() {
    	if(texture != null) texture.destroy();
    }
    
}
 
