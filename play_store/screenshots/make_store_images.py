#!/usr/bin/env python3
"""Build the Play Store images from the raw phone captures in raw/ (1080x2410, Pixel 10 Pro).

  clean_phone/  each capture scaled to 2160 px tall (Play allows at most 2:1), edges extended to 1080 wide
  store_cards/  headline + subtitle above the capture in a phone frame

Run from anywhere: python3 play_store/screenshots/make_store_images.py   (needs Pillow + numpy)
Take raw captures with the SystemUI demo status bar (10:00, full battery) and Do Not Disturb on.
"""
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

HERE = Path(__file__).resolve().parent
W, H = 1080, 2160
FONT_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
BG_TOP, BG_BOTTOM = (14, 18, 26), (23, 29, 41)
ACCENT = (127, 209, 255)
FRAME = (45, 54, 72)

# raw capture, output name, headline, subtitle
CARDS = [
    ("raw_01_glasses_main", "01_device_connection", "DPVR G5 Companion", "Direct BLE connection · No account · No telemetry"),
    ("raw_02_gallery_grid", "02_media_sync", "Wi-Fi Direct Media Sync", "Fast offline download of photos, videos & audio"),
    ("raw_03_photo_viewer", "03_media_viewer", "High-Res Media Viewer", "Inspect POV shots with smooth pinch & pan zoom"),
    ("raw_04_ai_settings_top", "04_ai_multimodel", "Your Choice of AI", "Gemini, Claude, OpenAI & local endpoints via AI button"),
    ("raw_05_action_verbs", "05_voice_intents", "Voice Action Intents", "Trigger navigation, music & sharing hands-free"),
    ("raw_06_hands_free_settings", "06_hands_free", "Hands-Free In Pocket", "Read notifications aloud & announce incoming calls"),
]


def clean_phone(shot: Image.Image) -> Image.Image:
    """Uniform scale to H tall, then repeat each row's edge pixels out to W (no stretching of the UI)."""
    w = round(shot.width * H / shot.height)
    px = np.asarray(shot.resize((w, H), Image.LANCZOS))
    left = (W - w) // 2
    return Image.fromarray(np.pad(px, ((0, 0), (left, W - w - left), (0, 0)), mode="edge"))


def store_card(shot: Image.Image, title: str, subtitle: str) -> Image.Image:
    t = np.linspace(0, 1, H)[:, None, None]
    grad = (np.array(BG_TOP) * (1 - t) + np.array(BG_BOTTOM) * t).astype(np.uint8)
    card = Image.fromarray(np.repeat(grad, W, axis=1))
    d = ImageDraw.Draw(card)
    d.text((W / 2, 105), title, font=ImageFont.truetype(FONT_BOLD, 44), fill="white", anchor="mm")
    d.text((W / 2, 160), subtitle, font=ImageFont.truetype(FONT, 24), fill=ACCENT, anchor="mm")
    d.rectangle((480, 194, 600, 196), fill=ACCENT)

    # Phone: 4 px frame, 860 px wide screen, bottom running off the card.
    x0, y0, sw, radius = 106, 236, 860, 56
    sh = round(shot.height * sw / shot.width)
    shadow = Image.new("L", (W, H), 0)
    ImageDraw.Draw(shadow).rounded_rectangle((x0, y0 + 12, x0 + sw + 8, H + 200), radius, fill=110)
    card.paste((0, 0, 0), (0, 0), shadow.filter(ImageFilter.GaussianBlur(24)))
    ImageDraw.Draw(card).rounded_rectangle((x0, y0, x0 + sw + 8, H + 200), radius, fill=FRAME)
    mask = Image.new("L", (sw, sh), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, sw - 1, sh + radius), radius - 4, fill=255)
    card.paste(shot.resize((sw, sh), Image.LANCZOS), (x0 + 4, y0 + 4), mask)
    return card


def main() -> None:
    for raw, out, title, subtitle in CARDS:
        shot = Image.open(HERE / "raw" / f"{raw}.png").convert("RGB")
        assert shot.size == (1080, 2410), f"{raw}: expected a 1080x2410 capture, got {shot.size}"
        clean_phone(shot).save(HERE / "clean_phone" / f"{out}.png", optimize=True)
        store_card(shot, title, subtitle).save(HERE / "store_cards" / f"{out}.png", optimize=True)
        print(out)


if __name__ == "__main__":
    main()
