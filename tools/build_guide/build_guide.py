import json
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
CABLE_ENTRY = (48.5, 5.5)
CABLE_ENTRY_RADIUS = 2.0
CABLE_FAN_OUT = (50.5, 8.2)
ANTENNA = (9.5, 49.5)
CONTACT_MINUS_ACROSS = 15.0
CONTACT_PLUS_ACROSS = 26.0
CONTACT_HEIGHT = 17.5
CONTACT_NUT_LENGTH = 9.5
CONTACT_NUT_WIDTH = 5.5
CONTACT_SHANK_WIDTH = 3.0
CONTACT_HEAD_HEIGHT = 2.4
CONTACT_HEAD_WIDTH = 5.6
STEP_UP = (9.0, 20.5, 18.5, 27.5)
LEVEL_CONVERTER = (11.0, 21.0, 28.0, 41.0)
BUZZER_CENTRE = (16.5, 6.2)
BUZZER_RADIUS = 6.0
BUZZER_PIN_OFFSET = 3.25
BUZZER_PIN_RADIUS = 0.7

SENSOR_MIDDLE_ALONG = INNER_LENGTH / 2
SENSOR_BODY_LENGTH = 44.0
SENSOR_BODY_WIDTH = 36.0
SENSOR_BODY_DEPTH = 32.0
SENSOR_COVER_LENGTH = 24.0
SENSOR_COVER_DEPTH = 8.0
SENSOR_SCREWS_ALONG = (43.0, 62.0)
GLUE_THICKNESS = 0.5
CONNECTOR_NUT_LENGTH = 14.0
CONNECTOR_NUT_WIDTH = 32.0
HOSE_OUTER = 26.0
HOSE_PIECE_LENGTH = 40.0
LID_SCREWS_ALONG = (5.4, 99.5)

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
SECTION_RIGHT_EDGE = 140

HERO_BOX_LEFT = 32.05
HERO_BOX_TOP = 70
HERO_BOX_WIDTH = 59.9
HERO_BOX_LENGTH = 109.9
HERO_LABEL_LEFT = 112
HERO_LINE_HEIGHT = 3.7

SHEET_WIDTH = 210.0
SHEET_EDGE = 10.0
SHEET_LINE_HEIGHT = 4.5
BASE_HEIGHT = 25.15
LID_LENGTH = 109.9
LID_WIDTH = 59.9
LID_LIP_INNER_LENGTH = 101.8
LID_LIP_INNER_WIDTH = 52.35
LID_HOLE_SPACING_ALONG = 94.15
LID_HOLE_SPACING_ACROSS = 44.3
LID_HOLE_RADIUS = 1.825
SWITCH_SLOT_HEIGHT = (10.75, 13.25)
TEMPLATE_MARGIN = 2.0
WINDOW_DRILL_RADIUS = 1.5
WINDOW_DRILL_INSET = 2.5
WINDOW_DRILL_COLUMNS = 6
SLOT_DRILL_RADIUS = 1.25
CONTACT_HOLE_RADIUS = 1.5
CLEAR_PLATE_LENGTH = 30.0
CLEAR_PLATE_WIDTH = 20.0
RULER_LENGTH = 100
FLOOR_TEMPLATE_AT = (10.0, 30.0)
LID_TEMPLATE_AT = (75.0, 30.0)
PLATE_TEMPLATE_AT = (141.0, 30.0)
HOW_TO_AT = (141.0, 62.0)
PLAN_TEMPLATE_AT = (40.0, 150.0)
WALL_TEMPLATE_AT = (140.0, 150.0)
UPRIGHT_RULER_AT = (146.0, 183.0)
LINE_LEGEND_AT = (160.0, 192.0)
FLAT_RULER_AT = (10.0, 283.0)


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


def polyline(points, cls):
    drawn = ' L'.join(f'{n(x)} {n(y)}' for x, y in points)
    return f'<path class="{cls}" d="M{drawn}"/>'


def segments(pairs, cls):
    drawn = ' '.join(f'M{n(x_from)} {n(y_from)} L{n(x_to)} {n(y_to)}' for (x_from, y_from), (x_to, y_to) in pairs)
    return f'<path class="{cls}" d="{drawn}"/>'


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


def hero_label(lead, first_line_y, label):
    lines = label if isinstance(label, list) else [label]
    named = [text(HERO_LABEL_LEFT, first_line_y + index * HERO_LINE_HEIGHT, line) for index, line in enumerate(lines)]
    return [path(lead, 'lead')] + named


def hero(labels):
    out = []
    box_bottom = HERO_BOX_TOP + HERO_BOX_LENGTH
    hose_axis = HERO_BOX_LEFT + HERO_BOX_WIDTH / 2
    sensor_top = HERO_BOX_TOP + (HERO_BOX_LENGTH - SENSOR_BODY_LENGTH) / 2
    sensor_bottom = sensor_top + SENSOR_BODY_LENGTH
    valve_top = sensor_bottom + CONNECTOR_NUT_LENGTH + HOSE_PIECE_LENGTH
    nut_left = hose_axis - CONNECTOR_NUT_WIDTH / 2
    body_left = hose_axis - SENSOR_BODY_WIDTH / 2
    body_right = body_left + SENSOR_BODY_WIDTH
    out.append(path('M22 6 H102 L75 36 H49 Z', 'p-hose o'))
    out += hose_piece(49, 36, 26, 14)
    out.append(path('M47 50 q7.5 -3 15 0 t15 0', 'p-none o'))
    out.append(path('M47 57 q7.5 -3 15 0 t15 0', 'p-none o'))
    out += hose_piece(49, 57, 26, HERO_BOX_TOP - 57 + 4)
    out += hose_piece(49, box_bottom - 4, 26, valve_top - box_bottom + 4)
    out += clamp(valve_top - 8.5)
    out.append(rect(47, valve_top, 30, 26, 'p-metal o', 3))
    out.append(circ(62, valve_top + 13, 10, 'p-metal o'))
    out.append(path(f'M62 {valve_top + 9.8} L99 {valve_top + 4} L100 {valve_top + 9} L63 {valve_top + 16.6} Z', 'handle o'))
    out.append(circ(62, valve_top + 13, 2, 'p-plastic'))
    out += hose_piece(52, valve_top + 26, 20, 14)
    out.append(path(f'M52 {valve_top + 40} H72', 'p-none o'))
    out.append(rect(HERO_BOX_LEFT, HERO_BOX_TOP, HERO_BOX_WIDTH, HERO_BOX_LENGTH, 'p-plastic o', 3))
    out.append(rect(nut_left, sensor_top - CONNECTOR_NUT_LENGTH, CONNECTOR_NUT_WIDTH, CONNECTOR_NUT_LENGTH, 'behind', 1.5))
    out.append(rect(body_left, sensor_top, SENSOR_BODY_WIDTH, SENSOR_BODY_LENGTH, 'behind', 3))
    out.append(rect(nut_left, sensor_bottom, CONNECTOR_NUT_WIDTH, CONNECTOR_NUT_LENGTH, 'behind', 1.5))
    window_left = hero_x(WINDOW[3])
    window_right = hero_x(WINDOW[2])
    window_top = hero_y(WINDOW[1])
    window_middle = window_top + (WINDOW[1] - WINDOW[0]) / 2
    out.append(rect(window_left, window_top, WINDOW[3] - WINDOW[2], WINDOW[1] - WINDOW[0], 'p-glass win', 0.8))
    out.append(text(window_left + 12, window_top + 9, '4.82 s', 'digits', 'middle'))
    out.append(rect(hero_x(SWITCH_KNOB[1]), box_bottom, SWITCH_KNOB[1] - SWITCH_KNOB[0], 1.5, 'knob o', 0.3))
    for contact_across in (CONTACT_MINUS_ACROSS, CONTACT_PLUS_ACROSS):
        out.append(rect(hero_x(contact_across) - CONTACT_NUT_WIDTH / 2, box_bottom, CONTACT_NUT_WIDTH, CONTACT_NUT_LENGTH, 'p-metal o', 1.6))
    right_nut_edge = hero_x(CONTACT_MINUS_ACROSS) + CONTACT_NUT_WIDTH / 2
    sensor_lead = sensor_top + 8
    out += hero_label('M110 17 H97', 18.3, labels['hero_funnel'])
    out += hero_label('M110 44 H76', 45.3, labels['hero_hose'])
    out += hero_label(f'M110 {HERO_BOX_TOP + 14} H92.5', HERO_BOX_TOP + 15.3, labels['hero_box'])
    out += hero_label(f'M110 {sensor_lead} H{body_right + 0.6}', sensor_lead + 1.3, labels['hero_sensor'])
    out += hero_label(f'M110 {window_middle} H{window_right + 0.6}', window_middle + 1.3, labels['hero_display'])
    out += hero_label(f'M110 {box_bottom + 4.6} H{right_nut_edge + 0.5}', box_bottom + 5.9, labels['hero_contacts'])
    out += hero_label(f'M110 {valve_top - 2.2} H75.6', valve_top - 0.9, labels['hero_hose_piece'])
    out += hero_label(f'M110 {valve_top + 22} H77.6', valve_top + 23.3, labels['hero_valve'])
    out += hero_label(f'M110 {valve_top + 34} H72.6', valve_top + 35.3, labels['hero_mouth'])
    out.append(path(f'M26 {box_bottom + 0.8} H46.6', 'lead'))
    out.append(text(25, box_bottom + 2.1, labels['hero_switch'], '', 'end'))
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
    openings = [wall_opening(SWITCH_SLOT)]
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


def display_board():
    board = [
        plan_rect(DISPLAY, 'p-oled o', 0.5),
        plan_rect(WINDOW, 'p-glass winmark', 0.5),
    ]
    pads = [plan_circ(48.7, pad_across, 0.65, 'p-pad') for pad_across in (23.94, 26.48, 29.02, 31.56)]
    return board + pads


def display_on_plan(labels):
    names = [
        plan_text(32.9, 27.75, labels['plan_window'], 't-s on-dark', 'middle'),
        plan_text(23.6, 27.75, labels['plan_display'], 't-s on-dark', 'middle'),
    ]
    return display_board() + names


def contact_on_plan(across):
    outer_wall_face = plan_y(0) + END_WALL
    return [
        rect(plan_x(across - CONTACT_NUT_WIDTH / 2), outer_wall_face, CONTACT_NUT_WIDTH, CONTACT_NUT_LENGTH, 'p-metal o', 1.6),
        rect(plan_x(across - CONTACT_SHANK_WIDTH / 2), plan_y(0), CONTACT_SHANK_WIDTH, END_WALL, 'p-metal'),
        rect(plan_x(across - CONTACT_HEAD_WIDTH / 2), plan_y(CONTACT_HEAD_HEIGHT), CONTACT_HEAD_WIDTH, CONTACT_HEAD_HEIGHT, 'p-metal o', 0.6),
    ]


def contacts_on_plan():
    return contact_on_plan(CONTACT_MINUS_ACROSS) + contact_on_plan(CONTACT_PLUS_ACROSS)


def lower_end_labels(labels):
    contacts_middle = plan_x((CONTACT_MINUS_ACROSS + CONTACT_PLUS_ACROSS) / 2)
    box_middle = PLAN_LEFT + OUTER_WIDTH / 2
    return [
        text(contacts_middle, 131.4, labels['plan_contacts'], '', 'middle'),
        text(box_middle, 134.6, labels['plan_lower_end'], 't-s muted', 'middle'),
        plan_text(0.6, CONTACT_MINUS_ACROSS + 3.4, '-', 'mono t-s'),
        plan_text(0.6, CONTACT_PLUS_ACROSS + 3.4, '+', 'mono t-s'),
    ]


def charging_wires(labels):
    five_volt_along = XIAO[0] + PAD_OFFSETS[0]
    ground_along = XIAO[0] + PAD_OFFSETS[1]
    left_pad_across = XIAO[2] + PAD_INSET
    diode_from, diode_to = 19.0, 23.0
    diode_along = 6.5
    return [
        plan_line([(CONTACT_HEAD_HEIGHT, CONTACT_PLUS_ACROSS), (diode_along, 24.5), (diode_along, diode_to)], 'wire w-red'),
        plan_line([(diode_along, diode_from), (diode_along, 16.5), (10, 13.3), (five_volt_along, 13.3), (five_volt_along, left_pad_across - 0.7)], 'wire w-red'),
        rect(plan_x(diode_from), plan_y(diode_along) - 0.9, diode_to - diode_from, 1.8, 'p-plastic o', 0.3),
        rect(plan_x(diode_from) + 0.5, plan_y(diode_along) - 0.9, 0.7, 1.8, 'p-light'),
        plan_text(8.9, 28, labels['plan_diode'], 't-xs muted'),
        plan_line([(CONTACT_HEAD_HEIGHT, CONTACT_MINUS_ACROSS), (7, 12.4), (ground_along, 12.4), (ground_along, left_pad_across - 0.7)], 'wire w-black'),
    ]


def switch_on_plan():
    return [
        plan_rect(SWITCH, 'p-light o', 0.3),
        rect(plan_x(SWITCH_KNOB[0]), plan_y(0), SWITCH_KNOB[1] - SWITCH_KNOB[0], END_WALL + 1.5, 'knob o', 0.3),
    ]


def buzzer_on_plan():
    along, across = BUZZER_CENTRE
    pins = [plan_circ(along, across + offset, BUZZER_PIN_RADIUS, 'p-pad') for offset in (-BUZZER_PIN_OFFSET, BUZZER_PIN_OFFSET)]
    return [plan_circ(along, across, BUZZER_RADIUS, 'p-plastic o')] + pins


def buzzer_wires():
    along, across = BUZZER_CENTRE
    buzzer_pin_along = XIAO[0] + PAD_OFFSETS[3]
    left_pad_across = XIAO[2] + PAD_INSET
    ground_wire_across = 12.4
    return [
        plan_line([(along, across - BUZZER_PIN_OFFSET), (23.4, across - BUZZER_PIN_OFFSET), (25.4, 9.1), (buzzer_pin_along, 9.1), (buzzer_pin_along, left_pad_across - 0.7)], 'wire w-purple'),
        plan_line([(along, across + BUZZER_PIN_OFFSET), (along, ground_wire_across)], 'wire w-black'),
        plan_circ(along, ground_wire_across, 0.6, 'dot-black'),
    ]


def buzzer_callout(labels):
    lead_y = plan_y(BUZZER_CENTRE[0])
    buzzer_left = plan_x(BUZZER_CENTRE[1] - BUZZER_RADIUS)
    return callout(labels['plan_buzzer'], 29.5, lead_y + 0.6, 'end', f'M30.1 {lead_y} H{buzzer_left - 0.3}')


def cable_entry_on_plan():
    entry_along, entry_across = CABLE_ENTRY
    return [
        plan_line([CABLE_ENTRY, CABLE_FAN_OUT], 'cable'),
        plan_circ(entry_along, entry_across, CABLE_ENTRY_RADIUS, 'cut'),
    ]


def cable_entry_callout(labels):
    lead_y = plan_y(CABLE_ENTRY[0]) + 0.8
    ring_left = plan_x(CABLE_ENTRY[1]) - CABLE_ENTRY_RADIUS
    return callout(labels['plan_cable_entry'], 29.5, lead_y + 0.6, 'end', f'M30.1 {lead_y} H{ring_left + 0.1}')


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


def xiao_board():
    return [
        plan_rect(XIAO, 'p-pcb o', 0.8),
        plan_rect(USB_PORT, 'p-metal o', 0.6),
    ]


def pin_pads(labelled):
    return [mark for offset, left_name, right_name in zip(PAD_OFFSETS, LEFT_PINS, RIGHT_PINS) for mark in pad_pair(offset, left_name, right_name, labelled)]


def xiao_on_plan(labelled):
    underside = [
        plan_circ(BAT_PLUS_PAD[0], BAT_PLUS_PAD[1], 0.7, 'p-pad under-pad'),
        plan_circ(BAT_MINUS_PAD[0], BAT_MINUS_PAD[1], 0.7, 'p-pad under-pad'),
        plan_text(BAT_PLUS_PAD[0] + 1.2, BAT_PLUS_PAD[1], 'BAT+', 'mono t-xs on-dark', 'middle'),
        plan_text(BAT_MINUS_PAD[0] - 0.48, BAT_MINUS_PAD[1] + 0.95, 'BAT-', 'mono t-xs on-dark'),
        plan_circ(ANTENNA_SOCKET[0], ANTENNA_SOCKET[1], 0.9, 'socket'),
        plan_text(62.2, 31, 'XIAO', 'on-dark t-s', 'middle'),
    ]
    return xiao_board() + pin_pads(labelled) + underside


def converter_boards_on_plan(labels):
    step_up_lines = [plan_text(15.4 - index * 1.8, 23, line, 't-xs on-dark', 'middle') for index, line in enumerate(labels['bay_step_up_board'])]
    level_lines = [plan_text(16.6 - index * 1.8, 34.5, line, 't-xs on-dark', 'middle') for index, line in enumerate(labels['bay_level_board'])]
    return [
        plan_rect(STEP_UP, 'p-board o', 0.4),
        *step_up_lines,
        plan_rect(LEVEL_CONVERTER, 'p-board o', 0.4),
        *level_lines,
    ]


def inside(labels):
    out = []
    box_middle = PLAN_LEFT + OUTER_WIDTH / 2

    out.append(text(box_middle, 4.6, labels['plan_title'], 'hd', 'middle'))
    out.append(text(box_middle, 8, labels['plan_upper_end'], 't-s muted', 'middle'))

    out += base_frame()
    out.append(rect(plan_x(INNER_WIDTH - 0.8), plan_y(ANTENNA[1]), 0.6, ANTENNA[1] - ANTENNA[0], 'antfill'))
    out += display_on_plan(labels)
    out.append(plan_rect(BATTERY, 'p-batt o', 1.5))
    out.append(plan_rect(BATTERY_TAB, 'batt-tab'))
    out.append(plan_text(92, 27.8, labels['plan_battery'], '', 'middle'))
    out.append(plan_text(89.2, 27.8, labels['plan_battery_size'], 't-s muted', 'middle'))
    out.append(plan_text(86.8, 27.8, labels['plan_battery_tape'], 't-s muted', 'middle'))
    out += posts()
    out += switch_on_plan()
    out += buzzer_on_plan()
    out += contacts_on_plan()
    out += lower_end_labels(labels)
    out += converter_boards_on_plan(labels)
    out += charging_wires(labels)
    out += cable_entry_on_plan()

    out.append(plan_line([(51.9, 40.5), (50.95, 40.5), (50.95, 42.8), (11.5, 42.8), (8, 41)], 'wire w-red'))
    out.append(plan_line([(8, 43.54), (11, 44.2), (69.7, 44.2), (69.7, XIAO[3])], 'wire w-red'))
    out.append(plan_line([CABLE_FAN_OUT, (51.3, 12.4)], 'wire w-black'))
    out.append(plan_circ(51.3, 12.4, 0.6, 'dot-black'))
    out.append(plan_line([CABLE_FAN_OUT, (48.5, 9.8), (24, 9.8), (21.2, 12.6), (21.2, 21), (STEP_UP[1], 21)], 'wire w-red'))
    out.append(plan_line([(48.7, 25.2), (53, 17.6), (57, 17.6)], 'ribbon'))
    out.append(plan_line([(48.7, 30.3), (53, 38.2), (67.2, 38.2), (67.2, 36.4)], 'ribbon'))
    out.append(plan_line([ANTENNA_SOCKET, (75, 36.5), (75, 46.2), (64.5, 46.2), (56, 54.2), (ANTENNA[1], 54.9)], 'coax'))

    out += buzzer_wires()
    out += xiao_on_plan({'5V', 'GND', '3V3', 'D1', 'D4', 'D5', 'D10'})
    out.append(plan_line([(69.7, XIAO[3]), (69.7, BAT_PLUS_PAD[1] + 0.7)], 'wire w-red hid'))
    out.append(plan_line([(51.9, 28), (BAT_MINUS_PAD[0] - 0.7, BAT_MINUS_PAD[1] + 0.1)], 'wire w-black hid'))
    out.append(plan_line([CABLE_FAN_OUT, (48.5, 11), (24, 11), (22.1, 13), (22.1, 34.5), (LEVEL_CONVERTER[1], 34.5)], 'wire w-yellow'))

    out += callout(labels['plan_screw_post'], 29.5, 17.7, 'end', f'M30.1 17.1 H{plan_x(5.4) - 3.4}')
    out += callout(labels['plan_xiao'], 29.5, 52.1, 'end', f'M30.1 51.5 H{plan_x(XIAO[2]) - 0.3}')
    out += cable_entry_callout(labels)
    out += callout(labels['plan_floor_post'], 29.5, 82.5, 'end', f'M30.1 81.9 H{plan_x(5.6) - 3.3}')
    out += buzzer_callout(labels)

    out += callout(labels['plan_antenna_cable'], 92.6, 56.9, None, f'M92 56.3 H{plan_x(50.15) + 0.5}')
    out += callout(labels['plan_usb_port'], 92.6, 62.6, None, f'M92 62 H{plan_x(USB_PORT[3]) + 0.3}')
    out += callout(labels['plan_display_pads'], 92.6, 68.5, None, f'M92 67.9 H{plan_x(31.56) + 0.9}')
    out += callout(labels['plan_window_cut'], 92.6, 78.6, None, f'M92 78 H{plan_x(WINDOW[3]) + 0.3}')
    out += callout(labels['plan_ribs'], 92.6, 85.9, None, f'M92 85.3 H{plan_x(INNER_WIDTH) + 0.2}')
    out += callout(labels['plan_battery_wires'], 92.6, 93.2, None, f'M92 92.6 H{plan_x(44.2) + 0.5}')
    out += callout(labels['plan_antenna'], 92.6, 101.2, None, f'M92 100.6 H{plan_x(INNER_WIDTH) + 0.2}')
    out += callout(labels['plan_switch'], 92.6, 123.2, None, f'M92 122.6 H78 L{plan_x(SWITCH_KNOB[1]) + 0.3} 120.6')
    return '\n'.join(out)


def bay(labels):
    out = []
    out += base_frame()
    out += display_on_plan(labels)
    out += posts()
    out += switch_on_plan()
    out += buzzer_on_plan()
    out += contacts_on_plan()
    out += lower_end_labels(labels)
    out += cable_entry_on_plan()
    out += converter_boards_on_plan(labels)
    out += cable_entry_callout(labels)
    out += buzzer_callout(labels)
    step_up_lead_y = round(plan_y(STEP_UP[0]) - 0.7, 3)
    out += callout(labels['bay_step_up'], 29.5, step_up_lead_y + 0.6, 'end', f'M30.1 {step_up_lead_y} H{plan_x(STEP_UP[2]) - 0.3}')
    out += callout(labels['bay_level'], 92.6, 101.2, None, f'M92 100.6 H{plan_x(LEVEL_CONVERTER[3]) + 0.3}')
    out += callout(labels['bay_switch'], 92.6, 123.2, None, f'M92 122.6 H78 L{plan_x(SWITCH_KNOB[1]) + 0.3} 120.6')
    return '\n'.join(out)


def connector_on_section(nut_left, hose_axis):
    nut_top = hose_axis - CONNECTOR_NUT_WIDTH / 2
    nut_right = nut_left + CONNECTOR_NUT_LENGTH
    facets = f'M{nut_left} {nut_top + 8} H{nut_right} M{nut_left} {nut_top + 24} H{nut_right}'
    return [
        rect(nut_left, nut_top, CONNECTOR_NUT_LENGTH, CONNECTOR_NUT_WIDTH, 'p-brass o', 1.5),
        path(facets, 'p-none o'),
    ]


def hose_on_section(hose_left, hose_length, clamp_left, hose_axis):
    hose_top = hose_axis - HOSE_OUTER / 2
    hose_right = hose_left + hose_length
    outline = f'M{hose_left} {hose_top} H{hose_right} M{hose_left} {hose_top + HOSE_OUTER} H{hose_right}'
    return [
        rect(hose_left, hose_top, hose_length, HOSE_OUTER, 'p-hose'),
        path(outline, 'p-none o'),
        rect(clamp_left, hose_top - 1.5, 4.5, HOSE_OUTER + 3, 'p-metal o', 0.4),
        rect(clamp_left - 0.5, hose_top - 5.5, 5.5, 4, 'p-metal o', 0.4),
    ]


def lid_screw_head(screw_middle, lid_top):
    return poly([(screw_middle - 1.8, lid_top), (screw_middle + 1.8, lid_top), (screw_middle + 0.9, lid_top + 1.4), (screw_middle - 0.9, lid_top + 1.4)], 'p-metal o')


def section(labels):
    out = []
    outer_right = SECTION_LEFT + OUTER_LENGTH
    lid_bottom = section_y(INNER_HEIGHT)
    lid_top = section_y(INNER_HEIGHT + LID_THICKNESS)
    floor_bottom = SECTION_FLOOR + FLOOR_THICKNESS
    switch_slot = SWITCH_SLOT_HEIGHT
    usb_top = 16.2
    glue_top = lid_top - GLUE_THICKNESS
    cover_top = glue_top - SENSOR_COVER_DEPTH
    body_top = cover_top - SENSOR_BODY_DEPTH
    hose_axis = cover_top - SENSOR_BODY_DEPTH / 2
    sensor_middle = section_x(SENSOR_MIDDLE_ALONG)
    body_left = sensor_middle - SENSOR_BODY_LENGTH / 2
    body_right = body_left + SENSOR_BODY_LENGTH
    cover_left = sensor_middle - SENSOR_COVER_LENGTH / 2
    cover_right = cover_left + SENSOR_COVER_LENGTH
    lower_nut_left = body_left - CONNECTOR_NUT_LENGTH
    upper_nut_right = body_right + CONNECTOR_NUT_LENGTH
    upper_nut_middle = body_right + CONNECTOR_NUT_LENGTH / 2
    cable_middle = section_x(CABLE_ENTRY[0])
    label_line = body_top - 3.9
    gap_line = lid_top - 3.2

    out += hose_on_section(-1, lower_nut_left + 1, lower_nut_left - 6.5, hose_axis)
    out += hose_on_section(upper_nut_right, SECTION_RIGHT_EDGE + 1 - upper_nut_right, upper_nut_right + 2, hose_axis)
    out += connector_on_section(lower_nut_left, hose_axis)
    out += connector_on_section(body_right, hose_axis)
    out.append(rect(body_left, body_top, SENSOR_BODY_LENGTH, SENSOR_BODY_DEPTH, 'p-plastic o', 3))
    out.append(path(f'M{sensor_middle + 11} {hose_axis} H{sensor_middle - 11} M{sensor_middle - 6.8} {hose_axis - 3.4} L{sensor_middle - 11} {hose_axis} L{sensor_middle - 6.8} {hose_axis + 3.4}', 'arrow'))
    out.append(rect(cover_left, cover_top, SENSOR_COVER_LENGTH, SENSOR_COVER_DEPTH, 'p-plastic o', 1))
    out.append(rect(cover_left, glue_top, SENSOR_COVER_LENGTH, GLUE_THICKNESS, 'dot-orange'))

    out.append(rect(SECTION_LEFT, SECTION_FLOOR, section_x(WINDOW[0]) - SECTION_LEFT, FLOOR_THICKNESS, 'p-wall'))
    out.append(rect(section_x(WINDOW[1]), SECTION_FLOOR, outer_right - section_x(WINDOW[1]), FLOOR_THICKNESS, 'p-wall'))
    out.append(rect(section_x(23), floor_bottom, 21, 0.8, 'plate'))
    for wall_from, wall_to in ((0, switch_slot[0]), (switch_slot[1], INNER_HEIGHT)):
        out.append(rect(SECTION_LEFT, section_y(wall_to), END_WALL, wall_to - wall_from, 'p-wall'))
    out.append(rect(outer_right - END_WALL, lid_bottom, END_WALL, INNER_HEIGHT, 'p-wall'))
    out.append(rect(SECTION_LEFT, lid_top, OUTER_LENGTH, LID_THICKNESS, 'p-wall'))
    out.append(rect(SECTION_LEFT + END_WALL + 0.25, lid_bottom, 1.5, LID_LIP, 'p-wall'))
    out.append(rect(outer_right - END_WALL - 1.75, lid_bottom, 1.5, LID_LIP, 'p-wall'))
    out.append(path(f'M{SECTION_LEFT} {lid_bottom} H{SECTION_LEFT + END_WALL} M{outer_right - END_WALL} {lid_bottom} H{outer_right}', 'gasket'))

    for screw_along in SENSOR_SCREWS_ALONG:
        screw_middle = section_x(screw_along)
        out.append(rect(screw_middle - 0.6, cover_top + 2.5, 1.2, lid_bottom - cover_top - 2.5, 'p-metal'))
        out.append(rect(screw_middle - 1.7, lid_bottom, 3.4, 1.1, 'p-metal o', 0.3))
    out.append(path(f'M{cable_middle - 2.8} {lid_bottom + 0.3} H{cable_middle + 2.8}', 'gasket'))
    out.append(rect(cable_middle - 1.6, cover_top + 3, 3.2, lid_bottom - cover_top - 0.4, 'p-plastic', 1.6))
    out += [lid_screw_head(section_x(screw_along), lid_top) for screw_along in LID_SCREWS_ALONG]

    out.append(section_rect(DISPLAY[0], DISPLAY[1], 0, 4, 'p-oled o', 0.3))
    out.append(text(section_x(36), section_y(1.3), labels['section_display'], 't-s on-dark', 'middle'))
    out.append(section_rect(BATTERY[0], BATTERY[1], 0, 0.5, 'foam'))
    out.append(section_rect(BATTERY[0], BATTERY[1], 0.5, 10, 'p-batt o', 0.8))
    out.append(text(section_x(84), section_y(4.4), labels['section_battery'], '', 'middle'))
    out.append(section_rect(XIAO[0] + 0.5, XIAO[1] - 0.5, 10, 12, 'foam'))
    out.append(section_rect(XIAO[0], XIAO[1], 12, 13, 'p-pcb'))
    out.append(section_rect(USB_PORT[0], USB_PORT[1], 13, usb_top, 'p-metal o', 0.3))
    out.append(section_rect(61, 70, 13, 15.3, 'chip'))
    out.append(section_rect(27.4, USB_PORT[0], 11.35, 17.85, 'ghostplug', 1))
    out.append(text(section_x(39.4), section_y(13.9), labels['section_usb_plug'], 't-s muted', 'middle'))

    out.append(section_rect(0, 6.5, switch_slot[0], switch_slot[1], 'p-light o', 0.2))
    out.append(rect(SECTION_LEFT - 1.6, section_y(12.65), END_WALL + 1.6, 1.3, 'knob o', 0.2))
    out.append(path(f'M{section_x(6.5)} {section_y(12.6)} H{section_x(10)} M{section_x(6.5)} {section_y(11.4)} H{section_x(10)}', 'pinline'))
    contact_middle = section_y(CONTACT_HEIGHT)
    out.append(rect(SECTION_LEFT - CONTACT_NUT_LENGTH, contact_middle - CONTACT_NUT_WIDTH / 2, CONTACT_NUT_LENGTH, CONTACT_NUT_WIDTH, 'p-metal o', 1.6))
    out.append(rect(SECTION_LEFT, contact_middle - CONTACT_SHANK_WIDTH / 2, END_WALL, CONTACT_SHANK_WIDTH, 'p-metal'))
    out.append(rect(section_x(0), contact_middle - CONTACT_HEAD_WIDTH / 2, CONTACT_HEAD_HEIGHT, CONTACT_HEAD_WIDTH, 'p-metal o', 0.6))
    contact_label_right = SECTION_LEFT - CONTACT_NUT_LENGTH - 0.8
    out += [text(contact_label_right, contact_middle - 0.4 + index * 2.3, line, '', 'end') for index, line in enumerate(labels['section_contact'])]

    height_line = section_x(16)
    out.append(path(f'M{height_line} {lid_bottom} V{SECTION_FLOOR} M{height_line - 0.75} {lid_bottom} H{height_line + 0.75} M{height_line - 0.75} {SECTION_FLOOR} H{height_line + 0.75}', 'dimline'))
    out.append(text(height_line - 0.6, section_y(11.3), labels['section_inner_height'], 'mono t-s dim', 'middle', -90))
    free_line = section_x(56)
    out.append(path(f'M{free_line} {lid_bottom} V{section_y(usb_top)} M{free_line - 0.7} {lid_bottom} H{free_line + 0.7} M{free_line - 0.7} {section_y(usb_top)} H{free_line + 0.7}', 'dimline'))
    out.append(text(free_line + 1.3, section_y(18.9), labels['section_free_height'], 'mono t-s dim'))
    out.append(path(f'M{outer_right + 4} {lid_top} V{floor_bottom} M{outer_right + 3.2} {lid_top} H{outer_right + 4.8} M{outer_right + 3.2} {floor_bottom} H{outer_right + 4.8}', 'dimline'))
    out.append(text(outer_right + 6.3, (lid_top + floor_bottom) / 2, labels['section_outer_height'], 'mono t-s dim', 'middle', -90))
    out.append(path(f'M{section_x(0)} 57 H{section_x(INNER_LENGTH)} M{section_x(0)} 56.2 V57.8 M{section_x(INNER_LENGTH)} 56.2 V57.8', 'dimline'))
    out.append(text(section_x(INNER_LENGTH / 2), 59.8, labels['section_inner_length'], 'mono t-s dim', 'middle'))

    out += callout(labels['section_sensor'], sensor_middle, label_line, 'middle', f'M{sensor_middle} {label_line + 1} V{body_top - 0.3}')
    out += callout(labels['section_connector'], upper_nut_middle, label_line, 'middle', f'M{upper_nut_middle} {label_line + 1} V{body_top - 0.3}')
    out.append(text(4, hose_axis + 0.6, labels['section_to_valve'], 't-s muted'))
    out.append(text(SECTION_RIGHT_EDGE - 2, hose_axis + 0.6, labels['section_to_funnel'], 't-s muted', 'end'))
    lower_lid_screw = section_x(LID_SCREWS_ALONG[0])
    out.append(path(f'M{lower_lid_screw} {lid_top - 4.8} V{lid_top - 0.3}', 'lead'))
    out.append(text(lower_lid_screw - 3.6, lid_top - 5.4, labels['section_lid_screws']))
    out.append(path(f'M{cover_left - 1.8} {gap_line - 0.5} L{cover_left - 0.3} {glue_top - 0.1}', 'lead'))
    out.append(text(cover_left - 2.4, gap_line, labels['section_epoxy'], '', 'end'))
    out.append(path(f'M{cover_right + 2.1} {gap_line - 0.6} H{section_x(SENSOR_SCREWS_ALONG[1]) + 0.9}', 'lead'))
    out.append(text(cover_right + 2.6, gap_line, labels['section_sensor_screws']))
    out.append(text(cable_middle - 2.3, lid_bottom + 3.85, labels['section_cable'], '', 'end'))
    xiao_right = section_x(XIAO[1])
    out += callout(labels['section_xiao'], xiao_right + 2.9, section_y(12), None, f'M{xiao_right + 2.3} {section_y(12.6)} H{xiao_right + 0.4}')
    out.append(text(section_x(84), 52.6, labels['section_front'], 't-s muted', 'middle'))
    out += callout(labels['section_lid'], 17.5, lid_top + 0.8, 'end', f'M18 {lid_top + 0.3} H{SECTION_LEFT - 0.2}')
    out += callout(labels['section_plate'], section_x(33.5), 53.6, 'middle', f'M{section_x(33.5)} 51.6 V{floor_bottom + 1.1}')
    out.append(path(f'M18 {lid_bottom} H19.6', 'lead'))
    out.append(text(17.5, lid_bottom + 0.6, labels['section_gasket'], '', 'end'))
    out.append(text(17.5, section_y(11.4), labels['section_switch'], '', 'end'))
    return '\n'.join(out)


def text_lines(lines, x, y, cls='', anchor=None, line_height=SHEET_LINE_HEIGHT):
    return [text(x, y + index * line_height, line, cls, anchor) for index, line in enumerate(lines)]


def drill_mark(x, y, radius, cls='t-open'):
    arm = radius + 0.4
    return [
        circ(x, y, radius, cls),
        segments([((x - arm, y), (x + arm, y)), ((x, y - arm), (x, y + arm))], 't-cross'),
    ]


def upright_dimension(x, y_from, y_to, label):
    end_marks = [((x - 0.9, y_from), (x + 0.9, y_from)), ((x - 0.9, y_to), (x + 0.9, y_to))]
    return [
        segments([((x, y_from), (x, y_to))] + end_marks, 'dimline'),
        text(x - 1.2, (y_from + y_to) / 2, label, 'mono t-s dim', 'middle', -90),
    ]


def flat_dimension(y, x_from, x_to, label):
    end_marks = [((x_from, y - 0.9), (x_from, y + 0.9)), ((x_to, y - 0.9), (x_to, y + 0.9))]
    return [
        segments([((x_from, y), (x_to, y))] + end_marks, 'dimline'),
        text((x_from + x_to) / 2, y - 1.2, label, 'mono t-s dim', 'middle'),
    ]


def sheet_callout(lines, text_x, anchor, lead_points):
    lead_start_y = lead_points[0][1]
    return [polyline(lead_points, 'lead')] + text_lines(lines, text_x, lead_start_y + 1.1, '', anchor, 4.4)


def window_drill_offsets():
    window_width = WINDOW[3] - WINDOW[2]
    window_height = WINDOW[1] - WINDOW[0]
    pitch = (window_width - 2 * WINDOW_DRILL_INSET) / (WINDOW_DRILL_COLUMNS - 1)
    rows_down = (WINDOW_DRILL_INSET, window_height - WINDOW_DRILL_INSET)
    long_sides = [(WINDOW_DRILL_INSET + pitch * column, down) for down in rows_down for column in range(WINDOW_DRILL_COLUMNS)]
    short_sides = [(WINDOW_DRILL_INSET, window_height / 2), (window_width - WINDOW_DRILL_INSET, window_height / 2)]
    return long_sides + short_sides


def sheet_header(labels):
    return [
        text(SHEET_EDGE, 17, labels['sheet_title'], 't-title'),
        text(SHEET_WIDTH - SHEET_EDGE, 17, labels['sheet_scale'], 'mono', 'end'),
        text(SHEET_EDGE, 23.8, labels['sheet_print_hint']),
    ]


def floor_template(labels):
    left, top = FLOOR_TEMPLATE_AT
    bottom = top + OUTER_LENGTH
    middle = left + OUTER_WIDTH / 2
    window_left = left + SIDE_WALL + INNER_WIDTH - WINDOW[3]
    window_top = bottom - END_WALL - WINDOW[1]
    window_width = WINDOW[3] - WINDOW[2]
    window_height = WINDOW[1] - WINDOW[0]
    window_bottom = window_top + window_height
    paper = [
        rect(left, top, OUTER_WIDTH, OUTER_LENGTH, 't-edge', 3),
        rect(left + TEMPLATE_MARGIN, top + TEMPLATE_MARGIN, OUTER_WIDTH - 2 * TEMPLATE_MARGIN, OUTER_LENGTH - 2 * TEMPLATE_MARGIN, 't-cut'),
        rect(window_left, window_top, window_width, window_height, 't-open'),
    ]
    drills = [mark for across, down in window_drill_offsets() for mark in drill_mark(window_left + across, window_top + down, WINDOW_DRILL_RADIUS, 't-drill')]
    sizes = upright_dimension(left + 6.5, window_bottom, bottom, labels['sheet_window_from_end']) + flat_dimension(window_top + window_height / 2, left, window_left, labels['sheet_window_from_side'])
    names = [
        text(middle, top + 9.5, labels['plan_upper_end'], 't-s muted', 'middle'),
        text(middle, top + 21, labels['sheet_floor_title'], 'hd', 'middle'),
        text(middle, top + 26.5, labels['sheet_floor_side'], '', 'middle'),
        text(middle, window_top - 3.2, labels['sheet_window'], '', 'middle'),
        text(middle, bottom - 6, labels['plan_lower_end'], 't-s muted', 'middle'),
    ]
    advice = text_lines(labels['sheet_floor_margin'], middle, top + 36, 't-s muted', 'middle') + text_lines(labels['sheet_window_drill'], middle, window_bottom + 6.5, 't-s', 'middle')
    return paper + drills + sizes + names + advice


def lid_template(labels):
    left, top = LID_TEMPLATE_AT
    middle = left + LID_WIDTH / 2
    centre = top + LID_LENGTH / 2
    cut_left = middle - LID_LIP_INNER_WIDTH / 2
    cut_top = centre - LID_LIP_INNER_LENGTH / 2
    body_left = middle - SENSOR_BODY_WIDTH / 2
    body_top = centre - SENSOR_BODY_LENGTH / 2
    body_bottom = body_top + SENSOR_BODY_LENGTH
    cable_x = left + LID_WIDTH - SIDE_WALL - CABLE_ENTRY[1]
    cable_y = top + LID_LENGTH - END_WALL - CABLE_ENTRY[0]
    arrow_top = body_bottom + 3
    arrow_tip = body_bottom + 11
    hole_centres = [(middle + side * LID_HOLE_SPACING_ACROSS / 2, centre + end * LID_HOLE_SPACING_ALONG / 2) for side in (-1, 1) for end in (-1, 1)]
    paper = [
        rect(left, top, LID_WIDTH, LID_LENGTH, 't-edge', 3),
        rect(cut_left, cut_top, LID_LIP_INNER_WIDTH, LID_LIP_INNER_LENGTH, 't-cut', 2.5),
        rect(body_left, body_top, SENSOR_BODY_WIDTH, SENSOR_BODY_LENGTH, 't-edge', 3),
        segments([((middle, cut_top), (middle, cut_top + LID_LIP_INNER_LENGTH)), ((cut_left, centre), (cut_left + LID_LIP_INNER_WIDTH, centre))], 't-axis'),
        segments([((middle, arrow_top), (middle, arrow_tip)), ((middle - 2.4, arrow_tip - 3), (middle, arrow_tip)), ((middle + 2.4, arrow_tip - 3), (middle, arrow_tip))], 't-arrow'),
    ]
    holes = [circ(x, y, LID_HOLE_RADIUS, 't-hole') for x, y in hole_centres]
    cable = drill_mark(cable_x, cable_y, CABLE_ENTRY_RADIUS, 't-open t-maybe')
    names = [
        text(middle, top + 14, labels['plan_upper_end'], 't-s muted halo', 'middle'),
        text(middle, top + 22, labels['sheet_lid_title'], 'hd halo', 'middle'),
        text(middle, top + 27.5, labels['sheet_lid_side'], 'halo', 'middle'),
        text(cable_x + 2.5, cable_y + 6.6, labels['sheet_lid_cable'], 't-s halo', 'end'),
        text(middle, arrow_tip + 5, labels['sheet_lid_flow'], 't-s halo', 'middle'),
        text(middle, top + LID_LENGTH - 9.5, labels['plan_lower_end'], 't-s muted halo', 'middle'),
    ]
    advice = text_lines(labels['sheet_lid_rubbing'], middle, body_top + 10, 't-s muted halo', 'middle')
    return paper + holes + cable + names + advice


def plate_template(labels):
    left, top = PLATE_TEMPLATE_AT
    middle = left + CLEAR_PLATE_LENGTH / 2
    return [
        rect(left, top, CLEAR_PLATE_LENGTH, CLEAR_PLATE_WIDTH, 't-cut'),
        text(middle, top + 9, labels['sheet_plate_title'], 'hd', 'middle'),
        text(middle, top + 14.5, labels['sheet_plate_size'], 'mono t-s', 'middle'),
    ]


def how_to(labels):
    left, top = HOW_TO_AT
    return [text(left, top, labels['sheet_how_to_title'], 'hd')] + text_lines(labels['sheet_how_to'], left, top + 6.5)


def plan_template(labels):
    left, top = PLAN_TEMPLATE_AT
    box_middle = PLAN_LEFT + OUTER_WIDTH / 2
    part_middle = INNER_WIDTH / 2
    outer_bottom = PLAN_TOP + OUTER_LENGTH
    left_text = PLAN_LEFT - 1.7
    left_lead = PLAN_LEFT - 1
    right_text = PLAN_LEFT + OUTER_WIDTH + 1.75
    right_lead = right_text - 0.6
    right_wall = plan_x(INNER_WIDTH) + 0.2
    screw_post_y = plan_y(SCREW_POSTS[2][0])
    floor_post_y = plan_y(FLOOR_POSTS[2][0])
    cable_y = plan_y(CABLE_ENTRY[0])
    nut_y = outer_bottom + 5
    usb_y = plan_y(55)
    antenna_y = plan_y(46.6)
    window_y = plan_y(39.6)
    ribs_y = plan_y(29.6)
    switch_y = outer_bottom + 3.8
    buzzer_y = plan_y(BUZZER_CENTRE[0])
    buzzer_left = plan_x(BUZZER_CENTRE[1] - BUZZER_RADIUS)
    parts = (
        base_frame()
        + [rect(plan_x(INNER_WIDTH - 0.8), plan_y(ANTENNA[1]), 0.6, ANTENNA[1] - ANTENNA[0], 'antfill')]
        + display_board()
        + [plan_rect(BATTERY, 'p-batt o', 1.5), plan_rect(BATTERY_TAB, 'batt-tab')]
        + posts()
        + switch_on_plan()
        + buzzer_on_plan()
        + contacts_on_plan()
        + cable_entry_on_plan()
        + xiao_board()
        + pin_pads(set())
    )
    names = [
        text(box_middle, PLAN_TOP - 1.8, labels['plan_upper_end'], 't-s muted', 'middle'),
        plan_text(98, part_middle, labels['sheet_plan_title'], 'hd', 'middle'),
        plan_text(93.4, part_middle, labels['sheet_plan_view'], 't-s', 'middle'),
        plan_text(84.5, part_middle, labels['sheet_plan_battery'], '', 'middle'),
        plan_text(80, part_middle, labels['sheet_plan_battery_size'], 't-s muted', 'middle'),
        plan_text(63.5, part_middle, 'XIAO', 'on-dark', 'middle'),
        plan_text(53.7, part_middle, 'USB', 't-s', 'middle'),
        plan_text(42.6, part_middle, labels['sheet_plan_display'], 'on-dark', 'middle'),
        plan_text(32.3, part_middle, labels['plan_window'], 'on-dark', 'middle'),
        plan_text(23.3, part_middle, labels['sheet_plan_glass_down'], 't-s on-dark', 'middle'),
        plan_text(14.5, part_middle, labels['sheet_plan_bay'], 't-s muted', 'middle'),
        plan_text(4.6, CONTACT_MINUS_ACROSS, '-', 'mono', 'middle'),
        plan_text(4.6, CONTACT_PLUS_ACROSS, '+', 'mono', 'middle'),
        text(box_middle, outer_bottom + 13.7, labels['plan_lower_end'], 't-s muted', 'middle'),
    ]
    callouts = (
        sheet_callout(labels['sheet_plan_screw_post'], left_text, 'end', [(left_lead, screw_post_y), (plan_x(SCREW_POSTS[2][1]) - 3.4, screw_post_y)])
        + sheet_callout(labels['sheet_plan_floor_post'], left_text, 'end', [(left_lead, floor_post_y), (plan_x(FLOOR_POSTS[2][1]) - 3.2, floor_post_y)])
        + sheet_callout(labels['sheet_plan_cable'], left_text, 'end', [(left_lead, cable_y), (plan_x(CABLE_ENTRY[1]) - CABLE_ENTRY_RADIUS - 0.1, cable_y)])
        + sheet_callout(labels['sheet_plan_contacts'], left_text, 'end', [(left_lead, nut_y), (plan_x(CONTACT_MINUS_ACROSS) - CONTACT_NUT_WIDTH / 2 - 0.1, nut_y)])
        + sheet_callout(labels['sheet_plan_buzzer'], left_text, 'end', [(left_lead, buzzer_y), (buzzer_left - 0.3, buzzer_y)])
        + sheet_callout(labels['sheet_plan_usb'], right_text, None, [(right_lead, usb_y), (plan_x(USB_PORT[3]) + 0.3, usb_y)])
        + sheet_callout(labels['sheet_plan_antenna'], right_text, None, [(right_lead, antenna_y), (right_wall, antenna_y)])
        + sheet_callout(labels['sheet_plan_window'], right_text, None, [(right_lead, window_y), (plan_x(WINDOW[3]) + 0.3, window_y)])
        + sheet_callout(labels['sheet_plan_ribs'], right_text, None, [(right_lead, ribs_y), (right_wall, ribs_y)])
        + sheet_callout(labels['sheet_plan_switch'], right_text, None, [(right_lead, switch_y), (78, switch_y), (plan_x(SWITCH_KNOB[1]) + 0.3, outer_bottom + 1.8)])
    )
    moved_into_place = f'<g transform="translate({n(left - PLAN_LEFT)} {n(top - PLAN_TOP)})">'
    return [moved_into_place] + parts + names + callouts + ['</g>']


def end_wall_template(labels):
    left, top = WALL_TEMPLATE_AT
    cut_left = left + TEMPLATE_MARGIN
    cut_right = left + OUTER_WIDTH - TEMPLATE_MARGIN
    contact_y = top + INNER_HEIGHT - CONTACT_HEIGHT
    minus_x = left + SIDE_WALL + CONTACT_MINUS_ACROSS
    plus_x = left + SIDE_WALL + CONTACT_PLUS_ACROSS
    slot_left = left + SIDE_WALL + SWITCH_SLOT[0]
    slot_right = left + SIDE_WALL + SWITCH_SLOT[1]
    slot_top = top + INNER_HEIGHT - SWITCH_SLOT_HEIGHT[1]
    slot_bottom = top + INNER_HEIGHT - SWITCH_SLOT_HEIGHT[0]
    slot_middle = (slot_top + slot_bottom) / 2
    paper = [
        rect(left, top, OUTER_WIDTH, BASE_HEIGHT, 't-edge', 2),
        rect(cut_left, top, cut_right - cut_left, BASE_HEIGHT - TEMPLATE_MARGIN, 't-cut'),
        segments([((cut_left, top), (cut_right, top))], 't-rim'),
        rect(slot_left, slot_top, slot_right - slot_left, slot_bottom - slot_top, 't-open'),
    ]
    rim_marks = [poly([(x - 1.6, top + 3.4), (x + 1.6, top + 3.4), (x, top + 0.9)], 't-mark') for x in (cut_left + 3.5, cut_left + 8.5)]
    drills = (
        drill_mark(minus_x, contact_y, CONTACT_HOLE_RADIUS)
        + drill_mark(plus_x, contact_y, CONTACT_HOLE_RADIUS)
        + drill_mark(slot_left + SLOT_DRILL_RADIUS, slot_middle, SLOT_DRILL_RADIUS, 't-drill')
        + drill_mark(slot_right - SLOT_DRILL_RADIUS, slot_middle, SLOT_DRILL_RADIUS, 't-drill')
    )
    names = [
        text(minus_x, contact_y + 7, '-', 'mono', 'middle'),
        text(plus_x, contact_y + 7, '+', 'mono', 'middle'),
        text((plus_x + CONTACT_HOLE_RADIUS + cut_right) / 2, top + 5.4, labels['sheet_wall_rim'], 't-s', 'middle'),
        text(slot_left - 1.6, slot_middle + 1, labels['sheet_wall_slider'], 't-s', 'end'),
        text(cut_left + 2, top + 20.5, labels['sheet_wall_title'], 'hd'),
        text(cut_right - 2, top + 20.5, labels['sheet_wall_side'], 't-s', 'end'),
    ]
    return paper + rim_marks + drills + names


def ruler_tick_length(position):
    if position % 10 == 0:
        return 3.0
    if position % 5 == 0:
        return 2.1
    return 1.3


def flat_ruler(labels):
    left, baseline = FLAT_RULER_AT
    ticks = [((left + position, baseline), (left + position, baseline - ruler_tick_length(position))) for position in range(RULER_LENGTH + 1)]
    numbers = [text(left + position, baseline - 4.2, str(position), 'mono t-s', 'middle') for position in (0, 50, 100)]
    name = text(left + 75, baseline - 4.2, labels['sheet_ruler'], 't-s', 'middle')
    return [segments([((left, baseline), (left + RULER_LENGTH, baseline))] + ticks, 't-rule')] + numbers + [name]


def upright_ruler(labels):
    left, top = UPRIGHT_RULER_AT
    ticks = [((left, top + position), (left + ruler_tick_length(position), top + position)) for position in range(RULER_LENGTH + 1)]
    numbers = [text(left + 4.3, top + position + 1, str(position), 'mono t-s') for position in (0, 50, 100)]
    name = text(left - 2, top + 75, labels['sheet_ruler'], 't-s', 'middle', -90)
    return [segments([((left, top), (left, top + RULER_LENGTH))] + ticks, 't-rule')] + numbers + [name]


def line_legend(labels):
    left, top = LINE_LEGEND_AT
    sample_right = left + 9
    rows = [top + 7 + index * 5.5 for index in range(5)]
    samples = [
        segments([((left, rows[0] - 1), (sample_right, rows[0] - 1))], 't-cut'),
        segments([((left, rows[1] - 1), (sample_right, rows[1] - 1))], 't-edge'),
        rect(left, rows[2] - 2.6, 9, 3.2, 't-open'),
        circ(left + 4.5, rows[3] - 1, LID_HOLE_RADIUS, 't-hole'),
        segments([((left, rows[4] - 1), (sample_right, rows[4] - 1))], 't-axis'),
    ]
    names = [text(left + 12, row, name, 't-s') for row, name in zip(rows, labels['sheet_legend'])]
    notes = text_lines(labels['sheet_notes'], left, rows[4] + 12)
    return [text(left, top, labels['sheet_legend_title'], 'hd')] + samples + names + notes


def template_sheet(labels):
    pieces = [
        sheet_header(labels),
        floor_template(labels),
        lid_template(labels),
        plate_template(labels),
        how_to(labels),
        plan_template(labels),
        end_wall_template(labels),
        upright_ruler(labels),
        line_legend(labels),
        flat_ruler(labels),
    ]
    return '\n'.join(mark for piece in pieces for mark in piece)


def markers_in(template):
    return set(re.findall(r'@@([A-Za-z0-9_]+)@@', template))


def filled(template, replacements):
    page = template
    for marker, value in replacements.items():
        page = page.replace(f'@@{marker}@@', value)
    return page


def build(template_path, texts_path, output_path):
    with open(template_path, encoding='utf-8') as handle:
        template = handle.read()
    with open(texts_path, encoding='utf-8') as handle:
        texts = json.load(handle)
    labels = texts['figures']
    figures = {
        'HERO': hero(labels),
        'INSIDE': inside(labels),
        'SECTION': section(labels),
        'BAY': bay(labels),
        'TEMPLATES': template_sheet(labels),
    }
    replacements = {**texts['page'], **figures}
    markers_without_text = markers_in(template) - set(replacements)
    texts_without_marker = set(replacements) - markers_in(template)
    if markers_without_text or texts_without_marker:
        raise SystemExit(f'markers without a text: {sorted(markers_without_text)}, texts without a marker: {sorted(texts_without_marker)}')
    with open(output_path, 'w', encoding='utf-8') as handle:
        handle.write(filled(template, replacements))


build(sys.argv[1], sys.argv[2], sys.argv[3])
