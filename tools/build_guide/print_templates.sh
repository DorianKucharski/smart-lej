#!/bin/sh
set -eu
page="$(realpath "$1")"
"${CHROME:-google-chrome}" --headless --no-pdf-header-footer --virtual-time-budget=8000 --print-to-pdf="$2" "file://$page"
