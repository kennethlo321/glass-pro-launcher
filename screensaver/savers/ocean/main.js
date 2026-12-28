// The ocean of three.js's examples (webgl_shaders_ocean): its Water and its Sky, with a sun that slowly sinks and climbs again
import {
  WebGLRenderer, Scene, PerspectiveCamera, Vector3, PlaneGeometry, DataTexture, RGBAFormat, RepeatWrapping, LinearFilter,
  LinearMipmapLinearFilter, ACESFilmicToneMapping, MathUtils,
} from 'three';
import { Water } from 'three/examples/jsm/objects/Water.js';
import { Sky } from 'three/examples/jsm/objects/Sky.js';
import { root, ratio } from '../kit.js';

const renderer = new WebGLRenderer();
renderer.setPixelRatio(ratio(600));
renderer.setSize(innerWidth, innerHeight);
renderer.toneMapping = ACESFilmicToneMapping;
renderer.toneMappingExposure = 0.62;
root.append(renderer.domElement);
const scene = new Scene(), camera = new PerspectiveCamera(50, innerWidth / innerHeight, 1, 20000), sun = new Vector3();

// The picture of ripples the water is made of, worked out here: waves of many directions that meet at the edges
function ripples(size) {
  const height = new Float32Array(size * size), waves = [];
  for (let i = 0; i < 46; i++) {
    const turn = Math.random() * 6.283, many = 2 + Math.pow(Math.random(), 1.6) * 26;
    const a = Math.round(Math.cos(turn) * many), b = Math.round(Math.sin(turn) * many), long = Math.hypot(a, b) || 1;
    waves.push([a * 6.2832 / size, b * 6.2832 / size, Math.random() * 6.283, 1 / Math.pow(long, 1.05)]);
  }
  for (const [a, b, start, tall] of waves) for (let y = 0, i = 0; y < size; y++) for (let x = 0; x < size; x++, i++) {
    height[i] += tall * (1 - Math.abs(Math.sin((a * x + b * y + start) / 1)));
  }
  const data = new Uint8Array(size * size * 4), at = (x, y) => height[((y + size) % size) * size + (x + size) % size];
  for (let y = 0, i = 0; y < size; y++) for (let x = 0; x < size; x++, i += 4) {
    const dx = (at(x - 1, y) - at(x + 1, y)) * 1.7, dy = (at(x, y - 1) - at(x, y + 1)) * 1.7, long = Math.sqrt(dx * dx + dy * dy + 1);
    data[i] = 127.5 + 127.5 * dx / long;
    data[i + 1] = 127.5 + 127.5 * dy / long;
    data[i + 2] = 127.5 + 127.5 / long;
    data[i + 3] = 255;
  }
  const texture = new DataTexture(data, size, size, RGBAFormat);
  texture.wrapS = texture.wrapT = RepeatWrapping;
  texture.magFilter = LinearFilter;
  texture.minFilter = LinearMipmapLinearFilter;
  texture.generateMipmaps = true;
  texture.needsUpdate = true;
  return texture;
}

const water = new Water(new PlaneGeometry(10000, 10000), {
  textureWidth: 256, textureHeight: 256, waterNormals: ripples(256), sunDirection: new Vector3(),
  sunColor: 0xffffff, waterColor: 0x001e0f, distortionScale: 3.7, fog: false,
});
water.rotation.x = -Math.PI / 2;
scene.add(water);
const sky = new Sky();
sky.scale.setScalar(10000);
scene.add(sky);
const air = sky.material.uniforms;
air.turbidity.value = 10;
air.rayleigh.value = 2.4;
air.mieCoefficient.value = 0.005;
air.mieDirectionalG.value = 0.8;

const start = Math.random() * 6.283;
let last = 0, time = 0;
requestAnimationFrame(function draw(now) {
  time += Math.min(0.1, (now - (last || now)) / 1000);
  last = now;
  // Once down and up in twelve minutes
  const high = 1.7 + 1.5 * Math.cos(start + time * 6.283 / 720);
  sun.setFromSphericalCoords(1, MathUtils.degToRad(90 - high), MathUtils.degToRad(180));
  air.sunPosition.value.copy(sun);
  water.material.uniforms.sunDirection.value.copy(sun);
  water.material.uniforms.time.value = time * 0.55;
  camera.position.set(Math.sin(time * 0.05) * 6, 14 + Math.sin(time * 0.45) * 1.1, 100);
  camera.lookAt(Math.sin(time * 0.031) * 60, 32 + Math.sin(time * 0.38) * 1.5, -400);
  renderer.render(scene, camera);
  requestAnimationFrame(draw);
});
