import re
import sys

SCALE = 10

SIDE_WALL = 2.15
END_WALL = 2.2
FLOOR_THICKNESS = 2.5
LID_THICKNESS = 3.15
LID_LIP = 1.85
INNER_LENGTH = 105.4
INNER_WIDTH = 55.55
INNER_HEIGHT = 22.65
OUTER_LENGTH = 109.8
OUTER_WIDTH = 59.85

SCREW_POSTS = [(5.4, 5.4), (5.4, 49.95), (99.5, 5.4), (99.5, 49.95)]
FLOOR_POSTS = [(34.7, 5.6), (34.7, 50.05), (70.75, 5.3), (70.75, 50.3)]
RIB_STARTS = [29.0, 32.5, 72.8, 76.3]
RIB_THICKNESS = 1.1
RIB_DEPTH = 1.5

DISPLAY = (22.0, 50.0, 14.1, 41.4)
WINDOW = (27.0, 40.0, 15.75, 39.75)
BATTERY = (51.9, 104.4, 10.3, 45.3)
BATTERY_TAB = (51.9, 54.5, 13.3, 42.3)
XIAO = (52.9, 73.9, 18.85, 36.65)
USB_PORT = (51.4, 58.75, 23.25, 32.25)
SWITCH = (0.0, 6.5, 36.0, 46.0)
SWITCH_SLOT = (38.0, 44.0)
SWITCH_KNOB = (39.5, 42.5)
CABLE_HOLE = (13.0, 17.0)
ANTENNA = (9.5, 49.5)
CONTACT_MINUS_ACROSS = 20.0
CONTACT_PLUS_ACROSS = 31.0
CONTACT_HEIGHT = 17.5
CONTACT_NUT_LENGTH = 9.5
CONTACT_NUT_WIDTH = 5.5
CONTACT_SHANK_WIDTH = 3.0
CONTACT_HEAD_HEIGHT = 2.4
CONTACT_HEAD_WIDTH = 5.6
STEP_UP = (9.0, 20.5, 18.5, 27.5)
LEVEL_CONVERTER = (11.0, 21.0, 28.0, 41.0)

PAD_OFFSETS = [2.88 + 2.54 * index for index in range(7)]
LEFT_PINS = ['5V', 'GND', '3V3', 'D10', 'D9', 'D8', 'D7']
RIGHT_PINS = ['D0', 'D1', 'D2', 'D3', 'D4', 'D5', 'D6']
PAD_INSET = 1.28
BAT_PLUS_PAD = (69.7, 24.7)
BAT_MINUS_PAD = (66.7, 26.8)
ANTENNA_SOCKET = (71.6, 32.3)

PLAN_LEFT = 31
PLAN_TOP = 9

SECTION_LEFT = 20
SECTION_FLOOR = 46

HERO_BOX_LEFT = 32.05
HERO_BOX_TOP = 62
HERO_BOX_WIDTH = 59.9
HERO_BOX_LENGTH = 109.9
HERO_SHIFT = 24.9


def n(value):
    scaled = round(value * SCALE, 1)
    return str(int(scaled)) if scaled == int(scaled) else str(scaled)


def scaled_path(d):
    return re.sub(r'-?\d+\.?\d*', lambda match: n(float(match.group())), d)


def rect(x, y, w, h, cls, rx=0):
    radius = f' rx="{n(rx)}"' if rx else ''
    return f'<rect class="{cls}" x="{n(x)}" y="{n(y)}" width="{n(w)}" height="{n(h)}"{radius}/>'


def circ(x, y, r, cls):
    return f'<circle class="{cls}" cx="{n(x)}" cy="{n(y)}" r="{n(r)}"/>'


def path(d, cls):
    return f'<path class="{cls}" d="{scaled_path(d)}"/>'


def poly(points, cls):
    joined = ' '.join(f'{n(x)},{n(y)}' for x, y in points)
    return f'<polygon class="{cls}" points="{joined}"/>'


def text(x, y, content, cls='', anchor=None, rot=None):
    class_attr = f' class="{cls}"' if cls else ''
    anchor_attr = f' text-anchor="{anchor}"' if anchor else ''
    rot_attr = f' transform="rotate({rot} {n(x)} {n(y)})"' if rot is not None else ''
    return f'<text{class_attr} x="{n(x)}" y="{n(y)}"{anchor_attr}{rot_attr}>{content}</text>'


def callout(lines, x, y, anchor, lead, line_height=2.3):
    label_lines = [text(x, y + index * line_height, line, '', anchor) for index, line in enumerate(lines)]
    return [path(lead, 'lead')] + label_lines


def plan_x(across):
    return round(PLAN_LEFT + SIDE_WALL + across, 3)


def plan_y(along):
    return round(PLAN_TOP + END_WALL + INNER_LENGTH - along, 3)


def plan_rect(box, cls, rx=0):
    along_from, along_to, across_from, across_to = box
    return rect(plan_x(across_from), plan_y(along_to), across_to - across_from, along_to - along_from, cls, rx)


def plan_circ(along, across, radius, cls):
    return circ(plan_x(across), plan_y(along), radius, cls)


def plan_line(points, cls):
    drawn = [f'{plan_x(across)} {plan_y(along)}' for along, across in points]
    return path('M' + ' L'.join(drawn), cls)


def plan_text(along, across, content, cls='', anchor=None):
    return text(plan_x(across), plan_y(along), content, cls, anchor)


def section_x(along):
    return round(SECTION_LEFT + END_WALL + along, 3)


def section_y(height):
    return round(SECTION_FLOOR - height, 3)


def section_rect(along_from, along_to, height_from, height_to, cls, rx=0):
    return rect(section_x(along_from), section_y(height_to), along_to - along_from, height_to - height_from, cls, rx)


def hero_x(across):
    return round(HERO_BOX_LEFT + SIDE_WALL + INNER_WIDTH - across, 3)


def hero_y(along):
    return round(HERO_BOX_TOP + END_WALL + INNER_LENGTH - along, 3)


def hose_piece(x, y, w, h):
    return [
        rect(x, y, w, h, 'p-hose'),
        path(f'M{x} {y} V{y + h} M{x + w} {y} V{y + h}', 'p-none o'),
    ]


def clamp(y, screw_x=76.5):
    return [
        rect(47.5, y, 29, 4.5, 'p-metal o', 0.4),
        rect(screw_x, y - 0.5, 4, 5.5, 'p-metal o', 0.4),
    ]


def nut(y):
    return [
        poly([(48, y), (76, y), (78, y + 2.5), (78, y + 11.5), (76, y + 14), (48, y + 14), (46, y + 11.5), (46, y + 2.5)], 'p-brass o'),
        path(f'M54 {y} V{y + 14} M70 {y} V{y + 14}', 'p-none o'),
    ]


def hero():
    out = []
    below = HERO_SHIFT
    box_bottom = HERO_BOX_TOP + HERO_BOX_LENGTH
    out.append(path('M22 6 H102 L75 36 H49 Z', 'p-hose o'))
    out += hose_piece(49, 36, 26, 14)
    out.append(path('M47 50 q7.5 -3 15 0 t15 0', 'p-none o'))
    out.append(path('M47 57 q7.5 -3 15 0 t15 0', 'p-none o'))
    out += hose_piece(49, 57, 26, 111 + below)
    out.append(rect(HERO_BOX_LEFT, HERO_BOX_TOP, HERO_BOX_WIDTH, HERO_BOX_LENGTH, 'p-plastic o', 3))
    window_left = hero_x(WINDOW[3])
    window_top = hero_y(WINDOW[1])
    out.append(rect(window_left, window_top, WINDOW[3] - WINDOW[2], WINDOW[1] - WINDOW[0], 'p-glass win', 0.8))
    out.append(text(window_left + 12, window_top + 9, '4.82 s', 'digits', 'middle'))
    for strap_top in (hero_y(92.8), hero_y(15)):
        out.append(rect(HERO_BOX_LEFT - 1, strap_top, HERO_BOX_WIDTH + 2, 4.8, 'tie o', 0.6))
        out.append(rect(HERO_BOX_LEFT + HERO_BOX_WIDTH - 0.6, strap_top - 0.6, 3.2, 6, 'tie o', 0.5))
    out.append(rect(hero_x(SWITCH_KNOB[1]), box_bottom, SWITCH_KNOB[1] - SWITCH_KNOB[0], 1.5, 'knob o', 0.3))
    for contact_across in (CONTACT_MINUS_ACROSS, CONTACT_PLUS_ACROSS):
        out.append(rect(hero_x(contact_across) - CONTACT_NUT_WIDTH / 2, box_bottom, CONTACT_NUT_WIDTH, CONTACT_NUT_LENGTH, 'p-metal o', 1.6))
    out += clamp(161.5 + below, 43.5)
    out += nut(168 + below)
    out.append(rect(47, 182 + below, 30, 44, 'p-plastic o', 1.5))
    out.append(rect(44, 192 + below, 36, 24, 'p-plastic o', 3))
    out.append(rect(80, 199 + below, 7, 11, 'p-plastic o', 1))
    out.append(path(f'M62 {197 + below} V{209 + below} M58.6 {205.2 + below} L62 {209.4 + below} L65.4 {205.2 + below}', 'arrow'))
    out += nut(226 + below)
    out += hose_piece(49, 240 + below, 26, 24)
    out += clamp(243 + below)
    out += clamp(256.5 + below)
    out.append(rect(47, 264 + below, 30, 26, 'p-metal o', 3))
    out.append(circ(62, 277 + below, 10, 'p-metal o'))
    out.append(path(f'M62 {273.8 + below} L99 {268 + below} L100 {273 + below} L63 {280.6 + below} Z', 'handle o'))
    out.append(circ(62, 277 + below, 2, 'p-plastic'))
    out += hose_piece(52, 290 + below, 20, 14)
    out.append(path(f'M52 {304 + below} H72', 'p-none o'))
    cable_start = hero_x(15)
    housing_middle = 204.5 + below
    out.append(path(f'M{cable_start} {box_bottom} C{cable_start} {173.1 + below} 95 {167.1 + below} 95 {183.1 + below} S93 {housing_middle} 87 {housing_middle}', 'cable'))
    labels = [
        ('M110 17 H97', 18.3, 'Funnel'),
        ('M110 44 H76', 45.3, 'Hose, 19 mm inside'),
        ('M110 79.2 H95.2', 80.5, 'Strap'),
        ('M110 104 H92.5', 105.3, 'Box, 110 x 60 x 28 mm'),
        ('M110 136.1 H74.6', 137.4, 'Display behind a sealed window'),
        ('M110 157 H95.2', 158.3, 'Strap'),
        (f'M110 {172.1 + below} H90', 173.4 + below, 'Sensor cable'),
        (f'M110 {180.6 + below} H78.6', 181.9 + below, 'Brass connector'),
        (f'M110 {housing_middle} H87.6', housing_middle + 1.3, 'Flow sensor FS300A'),
        (f'M110 {233 + below} H78.6', 234.3 + below, 'Brass connector'),
        (f'M110 {245.2 + below} H81.2', 246.5 + below, 'Hose clamp'),
        (f'M110 {253 + below} H75.6', 254.3 + below, 'Hose piece, about 4 cm'),
        (f'M110 {286 + below} H77.6', 287.3 + below, 'Valve'),
        (f'M110 {298 + below} H72.6', 299.3 + below, 'To the mouth'),
    ]
    for lead, y, label in labels:
        out.append(path(lead, 'lead'))
        out.append(text(112, y, label))
    out.append(text(112, housing_middle + 6, 'arrow points down', 't-s muted'))
    out.append(path(f'M26 {box_bottom + 0.8} H46.6', 'lead'))
    out.append(text(25, box_bottom + 2.1, 'Slide switch', '', 'end'))
    left_contact_edge = hero_x(CONTACT_PLUS_ACROSS) - CONTACT_NUT_WIDTH / 2
    out.append(path(f'M26 {box_bottom + 4.6} H{left_contact_edge - 0.4}', 'lead'))
    out.append(text(25, box_bottom + 5.9, 'Charging', '', 'end'))
    out.append(text(25, box_bottom + 9.6, 'contacts', '', 'end'))
    return '\n'.join(out)


def wall_opening(opening):
    opening_from, opening_to = opening
    return rect(plan_x(opening_from), plan_y(0) - 0.1, opening_to - opening_from, END_WALL + 0.4, 'p-floor')


def rib_pair(start):
    rib_is_under_antenna = ANTENNA[0] <= start <= ANTENNA[1]
    right_rib_class = 'cut' if rib_is_under_antenna else 'p-wall'
    rib_top = plan_y(start + RIB_THICKNESS)
    return [
        rect(plan_x(0), rib_top, RIB_DEPTH, RIB_THICKNESS, 'p-wall'),
        rect(plan_x(INNER_WIDTH - RIB_DEPTH), rib_top, RIB_DEPTH, RIB_THICKNESS, right_rib_class),
    ]


def base_frame():
    shell = [
        rect(PLAN_LEFT, PLAN_TOP, OUTER_WIDTH, OUTER_LENGTH, 'p-wall o', 3),
        rect(plan_x(0), plan_y(INNER_LENGTH), INNER_WIDTH, INNER_LENGTH, 'p-floor', 1),
    ]
    openings = [wall_opening(opening) for opening in (CABLE_HOLE, SWITCH_SLOT)]
    ribs = [rib for start in RIB_STARTS for rib in rib_pair(start)]
    return shell + openings + ribs


def post_with_hole(centre, post_radius, hole_radius, cls):
    along, across = centre
    return [
        plan_circ(along, across, post_radius, cls),
        plan_circ(along, across, hole_radius, 'p-floor o'),
    ]


def posts():
    floor_posts = [mark for centre in FLOOR_POSTS for mark in post_with_hole(centre, 3.125, 1.2, 'fpost o')]
    screw_posts = [mark for centre in SCREW_POSTS for mark in post_with_hole(centre, 3.325, 1.7, 'post o')]
    return floor_posts + screw_posts


def display_on_plan():
    board = [
        plan_rect(DISPLAY, 'p-oled o', 0.5),
        plan_rect(WINDOW, 'p-glass winmark', 0.5),
    ]
    pads = [plan_circ(48.7, pad_across, 0.65, 'p-pad') for pad_across in (23.94, 26.48, 29.02, 31.56)]
    labels = [
        plan_text(32.9, 27.75, 'window', 't-s on-dark', 'middle'),
        plan_text(23.6, 27.75, 'Display, glass down', 't-s on-dark', 'middle'),
    ]
    return board + pads + labels


def contact_on_plan(across):
    outer_wall_face = plan_y(0) + END_WALL
    return [
        rect(plan_x(across - CONTACT_NUT_WIDTH / 2), outer_wall_face, CONTACT_NUT_WIDTH, CONTACT_NUT_LENGTH, 'p-metal o', 1.6),
        rect(plan_x(across - CONTACT_SHANK_WIDTH / 2), plan_y(0), CONTACT_SHANK_WIDTH, END_WALL, 'p-metal'),
        rect(plan_x(across - CONTACT_HEAD_WIDTH / 2), plan_y(CONTACT_HEAD_HEIGHT), CONTACT_HEAD_WIDTH, CONTACT_HEAD_HEIGHT, 'p-metal o', 0.6),
    ]


def contacts_on_plan():
    return contact_on_plan(CONTACT_MINUS_ACROSS) + contact_on_plan(CONTACT_PLUS_ACROSS)


def sensor_end_labels():
    contacts_middle = plan_x((CONTACT_MINUS_ACROSS + CONTACT_PLUS_ACROSS) / 2)
    box_middle = PLAN_LEFT + OUTER_WIDTH / 2
    return [
        text(contacts_middle, 131.4, 'Charging contacts', '', 'middle'),
        text(box_middle, 134.6, 'sensor end', 't-s muted', 'middle'),
        plan_text(0.6, CONTACT_MINUS_ACROSS + 3.4, '-', 'mono t-s'),
        plan_text(0.6, CONTACT_PLUS_ACROSS + 3.4, '+', 'mono t-s'),
    ]


def charging_wires():
    five_volt_along = XIAO[0] + PAD_OFFSETS[0]
    five_volt_pad_across = XIAO[2] + PAD_INSET
    diode_from, diode_to = 23.5, 27.5
    diode_along = 6.5
    return [
        plan_line([(CONTACT_HEAD_HEIGHT, CONTACT_PLUS_ACROSS), (diode_along, 29.5), (diode_along, diode_to)], 'wire w-red'),
        plan_line([(diode_along, diode_from), (diode_along, 16.5), (10, 13.3), (five_volt_along, 13.3), (five_volt_along, five_volt_pad_across - 0.7)], 'wire w-red'),
        rect(plan_x(diode_from), plan_y(diode_along) - 0.9, diode_to - diode_from, 1.8, 'p-plastic o', 0.3),
        rect(plan_x(diode_from) + 0.5, plan_y(diode_along) - 0.9, 0.7, 1.8, 'p-light'),
        plan_text(8.4, 25.5, 'diode, stripe to the XIAO', 't-xs muted', 'middle'),
        plan_line([(CONTACT_HEAD_HEIGHT, CONTACT_MINUS_ACROSS), (3.6, 13.95)], 'wire w-black'),
        plan_circ(3.6, 13.95, 0.6, 'dot-black'),
    ]


def switch_on_plan():
    return [
        plan_rect(SWITCH, 'p-light o', 0.3),
        rect(plan_x(SWITCH_KNOB[0]), plan_y(0), SWITCH_KNOB[1] - SWITCH_KNOB[0], END_WALL + 1.5, 'knob o', 0.3),
    ]


def cable_on_plan():
    cable_middle = plan_x(15)
    return [path(f'M{cable_middle} 127 V{plan_y(0) - 0.2}', 'cable')]


def pad_pair(offset, left_name, right_name, labelled):
    left_across = XIAO[2] + PAD_INSET
    right_across = XIAO[3] - PAD_INSET
    pad_along = XIAO[0] + offset
    pads = [
        plan_circ(pad_along, left_across, 0.7, 'p-pad'),
        plan_circ(pad_along, right_across, 0.7, 'p-pad'),
    ]
    left_label = [plan_text(pad_along - 0.48, left_across + 0.95, left_name, 'mono t-xs on-dark')] if left_name in labelled else []
    right_label = [plan_text(pad_along - 0.48, right_across - 0.95, right_name, 'mono t-xs on-dark', 'end')] if right_name in labelled else []
    return pads + left_label + right_label


def xiao_on_plan(labelled):
    board = [
        plan_rect(XIAO, 'p-pcb o', 0.8),
        plan_rect(USB_PORT, 'p-metal o', 0.6),
    ]
    pin_pads = [mark for offset, left_name, right_name in zip(PAD_OFFSETS, LEFT_PINS, RIGHT_PINS) for mark in pad_pair(offset, left_name, right_name, labelled)]
    underside = [
        plan_circ(BAT_PLUS_PAD[0], BAT_PLUS_PAD[1], 0.7, 'p-pad under-pad'),
        plan_circ(BAT_MINUS_PAD[0], BAT_MINUS_PAD[1], 0.7, 'p-pad under-pad'),
        plan_text(BAT_PLUS_PAD[0] + 1.2, BAT_PLUS_PAD[1], 'BAT+', 'mono t-xs on-dark', 'middle'),
        plan_text(BAT_MINUS_PAD[0] - 0.48, BAT_MINUS_PAD[1] + 0.95, 'BAT-', 'mono t-xs on-dark'),
        plan_circ(ANTENNA_SOCKET[0], ANTENNA_SOCKET[1], 0.9, 'socket'),
        plan_text(62.2, 31, 'XIAO', 'on-dark t-s', 'middle'),
    ]
    return board + pin_pads + underside


def inside():
    out = []
    left_pad_across = XIAO[2] + PAD_INSET
    right_pad_across = XIAO[3] - PAD_INSET
    ground_along = XIAO[0] + PAD_OFFSETS[1]
    supply_along = XIAO[0] + PAD_OFFSETS[2]
    pulse_along = XIAO[0] + PAD_OFFSETS[1]
    box_middle = PLAN_LEFT + OUTER_WIDTH / 2

    out.append(text(box_middle, 4.6, 'Inside the base, seen from the back', 'hd', 'middle'))
    out.append(text(box_middle, 8, 'far end, towards the funnel', 't-s muted', 'middle'))

    out += cable_on_plan()
    out += base_frame()
    out.append(rect(plan_x(INNER_WIDTH - 0.8), plan_y(ANTENNA[1]), 0.6, ANTENNA[1] - ANTENNA[0], 'antfill'))
    out += display_on_plan()
    out.append(plan_rect(BATTERY, 'p-batt o', 1.5))
    out.append(plan_rect(BATTERY_TAB, 'batt-tab'))
    out.append(plan_text(92, 27.8, 'Li-Pol battery', '', 'middle'))
    out.append(plan_text(89.2, 27.8, 'up to 52.5 x 35, 9.5 high', 't-s muted', 'middle'))
    out.append(plan_text(86.8, 27.8, 'on double-sided tape', 't-s muted', 'middle'))
    out += posts()
    out += switch_on_plan()
    out += contacts_on_plan()
    out += sensor_end_labels()
    out += charging_wires()

    out.append(plan_line([(51.9, 40.5), (50.95, 40.5), (50.95, 42.8), (11.5, 42.8), (8, 41)], 'wire w-red'))
    out.append(plan_line([(8, 43.54), (11, 44.2), (69.7, 44.2), (69.7, XIAO[3])], 'wire w-red'))
    out.append(plan_line([(0, 15.6), (7, 12.4), (ground_along, 12.4), (ground_along, left_pad_across - 0.7)], 'wire w-black'))
    out.append(plan_line([(0, 14.4), (7, 10.6), (supply_along, 10.6), (supply_along, left_pad_across - 0.7)], 'wire w-red'))
    out.append(rect(plan_x(10.15), plan_y(14.6), 1.8, 2.6, 'resistor o', 0.3))
    out.append(plan_line([(48.7, 25.2), (53, 17.6), (57, 17.6)], 'ribbon'))
    out.append(plan_line([(48.7, 30.3), (53, 38.2), (67.2, 38.2), (67.2, 36.4)], 'ribbon'))
    out.append(plan_line([ANTENNA_SOCKET, (75, 36.5), (75, 46.2), (64.5, 46.2), (56, 54.2), (ANTENNA[1], 54.9)], 'coax'))

    out += xiao_on_plan({'5V', 'GND', '3V3', 'D1', 'D4', 'D5'})
    out.append(plan_line([(69.7, XIAO[3]), (69.7, BAT_PLUS_PAD[1] + 0.7)], 'wire w-red hid'))
    out.append(plan_line([(51.9, 28), (BAT_MINUS_PAD[0] - 0.7, BAT_MINUS_PAD[1] + 0.1)], 'wire w-black hid'))
    out.append(plan_line([(0, 15), (7, 11.5), (59.6, 11.5), (59.6, 37.4), (pulse_along, 37.4), (pulse_along, right_pad_across + 0.7)], 'wire w-yellow'))

    out += callout(['Screw post (four)'], 29.5, 17.7, 'end', f'M30.1 17.1 H{plan_x(5.4) - 3.4}')
    out += callout(['XIAO on the battery,', 'on foam tape'], 29.5, 52.1, 'end', f'M30.1 51.5 H{plan_x(XIAO[2]) - 0.3}')
    out += callout(['USB port. The plug comes', 'in over the display'], 29.5, 63.7, 'end', f'M30.1 63.1 H{plan_x(USB_PORT[2]) - 0.3}')
    out += callout(['Sensor wires go up', 'the left side'], 29.5, 77.2, 'end', f'M30.1 76.6 H{plan_x(10.6) - 0.4}')
    out += callout(['Floor post, stays (four)'], 29.5, 82.5, 'end', f'M30.1 81.9 H{plan_x(5.6) - 3.3}')
    out += callout(['10 kΩ between yellow', 'and red'], 29.5, 103.9, 'end', f'M30.1 103.3 H{plan_x(10.15) - 0.3}')
    out += callout(['Sensor cable. Hole of', 'about 4 mm, sealed', 'with silicone'], 29.5, 121.2, 'end', f'M30.1 123 H{plan_x(15) - 1}')

    out += callout(['Antenna cable'], 92.6, 56.9, None, f'M92 56.3 H{plan_x(50.15) + 0.5}')
    out += callout(['Display pads, on this edge'], 92.6, 68.5, None, f'M92 67.9 H{plan_x(31.56) + 0.9}')
    out += callout(['Window, about 24 x 13.', 'Cut it from this side'], 92.6, 78.6, None, f'M92 78 H{plan_x(WINDOW[3]) + 0.3}')
    out += callout(['Ribs under the antenna,', 'cut off'], 92.6, 85.9, None, f'M92 85.3 H{plan_x(INNER_WIDTH) + 0.2}')
    out += callout(['Two red wires between', 'battery, switch and XIAO'], 92.6, 93.2, None, f'M92 92.6 H{plan_x(44.2) + 0.5}')
    out += callout(['Antenna on the side wall,', '40 x 20'], 92.6, 101.2, None, f'M92 100.6 H{plan_x(INNER_WIDTH) + 0.2}')
    out += callout(['Slide switch in epoxy.', 'The slider goes through', 'the end wall'], 92.6, 123.2, None, f'M92 122.6 H78 L{plan_x(SWITCH_KNOB[1]) + 0.3} 120.6')
    return '\n'.join(out)


def bay():
    out = []
    out += cable_on_plan()
    out += base_frame()
    out += display_on_plan()
    out += posts()
    out += switch_on_plan()
    out += contacts_on_plan()
    out += sensor_end_labels()
    out.append(plan_rect(STEP_UP, 'p-board o', 0.4))
    out.append(plan_text(15.4, 23, 'step-', 't-xs on-dark', 'middle'))
    out.append(plan_text(13.6, 23, 'up', 't-xs on-dark', 'middle'))
    out.append(plan_rect(LEVEL_CONVERTER, 'p-board o', 0.4))
    out.append(plan_text(16.6, 34.5, 'level', 't-xs on-dark', 'middle'))
    out.append(plan_text(14.8, 34.5, 'converter', 't-xs on-dark', 'middle'))
    out += callout(['Step-up converter,', '9 x 11.5, flat on', 'the floor'], 29.5, 101.2, 'end', f'M30.1 100.6 H{plan_x(STEP_UP[2]) - 0.3}')
    out += callout(['Sensor cable'], 29.5, 123.6, 'end', f'M30.1 123 H{plan_x(15) - 1}')
    out += callout(['Level converter, 13 x 10,', 'flat on the floor'], 92.6, 101.2, None, f'M92 100.6 H{plan_x(LEVEL_CONVERTER[3]) + 0.3}')
    out += callout(['Slide switch'], 92.6, 123.2, None, f'M92 122.6 H78 L{plan_x(SWITCH_KNOB[1]) + 0.3} 120.6')
    return '\n'.join(out)


def section():
    out = []
    outer_right = SECTION_LEFT + OUTER_LENGTH
    lid_bottom = section_y(INNER_HEIGHT)
    lid_top = section_y(INNER_HEIGHT + LID_THICKNESS)
    floor_bottom = SECTION_FLOOR + FLOOR_THICKNESS
    cable_hole = (3.0, 7.0)
    switch_slot = (10.75, 13.25)
    usb_top = 16.2

    out.append(rect(SECTION_LEFT, SECTION_FLOOR, section_x(WINDOW[0]) - SECTION_LEFT, FLOOR_THICKNESS, 'p-wall'))
    out.append(rect(section_x(WINDOW[1]), SECTION_FLOOR, outer_right - section_x(WINDOW[1]), FLOOR_THICKNESS, 'p-wall'))
    out.append(rect(section_x(23), floor_bottom, 21, 0.8, 'plate'))
    for wall_from, wall_to in ((0, cable_hole[0]), (cable_hole[1], switch_slot[0]), (switch_slot[1], INNER_HEIGHT)):
        out.append(rect(SECTION_LEFT, section_y(wall_to), END_WALL, wall_to - wall_from, 'p-wall'))
    out.append(rect(outer_right - END_WALL, lid_bottom, END_WALL, INNER_HEIGHT, 'p-wall'))
    out.append(rect(SECTION_LEFT, lid_top, OUTER_LENGTH, LID_THICKNESS, 'p-wall'))
    out.append(rect(SECTION_LEFT + END_WALL + 0.25, lid_bottom, 1.5, LID_LIP, 'p-wall'))
    out.append(rect(outer_right - END_WALL - 1.75, lid_bottom, 1.5, LID_LIP, 'p-wall'))
    out.append(path(f'M{SECTION_LEFT} {lid_bottom} H{SECTION_LEFT + END_WALL} M{outer_right - END_WALL} {lid_bottom} H{outer_right}', 'gasket'))

    out.append(section_rect(DISPLAY[0], DISPLAY[1], 0, 4, 'p-oled o', 0.3))
    out.append(text(section_x(36), section_y(1.3), 'display', 't-s on-dark', 'middle'))
    out.append(section_rect(BATTERY[0], BATTERY[1], 0, 0.5, 'foam'))
    out.append(section_rect(BATTERY[0], BATTERY[1], 0.5, 10, 'p-batt o', 0.8))
    out.append(text(section_x(84), section_y(4.4), 'battery, up to 9.5 high', '', 'middle'))
    out.append(section_rect(XIAO[0] + 0.5, XIAO[1] - 0.5, 10, 12, 'foam'))
    out.append(section_rect(XIAO[0], XIAO[1], 12, 13, 'p-pcb'))
    out.append(section_rect(USB_PORT[0], USB_PORT[1], 13, usb_top, 'p-metal o', 0.3))
    out.append(section_rect(61, 70, 13, 15.3, 'chip'))
    out.append(section_rect(27.4, USB_PORT[0], 11.35, 17.85, 'ghostplug', 1))
    out.append(text(section_x(39.4), section_y(13.9), 'USB-C plug, lid off', 't-s muted', 'middle'))

    out.append(section_rect(0, 6.5, switch_slot[0], switch_slot[1], 'p-light o', 0.2))
    out.append(rect(SECTION_LEFT - 1.6, section_y(12.65), END_WALL + 1.6, 1.3, 'knob o', 0.2))
    out.append(path(f'M{section_x(6.5)} {section_y(12.6)} H{section_x(10)} M{section_x(6.5)} {section_y(11.4)} H{section_x(10)}', 'pinline'))
    out.append(rect(3, section_y(cable_hole[1]), section_x(1.5) - 3, 4, 'p-plastic', 2))
    contact_middle = section_y(CONTACT_HEIGHT)
    out.append(rect(SECTION_LEFT - CONTACT_NUT_LENGTH, contact_middle - CONTACT_NUT_WIDTH / 2, CONTACT_NUT_LENGTH, CONTACT_NUT_WIDTH, 'p-metal o', 1.6))
    out.append(rect(SECTION_LEFT, contact_middle - CONTACT_SHANK_WIDTH / 2, END_WALL, CONTACT_SHANK_WIDTH, 'p-metal'))
    out.append(rect(section_x(0), contact_middle - CONTACT_HEAD_WIDTH / 2, CONTACT_HEAD_HEIGHT, CONTACT_HEAD_WIDTH, 'p-metal o', 0.6))
    contact_label_right = SECTION_LEFT - CONTACT_NUT_LENGTH - 0.8
    out.append(text(contact_label_right, contact_middle - 0.4, 'Charging', '', 'end'))
    out.append(text(contact_label_right, contact_middle + 1.9, 'contact', '', 'end'))

    height_line = section_x(16)
    out.append(path(f'M{height_line} {lid_bottom} V{SECTION_FLOOR} M{height_line - 0.75} {lid_bottom} H{height_line + 0.75} M{height_line - 0.75} {SECTION_FLOOR} H{height_line + 0.75}', 'dimline'))
    out.append(text(height_line - 0.6, section_y(11.3), '22.65', 'mono t-s dim', 'middle', -90))
    free_line = section_x(56)
    out.append(path(f'M{free_line} {lid_bottom} V{section_y(usb_top)} M{free_line - 0.7} {lid_bottom} H{free_line + 0.7} M{free_line - 0.7} {section_y(usb_top)} H{free_line + 0.7}', 'dimline'))
    out.append(text(free_line + 1.3, section_y(18.9), '6.4 free', 'mono t-s dim'))
    out.append(path(f'M{outer_right + 4} {lid_top} V{floor_bottom} M{outer_right + 3.2} {lid_top} H{outer_right + 4.8} M{outer_right + 3.2} {floor_bottom} H{outer_right + 4.8}', 'dimline'))
    out.append(text(outer_right + 6.3, (lid_top + floor_bottom) / 2, '28.3', 'mono t-s dim', 'middle', -90))
    out.append(path(f'M{section_x(0)} 57 H{section_x(INNER_LENGTH)} M{section_x(0)} 56.2 V57.8 M{section_x(INNER_LENGTH)} 56.2 V57.8', 'dimline'))
    out.append(text(section_x(INNER_LENGTH / 2), 59.8, '105.4 inside', 'mono t-s dim', 'middle'))

    out.append(text(section_x(84), 18.8, 'back, against the hose', 't-s muted', 'middle'))
    out.append(text(section_x(84), 52.6, 'front', 't-s muted', 'middle'))
    out += callout(['XIAO on foam tape'], section_x(66), 9, 'middle', f'M{section_x(66)} 10.2 V{section_y(15.5)}')
    out += callout(['Lid, a plain plate'], section_x(34), 13.4, 'middle', f'M{section_x(34)} 14.6 V{lid_top - 0.3}')
    out += callout(['Clear plate, glued over the window'], section_x(33.5), 53.6, 'middle', f'M{section_x(33.5)} 51.6 V{floor_bottom + 1.1}')
    out.append(path(f'M18 {lid_bottom} H19.6', 'lead'))
    out.append(text(17.5, lid_bottom + 0.6, 'Silicone gasket', '', 'end'))
    out.append(text(17.5, section_y(11.4), 'Slide switch', '', 'end'))
    out.append(text(2, section_y(8.2), 'Sensor cable', ''))
    return '\n'.join(out)


def build(template_path, output_path):
    with open(template_path, encoding='utf-8') as handle:
        page = handle.read()
    replacements = {
        '@@HERO@@': hero(),
        '@@INSIDE@@': inside(),
        '@@SECTION@@': section(),
        '@@BAY@@': bay(),
    }
    for marker, svg in replacements.items():
        page = page.replace(marker, svg)
    with open(output_path, 'w', encoding='utf-8') as handle:
        handle.write(page)


build(sys.argv[1], sys.argv[2])
