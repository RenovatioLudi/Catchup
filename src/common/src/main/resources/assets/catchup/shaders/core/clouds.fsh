#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float CloudEnd;

in vec2 texCoord0;
in vec3 viewPosition;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    if (color.a < 0.1) {
        discard;
    }
    color.a *= 1.0 - clamp(length(viewPosition) / CloudEnd, 0.0, 1.0);
    fragColor = color;
}
