#!/usr/bin/env python3
"""
Tạo ảnh sản phẩm placeholder (JPG 900x900) trong frontend/public/images/products
để các đường dẫn /images/products/*.jpg trong seed DB hiển thị được khi chưa có ảnh thật.

Chạy lại khi cần:
    python3 frontend/scripts/generate_product_images.py
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

SIZE = 900
OUT_DIR = Path(__file__).resolve().parent.parent / "public" / "images" / "products"
OUT_DIR.mkdir(parents=True, exist_ok=True)


def rgb(hex_color):
    hex_color = hex_color.lstrip("#")
    return tuple(int(hex_color[i : i + 2], 16) for i in (0, 2, 4))


def mix(c1, c2, t):
    c1, c2 = rgb(c1) if isinstance(c1, str) else c1, rgb(c2) if isinstance(c2, str) else c2
    return tuple(round(a + (b - a) * t) for a, b in zip(c1, c2))


def lighten(color, t):
    return mix(color, "#ffffff", t)


def darken(color, t):
    return mix(color, "#000000", t)


def background(colors, tint_index=0):
    bg = colors["bg"]
    top = lighten(bg, 0.55 if tint_index == 0 else 0.38)
    bottom = darken(bg, 0.05 if tint_index == 0 else 0.0)

    img = Image.new("RGBA", (SIZE, SIZE), (255, 255, 255, 255))
    draw = ImageDraw.Draw(img)
    for y in range(SIZE):
        t = y / (SIZE - 1)
        draw.line([(0, y), (SIZE, y)], fill=mix(top, bottom, t) + (255,))

    overlay = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    # Vòng tròn sáng phía sau sản phẩm
    od.ellipse([120 + tint_index * 16, 110, 780 - tint_index * 10, 770], fill=(255, 255, 255, 95))
    od.ellipse([190 - tint_index * 8, 180, 710 + tint_index * 12, 700], fill=(255, 255, 255, 70))
    # Chấm nhấn màu thương hiệu
    accent = colors["accent"]
    accent_rgb = rgb(accent)
    od.ellipse([675, 125, 755, 205], fill=accent_rgb + (45,))
    od.ellipse([95, 620, 150, 675], fill=accent_rgb + (35,))
    img = Image.alpha_composite(img, overlay)

    # Bóng đổ mềm dưới sản phẩm
    shadow = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    sd.ellipse([245, 705, 655, 775], fill=(17, 17, 17, 58))
    shadow = shadow.filter(ImageFilter.GaussianBlur(22))
    return Image.alpha_composite(img, shadow)


def helper_outline(d, kind, outline):
    """Viền mảnh cho sản phẩm màu sáng (ví dụ AirPods trắng)."""
    return {"outline": outline, "width": 4} if outline else {}


def draw_overear(d, c):
    body, cushion, accent = c["body"], c["cushion"], c["accent"]
    kw = helper_outline(d, "overear", c.get("outline"))

    # Mũ tai nghe (vòng cung)
    d.arc([215, 165, 685, 565], start=185, end=355, fill=body, width=54)
    d.arc([232, 184, 668, 548], start=200, end=340, fill=lighten(body, 0.22), width=8)
    d.arc([215, 165, 685, 565], start=257, end=283, fill=accent, width=18)

    # Đệm đầu
    d.rounded_rectangle([398, 180, 502, 228], radius=24, fill=cushion,
                        outline=c.get("outline"), width=3 if c.get("outline") else 0)

    # Chân nối hai bên
    d.rounded_rectangle([200, 352, 252, 480], radius=22, fill=body, **kw)
    d.rounded_rectangle([648, 352, 700, 480], radius=22, fill=body, **kw)

    # Hai củ tai
    for x in (155, 575):
        d.rounded_rectangle([x, 432, x + 170, 704], radius=78, fill=body, **kw)
        d.rounded_rectangle([x + 27, 472, x + 143, 664], radius=50, fill=cushion,
                            outline=c.get("outline"), width=3 if c.get("outline") else 0)
        d.ellipse([x + 63, 532, x + 107, 576], fill=accent)


def draw_tws(d, c):
    body, cushion, accent = c["body"], c["cushion"], c["accent"]
    kw = helper_outline(d, "tws", c.get("outline"))

    # Hộp sạc
    d.rounded_rectangle([255, 405, 645, 735], radius=100, fill=body, **kw)
    d.arc([258, 408, 642, 560], start=180, end=360, fill=lighten(body, 0.2), width=8)
    d.line([(292, 552), (608, 552)], fill=lighten(body, 0.25), width=7)
    d.rounded_rectangle([330, 668, 570, 682], radius=7, fill=accent)
    d.ellipse([436, 620, 464, 648], fill=accent)

    # Hai tai nghe
    for cx in (318, 582):
        d.rounded_rectangle([cx - 23, 330, cx + 23, 515], radius=23, fill=body, **kw)
        d.ellipse([cx - 64, 246, cx + 64, 382], fill=body, **kw)
        d.ellipse([cx - 37, 280, cx + 30, 350], fill=cushion,
                  outline=c.get("outline"), width=3 if c.get("outline") else 0)
        d.ellipse([cx - 10, 305, cx + 14, 329], fill=accent)


def draw_speaker(d, c, variant="mesh"):
    body, accent = c["body"], c["accent"]
    kw = helper_outline(d, "speaker", c.get("outline"))

    if variant == "clock":
        d.rounded_rectangle([215, 205, 685, 715], radius=112, fill=body, **kw)
        d.ellipse([298, 288, 602, 592], fill="#0b1220", outline=accent, width=12)
        for angle in range(0, 360, 30):
            import math

            r1, r2 = 118, 128
            cx, cy = 450, 440
            x1 = cx + r1 * math.cos(math.radians(angle))
            y1 = cy + r1 * math.sin(math.radians(angle))
            x2 = cx + r2 * math.cos(math.radians(angle))
            y2 = cy + r2 * math.sin(math.radians(angle))
            d.line([(x1, y1), (x2, y2)], fill=lighten(accent, 0.2), width=6)
        d.line([(450, 440), (450, 345)], fill="#f8fafc", width=11)
        d.line([(450, 440), (523, 476)], fill="#f8fafc", width=11)
        d.ellipse([434, 424, 466, 456], fill=accent)
        d.rounded_rectangle([330, 642, 570, 662], radius=10, fill=accent)
        return

    d.rounded_rectangle([210, 220, 690, 725], radius=116, fill=body, **kw)
    panel = mix(body, "#ffffff", 0.10)
    d.rounded_rectangle([265, 272, 635, 676], radius=72, fill=panel)
    dot = mix(body, "#ffffff", 0.32)
    for x in range(300, 630, 27):
        for y in range(308, 650, 27):
            d.ellipse([x - 5, y - 5, x + 5, y + 5], fill=dot)
    d.rounded_rectangle([265, 444, 635, 486], radius=21, fill=accent)
    d.ellipse([420, 449, 480, 481], fill=lighten(accent, 0.2))


def draw_in_ear(d, c):
    body, cushion, accent = c["body"], c["cushion"], c["accent"]
    kw = helper_outline(d, "inear", c.get("outline"))

    # Dây
    d.line([(332, 500), (372, 640), (450, 748), (528, 640), (568, 500)], fill=body, width=9, joint="curve")
    d.line([(450, 748), (450, 800)], fill=body, width=9)

    for cx, side in ((332, -1), (568, 1)):
        d.ellipse([cx - 58, 288, cx + 58, 398], fill=body, **kw)
        d.rounded_rectangle([cx - 20, 386, cx + 20, 520], radius=18, fill=accent)
        d.ellipse([cx - 34 + side * 12, 316, cx + 34 + side * 12, 386], fill=cushion,
                  outline=c.get("outline"), width=3 if c.get("outline") else 0)
        d.ellipse([cx - 9, 332, cx + 13, 354], fill=accent)


# ---------------------------------------------------------------------------
# Bảng màu + danh sách ảnh (khớp đường dẫn trong 02_seed.sql)
# ---------------------------------------------------------------------------
JBL = {"body": "#1f2937", "cushion": "#374151", "accent": "#f97316", "bg": "#f1f3f6"}
JBL_BLUE = {"body": "#2563eb", "cushion": "#60a5fa", "accent": "#fbbf24", "bg": "#eef5ff"}
JBL_RED = {"body": "#111827", "cushion": "#374151", "accent": "#ef4444", "bg": "#f5f4f2"}
JBL_GREEN = {"body": "#111827", "cushion": "#374151", "accent": "#22c55e", "bg": "#f0fdf5"}
JBL_SKY = {"body": "#0f172a", "cushion": "#334155", "accent": "#38bdf8", "bg": "#edf6ff"}
JBL_TEAL = {"body": "#111827", "cushion": "#374151", "accent": "#14b8a6", "bg": "#effbf9"}

SONY = {"body": "#111827", "cushion": "#374151", "accent": "#6366f1", "bg": "#f2f3f8"}
SONY_SKY = {"body": "#111827", "cushion": "#374151", "accent": "#38bdf8", "bg": "#eef6fc"}
SONY_RED = {"body": "#111827", "cushion": "#374151", "accent": "#ef4444", "bg": "#f7f3f3"}

APPLE_WHITE = {"body": "#ffffff", "cushion": "#f1f5f9", "accent": "#111827", "outline": "#cbd5e1", "bg": "#e9eef5"}
APPLE_SILVER = {"body": "#e5e7eb", "cushion": "#f8fafc", "accent": "#111827", "outline": "#cbd5e1", "bg": "#edf1f6"}

SENN = {"body": "#111827", "cushion": "#374151", "accent": "#a3a3a3", "bg": "#f3f4f3"}
SENN_TWS = {"body": "#1f2937", "cushion": "#4b5563", "accent": "#94a3b8", "bg": "#f1f4f8"}

MARSHALL = {"body": "#111111", "cushion": "#2b2b2b", "accent": "#c7a75a", "bg": "#f4efe4"}
ANKER_MOTION = {"body": "#1f2937", "cushion": "#374151", "accent": "#22d3ee", "bg": "#ecfbfd"}
ANKER_TWS = {"body": "#1f2937", "cushion": "#374151", "accent": "#2dd4bf", "bg": "#effbf8"}
UA = {"body": "#111827", "cushion": "#374151", "accent": "#ef4444", "bg": "#f6f3f3"}

ITEMS = [
    ("jbl-tune-750btnc.jpg", "overear", JBL, 0, 0),
    ("jbl-tune-750btnc-2.jpg", "overear", JBL, -7, 1),
    ("jbl-tune-750btnc-3.jpg", "overear", JBL, 7, 2),
    ("jbl-jr-310bt.jpg", "overear", JBL_BLUE, 0, 0),
    ("jbl-e55bt.jpg", "overear", JBL_RED, 0, 0),
    ("jbl-quantum-400.jpg", "overear", JBL_GREEN, 0, 0),
    ("jbl-quantum-one.jpg", "overear", JBL_SKY, 0, 0),
    ("jbl-horizon.jpg", "speaker:clock", JBL, 0, 0),
    ("jbl-tune-220tws.jpg", "tws", JBL, 0, 0),
    ("jbl-endurance-sprint.jpg", "inear", JBL_GREEN, 0, 0),
    ("ua-project-rock.jpg", "tws", UA, 0, 0),
    ("sony-wh-1000xm5.jpg", "overear", SONY, 0, 0),
    ("sony-wh-1000xm5-2.jpg", "overear", SONY, 8, 1),
    ("sony-wf-1000xm5.jpg", "tws", SONY_SKY, 0, 0),
    ("apple-airpods-pro-2.jpg", "tws", APPLE_WHITE, 0, 0),
    ("apple-airpods-max.jpg", "overear", APPLE_SILVER, 0, 0),
    ("apple-airpods-max-2.jpg", "overear", APPLE_SILVER, -8, 1),
    ("sennheiser-momentum-4.jpg", "overear", SENN, 0, 0),
    ("sennheiser-cx-plus.jpg", "tws", SENN_TWS, 0, 0),
    ("marshall-emberton-2.jpg", "speaker:mesh", MARSHALL, 0, 0),
    ("marshall-major-4.jpg", "overear", MARSHALL, 0, 0),
    ("anker-motion-plus.jpg", "speaker:mesh", ANKER_MOTION, 0, 0),
    ("anker-liberty-4.jpg", "tws", ANKER_TWS, 0, 0),
    ("sony-mdr-ex15ap.jpg", "inear", SONY_RED, 0, 0),
]


def render_item(filename, kind, colors, rotation, tint_index):
    img = background(colors, tint_index)

    layer = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    if kind == "overear":
        draw_overear(d, colors)
    elif kind == "tws":
        draw_tws(d, colors)
    elif kind == "inear":
        draw_in_ear(d, colors)
    elif kind == "speaker:clock":
        draw_speaker(d, colors, "clock")
    else:
        draw_speaker(d, colors, "mesh")

    if rotation:
        layer = layer.rotate(rotation, resample=Image.BICUBIC, center=(450, 450))

    img = Image.alpha_composite(img, layer)
    img = img.convert("RGB")
    img.save(OUT_DIR / filename, "JPEG", quality=88, optimize=True, progressive=True)


def main():
    for item in ITEMS:
        render_item(*item)
    print(f"Đã tạo {len(ITEMS)} ảnh placeholder trong {OUT_DIR}")


if __name__ == "__main__":
    main()
