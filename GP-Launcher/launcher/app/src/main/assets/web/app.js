'use strict';
// Glass Pro Launcher · Advanced Settings (served by the TV itself; see WebApi.java)

(() => {
  const $ = (sel, el = document) => el.querySelector(sel);
  const el = (tag, attrs = {}, ...kids) => {
    const e = document.createElement(tag);
    for (const [k, v] of Object.entries(attrs)) {
      if (v == null || v === false) continue;
      if (k === 'class') e.className = v;
      else if (k === 'text') e.textContent = v;
      else if (k.startsWith('on')) e.addEventListener(k.slice(2), v);
      else e.setAttribute(k, v === true ? '' : v);
    }
    for (const kid of kids.flat()) if (kid != null) e.append(kid);
    return e;
  };

  // ---------------------------------------------------------------- key and session

  let key = null;
  const hash = new URLSearchParams(location.hash.slice(1));
  if (hash.get('k')) {
    key = hash.get('k');
    try { sessionStorage.setItem('glassKey', key); } catch (_) {}
    history.replaceState(null, '', location.pathname); // the key doesn't stay in the address bar
  } else {
    try { key = sessionStorage.getItem('glassKey'); } catch (_) {}
  }
  let session = null;
  try { session = sessionStorage.getItem('glassSession'); } catch (_) {}
  if (!session) {
    const b = new Uint8Array(16);
    crypto.getRandomValues(b);
    session = Array.from(b, x => x.toString(16).padStart(2, '0')).join('');
    try { sessionStorage.setItem('glassSession', session); } catch (_) {}
  }

  // ---------------------------------------------------------------- text

  let dict = {}, en = {};
  const t = (id, vars = {}) => {
    let s = dict[id] || en[id] || id;
    for (const [k, v] of Object.entries(vars)) s = s.split('{' + k + '}').join(String(v));
    return s;
  };

  // ---------------------------------------------------------------- talking to the TV

  let fatal = false;
  class ApiError extends Error {
    constructor(status, code, data) { super(code); this.status = status; this.code = code; this.data = data; }
  }

  async function api(path, { method = 'GET', json, body, type } = {}) {
    const headers = { 'X-Glass-Key': key || '', 'X-Glass-Session': session };
    if (json !== undefined) { headers['Content-Type'] = 'application/json'; body = JSON.stringify(json); }
    else if (type) headers['Content-Type'] = type;
    let res;
    try {
      res = await fetch(path, { method, headers, body, cache: 'no-store' });
    } catch (e) {
      throw new ApiError(0, 'offline');
    }
    return handle(res.status, res.headers.get('Content-Type') || '', () => res.json(), () => res.blob());
  }

  async function handle(status, ctype, readJson, readBlob) {
    let data = null;
    if (ctype.includes('json')) { try { data = await readJson(); } catch (_) {} }
    else if (status === 200) return readBlob();
    if (status === 200) return data;
    const code = data && (data.error || data.verdict) || 'error';
    if (status === 401) stop('err_key');
    else if (status === 403) stop('err_locked');
    else if (status === 423) stop('err_busy');
    throw new ApiError(status, code, data);
  }

  /** Uploads with progress (fetch can't report it). onProgress gets 0–100. */
  function upload(path, file, type, onProgress) {
    return new Promise((resolve, reject) => {
      const x = new XMLHttpRequest();
      x.open('POST', path);
      x.setRequestHeader('X-Glass-Key', key || '');
      x.setRequestHeader('X-Glass-Session', session);
      x.setRequestHeader('Content-Type', type);
      x.upload.onprogress = e => { if (e.lengthComputable && onProgress) onProgress(Math.round(e.loaded * 100 / e.total)); };
      x.onerror = () => reject(new ApiError(0, 'offline'));
      x.onload = () => {
        const ctype = x.getResponseHeader('Content-Type') || '';
        handle(x.status, ctype, async () => JSON.parse(x.responseText), async () => null).then(resolve, reject);
      };
      x.send(file);
    });
  }

  function stop(messageId) {
    if (fatal) return;
    fatal = true;
    clearInterval(pinger);
    $('#tabs').replaceChildren();
    $('#main').replaceChildren(el('p', { class: 'status error', text: t(messageId) }));
  }

  function errorText(e) {
    if (!(e instanceof ApiError)) return t('err_generic');
    if (e.status === 0) return t('err_offline');
    if (e.status === 507 || e.code === 'save') return t('err_space'); // a failed save is almost always a full disk
    if (e.status === 413) return t('file_too_big_any');
    return t('err_generic');
  }

  let toastTimer;
  function toast(text, bad = false) {
    const box = $('#toast');
    box.textContent = text;
    box.classList.toggle('bad', bad);
    box.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => box.classList.remove('show'), bad ? 5000 : 2200);
  }

  // ---------------------------------------------------------------- state and layout

  let S = null;
  let tab = 'apps';
  let pinger = null;
  let openApp = null;
  let filter = '';

  async function load() {
    S = await api('/api/state');
    if (S.lang && S.lang !== 'en') {
      dict = (await fetchJson('/i18n.json'))[S.lang] || {};
      document.documentElement.lang = S.lang;
    } else {
      dict = {};
    }
    render();
  }

  async function fetchJson(path) {
    const res = await fetch(path, { cache: 'no-store' });
    return res.json();
  }

  function tierName(tier) { return t('tier_' + tier); }

  function resName(w, h) {
    const s = Math.min(w, h);
    return s >= 2160 ? '4K' : s >= 1440 ? '1440p' : s >= 1080 ? '1080p' : s + 'p';
  }

  // A 4K TV whose system draws apps at 1080p (Fire TV does): name both, so "1080p" doesn't read as a wrong guess
  function screenName(d) {
    const ui = resName(d.uiWidth, d.uiHeight);
    if (!(d.panelHeight > d.uiHeight)) return ui;
    return t('res_scaled', { panel: resName(d.panelHeight, d.panelHeight), ui });
  }

  function render() {
    if (fatal) return;
    $('#subtitle').textContent = t('subtitle');
    document.title = 'Glass Pro Launcher · ' + t('subtitle');
    const d = S.device;
    $('#device').textContent = t('device_line', { tier: tierName(d.tier), res: screenName(d), sdk: d.sdk });
    const tabs = [['apps', 'tab_apps'], ['background', 'tab_background'], ['display', 'tab_display'], ['more', 'tab_more']];
    $('#tabs').replaceChildren(...tabs.map(([id, label]) => el('button', {
      role: 'tab', 'aria-selected': String(tab === id), text: t(label),
      onclick: () => { tab = id; render(); scrollTo(0, 0); },
    })));
    const main = $('#main');
    main.replaceChildren();
    if (tab === 'apps') renderApps(main);
    else if (tab === 'background') renderBackground(main);
    else if (tab === 'display') renderDisplay(main);
    else renderMore(main);
  }

  // ---------------------------------------------------------------- apps

  function thumbUrl(app) {
    return '/api/thumb?pkg=' + encodeURIComponent(app.pkg) + '&v=' + app.stamp + '&n=' + encodeURIComponent(app.label);
  }

  /** Thumbnails need the key header, so they are fetched and shown as blob URLs. */
  const thumbCache = new Map();
  function setThumb(img, app, tries = 2) {
    const url = thumbUrl(app);
    if (thumbCache.has(url)) { img.src = thumbCache.get(url); return; }
    api(url).then(blob => {
      const u = URL.createObjectURL(blob);
      thumbCache.set(url, u);
      img.src = u;
    }).catch(e => {
      // A busy TV (503) or a dropped connection gets a short second chance
      const busy = e instanceof ApiError && (e.status === 503 || e.status === 0);
      if (busy && tries > 0 && img.isConnected) setTimeout(() => setThumb(img, app, tries - 1), 800);
    });
  }

  function renderApps(main) {
    const card = el('section', { class: 'card' },
      el('h2', { text: t('tab_apps') }),
      el('p', { class: 'desc', text: t('apps_hint') }));
    const search = el('input', { type: 'search', class: 'search', placeholder: t('apps_search'), value: filter,
      oninput: e => { filter = e.target.value; drawList(); } });
    const list = el('div', { class: 'apps' });
    card.append(search, list);
    main.append(card);
    function drawList() {
      const q = filter.trim().toLowerCase();
      list.replaceChildren(...S.apps.filter(a => !q || a.label.toLowerCase().includes(q) || a.pkg.toLowerCase().includes(q))
        .map(app => {
          const img = el('img', { alt: '', loading: 'lazy' });
          setThumb(img, app);
          const meta = [app.renamed || app.customIcon ? t('app_customized') : null, app.hidden ? t('app_hidden') : null].filter(Boolean).join(' · ');
          const row = el('div', { class: 'app' + (app.hidden ? ' hidden' : ''), onclick: () => { openApp = app.pkg; render(); } },
            img, el('div', {}, el('div', { class: 'name', text: app.label }), el('div', { class: 'meta', text: meta })));
          return row;
        }));
    }
    drawList();
    if (openApp) {
      const app = S.apps.find(a => a.pkg === openApp);
      if (app) showAppEditor(app);
    }
  }

  function showAppEditor(app) {
    const modal = $('#modal');
    const preview = el('img', { class: 'preview', alt: '' });
    setThumb(preview, app);
    const name = el('input', { type: 'text', value: app.label, maxlength: S.limits.nameMax, autocomplete: 'off' });
    const close = () => { modal.hidden = true; modal.replaceChildren(); openApp = null; };
    const pick = el('input', { type: 'file', accept: 'image/*', class: 'hide-input',
      onchange: e => { const f = e.target.files[0]; e.target.value = ''; if (f) cropPicture(f, 'icon', app); } });
    const hidden = el('input', { type: 'checkbox', checked: app.hidden,
      onchange: async e => {
        try { await api('/api/hidden', { method: 'POST', json: { pkg: app.pkg, hidden: e.target.checked } }); toast(t('saved')); await load(); }
        catch (err) { toast(errorText(err), true); e.target.checked = !e.target.checked; }
      } });
    modal.replaceChildren(el('div', { class: 'card', style: 'margin:auto 0; max-height:100%; overflow:auto' },
      el('h2', { text: app.label }),
      el('div', { class: 'editor' }, preview),
      el('label', { class: 'field', text: t('app_rename') }), name,
      el('div', { class: 'row', style: 'margin-top:10px' },
        el('button', { class: 'btn primary', text: t('save'), onclick: async () => {
          try { await api('/api/name', { method: 'POST', json: { pkg: app.pkg, name: name.value } }); toast(t('saved')); close(); await load(); }
          catch (err) { toast(errorText(err), true); }
        } }),
        app.renamed ? el('button', { class: 'btn', text: t('app_reset_name'), onclick: async () => {
          try { await api('/api/name', { method: 'POST', json: { pkg: app.pkg, name: '' } }); toast(t('saved')); close(); await load(); }
          catch (err) { toast(errorText(err), true); }
        } }) : null),
      el('div', { class: 'row', style: 'margin-top:10px' },
        el('button', { class: 'btn', text: t('app_change_icon'), onclick: () => pick.click() }), pick,
        app.customIcon ? el('button', { class: 'btn', text: t('app_reset_icon'), onclick: async () => {
          try { await api('/api/icon/reset', { method: 'POST', json: { pkg: app.pkg } }); toast(t('saved')); close(); await load(); }
          catch (err) { toast(errorText(err), true); }
        } }) : null),
      el('label', { class: 'switch' }, el('span', { text: t('app_hide') }), hidden),
      el('div', { class: 'row', style: 'margin-top:14px' }, el('button', { class: 'btn', text: t('close'), onclick: close }))));
    modal.hidden = false;
  }

  // ---------------------------------------------------------------- cropping (on the phone, so the TV does no picture work)

  function loadImage(file) {
    return new Promise((resolve, reject) => {
      const url = URL.createObjectURL(file);
      const img = new Image();
      img.onload = () => { resolve(img); };
      img.onerror = () => { URL.revokeObjectURL(url); reject(new Error('picture')); };
      img.src = url;
    });
  }

  /** Shrinks a decoded photo once (very large phone photos would otherwise strain the browser). */
  function downscale(img, maxSide) {
    const w = img.naturalWidth, h = img.naturalHeight;
    const s = Math.min(1, maxSide / Math.max(w, h));
    const c = document.createElement('canvas');
    c.width = Math.max(1, Math.round(w * s));
    c.height = Math.max(1, Math.round(h * s));
    c.getContext('2d').drawImage(img, 0, 0, c.width, c.height);
    URL.revokeObjectURL(img.src);
    return c;
  }

  async function cropPicture(file, kind, app) {
    let img;
    try { img = downscale(await loadImage(file), 4096); }
    catch (_) { toast(t('picture_err'), true); return; }
    const modal = $('#modal');
    let shape = kind === 'wallpaper' ? 'wide' : (img.width >= img.height * 1.4 ? 'wide' : 'square');
    const canvas = el('canvas');
    const ctx = canvas.getContext('2d');
    let scale = 1, minScale = 1, ox = 0, oy = 0;
    const zoom = el('input', { type: 'range', min: '1', max: '4', step: '0.01', value: '1' });
    function frame() {
      const box = $('.cropwrap', modal).getBoundingClientRect();
      const ratio = shape === 'wide' ? 16 / 9 : 1;
      let w = Math.min(box.width, 900), h = w / ratio;
      if (h > box.height) { h = box.height; w = h * ratio; }
      const dpr = window.devicePixelRatio || 1;
      canvas.width = Math.round(w * dpr); canvas.height = Math.round(h * dpr);
      canvas.style.width = w + 'px'; canvas.style.height = h + 'px';
      minScale = Math.max(canvas.width / img.width, canvas.height / img.height);
      scale = minScale * Number(zoom.value);
      clamp();
      draw();
    }
    function clamp() {
      const w = img.width * scale, h = img.height * scale;
      ox = Math.min(0, Math.max(canvas.width - w, ox));
      oy = Math.min(0, Math.max(canvas.height - h, oy));
    }
    function draw() {
      ctx.clearRect(0, 0, canvas.width, canvas.height);
      ctx.drawImage(img, ox, oy, img.width * scale, img.height * scale);
    }
    function center() {
      ox = (canvas.width - img.width * scale) / 2;
      oy = (canvas.height - img.height * scale) / 2;
    }
    zoom.oninput = () => {
      const cx = canvas.width / 2, cy = canvas.height / 2;
      const ns = minScale * Number(zoom.value);
      ox = cx - (cx - ox) * ns / scale; oy = cy - (cy - oy) * ns / scale;
      scale = ns; clamp(); draw();
    };
    const pointers = new Map();
    let pinchStart = null;
    canvas.addEventListener('pointerdown', e => { canvas.setPointerCapture(e.pointerId); pointers.set(e.pointerId, [e.clientX, e.clientY]); pinchStart = null; });
    canvas.addEventListener('pointermove', e => {
      if (!pointers.has(e.pointerId)) return;
      const dpr = canvas.width / canvas.getBoundingClientRect().width;
      const prev = pointers.get(e.pointerId);
      pointers.set(e.pointerId, [e.clientX, e.clientY]);
      if (pointers.size === 1) {
        ox += (e.clientX - prev[0]) * dpr; oy += (e.clientY - prev[1]) * dpr;
      } else if (pointers.size === 2) {
        const [a, b] = [...pointers.values()];
        const dist = Math.hypot(a[0] - b[0], a[1] - b[1]);
        if (!pinchStart) pinchStart = { dist, zoom: Number(zoom.value) };
        zoom.value = String(Math.min(4, Math.max(1, pinchStart.zoom * dist / pinchStart.dist)));
        zoom.oninput();
        return;
      }
      clamp(); draw();
    });
    const end = e => { pointers.delete(e.pointerId); pinchStart = null; };
    canvas.addEventListener('pointerup', end);
    canvas.addEventListener('pointercancel', end);
    const shapes = kind === 'icon' ? el('div', { class: 'seg' },
      ['wide', 'square'].map(s => el('button', { class: shape === s ? 'on' : '', text: t(s === 'wide' ? 'shape_banner' : 'shape_icon'),
        onclick: () => { shape = s; zoom.value = '1'; $('.seg', modal).querySelectorAll('button').forEach((b, i) => b.classList.toggle('on', ['wide', 'square'][i] === s)); frame(); center(); draw(); } }))) : null;
    const progress = el('div', { class: 'progress', hidden: true }, el('div'));
    const useBtn = el('button', { class: 'btn primary', text: t('use') });
    const close = () => { modal.hidden = true; modal.replaceChildren(); window.removeEventListener('resize', onResize); };
    const onResize = () => { frame(); };
    modal.replaceChildren(
      el('h2', { text: t('crop_title') }), el('p', { text: t('crop_hint') }), shapes || '',
      el('div', { class: 'cropwrap' }, canvas),
      el('div', { class: 'zoom' }, el('span', { text: t('crop_zoom') }), zoom),
      progress,
      el('div', { class: 'row', style: 'margin-top:10px' }, el('button', { class: 'btn', text: t('cancel'), onclick: close }), useBtn));
    modal.hidden = false;
    window.addEventListener('resize', onResize);
    requestAnimationFrame(() => { frame(); center(); draw(); });
    useBtn.onclick = async () => {
      // Output size: the TV's own screen for a background, tile size (2x) for a picture on a tile
      let ow, oh;
      if (kind === 'wallpaper') { ow = Math.min(3840, Math.max(1280, S.device.uiWidth)); oh = Math.round(ow * 9 / 16); }
      else if (shape === 'wide') { ow = 640; oh = 360; }
      else { ow = 256; oh = 256; }
      const out = document.createElement('canvas');
      out.width = ow; out.height = oh;
      const octx = out.getContext('2d');
      octx.imageSmoothingQuality = 'high';
      const k = ow / canvas.width;
      octx.drawImage(img, ox * k, oy * k, img.width * scale * k, img.height * scale * k);
      const type = kind === 'icon' && shape === 'square' ? 'image/png' : 'image/jpeg';
      const blob = await new Promise(r => out.toBlob(r, type, 0.9));
      if (!blob) { toast(t('picture_err'), true); return; }
      const max = kind === 'wallpaper' ? S.limits.pictureMax : S.limits.iconMax;
      if (blob.size > max) { toast(t('file_too_big', { mb: Math.floor(max / 1048576) }), true); return; }
      useBtn.disabled = true;
      progress.hidden = false;
      try {
        const path = kind === 'wallpaper' ? '/api/wallpaper' : '/api/icon?pkg=' + encodeURIComponent(app.pkg);
        await upload(path, blob, type, p => { progress.firstChild.style.width = p + '%'; });
        toast(t('saved'));
        close();
        openApp = null;
        await load();
      } catch (err) {
        useBtn.disabled = false;
        progress.hidden = true;
        toast(err.code === 'picture' ? t('picture_err') : errorText(err), true);
      }
    };
  }

  // ---------------------------------------------------------------- background

  let stillUrl = null, stillStamp = -1;

  function renderBackground(main) {
    const L = S.limits;
    const preview = el('div', { class: 'bgpreview' });
    const tagText = t(S.background === 'video' ? 'bg_video' : S.background === 'image' ? 'bg_image' : 'bg_default');
    if (S.background !== 'default') {
      const img = el('img', { alt: '' });
      if (stillUrl && stillStamp === S.backgroundStamp) img.src = stillUrl;
      else api('/api/background/still').then(b => { if (stillUrl) URL.revokeObjectURL(stillUrl); stillUrl = URL.createObjectURL(b); stillStamp = S.backgroundStamp; img.src = stillUrl; }).catch(() => {});
      preview.append(img);
    }
    preview.append(el('span', { class: 'tag', text: tagText }));
    const pickImage = el('input', { type: 'file', accept: 'image/*', class: 'hide-input',
      onchange: e => { const f = e.target.files[0]; e.target.value = ''; if (f) cropPicture(f, 'wallpaper'); } });
    const pickVideo = el('input', { type: 'file', accept: 'video/mp4,video/quicktime,video/*', class: 'hide-input',
      onchange: e => { const f = e.target.files[0]; e.target.value = ''; if (f) sendVideo(f); } });
    const progress = el('div', { class: 'progress', hidden: true }, el('div'));
    const status = el('p', { class: 'note' });
    main.append(el('section', { class: 'card' },
      el('h2', { text: t('bg_current') }), preview,
      el('div', { class: 'row' },
        el('button', { class: 'btn', text: t('bg_pick_image'), onclick: () => pickImage.click() }), pickImage,
        el('button', { class: 'btn', text: t('bg_pick_video'), onclick: () => pickVideo.click() }), pickVideo),
      S.background !== 'default' ? el('div', { class: 'row', style: 'margin-top:8px' },
        el('button', { class: 'btn danger', text: t('bg_reset'), onclick: async () => {
          try { await api('/api/background/reset', { method: 'POST', json: {} }); toast(t('saved')); await load(); }
          catch (err) { toast(errorText(err), true); }
        } })) : null,
      progress, status,
      el('p', { class: 'note', text: t('bg_picture_rules') }),
      el('p', { class: 'note', text: t('bg_video_rules', { hevc: L.hevc ? t('hevc_or') : '', res: L.videoShort >= 2160 ? '4K' : '1080p',
        sec: L.videoSeconds, mb: Math.floor(L.videoMax / 1048576) }) })));

    async function sendVideo(file) {
      if (file.size > L.videoMax) { toast(t('file_too_big', { mb: Math.floor(L.videoMax / 1048576) }), true); return; }
      // Quick checks on the phone first (length and size), so a wrong video isn't uploaded for nothing
      const meta = await videoMeta(file);
      if (meta) {
        if (meta.duration > L.videoSeconds + 0.5) { toast(t('video_err_too_long', { sec: L.videoSeconds }), true); return; }
        const lng = Math.max(meta.w, meta.h), sht = Math.min(meta.w, meta.h);
        if (lng > L.videoLong || sht > L.videoShort) { toast(t('video_err_too_big', { res: L.videoShort >= 2160 ? '4K' : '1080p' }), true); return; }
      }
      progress.hidden = false;
      status.textContent = t('uploading', { p: 0 });
      try {
        await upload('/api/video', file, file.type || 'video/mp4', p => {
          progress.firstChild.style.width = p + '%';
          status.textContent = p < 100 ? t('uploading', { p }) : t('checking_video');
        });
        toast(t('saved'));
        await load();
      } catch (err) {
        progress.hidden = true;
        status.textContent = '';
        const d = err.data || {};
        const v = err.code;
        const msg = v === 'too_slow' ? t('video_err_too_slow', { fps: d.decodeFps, need: Math.round(d.frameRate) })
          : v === 'format' ? t('video_err_format', { hevc: L.hevc ? t('hevc_or') : '' })
          : v === 'too_big' ? t('video_err_too_big', { res: L.videoShort >= 2160 ? '4K' : '1080p' })
          : v === 'too_long' ? t('video_err_too_long', { sec: L.videoSeconds })
          : v === 'hdr' ? t('video_err_hdr') : v === 'no_decoder' ? t('video_err_no_decoder')
          : v === 'not_video' ? t('video_err_not_video') : errorText(err);
        toast(msg, true);
        status.textContent = msg;
      }
    }
  }

  function videoMeta(file) {
    return new Promise(resolve => {
      const v = document.createElement('video');
      const url = URL.createObjectURL(file);
      const done = r => { URL.revokeObjectURL(url); resolve(r); };
      v.preload = 'metadata';
      v.muted = true;
      v.onloadedmetadata = () => done({ duration: v.duration, w: v.videoWidth, h: v.videoHeight });
      v.onerror = () => done(null); // the TV decides
      setTimeout(() => done(null), 8000);
      v.src = url;
    });
  }

  // ---------------------------------------------------------------- display

  function choice(on, title, desc, onclick, disabled) {
    return el('div', { class: 'choice' + (on ? ' on' : '') + (disabled ? ' off' : ''), role: 'radio', 'aria-checked': String(on),
      onclick: disabled ? null : onclick }, el('i', { class: 'dot' }), el('div', {}, el('b', { text: title }), desc ? el('span', { text: desc }) : null));
  }

  async function setSetting(json) {
    try { await api('/api/settings', { method: 'POST', json }); toast(t('saved')); await load(); }
    catch (err) { toast(errorText(err), true); }
  }

  /**
   * Dock size, 60% to 100% in steps of 5. The number follows the finger; the TV is only told
   * once the finger lets go, so dragging doesn't send (and redraw the TV for) every step.
   */
  function dockSizeSlider(size) {
    const label = n => n + '%' + (n === 100 ? ' · ' + t('dock_size_full') : '');
    const value = el('b', { class: 'value', text: label(size) });
    const range = el('input', { type: 'range', min: '60', max: '100', step: '5', value: String(size),
      'aria-label': t('dock_size'),
      oninput: e => { value.textContent = label(+e.target.value); },
      onchange: e => { const n = +e.target.value; if (n !== size) setSetting({ dockSize: n }); } });
    return el('div', { class: 'slider' }, el('div', { class: 'slider-row' }, range, value),
      el('p', { class: 'desc', text: t('dock_size_desc') }));
  }

  function renderDisplay(main) {
    const s = S.settings, d = S.device;
    const custom = S.background !== 'default';
    main.append(el('section', { class: 'card' },
      el('h2', { text: t('glass_title') }),
      el('div', { class: 'choices' },
        choice(s.glass === 'basic', t('glass_basic'), t('glass_basic_desc'), () => setSetting({ glass: 'basic' })),
        choice(s.glass === 'frost', t('glass_frost'), t('glass_frost_desc'), () => setSetting({ glass: 'frost' })),
        choice(s.glass === 'clear', t('glass_clear'), t('glass_clear_desc'), () => setSetting({ glass: 'clear' }))),
      !custom ? el('p', { class: 'note', text: t('glass_frost_need_bg') }) : null,
      custom && S.background === 'video' && s.glass === 'frost' && !d.liveFrost ? el('p', { class: 'note', text: t('glass_frost_still') }) : null));

    main.append(el('section', { class: 'card' },
      el('h2', { text: t('dock_title') }), el('p', { class: 'desc', text: t('dock_desc') }),
      el('h3', { text: t('dock_size') }),
      dockSizeSlider(s.dockSize || 100),
      el('h3', { text: t('dock_hide') }),
      el('div', { class: 'choices' },
        choice(s.dockHide !== 'idle', t('dock_hide_off'), null, () => setSetting({ dockHide: 'off' })),
        choice(s.dockHide === 'idle', t('dock_hide_idle'), t('dock_hide_idle_desc'), () => setSetting({ dockHide: 'idle' })))));

    main.append(el('section', { class: 'card' },
      el('h2', { text: t('glow_title') }), el('p', { class: 'desc', text: t('glow_desc') }),
      el('div', { class: 'choices' },
        choice(s.glow === 'auto', t('glow_auto'), null, () => setSetting({ glow: 'auto' })),
        choice(s.glow === 'on', t('glow_on'), null, () => setSetting({ glow: 'on' })),
        choice(s.glow === 'off', t('glow_off'), null, () => setSetting({ glow: 'off' })))));

    const res = resName(d.uiWidth, d.uiHeight);
    main.append(el('section', { class: 'card' },
      el('h2', { text: t('quality_title') }),
      el('div', { class: 'choices' },
        choice(s.quality === 'native' || !s.qualityChoice, t('quality_native', { res }), null, () => setSetting({ quality: 'native' }), !s.qualityChoice),
        // Power saving only exists where the system draws at 1440p or more; elsewhere it would be the same as native
        s.qualityChoice ? choice(s.quality === 'saver', t('quality_saver'), null, () => setSetting({ quality: 'saver' })) : null),
      el('p', { class: 'note', text: s.qualityChoice ? t('quality_warn')
        : d.panelHeight > d.uiHeight ? t('quality_upscaled', { panel: resName(d.panelHeight, d.panelHeight), ui: res })
        : t('quality_unavailable', { res }) })));

    const tiers = ['entry', 'mid', 'high'];
    const auto = d.measuredTier || d.specTier;
    main.append(el('section', { class: 'card' },
      el('h2', { text: t('tier_title') }), el('p', { class: 'desc', text: t('tier_explain') }),
      d.suggestion && s.tier === 'auto' ? el('div', { class: 'card', style: 'background:rgba(52,199,89,.12)' },
        el('p', { style: 'margin:0 0 10px', text: t('tier_suggest', { tier: tierName(d.suggestion) }) }),
        el('button', { class: 'btn primary', text: t('tier_accept'), onclick: async () => {
          try { await api('/api/tier/accept', { method: 'POST', json: {} }); toast(t('saved')); setTimeout(load, 600); }
          catch (err) { toast(errorText(err), true); }
        } })) : null,
      el('div', { class: 'choices' },
        choice(s.tier === 'auto', t('tier_auto', { tier: tierName(auto) }), null, () => setSetting({ tier: 'auto' })),
        ...tiers.map(x => choice(s.tier === x, tierName(x), null, () => setSetting({ tier: x })))),
      s.tier !== 'auto' && tiers.indexOf(s.tier) > tiers.indexOf(auto) ? el('p', { class: 'warn', text: t('tier_manual_warn') }) : null));
  }

  // ---------------------------------------------------------------- more

  async function setPref(json, reloadLater) {
    try {
      await api('/api/prefs', { method: 'POST', json });
      toast(t('saved'));
      setTimeout(load, reloadLater ? 700 : 300); // the TV applies it in its main process first
    } catch (err) { toast(errorText(err), true); }
  }

  /** Asks the TV to do something (it shows its own prompts there). */
  async function onTv(path, json = {}) {
    return api(path, { method: 'POST', json });
  }

  const sleep = ms => new Promise(r => setTimeout(r, ms));

  /**
   * The More tab, from the everyday to the rarely needed: language and screensaver, then keeping
   * Glass Pro Launcher up to date and backed up, then ADB Shell for the curious, and last where it
   * comes from (GitHub).
   */
  function renderMore(main) {
    const p = S.prefs;
    main.append(languageCard(p), screensaverCard(p), updatesCard(p), backupCard(), adbCard(p), aboutCard(p));
  }

  function languageCard(p) {
    const lang = el('select', { 'aria-label': t('pref_language'), onchange: e => setPref({ language: e.target.value }, true) },
      p.languages.map(([tag, name]) => el('option', { value: tag, selected: tag === p.language, text: name })));
    return el('section', { class: 'card' }, el('h2', { text: t('pref_language') }), el('p', { class: 'desc', text: t('lang_desc') }), lang);
  }

  function screensaverCard(p) {
    const saver = el('select', { 'aria-label': t('pref_screensaver'), onchange: e => setPref({ screensaver: Number(e.target.value) }) },
      p.screensaverChoices.map(m => el('option', { value: String(m), selected: m === p.screensaver,
        text: m === 0 ? t('screensaver_off') : t('screensaver_after', { n: m }) })));
    return el('section', { class: 'card' },
      el('h2', { text: t('pref_screensaver') }), el('p', { class: 'desc', text: t('screensaver_desc') }),
      saver,
      el('div', { class: 'row', style: 'margin-top:10px' },
        el('button', { class: 'btn', text: '▶ ' + t('screensaver_preview'), onclick: async () => {
          try { await onTv('/api/screensaver/preview'); toast(t('sent_tv')); } catch (err) { toast(errorText(err), true); }
        } })));
  }

  function updatesCard(p) {
    const u = p.updates;
    const checkBtn = el('button', { class: 'btn', text: t('updates_check'), onclick: async () => {
      const before = { checked: u.checkedAt, tried: u.triedAt };
      checkBtn.disabled = true;
      checkBtn.textContent = t('updates_checking');
      try {
        await onTv('/api/updates/check');
        // The TV asks GitHub in the background: wait for its answer (it shows it on the TV too)
        for (let i = 0; i < 8; i++) {
          await sleep(1500);
          await load();
          const now = S.prefs.updates;
          if (now.checkedAt !== before.checked) { toast(now.available ? t('updates_available', { v: now.available }) : t('updates_latest')); return; }
          if (now.triedAt !== before.tried && i >= 2) { toast(t('updates_failed'), true); return; }
        }
        toast(t('updates_failed'), true);
      } catch (err) { toast(errorText(err), true); render(); }
    } });
    return el('section', { class: 'card' },
      el('h2', { text: t('updates_title') }), el('p', { class: 'desc', text: t('updates_desc', { v: S.version }) }),
      u.available ? el('div', { class: 'card highlight' },
        el('b', { text: t('updates_available', { v: u.available }) }),
        u.notes ? el('p', { class: 'note', style: 'margin:4px 0 10px', text: u.notes }) : null,
        el('button', { class: 'btn primary', text: t('updates_install'), onclick: async () => {
          if (!confirm(t('updates_install_confirm'))) return;
          try { await onTv('/api/updates/install'); toast(t('updates_installing')); }
          catch (err) { toast(err.code === 'none' ? t('updates_latest') : errorText(err), true); }
        } })) : null,
      el('div', { class: 'choices' },
        choice(u.daily, t('updates_daily'), null, () => setPref({ updates: 'daily' })),
        choice(!u.daily, t('updates_manual'), null, () => setPref({ updates: 'off' }))),
      el('div', { class: 'row', style: 'margin-top:12px' }, checkBtn));
  }

  function backupCard() {
    const pick = el('input', { type: 'file', accept: '.zip,application/zip', class: 'hide-input',
      onchange: async e => {
        const f = e.target.files[0]; e.target.value = '';
        if (!f) return;
        if (f.size > S.limits.importMax) { toast(t('file_too_big', { mb: Math.floor(S.limits.importMax / 1048576) }), true); return; }
        if (!confirm(t('backup_import_confirm'))) return;
        try { await upload('/api/import', f, 'application/zip'); toast(t('backup_import_done')); setTimeout(load, 700); }
        catch (err) { toast(err.code === 'backup' ? t('backup_import_err') : errorText(err), true); }
      } });
    return el('section', { class: 'card' },
      el('h2', { text: t('backup_title') }), el('p', { class: 'desc', text: t('backup_desc') }),
      el('div', { class: 'row' },
        el('button', { class: 'btn', text: t('backup_export'), onclick: async () => {
          try {
            const blob = await api('/api/export');
            const a = el('a', { href: URL.createObjectURL(blob), download: 'glass-pro-launcher-backup.zip' });
            document.body.append(a); a.click(); a.remove();
            setTimeout(() => URL.revokeObjectURL(a.href), 30000);
          } catch (err) { toast(errorText(err), true); }
        } }),
        el('button', { class: 'btn', text: t('backup_import'), onclick: () => pick.click() }), pick));
  }

  /** The last command and what it printed: kept when the page redraws. */
  const adb = { cmd: '', output: null, running: false };

  function adbCard(p) {
    const out = el('pre', { class: 'console', hidden: adb.output == null && !adb.running }, adb.running ? t('adb_running') : adb.output || '');
    const input = el('input', { type: 'text', class: 'mono', value: adb.cmd, placeholder: t('adb_placeholder'),
      autocapitalize: 'off', autocorrect: 'off', spellcheck: 'false', 'aria-label': t('adb_command'),
      oninput: e => { adb.cmd = e.target.value; },
      onkeydown: e => { if (e.key === 'Enter') { e.preventDefault(); run(); } } });
    const runBtn = el('button', { class: 'btn primary', text: t('adb_run'), disabled: adb.running, onclick: () => run() });
    async function run() {
      const cmd = input.value.trim();
      if (!cmd || adb.running) return;
      adb.cmd = cmd; adb.running = true; adb.output = null;
      runBtn.disabled = true; out.hidden = false; out.textContent = t('adb_running');
      try {
        const { id } = await onTv('/api/adb/run', { cmd });
        // The first time the TV waits for "Allow USB debugging?", so give it a while
        for (let i = 0; i < 130; i++) {
          await sleep(1000);
          const r = await api('/api/adb/result?id=' + encodeURIComponent(id));
          if (r.done) { adb.output = r.output; break; }
        }
        if (adb.output == null) adb.output = t('adb_timeout');
      } catch (err) { adb.output = errorText(err); }
      adb.running = false;
      runBtn.disabled = false; out.textContent = adb.output;
      if (!out.isConnected && tab === 'more') render(); // the page was redrawn meanwhile
    }
    return el('section', { class: 'card' },
      el('h2', { text: t('adb_title') }), el('p', { class: 'desc', text: t('adb_desc') }),
      el('p', { class: p.adbSetUp ? 'good' : 'warn', style: 'margin:0 0 10px', text: p.adbSetUp ? '✓ ' + t('adb_ready') : t('adb_not_ready') }),
      el('div', { class: 'row' },
        el('button', { class: 'btn', text: t(p.adbSetUp ? 'adb_setup' : 'adb_setup_first'), onclick: async () => {
          try { await onTv('/api/adb/setup'); toast(t('adb_setup_sent')); setTimeout(load, 15000); } catch (err) { toast(errorText(err), true); }
        } })),
      el('h3', { text: t('adb_command') }),
      el('div', { class: 'cmd-row' }, input, runBtn),
      out);
  }

  function aboutCard(p) {
    return el('section', { class: 'card about' },
      el('img', { src: 'icon.png', alt: '', class: 'about-icon' }),
      el('div', { class: 'about-text' },
        el('h2', { text: t('about', { v: S.version }) }),
        el('p', { class: 'desc', text: t('about_desc') }),
        el('a', { class: 'btn', href: p.github, target: '_blank', rel: 'noopener noreferrer', text: t('about_github') + ' ↗' })));
  }

  // ---------------------------------------------------------------- start

  async function start() {
    try { en = (await fetchJson('/i18n.json')).en || {}; } catch (_) {}
    if (!key) { stop('err_key'); return; }
    try {
      await load();
    } catch (err) {
      if (!fatal) stop(err.status === 0 ? 'err_offline' : 'err_generic');
      return;
    }
    // Checking in keeps this phone's place; a phone that stops for 2 minutes lets another one in
    pinger = setInterval(() => {
      api('/api/ping', { method: 'POST', json: {} }).catch(err => { if (err.status === 0) toast(t('lost'), true); });
    }, 30000);
  }

  start();
})();
