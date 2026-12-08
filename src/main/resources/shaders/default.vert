#version 410 core

layout(location = 0) in vec3 position;
layout(location = 1) in vec4 color;
layout(location = 2) in vec2 uv;

uniform vec2 windowSize;

out vec4 vertexColor;
out vec2 vertexUV;

void main() {
	vec2 clipPosition = (position.xy / windowSize) * vec2(2.0, -2.0) + vec2(-1.0, 1.0);
	gl_Position = vec4(clipPosition, position.z, 1.0);
	vertexColor = color;
	vertexUV = uv;
}
