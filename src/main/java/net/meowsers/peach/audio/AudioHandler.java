package net.meowsers.peach.audio;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALCCapabilities;
import org.lwjgl.system.MemoryStack;


import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.openal.ALC10.*;
import static org.lwjgl.stb.STBVorbis.stb_vorbis_decode_filename;
import static org.lwjgl.stb.STBVorbis.stb_vorbis_decode_memory;
import static org.lwjgl.system.MemoryStack.stackPush;
import static org.lwjgl.system.libc.LibCStdlib.free;

public class AudioHandler {
	private static AudioHandler current;

	private final long device;
	private final long context;
	private final List<AudioFile> audios = new ArrayList<>();

	private AudioHandler() {
		device = alcOpenDevice((ByteBuffer) null);
		if(device == 0) throw new IllegalStateException("Failed to open default OpenAL device");

		long newContext = 0;
		try {
			ALCCapabilities deviceCaps = ALC.createCapabilities(device);
			newContext = alcCreateContext(device, (IntBuffer) null);
			if(newContext == 0 || !alcMakeContextCurrent(newContext)) {
				throw new IllegalStateException("Failed to make an OpenAL context current");
			}
			AL.createCapabilities(deviceCaps);
		} catch (RuntimeException | Error e) {
			closeContext(device, newContext);
			throw e;
		}
		context = newContext;
	}

	public static AudioFile decodeOgg(String path) {
		try (MemoryStack stack = stackPush()) {
			IntBuffer channelsBuffer = stack.mallocInt(1);
			IntBuffer sampleRateBuffer = stack.mallocInt(1);
			ShortBuffer samples = readOgg(path, channelsBuffer, sampleRateBuffer);
			if(samples == null) throw new IllegalArgumentException("Failed to decode " + path);

			try {
				int channels = channelsBuffer.get(0);
				int sampleRate = sampleRateBuffer.get(0);
				if(channels != 1 && channels != 2) {
					throw new IllegalArgumentException("Expected mono or stereo audio: " + path);
				}

				if(current == null) current = new AudioHandler();
				return current.load(samples, channels, sampleRate);
			} finally {
				free(samples);
			}
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + path, e);
		}
	}

	private static ShortBuffer readOgg(String path, IntBuffer channels, IntBuffer sampleRate) throws IOException {
		byte[] bytes;
		try (InputStream stream = AudioHandler.class.getClassLoader().getResourceAsStream(path)) {
			if(stream == null) return stb_vorbis_decode_filename(path, channels, sampleRate);
			bytes = stream.readAllBytes();
		}
		ByteBuffer encoded = BufferUtils.createByteBuffer(bytes.length);
		encoded.put(bytes).flip();
		return stb_vorbis_decode_memory(encoded, channels, sampleRate);
	}

	private AudioFile load(ShortBuffer samples, int channels, int sampleRate) {
		int format = channels == 1 ? AL_FORMAT_MONO16 : AL_FORMAT_STEREO16;
		int buffer = alGenBuffers();
		try {
			alBufferData(buffer, format, samples, sampleRate);
			int error = alGetError();
			if(error != AL_NO_ERROR) throw new IllegalStateException("Could not upload audio. OpenAL error " + error);

			AudioFile audio = new AudioFile(buffer, channels, sampleRate);
			audios.add(audio);
			return audio;
		} catch (RuntimeException | Error e) {
			if(buffer != 0) alDeleteBuffers(buffer);
			throw e;
		}
	}

	public static void exit() {
		if(current == null) return;

		AudioHandler handler = current;
		current = null;
		try {
			for(AudioFile audio : handler.audios) audio.destroy();
		} finally {
			closeContext(handler.device, handler.context);
		}
	}

	private static void closeContext(long device, long context) {
		if(context != 0) {
			alcMakeContextCurrent(0);
			AL.setCurrentProcess(null);
			alcDestroyContext(context);
		}
		alcCloseDevice(device);
	}
}
