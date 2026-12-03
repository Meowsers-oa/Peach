#version 410 core

in vec4 vertexColor;
in vec2 vertexUV;

uniform sampler2D diffuseTexture;

layout(location = 0) out vec4 fragColor;

void main() {
	fragColor = texture(diffuseTexture, vertexUV) * vertexColor;
}