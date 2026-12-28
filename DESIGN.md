---
version: 0.9.0
name: CoffeeTime
description: A coffee counter drawn like a marker doodle. It says when to drink the next coffee and shows when the coffee wears off if you stop.
colors:
  paper: "#fcfcfa"
  ink: "#1c1c1e"
  coffee: "#8a5530"
  crash: "#e2372b"
  pencil: "#6f6f76"
typography:
  all:
    fontFamily: Shantell Sans
    fontWeight: 500 to 800
---
## Overview
A sheet of paper and three markers. The sentence says when to drink next, the doodle of the day shows why, and the big cup is how you log a coffee.
## Colors
Black marker for lines and words, brown marker for coffee drunk, red marker for the after-lunch dip only (and a total over a limit), pencil for hours, small notes and the time the coffee wears off.
## Drawing
Every line is generated with a small seeded wobble, so it looks drawn by hand and stays still between redraws. Areas are coloured in with one zigzag stroke.
## Layout
One drawing style, and the page arranges itself for the screen. There is no separate phone version.
- Phone: one column. The sentence, the drawing, the mug near the thumb, the week at the bottom. Forms slide up from the bottom edge. "What the forecast is based on" is in the settings.
- Phone held sideways, or a foldable opened: the drawing on the left, the mug beside it.
- Computer, from 1000 px wide: the drawing on the left, the mug beside it, forms in the middle of the screen, the forecast link under the week.
- The drawing takes the height the rest leaves free (190 px at least), so the page scrolls only when the screen is too short.
- The sentence stays on one line. It shrinks to fit, and wraps only when it would go under 25 px.
- Buttons are at least 48 px high. Opening a form selects no field, so the keyboard does not jump up.
- Words on the drawing never sit on each other. Each note tries the places around what it points at and takes the best free one. When there is no room it uses a short form ("dip", or only the time), and "with the plan" is left out.
## Next coffee plan
"Cups a day" is a maximum. The plan gives only the coffees needed:
- One goes 15 minutes after lunch, so that it peaks as the after-lunch dip starts, unless a coffee was drunk around lunch.
- Each other one comes 45 minutes before the caffeine would fall under 32 mg, as long as that is before the "Keep me going until" time (18:00 at first).
- A planned cup that falls within 90 minutes before the lunch one replaces it.
- Never more than the maximum, never after the last coffee time. When nothing more is needed, the app says so.

## Forecast model
The curve is the caffeine left in the body, in mg. Sources are in the README.
- A coffee is 65 mg, a double 130 mg, a decaf 3 mg.
- Each cup peaks about 45 minutes after drinking and halves every 5 hours.
- The coffee has worn off when the total falls under 32 mg, the smallest dose shown to improve alertness. The pencil line marks it, the stretch after it is shaded in pencil and the note says "coffee wears off" with the time. The app does not call it a crash: no study predicts one. The code still names it `crash`.
- The day's total turns red above 400 mg.
- A dip that starts after 19:00 counts as the evening and is not drawn. This cutoff is our own choice, not from a study.
## Lunch
- A usual lunch time is set in the settings (12:30 at first). "I'm having lunch" logs today's real time. Tapping the drawing changes it or goes back to the usual time.
- A lunch drawing stands on the line: pencil at the usual time, ink when logged. Seven to choose from in the settings ("Lunch drawing"): bowl with a spoon (the first choice), noodles, cooking pot, sandwich wedge, stacked sandwich, baguette, fork and knife. Saved as `lunchIcon`. Small drawings use straight edges, because the wobbly smoothing turns them into blobs.
- The after-lunch dip is coloured in red under the line from 1 to 3 hours after lunch, with its own note and arrow. It is the only red on the drawing. It reaches at least the pencil line, so it shows before the first coffee.
- One planned coffee moves to 15 minutes after lunch when it is within 75 minutes of that time.
## The mug
The big cup is a mug with a face. It shows how you are doing right now and goes back by itself as the coffee fades.
- Awake: eyes open and blinking, steam, mug full. Right after a coffee and while plenty of caffeine is left.
- Drowsy: half-closed eyes, coffee lower. Under about 51 mg left (1.6 times the 32 mg line).
- Asleep: closed eyes, little z's, mug nearly empty. Under 32 mg, or before the first coffee.
- Asleep wears a nightcap: a band around the rim, a cone that droops to the right, a pompom at its tip.
- After-lunch dip: tired eyes and a drop of sweat. From 1 to 3 hours after lunch when no coffee was drunk since 30 minutes before lunch.
- Jittery: huge eyes, coffee spilling, red marks, the mug shakes. Over the cups a day or over 400 mg.
- Set for the day: closed smiling eyes and a tick. No more coffee is planned and the coffee lasts until the "keep me going until" time.
- Proud: a wink and sparkles. That time has passed and the coffee never wore off before it.
- Weekend: sunglasses, swaying. On a skipped Saturday or Sunday.
- First match wins, in this order: weekend, jittery, asleep, after-lunch dip, drowsy, proud, set, awake.
- The awake mug's pupils follow the finger or the mouse.
- The mood and the coffee level use the higher of the caffeine now and in 45 minutes, so a cup you just drank counts at once.
- Tapping it logs a coffee: coffee pours in, the face goes from how it was to surprised to awake, with a small hop.
- Five cups to choose from in the settings ("Cup", saved as `cup`): mug (the first choice), espresso cup on a saucer, takeaway cup, breakfast bowl, latte glass. All share the same faces and moods: the face is shifted down per cup and the nightcap is scaled to each rim. The small cups under the line match the chosen one.
- Each cup has a personality, shown only while it is awake and when a coffee is poured: the mug is steady and hops once; the espresso cup buzzes and rattles on its saucer; the takeaway cup paces and dashes off and back; the bowl rocks slowly and rolls; the latte glass stands tall, then stretches with a shimmy.
- The takeaway cup has a lid, so it shows no coffee level. The latte glass shows its level through the side.
## Weekends
The settings have "Saturday and Sunday": Track or Skip. Track is the default. With Skip, those days leave the week row, do not count towards the usual first coffee time, and on them the app rests: no plan, no tap, the mug says "Back on Monday". Coffees already saved on those days are kept.
## Do's and Don'ts
- Do let the drawing explain. No secondary labels or descriptions.
- Don't add cards, badges, gradients, glows, emoji, stat rows or invented numbers.
