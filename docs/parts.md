# Parts list

Prices and availability were read from the shop pages on 2026-12-21. Prices are in PLN and do not include delivery.

## Botland (electronics)

Each product page showed the status "Dostępny, wysyłka w środę" (available, ships on Wednesday) and an active "add to cart" button.

| # | Part | Role | Price | Link |
|---|---|---|---|---|
| 1 | Flow sensor FS300A, 3/4 inch thread, 1-60 l/min | detects the flow and counts the volume | 42.90 | https://botland.com.pl/czujniki-przeplywu/8895-czujnik-przeplywu-cieczy-fs300a-60lmin-gwint-34--5904422366186.html |
| 2 | Seeed XIAO ESP32-C3 | controller with Bluetooth 5.0 and a battery charger | 27.90 | https://botland.com.pl/xiao/21859-seeed-xiao-esp32-c3-wifibluetooth-seeedstudio-113991054.html |
| 3 | OLED display 0.96 inch, I2C, SSD1306, 28 x 27 mm | shows the time | 14.90 | https://botland.com.pl/wyswietlacze-i-ekrany/8866-wyswietlacz-oled-niebieski-graficzny-096-128x64px-i2c-niebieski-5904422337421.html |
| 4 | Step-up converter Pololu U1V10F5, 5 V | makes 5 V for the sensor from the battery | 23.90 | https://botland.com.pl/przetwornice-step-up/1891-u1v10f5-przetwornica-step-up-5v-12a-pololu-2564-5904422308209.html |
| 5 | Logic level converter Pololu 2595 | lowers the 5 V sensor signal to 3.3 V | 12.90 | https://botland.com.pl/konwertery-napiec/2523-konwerter-poziomow-logicznych-dwukierunkowy-4-kanalowy-pololu-2595-5903351248709.html |
| 6 | Li-Pol battery Akyga 1600 mAh, 3.7 V, 50 x 34 x 9 mm | power | 23.90 | https://botland.com.pl/akumulatory-li-pol-1s-37v/14407-akumulator-li-pol-akyga-37v-1s-1600mah-przewody-150-mm-50x34x9mm-5904422322113.html |
| 7 | Toggle switch 250 V / 3 A, pack of 5 | power switch | 11.90 | https://botland.com.pl/przelaczniki-dzwigienkowe/2478-przelacznik-dzwigniowy-on-on-250v-3a-5szt-5904422356361.html |
| 8 | Enclosure Kradex Z75, 95 x 45 x 23 mm, black ABS, IP54 | box for the electronics | 8.90 | https://botland.com.pl/obudowy/5323-obudowa-plastikowa-kradex-z75-95x45x23mm-czarna-5905275013739.html |
| 9 | Heat shrink tubes, 100 pieces | insulation of solder joints | 9.95 | https://botland.com.pl/rurki-termokurczliwe/5375-zestaw-rurek-termokurczliwych-100szt-rozne-kolory-5901969414615.html |

Botland total: 177.15 PLN.

Hookup wire, solder and a USB-C cable are not on the list. We assume they are at hand.

## Castorama (hose fittings)

| # | Part | Quantity | Unit price | Availability | Link |
|---|---|---|---|---|---|
| 1 | Mexen brass hose connector, 3/4 inch female thread to 19 mm hose, W97422-3419 | 2 | 5.89 | sold by Mexen, online only, active cart, delivery in 4-6 working days | https://www.castorama.pl/departments/z-czka-do-w-a-mexen-brass-mosi-na-3-4-gw-x-19-mm-w97422-3419-1-szt-/5905315937421_CAPL.prd |
| 2 | Stainless worm clamp 16-27 mm | 2 | 4.18 | sold from a local store, stock not checked | https://www.castorama.pl/opaska-slimakowa-nierdzewna-16-27-mm/5906711200607_CAPL.prd |
| 3 | PTFE thread tape Bisan, 12 m | 1 | 1.25 | sold from a local store, stock not checked | https://www.castorama.pl/tasma-p-t-f-e-bisan-standard-do-instalacji-wodnych-12-mb/5903978707009_CAPL.prd |
| 4 | Cable ties Diall 4.8 x 200 mm, to strap the box to the hose | 1 pack | not confirmed | sold from a local store, stock not checked | https://www.castorama.pl/opaski-zaciskowe-diall-4-8-x-200-mm-mix-kolorow-100-szt/3663602792543_CAPL.prd |

Castorama total for items 1 to 3: 21.39 PLN. The cable ties are not in the total, because the pack price was not confirmed.

Whole project: 198.54 PLN without delivery.

## Facts from the shop pages

Flow sensor FS300A (Botland):

- supply voltage 3.5 V to 24 V, 15 mA at 5 V
- range 1 to 60 l/min
- pulse frequency f = 6 x Q, where Q is the flow in l/min, so 360 pulses per litre
- accuracy good for hobby use, not better than 10%
- plastic body, 65 x 40 x 40 mm
- three wires: red is supply, black is ground, yellow is the pulse output

Seeed XIAO ESP32-C3 (Botland): 21 x 17.5 mm, Bluetooth 5.0, built-in Li-Pol charger, 44 uA in deep sleep. The set has the module and an antenna. Pin headers are not needed, because the wires are soldered directly to the module.

Enclosure Kradex Z75 (Botland): the page gives only the outer size. The inner size was not checked against the technical drawing.

## Not confirmed yet

- The sensor thread. The shop page says "3/4 inch thread". We assume male threads on both ends, which is typical for this sensor, so the connectors have female threads.
- The worm clamps fit a hose with an outer diameter up to 27 mm. Measure the hose before buying.
