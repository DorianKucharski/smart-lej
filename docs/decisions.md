# Decisions and open points

## Decisions

- No reset button. The device resets by itself after 3 seconds without flow, because a button would only make the use harder.
- The flow sensor has a 3/4 inch thread, because it matches the 19 mm hose. A 1/2 inch sensor (YF-S201) would narrow the flow too much.
- The controller is an ESP32, because it has Bluetooth built in. The ESP8266 boards we already have cannot be used, because the ESP8266 has no Bluetooth.
- The build is compact: a thumb-sized controller and a flat Li-Pol battery in a 95 x 45 x 23 mm box.
- All connections are soldered, so no carrier board and no plugs are needed.
- All electronics come from one shop (Botland). Only the hose fittings come from Castorama.
- The sensor is tested at 3.3 V before soldering. If it works, the whole device runs on one voltage, without the step-up converter and the level converter. If it does not, the sensor gets 5 V, which is inside its data sheet range.
- The step-up converter, the level converter and a bigger spare box are ordered as a reserve. They cost 46.70 PLN together, and a second order would cost delivery and a few days.
- The timer starts only on a flow of at least 50 ml in one piece. This keeps the filling of the hose out of the result. After the start, a flow counts from 25 ml in one piece, which keeps the last drops out.

## Design review on 2026-12-21

Two other AI models reviewed the design in three rounds: Codex (OpenAI, model gpt-6.2-sol) and Antigravity (Google, model gemini-4-neon-high). Each round got the design with the changes from the round before. We checked each point in the sources before changing anything.

Confirmed, and changed in the design:

| Point | Raised by | What we checked | Change |
|---|---|---|---|
| The step-up converter on the battery pads loads the charger during charging | both | XIAO schematic v1.3: with USB plugged in, only the battery pads hang on the charger | the converter is fed from the 3V3 pin |
| Filling the funnel sends beer through the sensor and starts the timer | both | the hose between the sensor and the valve holds one pulse per centimetre, and the sensor, the connector and the valve hold more | the timer starts only on a series of 18 pulses, the hose piece is as short as possible, the start limit is set above the measured filling, and the display shows READY |
| Late pulses from foam, drops, the slowing turbine or the rest draining from the funnel make the result longer | both | our own reading of the measurement rules | the flow counts only while pulses come less than 150 ms apart, and after the start a series counts from 9 pulses |
| The sensor may slow the flow too much at gravity pressure | both | no published value exists | test with water is the first step, with a fixed height and a limit compared to the bare hose |
| Running the sensor at 3.3 V is outside its data sheet, and a test on USB power misses a nearly empty battery | both | sensor label says 3.5 V minimum, Seeed says 4.5 V for the same kind | the test has a run at about 2.6 V with a diode in the supply wire and the pull-up on the sensor side of the diode, and the 5 V parts are ordered as the fallback |
| The fit in the box was never checked, and it is tight | both, in all three rounds | Kradex drawing: inside 90 x 40.4 x 17.65 mm with four posts on the floor | layout in wiring.md, the floor posts are cut off, the display loses its pin header, and the bigger box Z76 is ordered as a spare |
| The battery can be bigger than the shop page says | Codex | Akyga data sheet: up to 52.5 x 35 x 9.5 mm | the layout uses these numbers, and the battery is fixed with tape |
| Two numbers did not add up: the limits of 360 plus or minus 10%, and the hose length that holds 50 ml | Codex | recalculated | 324 to 396 pulses, and 17.6 cm |
| The antenna of the XIAO was missing in the layout | Antigravity | Seeed wiki: the antenna is a separate part on a cable | the antenna goes on the lid, away from the battery |
| Solder points of the display and sharp post stumps can pierce the soft battery | both | the battery is a pouch cell | the display is glued to the lid, the stumps are filed and taped |
| The toggle switch is too big | Antigravity | Botland page: total height 31 mm, the box is 17.65 mm high inside | slide switch ESP1010, 0.5 A, 10 x 2.5 x 6.5 mm, 7.00 PLN cheaper |
| The pull-up inside the XIAO pin is weak for a sensor output without its own pull-up | Codex | Espressif gives about 45 kOhm | a 10 kOhm resistor from D1 to 3V3 |
| The battery level and the end of charging are not visible | both | Seeed wiki: the board cannot measure the battery | optional battery level with two resistors on pin D2, and a small hole in the lid above the charge light |
| A change of the player during a run moves the result to the wrong person | Codex | our own reading of the Bluetooth plan | the device sends the player from the start of the run back with the result |
| The battery pads of the XIAO tear off easily | Antigravity | Seeed wiki warns about soldering them | thin wire and a drop of glue |
| Straight threads seal poorly with tape alone | both | manufacturer drawing shows G3/4 straight threads | flat washer as the better seal, hand-tight only |

Confirmed, with no change needed:

- The sensor has male threads on both ends (manufacturer drawing), so the female connectors fit.
- The battery has a protection circuit and accepts the 380 mA charging current (Botland page and Akyga data sheet).
- The 5V pin of the XIAO has no voltage on battery power (schematic).
- Pin D1 is not a boot pin, and D4 and D5 are the I2C pins (Seeed wiki).
- The sensor signal on pin D1 is safe in the simple version for every output type, because the sensor and the pin share the same 3.3 V.

Rejected:

| Proposal | Raised by | Why rejected |
|---|---|---|
| Skip the 3.3 V test and always build the 5 V version | both | the owner asked for one voltage. The test now has a run at about 2.6 V, and one failed run still means the 5 V version. |
| Replace the level converter with resistors | both | the board works for every output type of the sensor without measuring. Five resistors from the 10 kOhm pack do the same and save 12.90 PLN, so this stays the owner's choice. |
| The step-up converter pulls the 3.3 V down at power-up | both, as a guess | the converter takes about 28 mA of the 500 mA. It stays in the open risks with a fix. |
| The slide switch works too close to its limit | both, as a guess | the largest steady current is 380 mA and the rating is 500 mA |
| A bigger box with a clear lid | Antigravity | the Botland search shows no small one |
| Weigh the funnel with a load cell instead of measuring the flow | Codex | the device is held in the hand, so the weight reading jumps |
| A switch on the valve for the start and a touch sensor on the hose for the end | Antigravity | two sensors, no volume, and foam on the hose wall can fool the touch sensor. It stays as the last option if the flow sensor fails the water test. |
| Step-up converter with a shutdown pin (Pololu U1V11F5) | Antigravity | the power switch already cuts everything, and the sensor must be on to detect the start |
| ESP32-C3 board with a built-in 0.42 inch display | Antigravity | too small to read at a party, and it has no battery charger |
| The charger never stops because of the load on the battery pads | Antigravity | the count included the controller, which runs from USB during charging. The real load was about 25 mA, below the stop limit. We moved the converter anyway. |
| A pause of just over 3 seconds splits one beer into two results, and two runs less than 3 seconds apart become one | both | this follows from the 3 second rule that the owner chose |
| Start the timer on 50 ml within 1.5 seconds and count every later pulse | both, in the third round | every later pulse would let the rest draining from the funnel add seconds. The limit of 9 pulses after the start is a compromise, and it is tuned on logged runs. |
| Drinking in gulps smaller than 50 ml never starts the timer | both | beer in a bong flows by gravity in one piece. It stays as a known limit in firmware-and-app.md. |
| Sensor powered straight from the battery | our own question to both models | the voltage falls below 3.5 V on a nearly empty battery and reaches 4.2 V on a full one, which is too high for the XIAO pin |

## Rejected variants

Prices are from the shop pages on 2026-12-21.

| Variant | Cost | Why rejected |
|---|---|---|
| ESP32 DevKit, 18650 cell with holder, TP4056 charger, 1.3 inch OLED, Sonoff R2 BOX enclosure 152.5 x 100 x 48 mm | 241.35 PLN for the whole Botland list | too big |
| XIAO ESP32-C3 on the Seeed XIAO Expansion Board with its acrylic case | 221.34 PLN for the whole Botland list | the board is not needed when we solder. Its only function that the bare XIAO lacks is 5 V on battery power, and a small step-up converter gives the same |
| M5StickC Plus SE, 48 x 24 x 13.5 mm, with display, battery and case in one piece | 101.30 PLN at Kamami for the module alone | its battery has 120 mAh, and the sensor alone takes 15 mA |
| Toggle switch 250 V / 3 A, pack of 5 | 11.90 PLN | 31 mm high, and the largest current in the battery wire is only 380 mA. It has a nut, so it holds better than a glued switch. It is the choice if the slide switch turns out too weak. |
| 1 inch flow sensor ZJ-G1 | 56.90 PLN | 60 pulses per litre, so the time resolution is six times worse |
| Sonoff Hydro ONE garden valve with flow meter (SWV-ZFE), which we already own | 0 PLN | made for a water pressure of 0.6 to 8 bar, and the bong gives below 0.1 bar. Its flow meter starts at 2 l/min and the pulses per litre are not published. The maker does not recommend it for drinking water. Its Telink chip has Bluetooth, but new firmware needs the Telink tools and a port by hand, and the device has no display. At 152 x 100 x 46 mm it is bigger than the whole planned box. |

The Hydro ONE values come from the Sonoff help page (https://help.sonoff.tech/docs/SWVZFU-SWVZFE): chip TLSR8656, Zigbee 3.0 and Bluetooth Low Energy, four AA batteries, working water pressure 0.06 to 0.8 MPa, flow meter range 2 to 45 l/min.

What the Expansion Board did, checked in the Seeed schematic: an ETA1038 converter makes 5 V from the battery rail, an ETA6003 chip charges the battery, and the board has a power switch, a 0.96 inch OLED, a buzzer and a button.

## Open decisions for the owner

| Decision | Options | Our pick |
|---|---|---|
| Reserve parts | order the step-up converter, the level converter and the spare box (46.70 PLN) with the first order, or leave them out and order later if needed | order them |
| Signal level in the 5 V version | the Pololu board, or five resistors from the 10 kOhm pack, which saves 12.90 PLN and needs more soldering | the board |
| Power switch | slide switch glued to the lid (small, 4.90 PLN), or toggle switch with a nut (holds better, 31 mm high, 11.90 PLN) | slide switch |
| Battery level | build the option with two resistors, or leave it out | build it |
| Drink contact | accept the brass connectors and the plastic sensor, or look for connectors with a drinking water approval | the owner decides |
| Place of the sensor | above the valve as now, or below the valve if the valve has a hose end on its outlet. Below the valve no filling passes the sensor, but the part at the mouth gets longer and heavier. This option was not reviewed. | above the valve |

## Open risks

- The turbine in the sensor narrows the flow. We do not know by how much. Test 1 in wiring.md measures it with water. If the sensor fails, no good replacement is in stock.
- Nothing in the drink path has a food contact certificate. The sensor is a plastic part made for water, and the alloy of the brass connectors is not stated on the shop page. Brass for garden fittings often contains lead. The contact lasts a few seconds per drink. Rinse everything after use. This risk is the owner's to accept.
- The layout in the small box is an estimate from the drawing, and it is tight. The display thickness, the slider height of the switch and the antenna size are not on the shop pages. The bigger box Z76 is the spare.
- We do not know how many pulses a filling of the funnel gives. It is measured after the build, and the start limit of the timer is set above it.
- The slide switch is held only by glue.
- In the 5 V version the step-up converter starts together with the XIAO. If the XIAO restarts when it is switched on, a 100 uF capacitor between 3V3 and ground is the fix. Nobody measured this.
- The battery life of about 20 hours is an estimate and was not measured.
- The box is not sealed after cutting the window and the slot.

## Notes about shops

Checked on 2026-12-21 with an automated browser:

- Allegro blocks the automated browser (HTTP 403, "You have been blocked"), so no Allegro offer was checked.
- Leroy Merlin blocks it too (HTTP 403).
- Botland, Kamami, ABC-RC, Castorama and OBI open normally.
- ABC-RC shows exact stock numbers, but it has only the 1/2 inch flow sensor.
- Other Akyga Li-Pol batteries at Botland (400, 550, 800, 1000 mAh) were listed with shipping around 2026-12-28. The 1600 mAh one was in stock.
- The Botland search finds no single Schottky diode. It shows a 200-piece diode kit and the 1N4007.
