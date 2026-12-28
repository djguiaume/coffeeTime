---
version: gamma
name: CoffeeTime
description: A coffee counter drawn like a marker doodle. It says when to drink the next coffee and shows the crash you get if you stop.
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
Black marker for lines and words, brown marker for coffee drunk, red marker for the crash only, pencil for hours and small notes.
## Drawing
Every line is generated with a small seeded wobble, so it looks drawn by hand and stays still between redraws. Areas are coloured in with one zigzag stroke.
## Next coffee plan
The cups left (cups a day minus cups drunk) are spread evenly between the last coffee and the last coffee time, and the next one is never later than 40 minutes before the predicted crash.
## Forecast model (placeholder, to tune)
Each cup rises over about 50 minutes and fades by half every 5 hours. Coffee 80, double 160, decaf 4. The crash is when the curve falls under half of the day's peak. A dip that starts after 19:00 counts as the evening.
## Do's and Don'ts
- Do let the drawing explain. No secondary labels or descriptions.
- Don't add cards, badges, gradients, glows, emoji, stat rows or invented numbers.
