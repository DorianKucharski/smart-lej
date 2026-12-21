# Wiring

## Mechanical part

1. Cut the hose about 10 cm above the valve.
2. Wrap PTFE tape on both threads of the flow sensor.
3. Screw one brass connector on each end of the sensor.
4. Push the hose ends on the connectors and tighten the worm clamps.
5. Check that the arrow on the sensor points down, towards the valve.
6. Strap the box to the hose above the sensor with cable ties.

## Electrical connections

Everything is soldered. There are no plugs.

| From | To |
|---|---|
| Battery plus | power switch, then the BAT+ pad of the XIAO and VIN of the step-up converter |
| Battery minus | BAT- pad of the XIAO and ground |
| Step-up converter VOUT (5 V) | red wire of the sensor and HV of the level converter |
| XIAO 3V3 pin | VCC of the display and LV of the level converter |
| Display SDA and SCL | XIAO D4 and D5 |
| Yellow wire of the sensor | HV1 of the level converter |
| LV1 of the level converter | XIAO D1 |
| All grounds | together |

## Why each extra part is there

The step-up converter is needed because the XIAO has no 5 V on battery power. Its 5V pin is the USB input, and the sensor works best at 5 V.

The level converter is needed because the sensor signal follows its supply voltage, so it goes up to 5 V. The XIAO pins work at 3.3 V. We assume this behaviour of the signal, because it is typical for this kind of sensor. The shop page does not state it.

The switch is rated for 3 A, because the charging current also goes through it. A small slide switch from the same shop is rated for only 0.3 A.

## Things to check before soldering

- D4 and D5 are the I2C pins of the XIAO. D1 for the sensor signal is our choice. Check the Seeed pinout first, because some pins of the ESP32-C3 are used during boot and must stay free.
- The battery charges through the USB-C port of the XIAO. It charges only when the switch is on, because the switch disconnects the battery.
- The enclosure is black, so the display needs a window. Cut a hole in the lid and cover it with clear foil.
- The box is not sealed after cutting the window. Mount it above the sensor, where beer does not reach it.
