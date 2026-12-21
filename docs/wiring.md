# Wiring

## Tests before soldering

Two short tests decide the final shape of the device. Both need only the sensor, the XIAO, a USB cable and water.

### Test 1: does the sensor slow the flow

The sensor has a small turbine inside, and the beer flows only by gravity. Nobody published how much this sensor slows such a flow, so we measure it.

1. Put the hose with the valve together without the sensor. Hold the funnel as high as when drinking. Pour in 0.5 l of water, open the valve fully and time the flow into a bucket.
2. Add the sensor and repeat at the same height. Do one more run with sparkling water, because gas bubbles may slow the turbine more than plain water.
3. The sensor is fine if 0.5 l still drains in under 2 seconds, or if the time is no more than a quarter longer than without the sensor. Both limits are our own choice: a fast drinker needs about 2 seconds for 0.5 l, so a hose that is faster than that does not limit anybody.

If the sensor fails this test, there is no good replacement in stock. The 1 inch sensor ZJ-G1 from Botland (56.90 PLN, in stock on 2026-12-21) has a wider bore, but it gives only 60 pulses per litre. That is one pulse every 67 ms at 15 l/min, six times worse than the FS300A. Its hose connectors were not checked. The last option is a switch on the valve with a level sensor on the hose, described in [decisions.md](decisions.md).

### Test 2: does the sensor work at 3.3 V

The sensor is made for 3.5 V or more. The XIAO gives 3.3 V. If the sensor works at 3.3 V anyway, the device needs no step-up converter and no level converter.

1. Connect the red wire to the 3V3 pin, the black wire to GND and the yellow wire to D1. Add a 10 kOhm resistor between D1 and 3V3. This is safe, because the signal cannot go above the supply of the sensor.
2. Count the pulses while 1 l of water flows through at full speed, from the funnel with the valve fully open. The result should be about 360.
3. Repeat with a slow trickle and with water from the fridge, because beer is cold.
4. Repeat all three runs with a 1N4007 diode in the red wire, with its stripe towards the sensor. Move the resistor too: it now goes between D1 and the red wire on the sensor side of the diode, so the signal never goes above the supply of the sensor. The diode takes away about 0.7 V, so the sensor gets about 2.6 V. This run shows if the sensor has a reserve for a nearly empty battery, when the 3.3 V falls.
5. The test is passed if every run gives between 324 and 396 pulses per litre. That is 360 plus or minus 10%, the accuracy from the shop page.

If the test is passed, build the simple version below, without the diode. If one run fails, build the 5 V version.

## Mechanical part

1. Cut the hose as close above the valve as the connectors allow. A piece of about 4 cm is enough for the two hose ends. When the funnel is filled, the beer that fills the space between the sensor and the valve flows through the sensor. Each centimetre of hose holds 2.8 ml, which is one pulse. The lower half of the sensor, the connector and the valve hold some more, and we do not know how much. The firmware starts the timer only on a series of at least 18 pulses. After the build, fill the funnel a few times and read the pulse count. If it comes close to 18, raise the start limit in the firmware to at least one and a half times the highest count.
2. Wrap PTFE tape on both threads of the flow sensor. The threads are straight, so a flat 3/4 inch rubber washer inside each connector seals better, if you have one.
3. Screw one brass connector on each end of the sensor by hand. The sensor is plastic, so do not use a wrench.
4. Push the hose ends on the connectors and tighten the worm clamps.
5. Check that the arrow on the sensor points down, towards the valve.
6. Strap the box to the hose above the sensor with cable ties.

## Electrical connections

Everything is soldered. There are no plugs.

Both versions share these connections:

| From | To |
|---|---|
| Battery plus | slide switch, then the BAT+ pad of the XIAO |
| Battery minus | BAT- pad of the XIAO |
| Display VCC | XIAO 3V3 |
| Display SDA and SCL | XIAO D4 and D5 |
| All grounds | together |

### Simple version, sensor at 3.3 V

| From | To |
|---|---|
| Red wire of the sensor | XIAO 3V3 |
| Yellow wire of the sensor | XIAO D1 |
| 10 kOhm resistor | between XIAO D1 and XIAO 3V3 |

The resistor pulls the signal up to 3.3 V. The pull-up inside the XIAO pin is about 45 kOhm, which is weak for a 15 cm wire if the sensor output has no pull-up of its own.

### 5 V version

| From | To |
|---|---|
| XIAO 3V3 | VIN of the step-up converter and LV of the level converter |
| Step-up converter VOUT (5 V) | red wire of the sensor and HV of the level converter |
| Yellow wire of the sensor | H1 of the level converter |
| L1 of the level converter | XIAO D1 |

The level converter has no ground pin. It has its own 10 kOhm pull-up resistors, so the extra resistor of the simple version is left out.

## Why it is connected this way

The step-up converter is needed in the 5 V version because the XIAO has no 5 V on battery power. Its 5V pin is connected to the USB port only.

The step-up converter takes its power from the 3V3 pin and not from the battery. The reason is the charger. With a USB cable plugged in, the XIAO itself runs from USB, and the charger feeds only what hangs on the battery pads. A converter on the battery pads would take about 25 mA from the charger all the time. A charger of this kind stops when the current falls to about one tenth of the charging current, so about 38 mA. We did not check this value in the data sheet of the charger chip. A constant load that close to the limit would delay the end of charging and start it again and again. On the 3V3 pin the converter is fed from USB during charging, and the charger sees only the battery. The cost is about 28 mA from the 3V3 pin, which can give 500 mA. Both currents are our estimates from the 15 mA of the sensor.

The level converter is needed in the 5 V version because the sensor signal can go up to 5 V and the XIAO pins work at 3.3 V. We do not know if the sensor output has its own pull-up resistor. The level converter works in both cases.

The switch is in the battery wire, so the battery is fully disconnected when the device is off. The largest current in this wire is the 380 mA charging current, and the switch is rated for 500 mA.

Pin D1 is free of the boot function. Pins D0, D8 and D9 are used during boot and stay unconnected.

## Layout in the box

The drawings are in [build-guide.html](build-guide.html): the finished device, the wiring, scale plans of the base and the lid, a section and the order of the work. Open the file in a browser.

The inside of the box is 90 x 40.4 mm and 17.65 mm high, and the lid is about 3 mm thick. The layout is our design from the Kradex drawing. It is tight, mostly in the 5 V version. Try it with the real parts and wires before gluing anything. If it does not fit, use the spare box Kradex Z76 from the parts list. Its inside is about 105 x 55 mm and 22.65 mm high, so the same layout fits with room on every side.

The box hangs on the hose with one end down, towards the sensor. This is the sensor end. The other one is the far end.

1. Cut off the four posts on the floor of the box. The battery is 34 mm wide and does not fit between them. File the stumps flat and cover them with tape, because the battery is a soft pouch and a sharp edge can pierce it.
2. Put the XIAO at the sensor end, between the two screw posts. They are 22.8 mm apart and the XIAO is 17.8 mm wide. It takes 21 mm of the length. Cut an opening of about 13 x 7 mm in the end wall for the USB-C plug. The wall is 2.5 mm thick, so the whole head of the plug must pass through it.
3. Drill a hole of about 4 mm for the sensor cable in the left side wall, 16 mm from the sensor end. Both wall openings are then at the lower end, away from beer that runs down the hose.
4. Put the battery flat on the floor behind the XIAO, pushed against the right wall, and fix it with double-sided tape. Its data sheet allows up to 52.5 x 35 x 9.5 mm, so plan with these numbers. The room is 58.6 mm long. A channel of about 4.5 mm stays along the left wall for the battery wires.
5. Remove the pin header from the display and solder the wires straight to its board.
6. Cut a window of about 24 x 13 mm in the lid, above the far half of the battery, and cover it with clear foil. Glue the display behind it with the pads towards the far end. The battery is up to 9.5 mm high and the display about 4 mm, so about 3.6 mm is left between them. Cover the solder points on the back of the display with tape, so they cannot press into the battery.
7. Cut a slot of about 6 x 2.5 mm for the slide switch in the lid, above the free far end of the box, and glue the switch behind it with epoxy, so the whole body sits in glue.
8. Drill a hole of 2 mm in the lid above the charge light of the XIAO.
9. The XIAO comes with an antenna on a short cable. Plug it in and stick it to the inside of the lid near the sensor end. In the drawings it is 40 x 20 mm, and about half of it lies above the battery. The foil of the battery weakens the signal, so test the range before gluing.
10. Lead all wires from the lid down along the left long side, so the lid opens like a book.
11. In the 5 V version the two converter boards lie in the pockets beside the XIAO: the step-up converter on the left, the level converter on the right. The level converter has 0.3 mm to the XIAO and 0.1 mm to the wall ribs. File the ribs off or stack the two boards with tape between them.

## Optional: battery level

The XIAO cannot measure its battery by itself. Two 10 kOhm resistors from the pack add this:

| From | To |
|---|---|
| First 10 kOhm resistor | between the BAT+ pad of the XIAO and XIAO D2 |
| Second 10 kOhm resistor | between XIAO D2 and ground |

Pin D2 then sees half of the battery voltage, at most 2.1 V. The two resistors take 0.2 mA, and only when the switch is on. With this the display can show the battery level. In the simple version the device can also warn before the battery gets too low for the sensor. The level does not show the exact end of charging, because the voltage is already at its top during the last phase.

One case gives a wrong reading. With the switch off and a USB cable plugged in, the pads carry the voltage of the charger and not of the battery, so the display shows a full battery.

## Things to watch

- The battery pads on the back of the XIAO are small. Use thin wire and fix it with a drop of glue, so a pull on the wire does not tear the pad off.
- The battery charges through the USB-C port of the XIAO. It charges only when the switch is on, because the switch disconnects the battery.
- The red charge light of the XIAO is hidden inside the black box. By the schematic it is on while the battery charges and goes off at the end. A 2 mm hole in the lid above the light, closed with a drop of clear glue, makes it visible. A full charge of the empty battery takes about 5 hours. This is our estimate: 1600 mAh at 380 mA, plus the slow last phase.
- The box is not sealed after cutting the window and the slot. Mount it above the sensor, where beer does not reach it.
