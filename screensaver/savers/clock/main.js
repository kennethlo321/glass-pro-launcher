// After FlipClock (its "flipclock" theme: src/themes/flipclock): the same cards, colours and two-step flip, without its
// library. The TV says how it writes the time (h24) and the language of the date (lang).
import { root, css, param } from '../kit.js';

const h24 = param('h24', '1') === '1', lang = param('lang', 'en');
css(`
#root{display:flex;flex-direction:column;align-items:center;justify-content:center;color:#ccc;
 background:radial-gradient(ellipse at 50% 45%,#23262e 0%,#101216 55%,#050608 100%);font-family:"Helvetica Neue",Helvetica,Roboto,sans-serif}
.clock{display:flex;align-items:center;font-size:19vh;--h:1.45em}
.pair{display:flex}
.card{position:relative;width:1em;height:var(--h);margin:0 .035em;border-radius:.13em;font-weight:bold;text-align:center;
 box-shadow:0 .02em .04em rgba(0,0,0,.5),0 .06em .2em rgba(0,0,0,.45);perspective:5em}
.half{position:absolute;left:0;width:100%;height:50%;overflow:hidden;background:#333;box-shadow:inset 0 0 .16em rgba(0,0,0,.5);backface-visibility:hidden}
.top{top:0;line-height:var(--h);border-radius:.13em .13em 0 0;transform-origin:50% 100%}
.bottom{top:50%;line-height:0;border-radius:0 0 .13em .13em;transform-origin:50% 0}
.top:before,.bottom:before{content:"";position:absolute;left:0;width:100%;height:1px}
.top:before{bottom:0;background:#000;opacity:.55}
.bottom:before{top:0;background:#ccc;opacity:.12}
.half:after{content:"";position:absolute;left:0;top:0;right:0;bottom:0;opacity:0}
.before.top:after{background:linear-gradient(rgba(0,0,0,.1),#000)}
.before.bottom:after{background:linear-gradient(#000,rgba(0,0,0,.1))}
.before{z-index:3}
.active.bottom{z-index:4}
.flip .before.top{animation:fold .25s ease-in forwards}
.flip .before:after{animation:darken .25s ease-in forwards}
.flip .active.bottom{transform:rotateX(90deg);animation:unfold .25s ease-out .25s forwards}
@keyframes fold{to{transform:rotateX(-90deg)}}
@keyframes unfold{from{transform:rotateX(90deg)}to{transform:rotateX(0)}}
@keyframes darken{to{opacity:1}}
.dots{width:.34em;height:var(--h);position:relative}
.dots:before,.dots:after{content:"";position:absolute;left:.1em;width:.14em;height:.14em;border-radius:50%;background:#aaa}
.dots:before{top:.42em}.dots:after{bottom:.42em}
.seconds{font-size:.55em;align-self:flex-end;margin-left:.3em}
.half-day{font-size:.26em;margin-left:.6em;align-self:flex-start;font-weight:300;letter-spacing:.04em}
.date{margin-top:7vh;font-size:4.4vh;font-weight:300;color:#9a9da6;letter-spacing:.02em}
`);

const make = (kind, where, text) => {
  const e = document.createElement('div');
  e.className = kind;
  if (text) e.textContent = text;
  where.append(e);
  return e;
};
class Card {
  constructor(where) {
    this.box = make('card', where);
    [this.wasTop, this.wasBottom] = [make('half before top', this.box), make('half before bottom', this.box)];
    [this.isTop, this.isBottom] = [make('half active top', this.box), make('half active bottom', this.box)];
    this.value = null;
    // The new lower half has landed: the old card can go
    this.isBottom.addEventListener('animationend', () => this.rest());
  }
  rest() {
    this.wasTop.textContent = this.wasBottom.textContent = this.value;
    this.box.classList.remove('flip');
  }
  show(value) {
    if (value === this.value) return;
    const first = this.value === null;
    if (!first) this.rest();
    this.value = value;
    this.isTop.textContent = this.isBottom.textContent = value;
    if (first) return this.rest();
    this.box.offsetWidth; // starts the flip anew
    this.box.classList.add('flip');
  }
}

const clock = make('clock', root), pair = where => { const p = make('pair', where); return [new Card(p), new Card(p)]; };
const hours = pair(clock);
make('dots', clock);
const minutes = pair(clock), small = make('seconds', clock), seconds = pair(small);
const noon = h24 ? null : make('half-day', clock), date = make('date', root);
const written = (options, otherwise) => {
  try { return new Intl.DateTimeFormat(lang, options); } catch (e) { return new Intl.DateTimeFormat(otherwise, options); }
};
const day = written({ weekday: 'long', month: 'long', day: 'numeric' }, 'en'), half = written({ hour: 'numeric', hour12: true }, 'en');
const halfOf = now => {
  const part = half.formatToParts(now).find(p => p.type === 'dayPeriod');
  return part ? part.value : now.getHours() < 12 ? 'AM' : 'PM';
};
const two = (cards, n) => { cards[0].show(String(Math.floor(n / 10))); cards[1].show(String(n % 10)); };
(function tick() {
  const now = new Date(), h = now.getHours();
  two(hours, h24 ? h : h % 12 || 12);
  two(minutes, now.getMinutes());
  two(seconds, now.getSeconds());
  if (noon) noon.textContent = halfOf(now);
  const today = day.format(now);
  if (date.textContent !== today) date.textContent = today;
  setTimeout(tick, 1005 - now.getMilliseconds());
})();
