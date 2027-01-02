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

Result on 2026-12-30: the sensor worked at 3.3 V and gave no pulses with the diode, at about 2.6 V. So the device is built in the 5 V version. The numbers are in [decisions.md](decisions.md).

## Mechanical part

1. Cut the hose as close above the valve as the connectors allow. A piece of about 4 cm is enough for the two hose ends. When the funnel is filled, the beer that fills the space between the sensor and the valve flows through the sensor. Each centimetre of hose holds 2.8 ml, which is one pulse. The lower half of the sensor, the connector and the valve hold some more, and we do not know how much. The firmware starts the timer only on a series of at least 18 pulses. After the build, fill the funnel a few times and read the pulse count. If it comes close to 18, raise the start limit in the firmware to at least one and a half times the highest count.
2. Wrap PTFE tape on both threads of the flow sensor. The threads are straight, so a flat 3/4 inch rubber washer inside each connector seals better, if you have one.
3. Screw one brass connector on each end of the sensor by hand. The sensor is plastic, so do not use a wrench. Stop where the flat sides of the two nuts line up. From now on the sensor with its two connectors is one fixed module.
4. Push the hose ends on the connectors and tighten the worm clamps. Turn the screw housings of the clamps so that they do not cover the lid screws of the box.
5. Check that the arrow on the sensor points down, towards the valve.
6. The box sits on the sensor. Its lid is glued and screwed to the cover of the sensor, and the base with the window points to the front. The steps are in the section "Box on the sensor".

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
| Plus charging contact | diode, then the 5V pad of the XIAO. The stripe of the diode points to the XIAO. |
| Other charging contact | ground |

The order of the pads, read from the product photos of Botland and Pololu on 2026-12-30:

- display, with the glass towards you and the pads at the top, from the left: GND, VCC, SCL, SDA. The table on the shop page lists VCC first, but that is not the order on the board.
- step-up converter, with the parts towards you and the pads at the bottom, from the left: VIN, GND, VOUT.

Swapped GND and VCC can destroy the display, so read the print on the board before soldering.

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

The drawings are in [build-guide.html](build-guide.html): the finished device, the wiring, a scale plan of the base, a section, the seals, the charging and the order of the work. Open the file in a browser.

The box is the Kradex Z76. Its inside is 105.4 x 55.55 mm and 22.65 mm high. Every part is fixed in the base. No part is mounted on the lid. The lid is glued and screwed to the flow sensor, and only the sensor cable passes through it. The floor of the base is the front of the device, with the window of the display. The lid is the back.

The smaller Kradex Z75 does not work for this layout. The display and the battery are both too wide to lie between its screw posts, so they must share the 72 mm between the posts at the two ends. Together they are 80.5 mm long.

The layout is our design from the Kradex drawing. Try it with the real parts and wires before gluing anything. The sheet `docs/build-templates-a4.pdf` has this layout and the holes of the box as 1:1 templates. Print it at 100 % and check that both rulers on it are 100 mm long.

The box sits on the sensor with one end down, towards the valve. This is the lower end. The other one is the upper end. Left and right are meant as you look into the open base from the back.

1. Leave the first 22 mm from the lower end free. The switch and the two charging contacts sit there. In the 5 V version the two converter boards lie flat on the floor of this bay.
2. The sensor cable comes in through the lid. In the drawings its hole lies between the display and the battery. It is 48.5 mm from the lower end wall and 5.5 mm from the left inner wall. On the real sensor the hole goes where the cable leaves the cover. Make it only as wide as the cable, about 4 mm.
3. Cut a slot of about 6 x 2.5 mm for the slider of the switch in the lower end wall. Its middle is about 41 mm from the left inner wall. Glue the body of the switch to the inside of the wall with epoxy. The wall is about 2.2 mm thick.
4. Cut a window of about 24 x 13 mm in the floor, centred across the width. Its lower edge is 27 mm from the inner face of the lower end wall. Trace the lit area of your display before you cut.
5. Remove the pin header from the display and solder the wires straight to its board. Lay the display face down over the window, with the pads towards the upper end, and fix it at its edges with hot glue. It takes the length from 22 to 50 mm.
6. Put the battery flat on the floor behind the display, between the two upper screw posts. Fix it with two small pieces of double-sided tape. Its data sheet allows up to 52.5 x 35 x 9.5 mm, so plan with these numbers. The posts are 37.9 mm apart. Only 1 mm of length is left at the upper wall.
7. Stick the XIAO on top of the battery with two strips of foam tape, at the end near the display. The USB port points to the lower end. The battery wires run between the strips to the pads on the underside. The stack is 16.2 mm high, so 6.4 mm stay free under the lid. A USB plug in the port lies above the display.
8. The four posts on the floor stay. The wires of the charging contacts run up the left side, between the posts and the display. The two battery wires run along the right side. Each channel is about 5.4 mm wide. The three sensor wires are joined next to the XIAO, on its left side. About 8 cm of the cable stays inside, folded on the free part of the battery, so the base can be lifted off the lid.
9. The XIAO comes with an antenna on a short cable. Stick it to the inside of the right side wall, between the lower end and the upper edge of the display. In the drawings it is 40 x 20 mm. Cut off the two ribs on that part of the wall first. The wall is 20.8 mm high under the lip of the lid, so the antenna has 0.8 mm of play.

## Box on the sensor

The box sits on the flow sensor and not on the hose. This keeps the stiff part of the bong short, because the box adds no length of its own. The lid stays on the sensor for good. The base with all the electronics comes off with the four lid screws.

1. The lid goes on the cover of the sensor. This is the side with the small screws and the cable. The flat side with the arrow is flush with the connectors, so a box glued there would block them.
2. Put the sensor in the middle of the lid, with the hose along the box. Then both connectors stay free, and the four lid screws stay in reach beside the hose. By the Kradex drawing their heads are 22.2 mm from the centre line of the lid.
3. Mark the cover screws and the cable exit with a pencil rubbing of the cover on template 2 of the template sheet. Put the rubbing into the inner side of the lid, because on the outer side it would be mirrored. Drill a hole for each screw and a hole of about 4 mm for the cable.
4. Make the silicone gasket of the lid now, while the lid is still loose. The next section describes it.
5. Sand the outer side of the lid and the cover of the sensor, and wipe both with alcohol.
6. Take out the cover screws and keep the cover pressed down, so nothing under it moves. Spread epoxy on the cover, push the cable through its hole and lay the lid on.
7. Put longer screws through the lid from the inside into the old screw holes. They must be about 3 mm longer than the old ones, because the lid is 3.15 mm thick.
8. Let the glue cure for a day. Then run water through the sensor and check that it stays dry outside.

To open the box, take out the four lid screws from the sensor side. The base comes off to the front and hangs on the folded cable.

The size of the cover screws is not in the data of the sensor. Take one out and measure it before buying. If no longer screws can be found, glue the lid with epoxy and add one strap around the box and the sensor, beside the window. We do not trust hot glue alone for this joint, because it can let go of smooth plastic under a knock. We did not test it.

## Sealing the box

Beer runs over the box, so every opening is sealed. One tube of neutral silicone and a little epoxy are enough.

1. Lid: a gasket formed from silicone. Lay a bead on the rim of the base and a ring on top of each screw post. Rub a thin film of vaseline on the underside of the lid. Screw the lid on until the silicone just spreads, and let it cure for a day. The gasket then sticks to the base only. Do this before the electronics go in and before the lid is glued to the sensor.
2. Window: a clear plate of about 30 x 20 mm, cut from thin acrylic or from a clear package. Glue it over the window from outside, with glue all around the edge.
3. Openings in the lid: silicone around the cable on both sides of the lid, and a small cable tie on the inside against pulling. The holes of the sensor screws lie under the glued cover, so the epoxy closes them.
4. Switch: the body sits in epoxy, and vaseline is pressed into the slot around the slider. This is the weakest seal of the box.
5. Charging contacts: each screw fills its own hole, with silicone in the hole and under the washer on the outside.

The switch and the charging contacts are in the end wall that points down, so beer that runs down the box drips off below them. The cable hole is in the lid, right next to the sensor.

Before the first party, close the empty box with a piece of dry paper inside and hold it under the tap for a minute. The paper must stay dry. The box is made for spilled beer and a rinse, not for lying under water.

Do not fill the box with resin. The battery is a soft pouch and needs room. A potted board cannot be repaired or loaded with new firmware, and the USB port and the switch cannot be covered anyway. Hot glue is fine for holding wires and the cable, but keep it away from the battery.

## Charging

The box has no open charging port. Two screws in the lower end wall are the charging contacts, and a USB cable with two clips goes on them. The box stays closed and in its place on the sensor.

How the contacts are made:

1. Drill two holes of 3 mm in the lower end wall, 11 mm apart, about 17 mm from the floor. They are 15 and 26 mm from the left inner wall. The slot of the switch starts 38 mm from that wall, so about 10 mm of wall stays between the nearer hole and the slot.
2. Put a stainless M3 screw of 10 mm through each hole from the inside, with the bare end of a wire clamped under its head. Solder does not hold on stainless steel.
3. Put silicone into the hole and under a washer on the outside, and tighten a nut on it. A dome nut on top covers the sharp end. The plain nut does the clamping, because a dome nut alone can hit the end of the screw before it is tight.
4. Mark the contact at 26 mm with red paint. This is the plus contact.
5. Solder a diode into the wire of the plus contact, with its stripe towards the XIAO, and join the wire to the 5V pad. Join the wire of the other contact to ground.

How the cable is made: cut the small plug off any USB cable. The red wire inside is 5 V and the black wire is ground. Solder a crocodile clip to each, and mark the clip on the red wire.

To charge:

1. Wipe the two contacts dry. With 5 V on wet contacts the plus contact corrodes.
2. Put the marked clip on the plus contact and the other clip on the second contact. Plug the cable into a USB charger.
3. Move the switch to on. The switch disconnects the battery, so it charges only with the switch on.
4. Charge for about 5 hours from empty. This is our estimate: 1600 mAh at 380 mA, plus the slow last phase. The charger of the XIAO stops by itself. The red charge light is inside the box and cannot be seen with the box closed.

Why this is safe in beer:

- The contacts carry no voltage while the device runs on its battery. By the Seeed schematic the 5V pad is the supply line of the USB port, and the battery cannot reach it. So nothing flows between the contacts, at any distance.
- The same schematic shows that the charger takes its supply from this line, behind a fuse of 500 mA. So 5 V on the 5V pad charges the battery the same way as the USB port. We did not test it on the board.
- If the clips are swapped, the diode blocks the current and nothing happens.

The diode decides if the battery gets full. The 1N4007 from the parts list takes about 0.8 V, so the charger may get too little. Test it with the box open: with the clips on, the red light on the XIAO must come on. If it stays off, or the battery does not last, use a Schottky diode, for example a 1N5819. It takes about 0.4 V.

The USB-C port inside still charges the battery too. It needs the box open, so it is the way for new firmware and a spare way to charge. A full battery lasts about 20 hours with the switch on. This is an estimate and was not measured.

## Optional: battery level

The XIAO cannot measure its battery by itself. Two 10 kOhm resistors from the pack add this:

| From | To |
|---|---|
| First 10 kOhm resistor | between the BAT+ pad of the XIAO and XIAO D2 |
| Second 10 kOhm resistor | between XIAO D2 and ground |

Pin D2 then sees half of the battery voltage, at most 2.1 V. The two resistors take 0.2 mA, and only when the switch is on. With this the display can show the battery level. In the simple version the device can also warn before the battery gets too low for the sensor. The level does not show the exact end of charging, because the voltage is already at its top during the last phase.

One case gives a wrong reading. With the switch off and a USB cable plugged in, the pads carry the voltage of the charger and not of the battery, so the display shows a full battery.

## Buzzer

A small buzzer gives a sound when the device is ready, when the timer starts and when a result is saved. The signals are listed in [firmware-and-app.md](firmware-and-app.md). It must be a buzzer with its own generator, also called an active buzzer, made for 5 V.

| From | To |
|---|---|
| Buzzer plus, the longer leg, purple wire | XIAO D10 |
| Buzzer minus, the shorter leg, black wire | ground |

The buzzer hangs straight on the pin, with no other part. The firmware sets the pin to its strongest drive for this. A buzzer of this size takes up to 30 mA at 5 V, by the data sheet of the common TMB12A05. On the pin it gets 3.3 V at most, so it takes less and is quieter. We did not measure the current of the buzzer in this build.

Test the buzzer before soldering. Hold its longer leg on the 3V3 pin and the other leg on GND. If it stays silent, it does not work at 3.3 V and needs the transistor described below.

The buzzer sits on the floor of the base, in the left corner of the lower bay. Its middle is 16.5 mm from the lower end wall and 6 mm from the left wall. Take the sticker off the sound hole, if there is one. Glue the buzzer with the sound hole against the floor, with hot glue on the rim only. The floor is the front of the device, so the sound leaves to the front. Do not drill a hole for it, because every hole is one more seal. The closed box damps the sound, and we did not test how loud it is.

A louder way needs one small NPN transistor, for example a BC547, and a 1 kOhm resistor. The buzzer plus goes to the BAT+ pad and the buzzer minus to the collector. The emitter goes to ground, and the base goes through the resistor to D10. The buzzer then gets the battery voltage, 3.0 to 4.2 V, and the pin carries about 3 mA. The legs of transistors differ, so check the data sheet of yours.

A voltage regulator like the 7805 cannot replace the transistor. It is not a switch, and it needs about 7 V at its input to make 5 V.

## Bierstick version

This version times a Bierstick with two limit switches. It has no flow sensor, no step-up converter and no level converter. The battery, the power switch, the display, the buzzer and the charging contacts are connected as above.

Use small switches with a lever and three pins: C, NO and NC. NO closes when the lever is pressed. NC stays free.

| From | To |
|---|---|
| Start switch, pin C | ground |
| Start switch, pin NO | XIAO D3 |
| End switch, pin C | ground |
| End switch, pin NO | XIAO D7 |

No resistors are needed, because the firmware turns on the pull-ups inside the XIAO. D2 stays free for the optional battery level. D6 is not used, because the XIAO sends its boot messages on it and a pressed switch would short it to ground.

### Where the switches go

The Bierstick has an outer tube with the mouthpiece at one end and a collar at the other end. The plunger is a thinner tube that slides through the collar and has a round end plate outside. We know this from the drawings in the [design patent D593,801](https://patents.google.com/patent/USD593801S1/en) and from one photo. We did not measure a real one.

Both switches sit on the collar, outside the tube. So no switch touches the beer inside, and no wire goes to the moving part.

1. End switch: its lever points to the end plate. The plate presses it when the plunger is fully in. Set it so that it clicks just before the plate touches the collar, so the collar takes the force and not the switch.
2. Start switch: its roller touches the side of the plunger. Pull the plunger fully out and put a narrow ring of tape on it, right under the roller. The ring presses the lever only in this position.
3. The ring must pass through the collar when the plunger goes in. We do not know how wide the gap is, so try it first with one layer of tape. If the ring does not fit, leave it out. Tie a thin cord between the end plate and the lever, just long enough to pull the lever when the plunger is fully out.

Test the switches before you glue them. Connect the XIAO over USB, open the serial monitor at 115200 baud and move the plunger slowly. Fully out must print `switch start pressed`, and fully in must print `switch end pressed`. A full run must print one line that starts with `run`.

The switches are not sealed. Solder the wires, cover the pins with heat shrink tube and put the switches on the side of the collar that stays up. Take them off or keep them dry when you wash the tube.

## Things to watch

- The battery pads on the back of the XIAO are small. Use thin wire and fix it with a drop of glue, so a pull on the wire does not tear the pad off.
- The XIAO lies on the battery. The foam tape must cover the solder points on its underside, so they cannot press into the pouch.
- The seals were not tested. Do the test under the tap before the first use.
- Dry the box before you open it, so no beer drips inside.
- The lid screws are reached from the sensor side, beside the hose. Try it with a screwdriver before the lid is glued.
- The glue between the lid and the sensor was not tested. The cover screws through the lid are the second hold.
