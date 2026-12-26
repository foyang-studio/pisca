  // Silures vus du dessus : la même surface que les caustiques et les ondes. x, y en parts de l'écran, cap en radians.
  const SIL = [
    { x: -0.12, y: 0.17, cap: 0.42, len: 0.50, v: 0.17, z: 1, ph: 0 },
    { x: 1.10, y: 0.30, cap: 2.75, len: 0.34, v: 0.15, z: 0.75, ph: 2.1 },
    { x: 0.98, y: 0.86, cap: -2.55, len: 0.54, v: 0.14, z: 1, ph: 4.0 },
    { x: -0.06, y: 0.74, cap: -0.18, len: 0.38, v: 0.16, z: 0.8, ph: 1.2 },
    { x: 0.45, y: 1.08, cap: -1.25, len: 0.28, v: 0.13, z: 0.6, ph: 5.2 },
  ];
  const PROFIL = [[0, .05], [.04, .082], [.12, .102], [.2, .098], [.3, .082], [.5, .062], [.75, .036], [.92, .016], [1, .01]];
  const large = (s) => { for (let i = 1; i < PROFIL.length; i++) if (s <= PROFIL[i][0]) { const a = PROFIL[i - 1], b = PROFIL[i]; return lerp(a[1], b[1], (s - a[0]) / (b[0] - a[0])); } return .01; };
  function silure(x, y, cap, len, onde, amp, alpha) {
    const P = []; for (let i = 0; i <= 26; i++) { const s = i / 26; P.push([-s * len, Math.sin(onde - s * 5.2) * amp * len * (0.012 + 0.1 * s * s), large(s) * len]); }
    const trace = () => { c.beginPath(); P.forEach((p, i) => (i ? c.lineTo(p[0], p[1] - p[2]) : c.moveTo(p[0], p[1] - p[2]))); const q = P[26]; c.quadraticCurveTo(q[0] - len * .1, q[1] - len * .03, q[0] - len * .13, q[1]); c.quadraticCurveTo(q[0] - len * .1, q[1] + len * .03, q[0], q[1] + q[2]); [...P].reverse().forEach((p) => c.lineTo(p[0], p[1] + p[2])); c.quadraticCurveTo(len * .035, P[0][1], P[0][0], P[0][1] - P[0][2]); c.closePath(); };
    const nageoires = () => { for (const d of [-1, 1]) { const b = P[6], bat = Math.sin(onde * .6) * .02; c.beginPath(); c.moveTo(b[0] + len * .04, b[1] + d * b[2] * .8); c.quadraticCurveTo(b[0] + len * .01, b[1] + d * len * (.19 + bat), b[0] - len * .09, b[1] + d * len * (.17 + bat)); c.quadraticCurveTo(b[0] - len * .05, b[1] + d * len * .1, b[0] - len * .05, b[1] + d * b[2] * .7); c.closePath(); c.fill(); } };
    c.save(); c.translate(x + len * .05, y + len * .09); c.rotate(cap); c.globalAlpha = alpha * .35; c.fillStyle = '#04110F'; trace(); c.fill(); c.restore(); // ombre au fond
    c.save(); c.translate(x, y); c.rotate(cap); c.globalAlpha = alpha;
    c.fillStyle = '#0B2521'; nageoires();
    const g = c.createLinearGradient(0, -len * .1, 0, len * .1); g.addColorStop(0, '#0F302D'); g.addColorStop(.5, '#2F6F69'); g.addColorStop(1, '#0F302D'); c.fillStyle = g; trace(); c.fill();
    c.strokeStyle = '#0B2521'; c.lineWidth = len * .012; c.lineCap = 'round'; c.beginPath(); P.slice(9, 25).forEach((p, i) => (i ? c.lineTo(p[0], p[1]) : c.moveTo(p[0], p[1]))); c.stroke(); // dorsale
    c.strokeStyle = '#5ABEBC'; c.lineWidth = Math.max(1, len * .007); c.globalAlpha = alpha * .8;
    for (const d of [-1, 1]) for (const [l, e] of [[.2, .17], [.17, .07], [.11, .12]]) { const w = Math.sin(onde * .5 + e * 20) * .02; c.beginPath(); c.moveTo(-len * .005, P[0][1] + d * len * .04); c.quadraticCurveTo(len * l * .6, d * len * (e * .4), len * l, d * len * (e + w)); c.stroke(); }
    c.fillStyle = '#D9FCFC'; for (const d of [-1, 1]) { c.beginPath(); c.arc(-len * .055, P[1][1] + d * len * .068, Math.max(1, len * .009), 0, TAU); c.fill(); }
    c.restore();
  }
  function silures(t, k, q) { // q : 0 avant l'impact de la goutte, puis 0 → 1
    if (k <= 0.01) return;
    const tt = t / 1000, e = 1 - Math.pow(1 - q, 3);
    for (const f of SIL) {
      const derive = Math.sin(tt * .9 + f.ph) * .16, cap0 = f.cap + derive;
      let x = (f.x + Math.cos(f.cap) * f.v * tt) * L.W, y = f.y * L.H + Math.sin(f.cap) * f.v * tt * L.W;
      const loin = Math.atan2(y - L.dot.y, x - L.dot.x); let d = loin - cap0; d = Math.atan2(Math.sin(d), Math.cos(d));
      x += Math.cos(loin) * L.W * .42 * e * q; y += Math.sin(loin) * L.W * .42 * e * q;
      silure(x, y, cap0 + d * Math.min(1, e * 1.1), f.len * L.W, tt * 7 + f.ph * 3 + e * 16, 1 + 1.1 * Math.sin(Math.PI * q), k * lerp(.55, .95, f.z) * (1 - .4 * q));
    }
  }
