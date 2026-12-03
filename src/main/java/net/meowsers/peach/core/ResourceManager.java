package net.meowsers.peach.core;

import java.util.HashMap;
import java.util.Map;

public class ResourceManager {
	private static Map<Resource, ResourceType> resources = new HashMap<>();
	
	private static Resource resource(ResourceType type, String name, String data) {
		Resource resource = new Resource(name, data);
		resources.put(resource, type);
		return resource;
	}
	public static Resource asset(String name, String path) { return resource(ResourceType.Asset, name, path); }
	public static Resource constant(String name, String data) { return resource(ResourceType.Constant, name, data); }

	public static Resource get(String name) {
		for(Resource resource : resources.keySet()) {
			if(resource.name() == name) return resource;
		}
		System.err.println("Resource '" + name + "' not found!");
		return null;
	}
 	
}
