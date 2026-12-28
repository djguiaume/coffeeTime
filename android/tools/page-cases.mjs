// Runs the real page on many made-up days and writes down what it says. PageParityTest checks that the widget says the same.
// node page-cases.mjs <index.html> <cases.json>
import fs from "node:fs";
import vm from "node:vm";
process.env.TZ = "UTC";
const [page, out] = process.argv.slice(2);
const script = new vm.Script(fs.readFileSync(page, "utf8").match(/<script>([\s\S]*)<\/script>/)[1]);

let s = 42;
const rnd = () => { s = (s + 0x6D2B79F5) | 0; let t = Math.imul(s ^ (s >>> 15), 1 | s); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; };
const int = (a, b) => a + Math.floor(rnd() * (b - a + 1)), some = a => a[int(0, a.length - 1)], maybe = p => rnd() < p;

/* just enough of a browser for the page to run */
function element() {
  const classes = new Set();
  return { textContent: "", innerHTML: "", hidden: false, dataset: {}, clientWidth: 360, clientHeight: 300, offsetHeight: 40, scrollWidth: 100,
    style: { setProperty() {} }, classList: { add: c => classes.add(c), remove: c => classes.delete(c) }, addEventListener() {},
    getContext: () => ({ measureText: t => ({ width: t.length * 8 }) }), querySelector: element, get parentNode() { return element(); } };
}
function run(store, now) {
  const byId = {}, get = id => byId[id] ??= element();
  class FakeDate extends Date { constructor(...a) { a.length ? super(...a) : super(now); } static now() { return now; } }
  const box = { Date: FakeDate, Intl, Math, JSON, navigator: { language: "en" }, innerHeight: 800, setInterval() {}, setTimeout() {}, clearTimeout() {},
    addEventListener() {}, matchMedia: () => ({ matches: false }), getComputedStyle: () => ({ fontSize: "30px", paddingTop: "0", paddingBottom: "0" }),
    ResizeObserver: class { observe() {} }, localStorage: { getItem: () => JSON.stringify(store), setItem() {} },
    document: { getElementById: get, createElement: element, querySelectorAll: () => [], addEventListener() {}, documentElement: element() } };
  box.window = box;
  vm.createContext(box); script.runInContext(box);
  const more = vm.runInContext(`JSON.stringify({mood:mugState().mood,plan:resting()?[]:plan(S.days[6],S.now)})`, box);
  return { head: get("head").textContent, sub: get("sub").innerHTML.replace(/<\/?b>/g, ""), tally: get("tally").textContent.split(",")[0], over: !!get("tally").style.color, ...JSON.parse(more) };
}

const DAY = 864e5, start = Date.UTC(2026, 0, 5), key = t => new Date(t).toISOString().slice(0, 10), cases = [];
for (let i = 0; i < 1500; i++) {
  const day = start + int(0, 400) * DAY, now = int(300, 1739), last = int(780, 1080);
  const store = { lang: some(["en", "fr"]), limit: int(1, 8), last, days: {}, lunchLog: {}, cup: "mug" };
  if (maybe(.7)) store.lunch = int(660, 870);
  if (maybe(.7)) store.until = int(960, 1320);
  if (maybe(.4)) store.weekends = false;
  if (maybe(.3)) store.lunchLog[key(day)] = int(660, 900);
  for (let b = 0; b < 7; b++) if (maybe(b ? .6 : .92)) store.days[key(day - b * DAY)] = Array.from({ length: int(1, 7) }, () => ({ t: int(300, b ? 1200 : Math.min(now, maybe(.9) ? 1000 : 1700)), k: some(["coffee", "coffee", "coffee", "double", "decaf"]) }));
  const at = day + now * 6e4;
  cases.push({ at, store, ...run(store, at) });
}
fs.writeFileSync(out, JSON.stringify(cases));
