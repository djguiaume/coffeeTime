---
version: 0.2.1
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
The cups left (cups a day minus cups drunk) are spread evenly between the last coffee and the last coffee time, and the next one is never later than 40 minutes before the coffee wears off.
## Forecast model
The curve is the caffeine left in the body, in mg. Sources are in the README.
- A coffee is 65 mg, a double 130 mg, a decaf 3 mg.
- Each cup peaks about 45 minutes after drinking and halves every 5 hours.
- The coffee has worn off when the total falls under 32 mg, the smallest dose shown to improve alertness. The pencil line marks it, the stretch after it is shaded in pencil and the note says "coffee wears off" with the time. The app does not call it a crash: no study predicts one. The code still names it `crash`.
- The day's total turns red above 400 mg.
- A dip that starts after 19:00 counts as the evening and is not drawn. This cutoff is our own choice, not from a study.
## Lunch
- A usual lunch time is set in "my limits" (12:30 at first). "I'm having lunch" logs today's real time. Tapping the plate changes it or goes back to the usual time.
- The plate sits on the line: pencil at the usual time, ink when logged.
- The after-lunch dip is coloured in red under the line from 1 to 3 hours after lunch, with its own note and arrow. It is the only red on the drawing. It reaches at least the pencil line, so it shows before the first coffee.
- One planned coffee moves to 15 minutes after lunch when it is within 75 minutes of that time.
## Do's and Don'ts
- Do let the drawing explain. No secondary labels or descriptions.
- Don't add cards, badges, gradients, glows, emoji, stat rows or invented numbers.
