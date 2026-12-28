import { css, stage } from '../kit.js';
import { Fireworks } from './fireworks.ts';

css('#root{background:linear-gradient(#03050f 0%,#0a1230 60%,#1d2550 100%)}');
const box = stage(), city = document.createElement('canvas'), w = box.clientWidth, h = box.clientHeight;

const show = new Fireworks(box, {
  hue: { min: 0, max: 360 }, rocketsPoint: { min: 15, max: 85 },
  opacity: 0.2, acceleration: 1.02, friction: 0.965, gravity: 1.1, particles: 85, explosion: 6,
  traceLength: 3, traceSpeed: 6, intensity: 24, flickering: 45, lineStyle: 'round',
  delay: { min: 25, max: 70 }, brightness: { min: 50, max: 85 }, decay: { min: 0.007, max: 0.016 },
  lineWidth: { explosion: { min: 1, max: 3 }, trace: { min: 1, max: 2 } },
});
show.updateBoundaries({ x: w * 0.08, y: h * 0.1, width: w, height: h * 0.95 });

// A town below, in front of the rockets
city.width = w;
city.height = h;
city.style.cssText = 'position:absolute;left:0;top:0';
const ink = city.getContext('2d');
for (let x = -20; x < w;) {
  const wide = 34 + Math.random() * 60, tall = h * (0.05 + Math.random() * 0.13);
  ink.fillStyle = '#05070f';
  ink.fillRect(x, h - tall, wide + 1, tall);
  for (let a = x + 7; a < x + wide - 8; a += 11) for (let b = h - tall + 8; b < h - 6; b += 13) {
    if (Math.random() < 0.3) {
      ink.fillStyle = Math.random() < 0.8 ? 'rgba(255,214,140,.55)' : 'rgba(170,210,255,.5)';
      ink.fillRect(a, b, 4, 6);
    }
  }
  x += wide;
}
box.append(city);
show.start();
