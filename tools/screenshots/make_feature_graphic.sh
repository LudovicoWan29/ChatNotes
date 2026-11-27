#!/usr/bin/env bash
# Builds the 1024x500 F-Droid feature graphic from the phone screenshots.
# The swipe is the key: screenshot 3 (mid-swipe) -> screenshot 4 (the thread it opens).
# Needs ImageMagick 7 ("magick") and the Noto Sans font. Run take_screenshots.py first.
set -euo pipefail

REPO="$(cd "$(dirname "$0")/../.." && pwd)"
IMG="$REPO/fastlane/metadata/android/en-US/images"
SHOTS="$IMG/phoneScreenshots"
OUT="$IMG/featureGraphic.png"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

FONT_BOLD="/usr/share/fonts/noto/NotoSans-Bold.ttf"
FONT_REG="/usr/share/fonts/noto/NotoSans-Regular.ttf"
BG_TOP="#B07F57"    # brown gradient, same family as the launcher icon
BG_BOTTOM="#4A2E1D"
TITLE="#FFFFFF"
ACCENT="#FFE6BF"    # light amber for the subtitle
BEZEL="#0B0705"     # phone body colour

W=256               # screen width inside the phone
SIDE=9              # bezel thickness at the sides
TOP=18              # bezel thickness at the top (keeps the status bar well inside the screen)
PHONE_Y=34          # top of the phones in the banner (they bleed off the bottom edge)
A_X=384             # left phone x
B_X=740             # right phone x (arrow sits in the gap between them)
SHADOW_PAD=28       # extra margin the soft shadow adds around each phone image

# A phone: bezel + rounded screen showing the top part of a screenshot, soft shadow.
phone() {
  local src="$1" dst="$2"
  magick "$src" -crop 1080x2000+0+0 +repage -resize ${W}x +repage -alpha set "$TMP/raw.png"
  local h; h=$(magick identify -format %h "$TMP/raw.png")
  local fw=$((W + 2 * SIDE)) fh=$((h + TOP + 40))

  # rounded screen
  magick "$TMP/raw.png" \
    \( -size ${W}x${h} xc:none -fill white -draw "roundrectangle 0,0 $((W-1)),$((h-1)) 24,24" \) \
    -compose DstIn -composite -compose over "$TMP/screen.png"

  # body (bezel + thin light outline), then the screen inset into it, then the shadow
  magick -size ${fw}x${fh} xc:none \
    -fill "$BEZEL" -stroke "rgba(255,255,255,0.45)" -strokewidth 3 \
    -draw "roundrectangle 1,1 $((fw-2)),$((fh+60)) 34,34" -stroke none \
    "$TMP/screen.png" -geometry +${SIDE}+${TOP} -composite \
    \( +clone -background black -shadow 70x14+0+8 \) +swap -background none -layers merge +repage \
    "$dst"
}

phone "$SHOTS/3.png" "$TMP/swipe.png"
phone "$SHOTS/4.png" "$TMP/thread.png"

# rounded app icon
ICON="$TMP/icon.png"
magick "$IMG/icon.png" -resize 76x76 -alpha set \
  \( -size 76x76 xc:none -fill white -draw "roundrectangle 0,0 75,75 18,18" \) \
  -compose DstIn -composite -compose over \
  \( +clone -background black -shadow 60x8+0+4 \) +swap -background none -layers merge +repage "$ICON"

# arrow, centred in the gap between the two phones
GAP_L=$((A_X + W + 2 * SIDE))
GAP_R=$B_X
MID=$(((GAP_L + GAP_R) / 2))
AY=262
AX1=$((MID - 24)); AX2=$((MID + 10)); AX3=$((MID + 26))

magick -size 1024x500 xc: -sparse-color Barycentric "0,0 $BG_TOP 1024,500 $BG_BOTTOM" \
  "$ICON" -geometry +40+40 -composite \
  -font "$FONT_BOLD" -fill "$TITLE" -pointsize 30 -annotate +128+98 "Chat Notes" \
  -font "$FONT_BOLD" -fill "$TITLE" -pointsize 39 -annotate +42+236 "Notes as if you" \
  -font "$FONT_BOLD" -fill "$TITLE" -pointsize 39 -annotate +42+286 "were messaging" \
  -font "$FONT_BOLD" -fill "$ACCENT" -pointsize 24 -annotate +44+354 "Swipe a message" \
  -font "$FONT_BOLD" -fill "$ACCENT" -pointsize 24 -annotate +44+388 "and open its thread" \
  -font "$FONT_REG" -fill "#F1E2D3" -pointsize 17 -annotate +44+450 "Notes · Checklists · Tables" \
  -font "$FONT_REG" -fill "#F1E2D3" -pointsize 17 -annotate +44+474 "Offline · Private · Open source" \
  "$TMP/swipe.png"  -geometry +$((A_X - SHADOW_PAD))+$((PHONE_Y - SHADOW_PAD)) -composite \
  "$TMP/thread.png" -geometry +$((B_X - SHADOW_PAD))+$((PHONE_Y - SHADOW_PAD)) -composite \
  -stroke "$TITLE" -strokewidth 6 -fill none -draw "line $AX1,$AY $AX2,$AY" \
  -stroke none -fill "$TITLE" -draw "polygon $AX3,$AY $((AX2-6)),$((AY-15)) $((AX2-6)),$((AY+15))" \
  -alpha off -depth 8 -strip "$OUT"

echo "wrote $OUT ($(magick identify -format '%wx%h, %b' "$OUT"))"
