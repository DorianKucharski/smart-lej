# Firmware and app

Nothing here is written yet. This is the plan.

## Measurement logic

The sensor sends pulses while the liquid flows. An interrupt on the sensor pin counts the pulses and saves the time of the last one.

1. Start: the first pulse.
2. During the flow the display shows the running time.
3. When the pulses stop, the display freezes at the time of the last pulse.
4. End: 3 seconds without pulses. The result is the time from the first pulse to the last pulse.
5. If the flow comes back within those 3 seconds, the timer goes on and the pause counts into the result.
6. A measurement below 100 ml (36 pulses) is dropped as dripping.
7. The result stays on the display. The next flow starts a new measurement, without a button.

The volume comes from the pulse count: 360 pulses per litre, so 0.5 l is 180 pulses. It shows if somebody drank the whole beer.

At 15 l/min the sensor gives 90 pulses per second, so the time resolution is about 11 ms.

## Bluetooth interface

The device is a Bluetooth Low Energy peripheral with one service:

- result (notify): measurement number, time in milliseconds, volume in millilitres
- player (write): name of the player, shown on the display

Not decided yet: whether the device keeps results in memory when the phone is not connected.

## Android app

- Kotlin
- list of players
- choice of who drinks now
- each result from the device is saved to the chosen player
- ranking
- local database

The first test of the Bluetooth interface will use the ready nRF Connect app, before our own app exists.

## Battery life

About 20 hours on the 1600 mAh battery. This is an estimate for a current of about 75 mA, taken from typical values of the parts. It was not measured.
