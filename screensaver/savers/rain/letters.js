// 57 letters as distances to their edges, which the shader turns into sharp shapes of any size
const CELL = 64, ACROSS = 8, REACH = 4;

// The TV may have no Japanese letters: then they would all be the same empty box
function known(letter) {
  const draw = text => {
    const c = document.createElement('canvas'), ink = c.getContext('2d');
    c.width = c.height = 32;
    ink.font = '24px sans-serif';
    ink.fillText(text, 2, 26);
    return ink.getImageData(0, 0, 32, 32).data.join();
  };
  return draw(letter) !== draw('\u{10FFFE}');
}

// Squared distance to the nearest marked dot, along one line (Felzenszwalb and Huttenlocher)
function along(f, n, at, step) {
  const v = new Int16Array(n), z = new Float32Array(n + 1), g = new Float32Array(n);
  for (let q = 0; q < n; q++) g[q] = f[at + q * step];
  let k = 0;
  z[0] = -1e9;
  z[1] = 1e9;
  for (let q = 1; q < n; q++) {
    let s;
    do s = (g[q] + q * q - g[v[k]] - v[k] * v[k]) / (2 * q - 2 * v[k]); while (s <= z[k] && --k > -1);
    v[++k] = q;
    z[k] = s;
    z[k + 1] = 1e9;
  }
  for (let q = 0, i = 0; q < n; q++) {
    while (z[i + 1] < q) i++;
    f[at + q * step] = (q - v[i]) * (q - v[i]) + g[v[i]];
  }
}
function distances(marked, n) {
  const f = Float32Array.from(marked, m => m ? 0 : 1e6);
  for (let i = 0; i < n; i++) along(f, n, i, n);
  for (let i = 0; i < n; i++) along(f, n, i * n, 1);
  return f;
}

export default function letters() {
  const kana = Array.from('アイウエオカキクケコサシスセソタチツテトナニヌネノハヒフヘホマミムメモヤユヨラリルレロワヲン');
  const text = (known('ア') ? kana : Array.from('ABCDEFGHJKLMNPQRSTUVWXYZ+=*<>#%&?/$@{}[]|~^')).concat(Array.from('0123456789')).slice(0, 57);
  const size = CELL * ACROSS, canvas = document.createElement('canvas'), ink = canvas.getContext('2d');
  canvas.width = canvas.height = size;
  ink.font = `bold ${CELL * 0.72}px sans-serif`;
  ink.textAlign = 'center';
  ink.textBaseline = 'middle';
  ink.fillStyle = '#fff';
  text.forEach((letter, i) => ink.fillText(letter, (i % ACROSS + 0.5) * CELL, (Math.floor(i / ACROSS) + 0.53) * CELL));
  const picture = ink.getImageData(0, 0, size, size), dots = picture.data, inside = new Uint8Array(size * size);
  for (let i = 0; i < inside.length; i++) inside[i] = dots[i * 4 + 3] > 127 ? 1 : 0;
  const out = distances(inside, size), into = distances(inside.map(m => 1 - m), size);
  for (let i = 0; i < inside.length; i++) {
    const far = Math.sqrt(into[i]) - Math.sqrt(out[i]);
    dots[i * 4] = dots[i * 4 + 1] = dots[i * 4 + 2] = 127.5 + 127.5 * Math.max(-1, Math.min(1, far / REACH));
    dots[i * 4 + 3] = 255;
  }
  ink.putImageData(picture, 0, 0);
  return { canvas, count: text.length };
}
