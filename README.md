# Raytracer Implementation

This project implements a highly optimized ray tracer supporting advanced lighting effects, acceleration structures, and multithreaded rendering. The application is initialized through the `App` class, which starts the full rendering pipeline.

---

## 📸 Gallery

Rendered using this ray tracer:

<p align="center">
  <img src="./images/raytracing7.png" width="45%" />
  <img src="./images/raytracing8.png" width="45%" />
</p>
<p align="center">
  <img src="./images/raytracing9.png" width="45%" />
  <img src="./images/raytracing10.png" width="45%" />
</p>

---

## 🌟 Key Features

### Acceleration and Performance

- **Bounding Volume Hierarchy (BVH)**  
  Uses an optimized BVH structure to accelerate ray–object intersection tests.  
  - BVH construction relies on the **Surface Area Heuristic (SAH)** for optimal splitting.  
  - Supports **parallel construction** using a `ForkJoinPool`, enabled when dataset size exceeds `PARALLEL_THRESHOLD = 1000`.

- **Multithreaded Rendering**  
  The rendered image is split into tiles (`TILE_SIZE = 64`) and processed in parallel via an `ExecutorService`.

- **Numerical Stability**  
  A global `EPSILON = 1e-6` avoids self-intersection artifacts.

### Visual Effects and Quality

- **Anti-Aliasing (AA)**  
  Uses `ANTIALIAS_SAMPLES = 16` samples per pixel.  
  - Optional **Jittered Sampling** (`USE_JITTER_SAMPLING`).  
  - **Adaptive Sampling** compares contrast between corner/center samples using `CONTRAST_THRESHOLD = 0.1`.

- **Depth of Field (DOF)**  
  Controlled by `apertureSize` and `focalDistance` in the `Camera` class.

- **Reflection & Refraction**  
  Incorporates Fresnel effects (Schlick’s approximation) and Snell’s law with correct handling of ray entrance/exit transitions (normal flipping and refractive index adjustments).

- **Soft Shadows**  
  Implemented through area lights and spotlights with jittered sampling.  
  Transparent shadowing is supported by scaling the shadow factor with material transparency.

- **Global Illumination (Experimental)**  
  Adds soft indirect lighting using cosine-weighted random rays and a constant `GI_STRENGTH = 0.4`.

- **Skybox / Environment Mapping**  
  Uses a six-faced `CubeMap` (+X, -X, +Y, -Y, +Z, -Z).

---

## 🏗️ Architectural Overview

### Scene and Camera

- **Scene**  
  Manages objects, lights, BVH structures, and optional distance-sorted object lists. Supports `Sphere`, `Model3D`, and `Mesh` objects.

- **Camera**  
  Defines viewpoint, field orientation (`hAngle`), near/far distances, and DOF parameters.

### Geometry and Intersection

- **Object3D**  
  Abstract base for all geometry. Requires:
  - `getDistance`
  - `getIntersection`
  - `setBoundingBox`
  - `getNode` (for BVH)

- **Primitives**
  - **Triangle**: Uses the Möller–Trumbore algorithm. Supports:
    - Smooth shading via interpolated normals  
    - Texture coordinate interpolation  
  - **Sphere**: Uses analytical intersection tests and spherical UV mapping.

- **Models**
  - **Model3D**: Stores triangles and allows scaling/rotation.  
  - **Mesh**: Collection of `Model3D` instances with combined bounding box for broad-phase culling.

- **Bounding Box (AABB)**  
  Slab method used for fast intersection checks.

- **ObjectReader**  
  Parses `.obj` files including:
  - Vertices  
  - Normals  
  - Texture coordinates  
  - Smoothing groups  

  Converts data into `Mesh → Model3D → Triangle` hierarchy.

- **Intersection**  
  Stores hit information:
  - Position  
  - Normal  
  - Distance  
  - Color  
  - Material  

---

## 💡 Lighting Models

All lights inherit from the abstract **Light** class, implementing `getLightDirection` and `getDistance`.

| Light Type        | Characteristics                                  | Behavior                                 |
|------------------|--------------------------------------------------|-------------------------------------------|
| AmbientLight     | Uniform, directionless                           | Constant contribution                     |
| PointLight       | Emits from a point in all directions             | Direction = center → intersection        |
| DirectionalLight | Simulates distant, parallel rays                 | Fixed direction                           |
| AreaLight        | Rectangular surface light                        | Random sampling on light area             |
| SpotLight        | Light cone with direction and cutoff             | Cone-angle checks + jitter for soft edges |

---

## 🎨 Materials

The `Material` class defines surface appearance:

- Diffuse coefficient  
- Specular coefficient  
- Reflection coefficient  
- Shininess  
- Transparency  
- Refractive index (e.g., `AIR_INDEX = 1.0`, `GLASS_INDEX = 1.5`)

---

## 🚀 Execution

Run the raytracer by executing:

```java
// edu.up.isgc.raytracer.App
public class App {
    public static void main(String[] args) throws Exception {
        Raytracer raytracer = new Raytracer();
    }
}
```

This initializes the scene (e.g., SceneManager.getPicnicScene()), performs multithreaded rendering, and outputs:

raytracing.png