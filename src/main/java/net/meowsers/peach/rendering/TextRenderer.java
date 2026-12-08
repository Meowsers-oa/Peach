package net.meowsers.peach.rendering;

import static org.lwjgl.stb.STBTruetype.*;
import static org.lwjgl.system.MemoryUtil.memAlloc;
import static org.lwjgl.system.MemoryUtil.memCalloc;
import static org.lwjgl.system.MemoryUtil.memFree;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.system.MemoryStack;


public class TextRenderer {
	private static final int FIRST_CHARACTER = ' ';
	private static final int LAST_CHARACTER = '~';
	private static final int CHARACTER_COUNT = LAST_CHARACTER - FIRST_CHARACTER + 1;
	private static final int ATLAS_SIZE = 1024;
	private static final float ATLAS_FONT_SIZE = 64f;
	private static final int DISTANCE_PADDING = 5;
	private static final int EDGE_VALUE = 128;
	private static final float DISTANCE_SCALE = 32f;

	private final Glyph[] glyphs = new Glyph[CHARACTER_COUNT];
	private final float[][] kerning = new float[CHARACTER_COUNT][CHARACTER_COUNT];
	private final Texture texture;
	private final float ascent;
	private final float lineHeight;

	private record Glyph(float left, float top, float right, float bottom, float advance,
			float uLeft, float vTop, float uRight, float vBottom) {}

	public TextRenderer(String fontPath) {
		ByteBuffer fontData = readFont(fontPath);
		try (MemoryStack stack = MemoryStack.stackPush()) {
			STBTTFontinfo info = STBTTFontinfo.malloc(stack);
			int fontOffset = stbtt_GetFontOffsetForIndex(fontData, 0);
			if (fontOffset < 0 || !stbtt_InitFont(info, fontData, fontOffset)) {
				throw new IllegalArgumentException("Invalid TrueType font: " + fontPath);
			}

			IntBuffer fontAscent = stack.mallocInt(1);
			IntBuffer fontDescent = stack.mallocInt(1);
			IntBuffer fontLineGap = stack.mallocInt(1);
			stbtt_GetFontVMetrics(info, fontAscent, fontDescent, fontLineGap);

			float fontScale = stbtt_ScaleForMappingEmToPixels(info, ATLAS_FONT_SIZE);
			ascent = fontAscent.get(0) * fontScale;
			lineHeight = (fontAscent.get(0) - fontDescent.get(0) + fontLineGap.get(0)) * fontScale;
			for (int left = 0; left < CHARACTER_COUNT; left++) {
				for (int right = 0; right < CHARACTER_COUNT; right++) {
					kerning[left][right] = stbtt_GetCodepointKernAdvance(info,
							FIRST_CHARACTER + left, FIRST_CHARACTER + right) * fontScale;
				}
			}

			texture = buildAtlas(info, fontScale, fontPath, stack);
		} finally {
			memFree(fontData);
		}
	}

	private static ByteBuffer readFont(String fontPath) {
		try (InputStream stream = TextRenderer.class.getClassLoader().getResourceAsStream(fontPath)) {
			if (stream == null) {
				throw new IllegalArgumentException("Font not found: " + fontPath);
			}
			byte[] bytes = stream.readAllBytes();
			if (bytes.length < 12) {
				throw new IllegalArgumentException("Invalid TrueType font: " + fontPath);
			}
			return memAlloc(bytes.length).put(bytes).flip();
		} catch (IOException e) {
			throw new IllegalStateException("Could not read font: " + fontPath, e);
		}
	}

	private Texture buildAtlas(STBTTFontinfo info, float fontScale, String path, MemoryStack stack) {
		ByteBuffer bitmap = memCalloc(ATLAS_SIZE * ATLAS_SIZE);
		try {
			IntBuffer width = stack.mallocInt(1);
			IntBuffer height = stack.mallocInt(1);
			IntBuffer offsetX = stack.mallocInt(1);
			IntBuffer offsetY = stack.mallocInt(1);
			IntBuffer advanceWidth = stack.mallocInt(1);
			IntBuffer leftBearing = stack.mallocInt(1);
			int atlasX = 0;
			int atlasY = 0;
			int rowHeight = 0;

			for (int index = 0; index < CHARACTER_COUNT; index++) {
				int character = FIRST_CHARACTER + index;
				stbtt_GetCodepointHMetrics(info, character, advanceWidth, leftBearing);
				float advance = advanceWidth.get(0) * fontScale;
				ByteBuffer distance = stbtt_GetCodepointSDF(info, fontScale, character, DISTANCE_PADDING,
						(byte) EDGE_VALUE, DISTANCE_SCALE, width, height, offsetX, offsetY);
				if (distance == null) {
					glyphs[index] = new Glyph(0, 0, 0, 0, advance, 0, 0, 0, 0);
					continue;
				}

				try {
					int glyphWidth = width.get(0);
					int glyphHeight = height.get(0);
					if (atlasX + glyphWidth > ATLAS_SIZE) {
						atlasX = 0;
						atlasY += rowHeight;
						rowHeight = 0;
					}
					if (glyphWidth > ATLAS_SIZE || atlasY + glyphHeight > ATLAS_SIZE) {
						throw new IllegalArgumentException("Font glyphs do not fit in the atlas: " + path);
					}

					for (int y = 0; y < glyphHeight; y++) {
						int destination = (atlasY + y) * ATLAS_SIZE + atlasX;
						bitmap.put(destination, distance, y * glyphWidth, glyphWidth);
					}

					int left = offsetX.get(0);
					int top = offsetY.get(0);
					glyphs[index] = new Glyph(left, top, left + glyphWidth, top + glyphHeight, advance,
							atlasX / (float) ATLAS_SIZE, atlasY / (float) ATLAS_SIZE,
							(atlasX + glyphWidth) / (float) ATLAS_SIZE, (atlasY + glyphHeight) / (float) ATLAS_SIZE);
					atlasX += glyphWidth;
					rowHeight = Math.max(rowHeight, glyphHeight);
				} finally {
					stbtt_FreeSDF(distance);
				}
			}
			byte[] pixels = new byte[ATLAS_SIZE * ATLAS_SIZE * 4];
			for (int i = 0; i < ATLAS_SIZE * ATLAS_SIZE; i++) {
				pixels[i * 4] = pixels[i * 4 + 1] = pixels[i * 4 + 2] = (byte) 255;
				pixels[i * 4 + 3] = bitmap.get(i);
			}
			return new Texture(ATLAS_SIZE, ATLAS_SIZE, pixels);
		} finally {
			memFree(bitmap);
		}
	}

	/** Draws text from the top of the first line at the given em size in world units. */
	public void draw(String text, float x, float y, float size, Color color) {
		float scale = size / ATLAS_FONT_SIZE;
		float penX = x;
		float baseline = y + ascent * scale;
		int previous = -1;

		for (int offset = 0; offset < text.length();) {
			int character = text.codePointAt(offset);
			offset += Character.charCount(character);

			if (character == '\r') {
				continue;
			}
			if (character == '\n') {
				penX = x;
				baseline += lineHeight * scale;
				previous = -1;
				continue;
			}
			if (character < FIRST_CHARACTER || character > LAST_CHARACTER) {
				character = '?';
			}

			int index = character - FIRST_CHARACTER;
			Glyph glyph = glyphs[index];
			if (previous >= 0) {
				penX += kerning[previous][index] * scale;
			}
			if (glyph.uRight() > glyph.uLeft() && glyph.vBottom() > glyph.vTop()) {
				drawGlyph(glyph, penX, baseline, scale, color);
			}
			penX += glyph.advance() * scale;
			previous = index;
		}
	}

	private void drawGlyph(Glyph glyph, float x, float baseline, float scale, Color color) {
		float left = x + glyph.left() * scale;
		float top = baseline + glyph.top() * scale;
		float right = x + glyph.right() * scale;
		float bottom = baseline + glyph.bottom() * scale;

		Renderer.submit(0, texture, true,
				Render.vertex(left, bottom, glyph.uLeft(), (1f - glyph.vBottom()), color),
				Render.vertex(right, bottom, glyph.uRight(), (1f - glyph.vBottom()), color),
				Render.vertex(left, top, glyph.uLeft(), (1f - glyph.vTop()), color),
				Render.vertex(right, top, glyph.uRight(), (1f - glyph.vTop()), color));
	}
}
