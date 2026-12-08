#version 410 core

in vec4 vertexColor;
in vec2 vertexUV;

uniform sampler2D diffuseTexture;
uniform bool distanceField;

layout(location = 0) out vec4 fragColor;

void main() {
	vec4 texel = texture(diffuseTexture, vertexUV);
	if (distanceField) {
		// 128 is the contour value used when generating the glyph atlas.
		const float edge = 128.0 / 255.0;
		float halfWidth = max(0.5 * fwidth(texel.a), 0.00001);
		texel.a = smoothstep(edge - halfWidth, edge + halfWidth, texel.a);
	}
	fragColor = texel * vertexColor;
}
