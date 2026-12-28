// The digital rain of Rezmason/matrix (js/regl/main.js): the same shaders, with letters of the TV's own font instead of picture files
import createREGL from './lib/regl.min.js';
import * as glMatrix from './lib/gl-matrix.js';
import { root, ratio } from '../kit.js';
import { makeFullScreenQuad, makePipeline } from './utils.js';
import defaults from './config.js';
import makeRain from './rainPass.js';
import makeBloomPass from './bloomPass.js';
import makePalettePass from './palettePass.js';
import letters from './letters.js';

window.glMatrix = glMatrix;
const canvas = document.createElement('canvas');
canvas.style.cssText = 'width:100%;height:100%';
canvas.width = Math.round(innerWidth * ratio());
canvas.height = Math.round(innerHeight * ratio());
root.append(canvas);

const font = letters();
const config = {
  ...defaults,
  glyphMSDFURL: font.canvas, glyphSequenceLength: font.count, glyphTextureGridSize: [8, 8],
  numColumns: 64, animationSpeed: 0.9, bloomSize: 0.3, bloomStrength: 0.6, fps: 60,
};
const regl = createREGL({
  canvas, pixelRatio: 1, attributes: { antialias: false, alpha: false },
  extensions: ['OES_texture_half_float', 'OES_texture_half_float_linear'],
  optionalExtensions: ['EXT_color_buffer_half_float', 'WEBGL_color_buffer_float', 'OES_standard_derivatives'],
});
const everywhere = makeFullScreenQuad(regl);
const pipeline = makePipeline({ regl, config, lkg: { enabled: false, tileX: 1, tileY: 1 } }, [makeRain, makeBloomPass, makePalettePass]);
const toScreen = regl({ uniforms: { tex: pipeline[pipeline.length - 1].outputs.primary } });
Promise.all(pipeline.map(step => step.ready)).then(() => {
  pipeline.forEach(step => step.setSize(canvas.width, canvas.height));
  regl.frame(() => everywhere(() => {
    pipeline.forEach(step => step.execute(true));
    toScreen();
  }));
});
