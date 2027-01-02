# Parts list

Prices and availability were read from the shop pages on 2026-12-21. Prices are in PLN and do not include delivery.

## Botland (electronics)

Each product page showed the status "Dostępny, wysyłka w środę" (available, ships on Wednesday) and an active "add to cart" button.

| # | Part | Role | Price | Link |
|---|---|---|---|---|
| 1 | Flow sensor FS300A, 3/4 inch thread, 1-60 l/min | detects the flow and counts the volume | 42.90 | https://botland.com.pl/czujniki-przeplywu/8895-czujnik-przeplywu-cieczy-fs300a-60lmin-gwint-34--5904422366186.html |
| 2 | Seeed XIAO ESP32-C3 | controller with Bluetooth 5.0 and a battery charger | 27.90 | https://botland.com.pl/xiao/21859-seeed-xiao-esp32-c3-wifibluetooth-seeedstudio-113991054.html |
| 3 | OLED display 0.96 inch, I2C, SSD1306, 28 x 27 mm | shows the time | 14.90 | https://botland.com.pl/wyswietlacze-i-ekrany/8866-wyswietlacz-oled-niebieski-graficzny-096-128x64px-i2c-niebieski-5904422337421.html |
| 4 | Step-up converter Pololu U1V10F5, 5 V | makes 5 V for the sensor, spare if the sensor works at 3.3 V | 23.90 | https://botland.com.pl/przetwornice-step-up/1891-u1v10f5-przetwornica-step-up-5v-12a-pololu-2564-5904422308209.html |
| 5 | Logic level converter Pololu 2595 | lowers the 5 V sensor signal to 3.3 V, spare if the sensor works at 3.3 V | 12.90 | https://botland.com.pl/konwertery-napiec/2523-konwerter-poziomow-logicznych-dwukierunkowy-4-kanalowy-pololu-2595-5903351248709.html |
| 6 | Li-Pol battery Akyga 1600 mAh, 3.7 V, 50 x 34 x 9 mm | power | 23.90 | https://botland.com.pl/akumulatory-li-pol-1s-37v/14407-akumulator-li-pol-akyga-37v-1s-1600mah-przewody-150-mm-50x34x9mm-5904422322113.html |
| 7 | Slide switch ESP1010, 12 V / 0.5 A, 10 x 2.5 x 6.5 mm | power switch | 4.90 | https://botland.com.pl/przelaczniki-suwakowe-i-przesuwne/255-przelacznik-suwakowy-esp1010-prosty-5904422372774.html |
| 8 | Enclosure Kradex Z75, 95 x 45 x 23 mm, black ABS, IP54 | smaller box, not used, because it is too small when every part sits in the base | 8.90 | https://botland.com.pl/obudowy/5323-obudowa-plastikowa-kradex-z75-95x45x23mm-czarna-5905275013739.html |
| 9 | Heat shrink tubes, 100 pieces | insulation of solder joints | 9.95 | https://botland.com.pl/rurki-termokurczliwe/5375-zestaw-rurek-termokurczliwych-100szt-rozne-kolory-5901969414615.html |
| 10 | Resistors 10 kOhm, pack of 30 | pull-up for the sensor signal and the optional battery level, up to three pieces are used | 2.60 | https://botland.com.pl/rezystory-przewlekane/20150-rezystor-justpi-tht-cf-weglowy-14w-10k-30szt-5904422329280.html |
| 11 | Diodes 1N4007, pack of 10 | one piece lowers the sensor supply in the 3.3 V test, one piece sits in the plus wire of the charging contacts | 1.00 | https://botland.com.pl/diody-prostownicze/1803-dioda-prostownicza-1n4007-1a-1000v-10szt-5903351244435.html |
| 12 | Enclosure Kradex Z76, 109 x 59.5 x 28 mm, black ABS, IP54 | box for the electronics | 9.90 | https://botland.com.pl/obudowy/6188-obudowa-plastikowa-kradex-z76-109x59x28mm-czarna-5905275013753.html |

Botland total: 183.65 PLN.

All twelve parts were ordered and have arrived. This is the state on 2026-12-23.

Three parts may stay unused, 45.70 PLN together:

- Parts 4 and 5 (36.80 PLN) stay in the drawer if the sensor passes the 3.3 V test from [wiring.md](wiring.md).
- Part 8 (8.90 PLN) is not used. With every part in the base, the parts do not fit in the small box. The reason is in [wiring.md](wiring.md).

Parts 10 and 11 are not needed if a 10 kOhm resistor and any small diode are already at hand.

Hookup wire, solder and a USB-C cable are not on the list. We assume they are at hand.

## Castorama (hose fittings)

| # | Part | Quantity | Unit price | Availability | Link |
|---|---|---|---|---|---|
| 1 | Mexen brass hose connector, 3/4 inch female thread to 19 mm hose, W97422-3419 | 2 | 5.89 | sold by Mexen, online only, active cart, delivery in 4-6 working days | https://www.castorama.pl/departments/z-czka-do-w-a-mexen-brass-mosi-na-3-4-gw-x-19-mm-w97422-3419-1-szt-/5905315937421_CAPL.prd |
| 2 | Stainless worm clamp 16-27 mm | 2 | 4.18 | sold from a local store, stock not checked | https://www.castorama.pl/opaska-slimakowa-nierdzewna-16-27-mm/5906711200607_CAPL.prd |
| 3 | PTFE thread tape Bisan, 12 m | 1 | 1.25 | sold from a local store, stock not checked | https://www.castorama.pl/tasma-p-t-f-e-bisan-standard-do-instalacji-wodnych-12-mb/5903978707009_CAPL.prd |

Castorama total: 21.39 PLN.

Botland and Castorama together: 205.04 PLN without delivery. Without the three parts that may stay unused it is 159.34 PLN.

## Materials for the sealed box

These were not checked in any shop and are not in the totals. Any DIY store has them.

- neutral silicone, a small tube: gasket under the lid, window, cable entry
- two-part epoxy glue: holds the switch and glues the lid to the flow sensor
- vaseline: keeps the gasket from sticking to the lid, and fills the slot of the switch
- clear plate of about 30 x 20 mm: thin acrylic or a piece of a clear package
- screws for the cover of the flow sensor, about 3 mm longer than the ones in it: hold the lid on the sensor. Their size is in no data sheet, so take one out and measure it first.
- sandpaper and alcohol: roughen and clean the two glued surfaces
- one hook-and-loop strap or cable tie that opens again, 30 cm or longer: needed only if no longer screws can be found. It goes around the box and the sensor. By our estimate that loop is about 25 cm long.
- foam tape and double-sided tape: hold the XIAO and the battery
- two stainless M3 screws of 10 mm, two washers, two nuts and two dome nuts: the charging contacts
- two crocodile clips and any old USB cable: the charging cable
- a Schottky diode, for example 1N5819: needed only if the battery does not get full with the 1N4007. The Botland search shows no single Schottky diode.

## Part at hand

- an active buzzer for 5 V, through-hole, about 12 mm wide: gives the sounds described in [wiring.md](wiring.md). The owner had one, so it was not bought and is not in the totals.

## Limit switches for the Bierstick version

Not ordered yet. The page was read on 2027-01-02 and marked the part as in stock. This version does not need parts 1, 4 and 5 from the Botland list and nothing from Castorama.

| Part | Price | Link |
|---|---|---|
| Small limit switch with a roller WK625, 20 x 15 x 6 mm without the lever, pins C, NO and NC, pack of 5, two are used | 11.90 | https://botland.com.pl/czujniki-krancowe/919-wylacznik-czujnik-krancowy-mini-z-rolka-wk625-5szt-5904422372958.html |

## Other ways to charge with the box closed

Not ordered, and not needed with the screw contacts. Both pages were read on 2026-12-23 and marked the part as in stock. All ways are compared in [decisions.md](decisions.md).

| Part | Price | Link |
|---|---|---|
| Qi receiver module, 5 V / 1 A, flat coil, output on two wires | 14.00 | https://botland.com.pl/moduly-zasilajace/28663-modul-odbiornika-ladowania-bezprzewodowego-5v-1a.html |
| Adafruit 5358 magnetic connector pair, 4 pins, angled, 21 x 7 x 7 mm, 36 V / 2 A | 39.90 | https://botland.com.pl/zlacza-raster-254mm/21438-diy-magnetic-connector-katowe-zlacza-magnetyczne-4-pin-adafruit-5358.html |

The Qi receiver also needs a Qi charging pad, like the ones for phones.

## Facts from the sources

Flow sensor FS300A:

- Botland page: supply voltage 3.5 V to 24 V, 15 mA at 5 V, range 1 to 60 l/min, working pressure below 1.2 MPa
- Botland page: pulse frequency f = 6 x Q, where Q is the flow in l/min, so 360 pulses per litre
- Botland page: accuracy good for hobby use, not better than 10%
- Manufacturer drawing (Foshan Shunde Zhongjiang, https://www.fszjjn.com/lang/tl/productsdetail/19.html): male G3/4 threads on both ends, thread diameter 26.1 mm, length 66 mm, width 38 mm
- Manufacturer drawing: 150 mm cable with a three-pin plug. Red is supply, black is ground, yellow is the pulse output.
- Botland page, read on 2026-12-23: the material is "plastik" and the size is 65 x 40 x 40 mm. The kind of plastic and the cover screws are not described.
- Seeed sells a sensor of the same kind and gives a minimum of 4.5 V for it (https://wiki.seeedstudio.com/G3-4_Water_Flow_sensor/). So 3.5 V is the best case, and 3.3 V is below every published value.

Seeed XIAO ESP32-C3 (https://wiki.seeedstudio.com/XIAO_ESP32C3_Getting_Started/ and the schematic v1.3 linked there):

- 21 x 17.8 mm, Bluetooth 5.0, 44 uA in deep sleep
- the antenna is a separate part on a short cable and comes with the board
- built-in Li-Pol charger with a charging current of 380 mA
- no battery level measurement on the board. Seeed shows a way with two resistors on an analog pin.
- the 5V pin is connected to the USB port only. A diode blocks the battery from it, so the pin has no voltage on battery power.
- the wiki allows 5 V from an outside source on the 5V pin, with a diode between the source and the pin
- schematic v1.3 (https://files.seeedstudio.com/wiki/XIAO_WiFi/Resources/XIAO_ESP32C3_v1.3_SCH_260116.pdf, read on 2026-12-23): the 5V pin is the supply line of the USB port. Behind a fuse of 500 mA this line feeds the charger. The battery reaches the 3.3 V regulator by another path, through a transistor, and a diode keeps it away from the USB line.
- with a USB cable plugged in, the board runs from USB and the charger feeds only what is connected to the BAT pads
- the boot pins are GPIO2, GPIO8 and GPIO9, which are D0, D8 and D9. Pin D1 is GPIO3. Pins D4 and D5 are the I2C pins.

Li-Pol battery Akyga 1600 mAh (Botland page and the Akyga data sheet): protection circuit built in, standard charging current 0.8 A, maximum 1.6 A. The 380 mA of the XIAO charger is well below both. The data sheet allows a size of up to 52.5 x 35 x 9.5 mm, a bit more than the 50 x 34 x 9 mm from the shop page.

Slide switch ESP1010 (Botland page): one pole, two positions, 12 V / 0.5 A. That is above the 380 mA charging current, which is the largest current in the battery wire.

Enclosure Kradex Z75 (Kradex drawing, https://botland.cz/attachment/3672-z75pdf): the inside is 90 x 40.4 mm and 17.65 mm high. There are four posts in the corners and four more posts on the floor.

Enclosure Kradex Z76 (Kradex drawing, https://www.kradex.com.pl/products/332/Z76.pdf, read on 2026-12-23):

- outside 109.9 x 59.9 x 28.3 mm, inside 105.4 x 55.55 mm and 22.65 mm high
- side walls about 2.15 mm, end walls about 2.2 mm, floor 2.5 mm
- four screw posts in the corners, 6.65 mm wide. Between two posts of one end 37.9 mm are free.
- four posts on the floor, 6.25 mm wide and 5.8 mm high, about 35 mm from each end. Between two of them 38.2 mm are free.
- two pairs of ribs on each side wall. Their place is not dimensioned in the drawing.
- the lid is a plate of 3.15 mm with a lip of 1.85 mm that goes inside the walls
- the lid has four countersunk holes of 3.65 mm, 44.35 mm apart across and 94.1 mm apart along. The lid screws go in through the lid into the posts.
- the Kradex page lists the box as IP54 and without a gasket

OLED display (Botland page): works from 3.3 V to 5 V and has a pin header.

## Not confirmed yet

- The worm clamps fit a hose with an outer diameter up to 27 mm. Measure the hose before buying.
- The height of the slider on the switch is not on the shop page. If it is too short to reach through the end wall of about 2.2 mm, the wall must be thinned around the slot.
- The place of the ribs on the side walls of the Z76 was read from the picture in the drawing.
- The size of the coil of the Qi receiver is not on the shop page.
- The thickness of the display is not on the shop page. We assume about 4 mm without the pin header.
- The size of the XIAO antenna is not on the shop page.
- The size and the number of the cover screws of the flow sensor are on no page.
