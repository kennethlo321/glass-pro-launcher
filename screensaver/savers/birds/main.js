import * as THREE from 'three';
import { root, css, ratio } from '../kit.js';
import Birds from './vanta.birds.js';

css('#root{background:linear-gradient(#1a2850 0%,#4a4a82 38%,#b9708a 66%,#f0a878 84%,#f6c98e 100%)}');
const flock = Birds({
  el: root, THREE, mouseControls: false, touchControls: false, forceAnimate: true,
  scale: devicePixelRatio / ratio(), backgroundAlpha: 0,
  colorMode: 'lerp', color1: 0x10142c, color2: 0x3a2a4c,
  quantity: 4, birdSize: 1.7, wingSpan: 26, speedLimit: 4, separation: 42, alignment: 34, cohesion: 30,
});
// Seen from slowly changing sides
const before = flock.onUpdate.bind(flock);
flock.onUpdate = () => {
  before();
  const turn = flock.t * 0.0004;
  flock.camera.position.set(Math.sin(turn) * 70, Math.sin(turn * 1.7) * 45, 380);
  flock.camera.lookAt(0, 0, 0);
};
