# Electronic beer bong

A beer bong is a funnel with a hose and a valve at the end. This project adds electronics that measure the drinking time. A flow sensor in the hose detects when the beer starts and stops flowing. A small display shows the time. The device sends each result over Bluetooth to an Android app with a list of players.

Status on 2026-12-23: design, firmware and Android app. The parts were ordered and have arrived, and nothing was built yet. The owner tried the parts by hand, and the box moved from the hose onto the flow sensor. The firmware and the app compile and their tests pass on a computer, but they never ran on the real board or on a phone. Two other AI models reviewed the design in three rounds. The confirmed points are already in the documents. The list of them and the decisions still open are in [docs/decisions.md](docs/decisions.md).

## How it works

The hose has an inner diameter of 19 mm. The parts sit on it in this order, from the top:

1. Funnel
2. Hose
3. Hose connector
4. Flow sensor, with its arrow pointing down
5. Hose connector
6. Short piece of hose
7. Valve
8. Mouthpiece

The sensor sits above the valve, so it is full of beer before the start. The first pulse comes right after the valve opens.

The electronics are in one sealed box of 110 x 60 x 28 mm that sits on the flow sensor:

- Seeed XIAO ESP32-C3, a thumb-sized controller with Bluetooth and a battery charger
- 0.96 inch OLED display
- flat Li-Pol battery, 1600 mAh
- small slide switch for power
- 5 V step-up converter and logic level converter for the flow sensor

The last two parts are needed only if the sensor does not work at 3.3 V. A short test decides it before soldering. The test is in [docs/wiring.md](docs/wiring.md).

Beer runs over the box, so every part sits in the base, behind a silicone gasket. The lid is glued and screwed to the flow sensor, and the base comes off with four screws. The display looks out through a sealed window. The box has no open charging port. Two screws in the lower end wall are the charging contacts, and a USB cable with two clips goes on them. By our estimate one charge lasts about 20 hours of use.

## Measurement

There is no button. The device works like this:

1. A steady flow of at least 57 ml starts the timer. A stray pulse or the filling of the hose does not.
2. The measurement ends after 3 seconds without flow.
3. The time is counted from the first pulse of the flow to the last one, so the 3 seconds of waiting are not in the result.
4. The result stays on the display. The next flow starts a new measurement.

The sensor gives 318 pulses per litre, so the device also knows the volume. A measurement below 100 ml is dropped as dripping.

## Documents

- [docs/parts.md](docs/parts.md) - parts list with links, prices and availability
- [docs/wiring.md](docs/wiring.md) - tests before soldering, connections, the layout in the box, the seals and the charging
- [docs/build-guide.html](docs/build-guide.html) - drawings and the step by step guide: the finished device, the wiring, the layout in the box, the seals, the 1:1 templates and the build in seven stages
- [docs/build-guide.pl.html](docs/build-guide.pl.html) - the same page in Polish
- [docs/build-templates-a4.pdf](docs/build-templates-a4.pdf) - one A4 sheet of 1:1 templates for the window, the holes in the lower end wall, the lid and the place of each part. Print it at 100 % and measure the two check rulers
- [docs/build-templates-a4.pl.pdf](docs/build-templates-a4.pl.pdf) - the same sheet in Polish
- [tools/build_guide](tools/build_guide) - the script, the page template and one file of texts per language (`texts_en.json`, `texts_pl.json`) that make the drawings. After a change run `python3 tools/build_guide/build_guide.py tools/build_guide/build_guide_template.html tools/build_guide/texts_en.json docs/build-guide.html`, and the same command with `texts_pl.json` and `docs/build-guide.pl.html` for the Polish page. Then make the template sheets with `tools/build_guide/print_templates.sh docs/build-guide.html docs/build-templates-a4.pdf` and the same for the Polish page. This script needs Google Chrome.
- [docs/firmware-and-app.md](docs/firmware-and-app.md) - firmware logic, Bluetooth interface, the Android app and how to build both
- [firmware/beer_bong_timer](firmware/beer_bong_timer) - Arduino sketch for the XIAO ESP32-C3
- [android](android) - Android app in Kotlin
- [docs/decisions.md](docs/decisions.md) - decisions, review results, rejected variants and open risks
