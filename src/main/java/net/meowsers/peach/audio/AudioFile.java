package net.meowsers.peach.audio;

import static org.lwjgl.openal.AL10.alDeleteBuffers;

public class AudioFile {
	private final int buffer;
	private final int channels;
	private final int sampleRate;
	private final AudioPlayer player;

	AudioFile(int buffer, int channels, int sampleRate) {
		this.buffer = buffer;
		this.channels = channels;
		this.sampleRate = sampleRate;
		this.player = new AudioPlayer(buffer);
	}

	public void play() { player.play(); }

	public void pos(float x, float y) { player.pos(x, y); }

	public int channels() { return channels; }
	public int sampleRate() { return sampleRate; }

	void destroy() {
		player.destroy();
		alDeleteBuffers(buffer);
	}
}
