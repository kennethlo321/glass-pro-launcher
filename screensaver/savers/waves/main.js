import * as THREE from 'three';
import { root, ratio } from '../kit.js';
import Waves from './vanta.waves.js';

const sea = Waves({
  el: root, THREE, mouseControls: false, touchControls: false, forceAnimate: true,
  scale: devicePixelRatio / ratio(), backgroundColor: 0x000000,
  color: 0x005588, shininess: 60, waveHeight: 17, waveSpeed: 0.8, zoom: 0.9,
});
// Its colour drifts through blue, teal, violet and rose, one round in about eight minutes
const colour = new THREE.Color(), start = Math.random();
const before = sea.onUpdate.bind(sea);
sea.onUpdate = () => {
  const at = start + sea.t / 28800;
  sea.options.color = colour.setHSL((0.6 + 0.13 * Math.sin(at * 6.283)) % 1, 0.9, 0.17).getHex();
  before();
};
