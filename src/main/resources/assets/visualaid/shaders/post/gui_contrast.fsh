#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform ContrastConfig {
    float Brightness;
    float Contrast;
    float Saturation;
    float Gamma;
};

out vec4 fragColor;

void main() {
    vec4 color = texture(InSampler, texCoord);

    color.rgb += Brightness;

    color.rgb = (color.rgb - 0.5) * Contrast + 0.5;

    float luma = dot(color.rgb, vec3(0.299, 0.587, 0.114));
    color.rgb = mix(vec3(luma), color.rgb, Saturation);

    color.rgb = pow(max(color.rgb, 0.0), vec3(1.0 / Gamma));

    color.rgb = clamp(color.rgb, 0.0, 1.0);

    fragColor = vec4(color.rgb, color.a);
}
