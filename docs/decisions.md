# Decisions and open points

## Decisions

- No reset button. The device resets by itself after 3 seconds without flow, because a button would only make the use harder.
- The flow sensor has a 3/4 inch thread, because it matches the 19 mm hose. A 1/2 inch sensor (YF-S201) would narrow the flow too much.
- The controller is an ESP32, because it has Bluetooth built in. The ESP8266 boards we already have cannot be used, because the ESP8266 has no Bluetooth.
- The build is compact: a thumb-sized controller and a flat Li-Pol battery in a 110 x 60 x 28 mm box.
- All connections are soldered, so no carrier board and no plugs are needed.
- All electronics come from one shop (Botland). Only the hose fittings come from Castorama.
- The sensor is tested at 3.3 V before soldering. If it works, the whole device runs on one voltage, without the step-up converter and the level converter. If it does not, the sensor gets 5 V, which is inside its data sheet range.
- The device is built in the 5 V version. The tests on 2026-12-30 decided it. At 3.3 V two fast runs with 1 l of water gave 332 and 333 pulses with even gaps. With the diode in the supply wire, at about 2.6 V, the sensor gave no pulses at all. The 2.6 V is our estimate from the usual voltage drop of the diode, we did not measure it. We do not know at which voltage the sensor stops, so a weak battery could stop the counting.
- The first run with 1 l of water in the 5 V version gave 306 pulses in 9.2 seconds. Three of them split a normal gap in half, so they are extra pulses. We suspect noise on the output of the level converter. This is 1%, so the firmware does not filter it.
- The time of 1 l without the sensor was not measured. So we do not know yet if the sensor slows the flow too much. With the sensor, 1 l took 13.8 seconds in one run and 9.2 seconds in another.
- The step-up converter and the level converter were ordered as a reserve for 36.80 PLN, because a second order would cost delivery and a few days. Both boxes were ordered too.
- Every part sits in the base of the box, and no part is mounted on the lid. The owner asked for this on 2026-12-23. Parts under the lid mean many wires between the lid and the base, and a lid with openings is hard to seal. Since the later decision of the same day, one cable passes through the lid.
- The box is the bigger Kradex Z76, because the Z75 is too small for this layout. The owner tried the real parts in the Z75 and confirmed it. The floor of the base is the front with the display window, and the lid is the back.
- The box sits on the flow sensor. The lid is glued with epoxy to the cover of the sensor and held by the cover screws. The base comes off with the four lid screws. The owner proposed it on 2026-12-23. The reasons are in the section "Box on the sensor".
- The box is sealed with a silicone gasket under the lid, a clear plate over the window, silicone at the cable and epoxy at the switch. It is not filled with resin.
- The box has no open charging port. The battery is charged through two screw contacts in the lower end wall, with a USB cable that ends in two clips. The owner proposed two contacts and a home-made cable on 2026-12-23. The USB-C port inside the box stays for new firmware.
- The timer starts only on a flow of at least 50 ml in one piece. This keeps the filling of the hose out of the result. After the start, a flow counts from 25 ml in one piece, which keeps the last drops out.

## Design review on 2026-12-21

The layout changed on 2026-12-23. Where a row below names the lid, the floor posts or the small box, the current state is in the section "Sealed box and charging".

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

## Sealed box and charging, decided on 2026-12-23

The owner raised two points after the parts arrived. The bong gets covered in beer, so an open USB port will be flooded. And parts under the lid mean a bundle of wires between the lid and the base. The layout was redone for both. The details are in [wiring.md](wiring.md) and in [build-guide.html](build-guide.html).

Ways to charge the battery:

| Way | Extra parts | New openings | Verdict |
|---|---|---|---|
| Two stainless screws in the end wall as contacts, and a USB cable with two clips | two M3 screws with nuts, two clips, one diode | two holes of 3 mm, each filled by its screw and silicone | chosen. The box stays closed and in its place. A solid screw seals well and can be wiped clean. |
| Two female pin sockets in the wall and a cable with two pins. This was the first form of the owner's idea. | sockets and pins from a starter kit | two | changed to the screws. A socket is a hole that fills with beer and sugar and cannot be wiped, and the thin spring inside corrodes. Watches put the flat contacts on the watch and the springs in the charger for this reason. |
| USB-C port of the XIAO, with the box open | none | none | spare way to charge, and the way for new firmware. The cost is four screws. |
| Qi receiver with its coil on the floor under the battery | receiver for 14.00 PLN and a Qi pad | none | possible later. The box charges face down on the pad. Not tested. The size of the coil is not on the shop page, and the coil warms the battery a little. |
| Magnetic connector glued into a wall | 39.90 PLN | one, filled with epoxy | possible later. It does the same as the screws, for more money. Not tested. |
| USB-C opening in a wall, with or without a rubber plug | none | one | rejected. It cannot be made tight at home, and beer in the port corrodes the contacts. |
| Another socket, for example a round power socket | the socket and a cable | one | rejected. An open socket is no tighter than USB-C. A sealed socket with a cap is as big as the magnetic connector. |

Every way except the USB-C port feeds 5 V into the 5V and GND pads of the XIAO. Five things about that:

- By the Seeed schematic v1.3 the 5V pad is the supply line of the USB port, and the charger takes its supply from this line behind a fuse of 500 mA. So 5 V on the pad charges the battery like the USB port does. Read on 2026-12-23. Nobody tested it on the board.
- The same schematic shows that the battery cannot reach this line. So the contacts carry no voltage while the device runs on its battery, and beer between them does nothing, at any distance between them.
- Beer conducts. During charging the contacts do carry 5 V, and a wet plus contact corrodes. So the contacts are wiped dry first.
- The Seeed wiki asks for a diode between an outside source and the 5V pad. The diode also blocks swapped clips, which would destroy the XIAO. The 1N4007 from the parts list loses about 0.8 V, which may leave too little for the charger. A Schottky diode loses about 0.4 V and is the right part.
- The battery charges only with the switch on, as with USB.

Why the box is not filled with resin:

- The battery is a soft pouch. It swells a little with age and needs room. Hard resin around it is a safety risk.
- A potted board cannot be repaired or loaded with new firmware, and the USB port and the switch cannot be covered anyway.
- Hot glue over everything is not tight for long, because it does not bond to wire insulation. It is fine for holding wires and the cable. It must not touch the battery, because it is applied hot.

## Box on the sensor, decided on 2026-12-23

The owner tried the real parts and found the bong hard to hold at the angle for drinking. The box was strapped to the hose above the sensor. So the stiff part was the valve, a connector, the sensor, a second connector and then the whole box. The owner proposed to put the box on the sensor. This takes about 14 cm off the stiff part: 11 cm of box and 3 cm of free hose under it.

The owner settled these points:

- The box is the Kradex Z76.
- The sensor and the two brass connectors are one fixed module. PTFE tape seals the threads, and the flat sides of the nuts are lined up.
- The lid is glued to the cover of the sensor, the side with the screws and the cable. The flat side with the arrow is flush with the connectors, so a box there would block them. On the cover side there is room, the arrow stays visible and the cable takes the shortest way.
- The cable is fixed for good, without a plug. No small plug was at hand, and the build should start now.

Three questions were open, and the owner answered them:

| Question | Options | Answer |
|---|---|---|
| Where the cable enters the box | through the lid next to the cable exit of the sensor, or through a side wall of the base | through the lid. About 1 cm of cable is outside and nothing hangs loose. The cost is one cable between the lid and the base, with about 8 cm of slack inside. |
| Where the switch and the charging contacts go | the lower end wall as before, the upper end wall, or a side wall | the lower end wall. Beer drips off below them, and the cable no longer shares that wall. The contacts moved into the freed place. Now 8 mm of wall is between the two holes, and about 10 mm between the nearer hole and the slot. |
| How the lid is held on the sensor | epoxy alone, hot glue, or epoxy and the cover screws through the lid | epoxy and the cover screws. The screws must be about 3 mm longer, because the lid is 3.15 mm thick. |

What follows from the answers:

- The four lid screws go in through the lid, so their heads are on the sensor side. By the Kradex drawing they are 22.2 mm from the centre line of the lid. A hose of 26 mm reaches 13 mm from it. So a screwdriver should pass beside the hose. Nobody tried it on the real parts.
- The sensor sits in the middle of the lid, so both connectors stay free.
- The straps are no longer needed.

Three things are not known. They are the size of the cover screws, the hold of epoxy on the sensor plastic and the side of the cable exit. If no longer screws can be found, the fallback is epoxy and one strap around the box and the sensor, beside the window.

## Bierstick version, added on 2027-01-02

The owner asked for a version with limit switches for a Bierstick.

- One firmware serves both devices, without a build setting. A device has either the flow sensor or the switches, and the inputs that are not connected stay quiet.
- The Bluetooth interface is the same, so the apps did not change. Runs from the funnel and from the Bierstick go to one ranking in the app.
- Two switches are used and not one. A single switch at the end cannot tell when the run started.
- The volume is a fixed 500 ml, because the switches only see the position of the plunger.
- Not confirmed: the gap between the plunger and the collar, how well the switches hold on the collar and how they stand the beer. The version was not built yet.

## Rejected variants

Prices are from the shop pages on 2026-12-21.

| Variant | Cost | Why rejected |
|---|---|---|
| ESP32 DevKit, 18650 cell with holder, TP4056 charger, 1.3 inch OLED, Sonoff R2 BOX enclosure 152.5 x 100 x 48 mm | 241.35 PLN for the whole Botland list | too big |
| XIAO ESP32-C3 on the Seeed XIAO Expansion Board with its acrylic case | 221.34 PLN for the whole Botland list | the board is not needed when we solder. Its only function that the bare XIAO lacks is 5 V on battery power, and a small step-up converter gives the same |
| M5StickC Plus SE, 48 x 24 x 13.5 mm, with display, battery and case in one piece | 101.30 PLN at Kamami for the module alone | its battery has 120 mAh, and the sensor alone takes 15 mA |
| Toggle switch 250 V / 3 A, pack of 5 | 11.90 PLN | 31 mm high, and the largest current in the battery wire is only 380 mA. It has a nut, so it holds better than a glued switch. It is the choice if the slide switch turns out too weak. |
| 1 inch flow sensor ZJ-G1 | 56.90 PLN | 60 pulses per litre, so the time resolution is six times worse |
| Display, switch and antenna under the lid, USB-C opening in the end wall, in the Kradex Z75. This was the layout until 2026-12-22. | 0 PLN | many wires between the lid and the base, five openings that are hard to seal, and the owner rejected it |
| Kradex Z75 with every part in the base | 0 PLN | the display and the battery need 80.5 mm between the screw posts, and the box has 72 mm |
| Box strapped to the hose above the sensor, with the cable through the end wall. This was the layout until the owner tried the parts on 2026-12-23. | 0 PLN | the stiff part of the bong gets about 14 cm longer, and the cable, the contacts and the switch crowd one end wall |
| Lid glued to the flat side of the sensor, the one with the arrow | 0 PLN | that side is flush with the connectors, so they could not be unscrewed, and the arrow would be hidden |
| Sensor cable through a side wall of the base | 0 PLN | the cable needs a loop outside the box, where it can catch |
| Charging contacts in the upper end wall, or the switch in a side wall | 0 PLN | beer that runs down the box stays on them, and the holes spread over more walls |
| Lid held on the sensor by hot glue alone | 0 PLN | we do not trust it to hold a smooth plastic part under a knock. Not tested. |
| Sonoff Hydro ONE garden valve with flow meter (SWV-ZFE), which we already own | 0 PLN | made for a water pressure of 0.6 to 8 bar, and the bong gives below 0.1 bar. Its flow meter starts at 2 l/min and the pulses per litre are not published. The maker does not recommend it for drinking water. Its Telink chip has Bluetooth, but new firmware needs the Telink tools and a port by hand, and the device has no display. At 152 x 100 x 46 mm it is bigger than the whole planned box. |

The Hydro ONE values come from the Sonoff help page (https://help.sonoff.tech/docs/SWVZFU-SWVZFE): chip TLSR8656, Zigbee 3.0 and Bluetooth Low Energy, four AA batteries, working water pressure 0.06 to 0.8 MPa, flow meter range 2 to 45 l/min.

What the Expansion Board did, checked in the Seeed schematic: an ETA1038 converter makes 5 V from the battery rail, an ETA6003 chip charges the battery, and the board has a power switch, a 0.96 inch OLED, a buzzer and a button.

## Open decisions for the owner

| Decision | Options | Our pick |
|---|---|---|
| Signal level in the 5 V version | the Pololu board, or five resistors from the 10 kOhm pack, which saves 12.90 PLN and needs more soldering | the board |
| Power switch | slide switch glued behind a slot in the end wall (small, 4.90 PLN), or toggle switch with a nut (holds better, 31 mm high, 11.90 PLN) | slide switch |
| Diode in the plus wire of the charging contacts | the 1N4007 from the pack, or a Schottky diode that must be bought | start with the 1N4007 and test if the charge light comes on |
| Battery level | build the option with two resistors, or leave it out | build it |
| Drink contact | accept the brass connectors and the plastic sensor, or look for connectors with a drinking water approval | the owner decides |
| Place of the sensor | above the valve as now, or below the valve if the valve has a hose end on its outlet. Below the valve no filling passes the sensor, but the part at the mouth gets longer and heavier. This option was not reviewed. | above the valve |

## Open risks

- The turbine in the sensor narrows the flow. We do not know by how much. Test 1 in wiring.md measures it with water. If the sensor fails, no good replacement is in stock.
- Nothing in the drink path has a food contact certificate. The sensor is a plastic part made for water, and the alloy of the brass connectors is not stated on the shop page. Brass for garden fittings often contains lead. The contact lasts a few seconds per drink. Rinse everything after use. This risk is the owner's to accept.
- The layout in the Z76 box is an estimate from the drawing. The battery has only 1 mm of length left, and the antenna has 0.8 mm of height left. The display thickness, the slider height of the switch, the antenna size and the place of the wall ribs are not confirmed.
- We do not know how many pulses a filling of the funnel gives. It is measured after the build, and the start limit of the timer is set above it.
- The mount of the box on the sensor was not tried. Not confirmed: the size of the cover screws, the hold of the epoxy and the reach of a screwdriver to the lid screws.
- The cover screws of the sensor come out once, when the lid is glued on. If the cover moves then, the sensor may leak. A run with water after the glue has cured shows it.
- The slide switch is held only by glue. It is not a sealed part, so its slot is the weakest seal of the box.
- In the 5 V version the step-up converter starts together with the XIAO. If the XIAO restarts when it is switched on, a 100 uF capacitor between 3V3 and ground is the fix. Nobody measured this.
- The battery life of about 20 hours is an estimate and was not measured.
- The seals were not tested. The test under the tap from wiring.md comes before the first use.
- Charging through the 5V pad was checked in the schematic only. With the 1N4007 in the wire the charger may get too little voltage.
- With the box closed nothing shows the end of charging. The battery level option on pin D2 could show it on the display, but the firmware does not read it yet.
- The XIAO lies on the battery, and its charger gets warm. We expect about half a watt. Nobody measured it.

## Notes about shops

Checked on 2026-12-21 with an automated browser:

- Allegro blocks the automated browser (HTTP 403, "You have been blocked"), so no Allegro offer was checked.
- Leroy Merlin blocks it too (HTTP 403).
- Botland, Kamami, ABC-RC, Castorama and OBI open normally.
- ABC-RC shows exact stock numbers, but it has only the 1/2 inch flow sensor.
- Other Akyga Li-Pol batteries at Botland (400, 550, 800, 1000 mAh) were listed with shipping around 2026-12-28. The 1600 mAh one was in stock.
- The Botland search finds no single Schottky diode. It shows a 200-piece diode kit and the 1N4007.
