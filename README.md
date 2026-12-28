# CoffeeTime

A simple coffee counter to keep the afternoon steady. It tells you when to drink your next coffee, and draws the after-lunch dip and the time the coffee wears off if you stop.

Open it: https://djguiaume.github.io/coffeeTime/

- Tap the cup when you drink a coffee.
- Set your usual lunch time in the settings, or tap "I'm having lunch" when it differs. The small drawing on the line is your lunch, and you can pick it in the settings.
- Pick your cup in the settings too: mug, espresso cup, takeaway cup, breakfast bowl or latte glass. Each one moves in its own way.
- "Cups a day" is a maximum. The app plans only the coffees you need to keep going until the time you set, with one after lunch, and never after your last coffee time (in the settings).
- Do not want it on Saturday and Sunday? Choose "Skip" in the settings.
- Everything is one page, `index.html`. Your coffees stay in your browser. There is no account and no server.
- English and French.

## Change it

Edit `src/index.html`, then run `python3 build.py`. It puts the font inside the page and writes `index.html`.

There is also an Android test app with a home screen widget and reminders, built from the same page. See `android/README.md`.

The look and the forecast rules are described in `DESIGN.md`.

## What the forecast is based on

The graph shows the caffeine left in your body, in mg. It is an estimate for an average adult, not medical advice.

| In the app | Value | Source |
| --- | --- | --- |
| Caffeine in a coffee | 65 mg (double 130 mg) | Capsule espresso and lungo both measured at 66 mg on average, range 19 to 147 mg. [Desbrow et al. 2019](https://doi.org/10.1177/0260106018810941) |
| Rise after a cup | Peak at about 45 minutes | "99 percent absorbed within 45 minutes", peak between 15 and 120 minutes. [Antonio et al. 2024](https://pmc.ncbi.nlm.nih.gov/articles/PMC10930107/) |
| Fade | Halves every 5 hours | Mean half-life about 5 hours, range 1.5 to 9.5 (same review). EFSA gives about 4 hours, range 2 to 8. |
| "Coffee wears off" line | 32 mg left | The smallest dose that improved vigilance and reaction time. [Lieberman et al. 1987](https://link.springer.com/doi/10.1007/BF00210835). EFSA asks for 75 mg per serving before a product may claim alertness. |
| After-lunch dip zone | 1 to 3 hours after lunch | People felt sleepier 2 to 3 hours after a meal ([Wells et al. 1997](https://pubmed.ncbi.nlm.nih.gov/9145937/)), and attention tests 1 and 2 hours after lunch time show the early-afternoon drop ([Smith 2024](https://orca.cardiff.ac.uk/166013/1/a763eac079ff1049836adc675353fe04.pdf)). |
| Day total turns red | Above 400 mg | Up to 400 mg a day and 200 mg at once raise no safety concern for healthy adults. [EFSA 2015](https://www.efsa.europa.eu/en/efsajournal/pub/4102) |

What the studies do not say:

- There is no study that predicts a "crash" time. The same 2024 review found no evidence that morning coffee causes an afternoon crash. So the app does not call it a crash: it says "coffee wears off", in pencil, for the moment the caffeine no longer covers you.
- A mid-afternoon dip in alertness happens anyway, even without lunch ([Monk 2005](https://pubmed.ncbi.nlm.nih.gov/15892914/)). Coffee can mask it, not remove it. The same drop showed up whether people ate lunch or not (Smith 2024), so the red zone is tied to lunch time only as a practical marker.
- Placing each other coffee 45 minutes before the caffeine falls under 32 mg is also our own rule, from the same 45 minute peak.
- Placing one planned coffee 15 minutes after lunch, so that it peaks as the zone starts, is our own rule built from the 45 minute peak. No study tested that timing.
- People differ a lot. Smoking shortens the half-life, the pill and pregnancy lengthen it.
- For sleep, 400 mg taken even 6 hours before bed cut sleep by about an hour ([Drake et al. 2013](https://pmc.ncbi.nlm.nih.gov/articles/PMC3805807)), and 100 mg close to bedtime can affect sleep (EFSA). A last coffee at 15:00 fits that.

The font is Shantell Sans, under the SIL Open Font License (`src/ShantellSans-OFL.txt`).
