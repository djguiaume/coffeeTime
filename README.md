# CoffeeTime

A simple coffee counter to avoid the afternoon crash. It tells you when to drink your next coffee and draws the crash you get if you stop.

Open it: https://djguiaume.github.io/coffeeTime/

- Tap the cup when you drink a coffee.
- The next coffee time comes from your cups a day and your last coffee time ("my limits").
- Everything is one page, `index.html`. Your coffees stay in your browser. There is no account and no server.
- English and French.

## Change it

Edit `src/index.html`, then run `python3 build.py`. It puts the font inside the page and writes `index.html`.

The look and the forecast rules are described in `DESIGN.md`. The forecast is a simple estimate, not medical advice.

The font is Shantell Sans, under the SIL Open Font License (`src/ShantellSans-OFL.txt`).
