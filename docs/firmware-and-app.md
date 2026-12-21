# Firmware and app

Nothing here is written yet. This is the plan.

## Measurement logic

The sensor sends pulses while the liquid flows. An interrupt on the sensor pin counts the pulses and saves the time of each one.

The firmware treats the liquid as flowing while the pulses come less than 150 ms apart. A longer gap means the flow stopped. A gap of 150 ms is a flow of 1.1 l/min, and the sensor range starts at 1 l/min.

A series counts only if it has at least 18 pulses, which is 50 ml. Shorter series are ignored everywhere: before the start, in a pause and after the end. This rule drops three things that would spoil the result. The first is the beer that fills the hose piece above the valve when the funnel is filled. The second is a single pulse from a drop or from a knock on the hose. The third is the rest that drains from the funnel after the run.

1. Start: the first pulse of the first series that counts.
2. During the flow the display shows the running time.
3. When the gap between pulses gets longer than 150 ms, the display freezes at the last pulse before the gap. Late pulses from the turbine slowing down, from foam or from the last drops do not make the result longer.
4. End: 3 seconds without a new series that counts. The result is the time from the first pulse of the first series to the last pulse of the last series.
5. If the flow comes back within those 3 seconds with a series that counts, the timer goes on and the pause counts into the result.
6. A measurement below 100 ml (36 pulses) is dropped as dripping.
7. The result stays on the display. The next flow starts a new measurement, without a button.

The values 150 ms and 18 pulses are starting points. They get their final values in tests with water and then with beer.

The volume comes from the pulse count: 360 pulses per litre, so 0.5 l is 180 pulses. It shows how much went through the sensor. A spilled beer counts the same as a drunk one.

Two limits follow from these rules. A flow slower than 1.1 l/min is not counted, so the last slow drops are cut off. Two runs less than 3 seconds apart count as one run with a pause.

At 15 l/min the sensor gives 90 pulses per second, so the time resolution is about 11 ms.

## Bluetooth interface

The device is a Bluetooth Low Energy peripheral with one service:

- result (notify): measurement number, time in milliseconds, volume in millilitres, and the player that was set when the run started
- player (write): name of the player, shown on the display

The device keeps the player from the start of the run and sends it back with the result. This way a change of the player during the run cannot move the result to the wrong person.

Not decided yet: whether the device keeps results in memory when the phone is not connected.

## Android app

- Kotlin
- list of players
- choice of who drinks now
- each result from the device is saved to the player who was chosen when the run started, also when the choice changes during the run
- ranking
- local database

The first test of the Bluetooth interface will use the ready nRF Connect app, before our own app exists.

## Battery life

About 20 hours on the 1600 mAh battery. This is an estimate for a current of about 75 mA, taken from typical values of the parts. It was not measured.

The device does not show the battery level. In the simple version the sensor is the first part to fail on a nearly empty battery, because its supply falls together with the battery.
