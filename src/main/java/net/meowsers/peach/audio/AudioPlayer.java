package net.meowsers.peach.audio;

import org.lwjgl.openal.AL;

import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.openal.SOFTSourceSpatialize.AL_SOURCE_SPATIALIZE_SOFT;

class AudioPlayer {
	private int source;

	AudioPlayer(int buffer) {
		source = alGenSources();
		alSourcei(source, AL_BUFFER, buffer);
		alSourcei(source, AL_SOURCE_RELATIVE, AL_TRUE);
		if(AL.getCapabilities().AL_SOFT_source_spatialize) {
			alSourcei(source, AL_SOURCE_SPATIALIZE_SOFT, AL_TRUE);
		}
		alSource3f(source, AL_POSITION, 0, 0, 0);

		int error = alGetError();
		if(error != AL_NO_ERROR) {
			if(source != 0) alDeleteSources(source);
			throw new IllegalStateException("Could not create an audio player. OpenAL error " + error);
		}
	}

	void play() {
		int id = activeSource();
		alSourceStop(id);
		alSourcePlay(id);
	}

	void pos(float x, float y) { alSource3f(activeSource(), AL_POSITION, x, y, 0); }

	void destroy() {
		alDeleteSources(source);
		source = 0;
	}

	private int activeSource() {
		if(source == 0) throw new IllegalStateException("Audio has been released");
		return source;
	}
}
