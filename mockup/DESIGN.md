---
version: beta
name: CoffeeTime
description: A coffee counter built around one graph of the day that shows the predicted crash.
colors:
  sky: "#cfe1ec"
  sky-night: "#13212c"
  ink: "#1a1310"
  ink-night: "#f3f6f8"
  coffee: "#4a2a1a"
  coffee-night: "#c98b5c"
  crash: "#d7281c"
  crash-night: "#ff5a47"
typography:
  forecast:
    fontFamily: Archivo
    fontStretch: 62%
    fontWeight: 800
    fontSize: clamp(54px, 17.5vw, 132px)
    lineHeight: 0.88
  text:
    fontFamily: Archivo
    fontWeight: 400
    fontSize: 17px
    lineHeight: 1.4
---
## Overview
One sentence says when the crash comes. The graph under it shows why. The buttons to log a coffee sit under the graph. Everything is left aligned.
## Colors
Flat fields only. Red means the crash and nothing else. Brown is the lift from coffee already drunk.
## Typography
Archivo only, embedded in the page: extra condensed and heavy for the forecast sentence, normal width for the rest. Sentence case.
## Graph
- The day runs from 05:00 to 01:00.
- Solid is what happened, hatched is what is predicted, a dotted line is a coffee you could still drink.
- The dashed line is half of the day's peak. The crash is where the curve falls under it.
- The baseline is heavy until the last coffee time.
- Each coffee is a dot on the baseline. A double is a bigger dot, a decaf is a hollow one.
## Forecast model (placeholder, to tune)
Each cup rises over about 50 minutes and fades by half every 5 hours. Coffee 80, double 160, decaf 4. A dip that starts after 19:00 counts as the evening, not as a crash.
## Do's and Don'ts
- Do let the layout explain. No secondary labels or descriptions.
- Don't add cards, badges, gradients, glows, emoji, stat rows or invented numbers.
