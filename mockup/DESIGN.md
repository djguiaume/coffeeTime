---
version: alpha
name: CoffeeTime
description: A coffee counter drawn as a café table. One saucer per coffee.
colors:
  wall: "#a9cdb9"
  wall-night: "#17392f"
  table: "#a3212b"
  table-night: "#7a1720"
  ink: "#1c1a17"
  ink-night: "#f3efe4"
  china: "#ffffff"
  espresso: "#1f3f8f"
  filter: "#efb21d"
  flat-white: "#e4572e"
  latte: "#4d8232"
typography:
  count:
    fontFamily: Sansita
    fontSize: 72px
    fontWeight: 800
    lineHeight: 1
  text:
    fontFamily: Sansita
    fontSize: 17px
    fontWeight: 400
    lineHeight: 1.35
spacing:
  saucer-step: 30px
---
## Overview
The pile of saucers is the counter, the day's log and the warning. Everything else stays quiet.
## Colors
Flat fields only: wall and table. Rim colors belong to drinks and are never used for anything else.
## Typography
Sansita only, in 400 and 800, embedded in the page. Sentence case.
## Layout
The count is top left. The pile stands on the table. Cups on the table add a coffee in one tap. The shelf holds the last seven days.
## Components
- Limit: one dashed line, drawn at the same saucer height on the pile and on the shelf. Above it the pile starts to lean.
- Advice: one sentence under the count. Its underlined part opens the limits.
## Do's and Don'ts
- Do let the layout explain. No secondary labels or descriptions.
- Don't add cards, badges, gradients, glows, emoji, stat rows or invented numbers.
