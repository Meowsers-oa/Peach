package net.meowsers.peach.utils;

public class Mathz {

	public record Range(float min, float max) {}
		
	public static float mapValue(Range src, Range out, float value) {
	    if (src.max() == src.min()) return out.min(); 
	    return out.min() + ((value - src.min()) / (src.max() - src.min())) * (out.max() - out.min());
	}
	
	public static float clamp(float min, float max, float value) {
        return Math.clamp(value, min, max);
    }
	
	public static float normalize(float value) {
		return mapValue(new Range(Float.MIN_VALUE, Float.MAX_VALUE), new Range(0, 1), value);
	}
	
}
