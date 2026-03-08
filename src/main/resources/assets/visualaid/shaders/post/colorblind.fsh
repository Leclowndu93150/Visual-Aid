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

layout(std140) uniform ErrorShift {
    vec3 ShiftRow0;
    vec3 ShiftRow1;
    vec3 ShiftRow2;
};

out vec4 fragColor;

void main() {
    vec4 color = texture(InSampler, texCoord);
    vec3 rgb = color.rgb;

    vec3 simulated = vec3(dot(rgb, Row0), dot(rgb, Row1), dot(rgb, Row2));
    vec3 error = rgb - simulated;
    vec3 correction = vec3(dot(error, ShiftRow0), dot(error, ShiftRow1), dot(error, ShiftRow2));

    fragColor = vec4(clamp(rgb + correction, 0.0, 1.0), color.a);
}
