// What every screensaver here shares. The TV opens a page with ?seed=…&h24=0|1&lang=… and shows it full screen; any key closes it.
const asked = new URLSearchParams(location.search);
export const param = (name, otherwise) => asked.get(name) || otherwise;

// The same seed is the same picture
let state = (+asked.get('seed') || Date.now()) >>> 0;
Math.random = () => {
  state = (state + 0x6D2B79F5) >>> 0;
  let t = Math.imul(state ^ (state >>> 15), 1 | state);
  t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
  return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
};

// Drawn with this many lines and enlarged by the TV: a TV's graphics chip is far smaller than its screen
export const LINES = 720;
export const ratio = (lines = LINES) => Math.min(window.devicePixelRatio || 1, lines / window.innerHeight);

// A TV that can't keep up with 60 pictures a second gets an even 30 instead of an uneven 45
const real = window.requestAnimationFrame.bind(window);
let half = false, shown = 0, before = 0, late = 0, seen = 0;
real(function watch(t) {
  if (before && seen++ > 60 && t - before < 250) late += t - before > 20 ? 1 : 0;
  before = t;
  if (seen > 60 && seen % 180 === 0) {
    if (late > 45) { half = true; return; }
    late = 0;
  }
  real(watch);
});
window.requestAnimationFrame = callback => real(function next(t) {
  if (half && t !== shown && t - shown < 25) return real(next);
  shown = t;
  callback(t);
});

const style = document.createElement('style');
style.textContent = 'html,body,#root{margin:0;width:100%;height:100%;overflow:hidden;background:#000}canvas{display:block}';
document.head.append(style);
export const root = document.getElementById('root');
export const css = text => { style.textContent += text; };

// A box of this many lines, enlarged to the whole screen: for what is drawn in a plain canvas
export function stage(lines = LINES) {
  const scale = ratio(lines), box = document.createElement('div');
  box.id = 'stage';
  box.style.cssText = `position:absolute;left:0;top:0;width:${Math.round(innerWidth * scale)}px;height:${Math.round(innerHeight * scale)}px;transform-origin:0 0;transform:scale(${1 / scale})`;
  root.append(box);
  return box;
}
