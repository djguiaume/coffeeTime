---
version: 0.6.0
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
- The page scrolls only when the screen is too short. The drawing takes the height the rest leaves free (230 px at least).
- The sentence stays on one line. It shrinks to fit, and wraps only when it would go under 28 px.
- From 1000 px wide, the drawing is on the left and the cup beside it.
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
- A usual lunch time is set in "my limits" (12:30 at first). "I'm having lunch" logs today's real time. Tapping the plate changes it or goes back to the usual time.
- A plate with a fork and a knife sits on the line: pencil at the usual time, ink when logged.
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
## Weekends
"my limits" has "Saturday and Sunday": Track or Skip. Track is the default. With Skip, those days leave the week row, do not count towards the usual first coffee time, and on them the app rests: no plan, no tap, the mug says "Back on Monday". Coffees already saved on those days are kept.
## Do's and Don'ts
- Do let the drawing explain. No secondary labels or descriptions.
- Don't add cards, badges, gradients, glows, emoji, stat rows or invented numbers.
