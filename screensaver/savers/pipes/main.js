// After screensaver.js of 1j01/pipes. Changed for Glass Pro Launcher: every pipe, joint and teapot is an instance of one of
// four shapes, so a long evening costs no more memory than the first minute; a pipe that is stuck looks for another way
// or begins again elsewhere; no menu, no mouse, no picture files.
import {
  WebGLRenderer, Scene, PerspectiveCamera, AmbientLight, DirectionalLight, MeshPhongMaterial, InstancedMesh, CylinderGeometry,
  SphereGeometry, Vector3, Matrix4, Quaternion, Color,
} from 'three';
import { TeapotGeometry } from 'three/examples/jsm/geometries/TeapotGeometry.js';
import { root, ratio } from '../kit.js';

const random = (a, b) => Math.random() * (b - a) + a, chance = value => Math.random() < value;
const EDGE = new Vector3(14, 8, 9), RADIUS = 0.2, MOST = 1600, STEP = 0.075;
const renderer = new WebGLRenderer({ antialias: true });
renderer.setPixelRatio(ratio());
renderer.setSize(innerWidth, innerHeight);
root.append(renderer.domElement);
const scene = new Scene(), camera = new PerspectiveCamera(45, innerWidth / innerHeight, 1, 1000);
scene.add(new AmbientLight(0x666666));
const light = new DirectionalLight(0xffffff, 0.9);
light.position.set(-1.2, 1.5, 0.5);
scene.add(light);

const material = new MeshPhongMaterial({ specular: 0xa9fcff, shininess: 100 });
const shape = (geometry, most) => {
  const mesh = new InstancedMesh(geometry, material, most);
  mesh.count = 0;
  mesh.most = most;
  mesh.frustumCulled = false;
  mesh.setColorAt(0, new Color());
  scene.add(mesh);
  return mesh;
};
const tubes = shape(new CylinderGeometry(RADIUS, RADIUS, 1, 12, 1, true), MOST), elbows = shape(new SphereGeometry(RADIUS, 12, 8), MOST);
const balls = shape(new SphereGeometry(RADIUS * 1.5, 14, 10), MOST), teapots = shape(new TeapotGeometry(RADIUS * 2, 5), 60);
const shapes = [tubes, elbows, balls, teapots];

const matrix = new Matrix4(), turn = new Quaternion(), up = new Vector3(0, 1, 0), one = new Vector3(1, 1, 1), middle = new Vector3(), size = new Vector3();
function put(mesh, index, position, rotation, scale) {
  mesh.setMatrixAt(index, matrix.compose(position, rotation, scale));
  mesh.instanceMatrix.needsUpdate = true;
}
function add(mesh, position, rotation, scale, colour) {
  if (mesh.count >= mesh.most) return 0;
  mesh.setColorAt(mesh.count, colour);
  mesh.instanceColor.needsUpdate = true;
  put(mesh, mesh.count, position, rotation, scale);
  return mesh.count++;
}
const still = new Quaternion();

const WAYS = [[1, 0, 0], [-1, 0, 0], [0, 1, 0], [0, -1, 0], [0, 0, 1], [0, 0, -1]].map(w => new Vector3(...w));
let taken = new Set(), pipes = [], joints = {};
const name = p => p.x + ',' + p.y + ',' + p.z;
const free = p => Math.abs(p.x) <= EDGE.x && Math.abs(p.y) <= EDGE.y && Math.abs(p.z) <= EDGE.z && !taken.has(name(p));

class Pipe {
  constructor() {
    this.colour = new Color().setHSL(Math.random(), random(0.45, 0.95), random(0.4, 0.62));
    this.begin();
  }
  begin() {
    this.at = null;
    for (let i = 0; i < 60 && !this.at; i++) {
      const p = new Vector3(...EDGE.toArray().map(e => Math.round(random(-e, e))));
      if (free(p)) this.at = p;
    }
    this.way = this.next = null;
    if (!this.at) return;
    taken.add(name(this.at));
    add(balls, this.at, still, one, this.colour);
  }
  // Moves on by one: straight ahead half of the time, else any way that is free
  step() {
    if (this.next) this.at = this.next;
    this.next = null;
    if (!this.at) return;
    const open = WAYS.filter(w => free(middle.addVectors(this.at, w)));
    if (!open.length) {
      add(balls, this.at, still, one, this.colour);
      return this.begin();
    }
    const way = this.way && chance(0.5) && open.includes(this.way) ? this.way : open[Math.floor(Math.random() * open.length)];
    if (this.way && way !== this.way) {
      if (chance(joints.teapots)) add(teapots, this.at, new Quaternion().setFromAxisAngle(WAYS[Math.floor(random(0, 6))], Math.floor(random(0, 4)) * Math.PI / 2), one, this.colour);
      else add(chance(joints.balls) ? balls : elbows, this.at, still, one, this.colour);
    }
    this.way = way;
    this.next = new Vector3().addVectors(this.at, way);
    taken.add(name(this.next));
    this.tube = add(tubes, this.at, still, size.set(1, 0.001, 1), this.colour);
  }
  grow(part) {
    if (!this.next) return;
    turn.setFromUnitVectors(up, this.way);
    put(tubes, this.tube, middle.copy(this.at).addScaledVector(this.way, part / 2), turn, size.set(1, Math.max(part, 0.001), 1));
  }
}

// The old picture leaves in small squares, as it did in the 1990s
const veil = document.createElement('canvas'), ink = veil.getContext('2d');
veil.width = Math.ceil(innerWidth / innerHeight * 27);
veil.height = 27;
veil.style.cssText = 'position:absolute;left:0;top:0;width:100%;height:100%;image-rendering:pixelated';
root.append(veil);
let squares = [];

function reset() {
  shapes.forEach(mesh => { mesh.count = 0; });
  taken = new Set();
  const kind = Math.floor(random(0, 3));
  joints = { balls: [0, 1, 1 / 3][kind], teapots: chance(1 / 20) ? 1 / 20 : 1 / 200 };
  pipes = Array.from({ length: 2 + Math.round(random(0, 2)) }, () => new Pipe());
  if (chance(0.5)) camera.position.set(0, 0, 20);
  else camera.position.set(random(-1, 1), random(-0.7, 0.7), 1.1).setLength(23);
  camera.lookAt(0, 0, 0);
  ends = random(45, 65);
  ink.clearRect(0, 0, veil.width, veil.height);
}

let ends = 0, last = 0, stepped = 0;
reset();
requestAnimationFrame(function draw(now) {
  const passed = Math.min(0.1, (now - (last || now)) / 1000);
  last = now;
  if ((ends -= passed) > 0) {
    stepped += passed;
    if (stepped >= STEP) {
      pipes.forEach(p => { p.grow(1); p.step(); });
      stepped %= STEP;
    }
    pipes.forEach(p => p.grow(stepped / STEP));
    renderer.render(scene, camera);
  } else {
    if (!squares.length) {
      squares = Array.from({ length: veil.width * veil.height }, (_, i) => i);
      for (let i = squares.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [squares[i], squares[j]] = [squares[j], squares[i]];
      }
    }
    ink.fillStyle = '#000';
    for (const i of squares.splice(0, Math.ceil(veil.width * veil.height * passed / 2) + 1)) ink.fillRect(i % veil.width, Math.floor(i / veil.width), 1, 1);
    if (!squares.length) reset();
  }
  requestAnimationFrame(draw);
});
