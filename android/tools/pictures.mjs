// Photographs the page's own cups for the widget, the app icon and the notification icon, so that they are the same drawings.
// Needs Playwright with Chromium: node pictures.mjs, then python3 pictures.py
import { createRequire } from "node:module";
import { fileURLToPath } from "node:url";
import fs from "node:fs";
import path from "node:path";
const { chromium } = createRequire(import.meta.url)("playwright");
const here = path.dirname(fileURLToPath(import.meta.url)), out = path.join(here, "../build/pictures");
fs.mkdirSync(out, { recursive: true });

const browser = await chromium.launch();
const page = await browser.newPage({ viewport: { width: 700, height: 700 }, deviceScaleFactor: 2, reducedMotion: "reduce" });
await page.goto("file://" + path.join(here, "../../index.html"));
await page.evaluate(() => document.fonts.ready);
await page.addStyleTag({ content: "html,body{background:none!important}main{display:none!important}#shot{position:absolute;left:0;top:0}#shot svg{overflow:visible;display:block}" });
await page.evaluate(() => {
  const shot = document.createElement("div");
  shot.innerHTML = '<div id="cup"></div>';
  shot.id = "shot"; document.getElementById("cup").remove(); document.body.append(shot);
});
/* how full each mood is: about what the page shows then */
const FILL = { awake: .9, set: .75, proud: .55, weekend: 1, jittery: 1, drowsy: .4, dip: .5, asleep: .22, pour: .6 };
const shoot = async (name, w, h) => page.screenshot({ path: path.join(out, name + ".png"), clip: { x: 0, y: 0, width: w, height: h }, omitBackground: true });
for (const cup of ["mug", "espresso", "takeaway", "bowl", "glass"]) for (const [mood, fill] of Object.entries(FILL)) {
  await page.evaluate(([cup, mood, fill]) => {
    const pour = mood === "pour";
    mugState = () => ({ mood: pour ? "wow" : mood, fill }); S.cup = cup; seed = 106; S.day = 6; drawCup();
    const svg = $("cup").querySelector("svg"); svg.setAttribute("viewBox", "-6 -24 220 204"); svg.style.cssText = "width:220px;height:204px;aspect-ratio:auto";
    $("cup").querySelector("span").remove(); $("cup").style.cssText += "padding:0;border-radius:0;display:block;font-size:0";
    if (pour) svg.querySelector(".stream").style.cssText = "stroke-dasharray:none;stroke-dashoffset:0";
  }, [cup, mood, fill]);
  await shoot(`${cup}_${mood}`, 220, 204);
}
/* the app icon: the awake mug without its steam and shadow, inside the middle two thirds that every launcher shows */
for (const mono of [false, true]) {
  await page.evaluate(mono => {
    mugState = () => ({ mood: "awake", fill: .9 }); S.cup = "mug"; seed = 106; drawCup();
    const svg = $("cup").querySelector("svg"); svg.querySelector(".steam").remove(); svg.querySelector(":scope>path:last-of-type").remove(); svg.setAttribute("viewBox", "4 -10 224 224"); svg.style.cssText = "width:216px;height:216px;aspect-ratio:auto";
    for (const line of svg.querySelectorAll(".mk")) line.setAttribute("stroke-width", line.getAttribute("stroke-width") * 1.45);
    if (mono) { document.body.style.setProperty("--ink", "#000"); }
    $("cup").querySelector("span").remove();
  }, mono);
  await shoot(mono ? "ic_mug_mono" : "ic_mug", 216, 216);
}
/* the notification icon: the page's small mug */
await page.evaluate(() => {
  seed = 7;
  $("shot").innerHTML = `<svg style="width:96px;height:96px" viewBox="-14 -21.5 31 25">${cupShape(0, 0, 1, null, "#000", 2.6, true, "mug")}</svg>`;
});
await shoot("ic_cup", 96, 96);
/* the picture in Android's list of widgets */
for (const [name, words] of [["widget_preview", "Next coffee<br>at 14:10"], ["widget_preview_fr", "Prochain café<br>à 14:10"]]) {
  await page.evaluate(words => {
    mugState = () => ({ mood: "awake", fill: .9 }); S.cup = "mug"; seed = 106;
    $("shot").innerHTML = '<div style="box-sizing:border-box;width:300px;height:150px;border:2.5px solid var(--ink);border-radius:18px 22px 16px 24px;background:var(--paper);display:flex;align-items:center;gap:10px;padding:12px"><div id="cup"></div><h1 style="font-size:' + (words.length > 23 ? 20 : 24) + 'px;white-space:nowrap">' + words + "</h1></div>";
    drawCup(); $("cup").querySelector("span").remove(); $("cup").style.cssText += "padding:0;border-radius:0;flex:none";
    $("cup").querySelector("svg").style.cssText = "width:112px;height:104px;aspect-ratio:auto";
  }, words);
  await shoot(name, 300, 150);
}
await browser.close();
