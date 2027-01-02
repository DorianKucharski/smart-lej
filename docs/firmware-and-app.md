# Firmware and app

The firmware is written and is in `firmware/smart_lej`. It runs on the real device, and its measurement logic passes tests on a computer. The Android app is written and is in `android`. It builds and its tests pass.

## Measurement logic

The sensor sends pulses while the liquid flows. An interrupt on the sensor pin counts the pulses and saves the time of each one.

The firmware treats the liquid as flowing while the pulses come less than 150 ms apart. A longer gap means the flow stopped. A gap of 150 ms is a flow of 1.3 l/min, and the sensor range starts at 1 l/min.

A series is a row of pulses that come less than 150 ms apart.

The timer starts only on a series of at least 18 pulses, which is 57 ml. This keeps two things out of the result. The first is the beer that fills the space between the sensor and the valve when the funnel is filled. The second is a single pulse from a drop or from a knock on the hose. The start limit must stay well above the pulse count of a filling, which is measured after the build.

When no run is going on, the display shows READY next to the last result. The valve is opened only when READY is on. If a filling starts the timer anyway, the device drops this run after 3 seconds, because it is below 100 ml, and READY comes back.

After the start, a later series counts if it has at least 9 pulses, which is 25 ml. This limit is a compromise. A lower limit lets the rest that drains from the funnel after the run add seconds to the result. A higher limit cuts off the real end of a run when foam stops the flow for a moment.

1. Start: the first pulse of the first series of at least 18 pulses.
2. During the flow the display shows the running time and the volume.
3. When the gap between pulses gets longer than 150 ms, the display freezes at the last pulse before the gap. Single late pulses from the turbine slowing down or from the last drops do not make the result longer.
4. End: 3 seconds without a new series that counts. The result is the time from the first pulse of the first series to the last pulse of the last series that counts.
5. If the flow comes back within those 3 seconds with a series of at least 9 pulses, the timer goes on and the pause counts into the result.
6. A measurement below 100 ml (32 pulses) is dropped as dripping.
7. The result stays on the display. The next flow starts a new measurement, without a button.

The values 150 ms, 18 pulses and 9 pulses are starting points. They get their final values in tests with water and then with beer. The test log should hold the time of every pulse, so the rules can be tried on real runs.

The volume comes from the pulse count: 318 pulses per litre, so 0.5 l is 159 pulses. The shop page gives 360, but four runs with 1 l of water on 2026-12-30 gave between 303 and 333, and 318 is their mean. So the shown volume can be off by about 5%. It shows how much went through the sensor. A spilled beer counts the same as a drunk one.

Three limits follow from these rules. A flow slower than 1.3 l/min is not counted, so the last slow drops are cut off. Two runs less than 3 seconds apart count as one run with a pause. Somebody who drinks only in gulps smaller than 57 ml never starts the timer.

At 15 l/min the sensor gives about 80 pulses per second, so the time resolution is about 13 ms.

## Measurement logic of the Bierstick version

One firmware serves both versions. It reads the flow sensor and the two limit switches all the time, and a device has only one of them connected. Inputs without a part stay quiet, because the pins have pull-ups.

The start switch is pressed when the plunger is fully out. The end switch is pressed when the plunger is fully in.

1. The stick counts as loaded when the start switch is pressed for 0.5 seconds and the end switch is free. The device gives the ready beep and the display shows GO.
2. The run starts at the moment the plunger leaves the start switch.
3. The run ends when the end switch is pressed and stays pressed for 30 ms. The 30 ms are not in the result. They only filter out a knock on the switch.
4. If the plunger comes back to the start switch for 30 ms, the run is cancelled and the stick is loaded again. So a small move while you fill the tube does no harm.
5. A run below 0.3 seconds is dropped as a mistake. A run that does not reach the end within 60 seconds is dropped too.
6. The next run needs the plunger fully out again.

The contacts of a switch bounce for a few milliseconds, so the result can be off by about that much.

Each run is saved with 500 ml, because the switches cannot measure the volume. Fill the tube with one 0.5 l beer. For another portion change `stickPortionMl` in `StickDetector.h`. The app ranks only runs of at least 400 ml.

The Bierstick holds up to 24 US ounces, which is about 710 ml, by a [product page](https://thegadgetflow.com/product/revolutionary-drinking-device/). With 0.5 l inside, the first part of the move pushes out air. This time is in the result.

The limits of 0.5 seconds, 30 ms, 0.3 seconds and 60 seconds are our own choice. They were not tuned on real runs.

## Sounds

The buzzer on pin D10 gives three signals.

| When | Sound |
|---|---|
| The device is ready after power on | one short beep of 60 ms |
| The Bierstick is loaded, so the run can start | one short beep of 60 ms |
| The timer started | one long beep of 200 ms |
| A run ended and its result was kept | two beeps of 120 ms with a gap of 120 ms |

With the flow sensor the start beep comes when the first series reaches 18 pulses, so about 0.2 seconds after the real start at full flow. The two beeps come 3 seconds after the last flow, when the result is final. With the limit switches both signals come at once. A dropped run gives no end signal.

The buzzer has its own generator, so the firmware only switches the pin on and off. The wiring is in [wiring.md](wiring.md).

## Bluetooth interface

### How the phone connects

There is no button and no pairing mode. The device is a Bluetooth Low Energy peripheral.

1. After power on, the device advertises all the time, under the name `SmartLej` and with the identifier of its service. Advertising costs little next to the board and the display, so it never stops.
2. The app scans for the service identifier, finds the device and connects by itself. There is no pairing in the phone settings and no PIN. Android asks once if the app may use Bluetooth.
3. After connecting, the app turns on notifications of the result. From then on the device sends each finished run at once.
4. When the connection is lost, the device advertises again and the app connects again by itself.
5. Runs measured without a phone wait in the device. It keeps the last 20 and sends them, oldest first, when a phone connects and turns on notifications. They are kept in working memory only, so they are lost when the device is switched off.

The display shows `BT` when a phone is connected and waits for results. A watch alone does not count, because it does not save the results. Without a phone it shows `no BT`, or `kept 3` when three runs wait for a phone.

Two limits follow from this. Any phone in range with the app can connect, because there is no pairing. Up to three devices can be connected at once, for example a phone and a watch.

### Service

Service identifier: `7b1d0001-5c3a-4e2b-9f6a-2d8c41e0b7a5`

| Characteristic | Identifier | Access | Content |
|---|---|---|---|
| result | `7b1d0002-5c3a-4e2b-9f6a-2d8c41e0b7a5` | read, notify | one finished run |
| player | `7b1d0003-5c3a-4e2b-9f6a-2d8c41e0b7a5` | read, write | name of the player in UTF-8, shown on the display |
| live | `7b1d0004-5c3a-4e2b-9f6a-2d8c41e0b7a5` | read, notify | the time and the volume at this moment |

Bytes of the result, numbers with the lowest byte first:

| Bytes | Content |
|---|---|
| 0-1 | measurement number, counted from 1 after power on |
| 2-5 | time in milliseconds |
| 6-7 | volume in millilitres |
| 8-19 | player that was set when the run started, 0 to 12 bytes of UTF-8 |

The result is at most 20 bytes, so it fits one notification without any setting on the phone. For this reason the device cuts the player name to 12 bytes, between two characters. Letters with Polish marks take 2 bytes each.

The device keeps the player from the start of the run and sends it back with the result. This way a change of the player during the run cannot move the result to the wrong person.

Bytes of the live reading, numbers with the lowest byte first:

| Bytes | Content |
|---|---|
| 0 | state: 0 ready, 1 the liquid flows, 2 the flow stopped and the device waits for the end of the run |
| 1-4 | time in milliseconds |
| 5-6 | volume in millilitres |
| 7-8 | number of the last saved run |

During a run the device sends the live reading 10 times per second, and when it is ready once per second. When the state changes, it sends the reading at once. In the ready state the time and the volume are from the last saved run, so a device that only shows the numbers does not need the result characteristic. The run starts after 57 ml, so the first reading of a run comes a moment after the flow starts, with the right time.

A run is removed from the device when it is sent. The device does not wait for a confirmation from the app, so a run sent in the moment the connection breaks can be lost.

## Building the firmware

The code is an Arduino sketch for the board `esp32:esp32:XIAO_ESP32C3`. It needs the ESP32 board package and one library, U8g2, for the display. The Bluetooth library is part of the board package. The code was compiled with version 3.3.12 of the board package and version 2.36.19 of U8g2. It uses the subscription event of the Bluetooth library in this version, so an older board package may not compile it.

With the Arduino command line tool, from the repository root:

```
arduino-cli core install esp32:esp32
arduino-cli lib install U8g2
arduino-cli compile --fqbn esp32:esp32:XIAO_ESP32C3 firmware/smart_lej
arduino-cli upload --fqbn esp32:esp32:XIAO_ESP32C3 -p /dev/ttyACM0 firmware/smart_lej
```

The measurement rules, the result bytes and the sound patterns have tests that run on a computer:

```
g++ -std=c++17 -o /tmp/host_tests firmware/test/host_tests.cpp firmware/smart_lej/RunDetector.cpp firmware/smart_lej/ResultPayload.cpp firmware/smart_lej/LiveReading.cpp firmware/smart_lej/PayloadBytes.cpp firmware/smart_lej/SignalPattern.cpp firmware/smart_lej/StickDetector.cpp
/tmp/host_tests
```

Over USB the firmware prints the time of every pulse, every change of a limit switch and every finished run at 115200 baud. This is the test log for tuning the limits.

The firmware does not read the battery level yet.

## Android apps

There are two apps in `android`: one for the phone in `app` and one for a watch in `wear`. Both use the same Bluetooth code from `link`.

### Phone

The phone app is written in Kotlin with Jetpack Compose, keeps its data in a local Room database and talks to the device with the Bluetooth classes of Android, without an extra library.

It is built for one phone, a Google Pixel 11 Pro. It compiles against Android 37.2 and targets API level 37. The lowest supported level is API 33, because the app uses the Bluetooth calls added there.

What it does:

- Drink tab: the state of the connection, the choice of who drinks now, the last run in large digits and the 20 most recent runs. During a run the large digits show the running time and the volume. A run can be deleted, for example after a spill. The screen stays on while this tab is open.
- Players tab: add and delete players. Deleting a player deletes the runs of this player too.
- Google Health section in the Players tab: the Set up button opens a list where you choose which player is the owner of the phone. This does not change who drinks now. The section shows only on Android 17 and newer. See below.
- Ranking tab: the best time of each player, fastest first. Only runs of at least 400 ml count, so a short sip cannot win. The limit is our choice and is one constant in the code.
- About tab: links to the build guide and to this repository. They open in the browser.

How it works with the device:

- The app asks once for the Bluetooth permission. Then it scans for the service of the device, connects and turns on notifications, as described above. After a lost connection it scans again.
- It connects only while it is on the screen. Runs made while the phone is locked wait in the device and arrive when the app is opened again.
- When a player is chosen, the app writes the name to the device, cut to 12 bytes the same way the device cuts it. A result is saved to the player whose cut name is equal to the name in the result. For this reason the app does not accept two players whose names are equal in their first 12 bytes.
- The device has to confirm each written name. When the write is refused, the app writes again after 0.5 seconds. When there is no answer for 3 seconds, the app drops the connection, connects again and writes the name again. A line below the names says whether the device has the choice.
- The running time and the volume come from the `live` characteristic. With older firmware, which does not have it, the app works as before and shows only finished runs.
- A result with no name, or with a name of a deleted player, is saved without a player. It shows in the recent runs and not in the ranking.
- The time of a run in the database is the time when the phone received it. For a run that waited in the device this is later than the real time.

How it works with Google Health:

- The app writes to Health Connect, the store for health data that is built into Android. Google Health reads from it when the sync with Health Connect is on in Google Health. No extra library is needed.
- Only runs that arrive after the player was chosen are written. A run that waited in the device counts too, with the time when the phone received it. Runs of other players and runs without a player stay in SmartLej.
- One run gives two records: a meal called "Beer" with the calories, and an alcohol record with the volume. The [help page of Google Health](https://support.google.com/googlehealth/answer/14506680), read on 2026-12-31, lists nutrition among the data it reads and does not mention alcohol. So for now the alcohol shows only in Health Connect.
- SmartLej does not know what is in the funnel. It counts every run as a beer with 5% alcohol and 43 kcal per 100 ml. Both numbers are our estimate for a light beer and are constants in the code.
- Deleting a run or a player in SmartLej deletes the records from Health Connect too. This needs the same permission as writing. Without it the records stay and can be deleted in the Health Connect settings.
- When Health Connect refuses a write or a delete, the app writes this to the system log and does not try again.
- The app asks only for the permission to write these two records. It does not read health data.

### Watch

The watch app is made for a Google Pixel Watch and needs Wear OS 4 or newer. It connects straight to the device, so the phone does not have to be near.

- It shows the time and the volume during a run, and the last run after it.
- It vibrates once when a run starts and twice when the device saves the run. A dropped run gives no vibration.
- The screen stays on for 5 minutes after the last run or after the app is opened. Then the watch turns it off as usual, which also closes the connection.
- It does not save anything and does not take results from the phone. Players and the ranking are only on the phone.
- It needs firmware with the `live` characteristic. With older firmware it keeps looking for the device.

### Building

The texts in both apps are in English.

Building, from the `android` folder, with a JDK from version 17 and the Android SDK (platform 37.2) in `ANDROID_HOME`:

```
./gradlew testDebugUnitTest lintDebug assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The watch app is installed over Wi-Fi. The watch and the computer must be in the same network:

1. On the watch open Settings, System, About, Versions and tap the build number 7 times.
2. In Settings, Developer options turn on ADB debugging and Wireless debugging.
3. In Wireless debugging choose Pair new device. Use the address and the code from this screen in `adb pair`.
4. Go back one screen. Use the address from there in `adb connect`, because its port is different.

```
adb pair <address from the pairing screen>
adb connect <address from the Wireless debugging screen>
adb -s <the same address as in connect> install -r wear/build/outputs/apk/debug/wear-debug.apk
```

Turn off Wireless debugging after the install, because it uses the battery.

A build for a release needs the signing key of the owner, which is not in the repository. Set `SMART_LEJ_KEYSTORE_FILE` to the path of the key file and `SMART_LEJ_KEYSTORE_PASSWORD` to its password:

```
./gradlew assembleRelease
```

The files are `app/build/outputs/apk/release/app-release.apk` and `wear/build/outputs/apk/release/wear-release.apk`. Without the two variables the build gives unsigned files, which a phone and a watch do not install. Every release must have the same key, because Android does not accept an update with another one.

Android Studio can open the `android` folder as well. Versions used: Android Gradle plugin 9.5.3, Kotlin 2.5.0, Gradle 9.9.4, Compose BOM 2026.12.00, Wear Compose 1.7.2, Room 2.8.5.

The first test of the Bluetooth interface can still use the ready nRF Connect app, to see the raw bytes.

## Battery life

About 20 hours on the 1600 mAh battery. This is an estimate for a current of about 75 mA, taken from typical values of the parts. It was not measured.

The device shows the battery level only with the optional two resistors from wiring.md. In the simple version the sensor is the first part to fail on a nearly empty battery, because its supply falls together with the battery. With the battery level the device can warn before that happens.
