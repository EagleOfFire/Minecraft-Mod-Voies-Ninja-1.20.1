#version 150

#moj_import <fog.glsl>

in vec3 Position;             // On a sphere of radius 1: it is also the direction from the center

uniform mat4 ModelViewMat;    // Only turns the world with the camera
uniform mat4 ProjMat;
uniform int FogShape;

uniform vec3 CameraPos;       // From the center of the dome, in blocks
uniform float Radius;

out vec3 outward;
out vec3 toCamera;
out float vertexDistance;

void main() {
    vec3 fromCamera = Position * Radius - CameraPos;
    gl_Position = ProjMat * ModelViewMat * vec4(fromCamera, 1.0);

    outward = Position;
    toCamera = -fromCamera;
    vertexDistance = fog_distance(ModelViewMat, fromCamera, FogShape);
}
