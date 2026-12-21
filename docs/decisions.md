# Decisions and open points

## Decisions

- No reset button. The device resets by itself after 3 seconds without flow, because a button would only make the use harder.
- The flow sensor has a 3/4 inch thread, because it matches the 19 mm hose. A 1/2 inch sensor (YF-S201) would narrow the flow too much.
- The controller is an ESP32, because it has Bluetooth built in. The ESP8266 boards we already have cannot be used, because the ESP8266 has no Bluetooth.
- The build is compact: a thumb-sized controller and a flat Li-Pol battery in a 95 x 45 x 23 mm box.
- All connections are soldered, so no carrier board and no plugs are needed.
- All electronics come from one shop (Botland). Only the hose fittings come from Castorama.

## Rejected variants

Prices are from the shop pages on 2026-12-21.

| Variant | Cost | Why rejected |
|---|---|---|
| ESP32 DevKit, 18650 cell with holder, TP4056 charger, 1.3 inch OLED, Sonoff R2 BOX enclosure 152.5 x 100 x 48 mm | 241.35 PLN for the whole Botland list | too big |
| XIAO ESP32-C3 on the Seeed XIAO Expansion Board with its acrylic case | 221.34 PLN for the whole Botland list | the board is not needed when we solder. Its only function that the bare XIAO lacks is 5 V on battery power, and a small step-up converter gives the same |
| M5StickC Plus SE, 48 x 24 x 13.5 mm, with display, battery and case in one piece | 101.30 PLN at Kamami for the module alone | its battery has 120 mAh, and the sensor alone takes 15 mA |

What the Expansion Board did, checked in the Seeed schematic: an ETA1038 converter makes 5 V from the battery rail, an ETA6003 chip charges the battery, and the board has a power switch, a 0.96 inch OLED, a buzzer and a button.

## Open risks

- The turbine in the sensor narrows the flow. We do not know by how much. The first test should be done with water.
- The sensor is a plastic part made for water. It has no food contact certificate. Rinse it after use.
- The inner size of the enclosure was not checked. The battery (50 x 34 x 9 mm), the display (28 x 27 mm) and the small boards should fit by our estimate.
- The sensor needs at least 3.5 V according to the shop page. That is why it gets 5 V from the step-up converter and not 3.3 V from the controller.

## Notes about shops

Checked on 2026-12-21 with an automated browser:

- Allegro blocks the automated browser (HTTP 403, "You have been blocked"), so no Allegro offer was checked.
- Leroy Merlin blocks it too (HTTP 403).
- Botland, Kamami, ABC-RC, Castorama and OBI open normally.
- ABC-RC shows exact stock numbers, but it has only the 1/2 inch flow sensor.
- Other Akyga Li-Pol batteries at Botland (400, 550, 800, 1000 mAh) were listed with shipping around 2026-12-28. The 1600 mAh one was in stock.
