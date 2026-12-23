#version 150

// One direction of a box blur 2 * Radius + 1 pixels wide. With linear filtering, a read halfway between two pixels
// averages them, so the pixels are read in pairs and the odd one at the end counts half.

uniform sampler2D DiffuseSampler;
uniform vec2 BlurDir;
uniform float Radius;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec3 sum = vec3(0.0);
    for (float i = 0.5 - Radius; i <= Radius; i += 2.0) {
        sum += texture(DiffuseSampler, texCoord + BlurDir * i).rgb;
    }
    sum += texture(DiffuseSampler, texCoord + BlurDir * Radius).rgb * 0.5;
    fragColor = vec4(sum / (Radius + 0.5), 1.0);
}
