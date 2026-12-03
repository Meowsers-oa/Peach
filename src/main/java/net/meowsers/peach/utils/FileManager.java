package net.meowsers.peach.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileManager {

	public static String read(String path) {
		try {
			return Files.readString(Path.of(path));
		} catch (IOException e) {
			e.printStackTrace();
		}
		return "";
	}
	
	public static String readResource(String path) {
		try (InputStream stream = FileManager.class.getClassLoader().getResourceAsStream(path)) {
			if(stream == null) throw new IllegalArgumentException("Resource not found: " + path);
			return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read resource: " + path, e);
		}
	}
	
}
