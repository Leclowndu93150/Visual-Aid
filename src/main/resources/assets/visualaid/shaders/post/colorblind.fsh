#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform ColorMatrix {
    vec3 Row0;
    vec3 Row1;
    vec3 Row2;
};

out vec4 fragColor;

void main() {
    vec4 color = texture(InSampler, texCoord);
    float r = dot(color.rgb, Row0);
    float g = dot(color.rgb, Row1);
    float b = dot(color.rgb, Row2);
    fragColor = vec4(r, g, b, 1.0);
}
