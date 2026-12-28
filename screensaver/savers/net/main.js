import { css, stage } from '../kit.js';
import './particles.js';

css('#root{background:radial-gradient(ellipse at 50% 110%,#17406b 0%,#0b1b3a 45%,#04070f 100%)}');
stage();
window.particlesJS('stage', {
  particles: {
    number: { value: 105, density: { enable: false } },
    color: { value: ['#ffffff', '#9fd4ff', '#ffd9a0', '#c5b3ff'] },
    shape: { type: 'circle' },
    opacity: { value: 0.9, random: true, anim: { enable: true, speed: 0.5, opacity_min: 0.4, sync: false } },
    size: { value: 5, random: true, anim: { enable: false } },
    line_linked: { enable: true, distance: 165, color: '#8fc3ff', opacity: 0.7, width: 1.4 },
    move: { enable: true, speed: 0.9, direction: 'none', random: true, straight: false, out_mode: 'out' },
  },
  interactivity: { events: { onhover: { enable: false }, onclick: { enable: false }, resize: false } },
  retina_detect: false,
});
