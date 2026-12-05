#!/usr/bin/env python3
"""
Generate placeholder texture assets for the Scripture Scroll UI.
Creates PNG files with the required nine-slice format.
"""
import os
import sys
from pathlib import Path

try:
    from PIL import Image, ImageDraw, ImageFont
except ImportError:
    print("PIL/Pillow not installed. Installing...")
    import subprocess
    subprocess.check_call([sys.executable, "-m", "pip", "install", "Pillow"])
    from PIL import Image, ImageDraw, ImageFont

OUTPUT_DIR = Path(r"C:\Users\Admin\Downloads\MinecraftModding\src\main\resources\assets\examplemod\textures\gui\scripture")

# Color palette
VOID_BLACK = (0x0A, 0x05, 0x0A, 0xFF)
INK_BLACK = (0x14, 0x08, 0x14, 0xFF)
DARK_JADE = (0x0D, 0x1A, 0x14, 0xFF)
IMPERIAL_GOLD = (0xE6, 0xC3, 0x00, 0xFF)
ANTIQUE_GOLD = (0xC9, 0xA8, 0x3C, 0xFF)
CINNABAR = (0xD6, 0x33, 0x6C, 0xFF)
ROSE_QUARTZ = (0xF8, 0xBB, 0xD9, 0xFF)
SPIRIT_CYAN = (0x00, 0xE5, 0xFF, 0xFF)
PAPER_WHITE = (0xF5, 0xF0, 0xF5, 0xFF)

def ensure_dir():
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

def create_scroll_paper():
    """Ancient paper texture - 256x256 with 32px edges for nine-slice"""
    size = 256
    edge = 32
    img = Image.new('RGBA', (size, size), INK_BLACK)
    draw = ImageDraw.Draw(img)

    # Base paper color (warm off-white with purple undertone)
    paper_base = (0x1E, 0x0A, 0x1E, 0xFF)
    img.paste(paper_base, (0, 0, size, size))

    # Add subtle vertical fiber texture
    import random
    random.seed(42)
    for x in range(size):
        for y in range(size):
            # Vertical fibers
            fiber = (random.random() - 0.5) * 8
            r = min(255, max(0, paper_base[0] + int(fiber)))
            g = min(255, max(0, paper_base[1] + int(fiber * 0.5)))
            b = min(255, max(0, paper_base[2] + int(fiber * 0.8)))
            img.putpixel((x, y), (r, g, b, 0xFF))

    # Add subtle stains/aging
    for _ in range(30):
        cx = random.randint(0, size - 1)
        cy = random.randint(0, size - 1)
        radius = random.randint(10, 40)
        for dx in range(-radius, radius + 1):
            for dy in range(-radius, radius + 1):
                if dx*dx + dy*dy <= radius*radius:
                    px, py = cx + dx, cy + dy
                    if 0 <= px < size and 0 <= py < size:
                        current = img.getpixel((px, py))
                        # Darken slightly
                        img.putpixel((px, py), (
                            max(0, current[0] - 10),
                            max(0, current[1] - 8),
                            max(0, current[2] - 12),
                            0xFF
                        ))

    # Burnt edges (darker at borders)
    for x in range(size):
        for y in range(size):
            dist_to_edge = min(x, y, size - 1 - x, size - 1 - y)
            if dist_to_edge < edge:
                factor = dist_to_edge / edge
                current = img.getpixel((x, y))
                img.putpixel((x, y), (
                    int(current[0] * (0.3 + 0.7 * factor)),
                    int(current[1] * (0.3 + 0.7 * factor)),
                    int(current[2] * (0.3 + 0.7 * factor)),
                    0xFF
                ))

    img.save(OUTPUT_DIR / "scroll_paper.png")
    print(f"Created scroll_paper.png ({size}x{size})")

def create_cloud_border():
    """Cloud border motif - 128x128 with 16px edges"""
    size = 128
    edge = 16
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Draw cloud motif (祥云) in imperial gold
    gold = IMPERIAL_GOLD

    # Center region - continuous cloud pattern
    for y in range(edge, size - edge):
        for x in range(edge, size - edge):
            # Cloud wave pattern
            wave = (x + y * 0.5) * 0.1
            cloud = (abs((wave % 2) - 1) - 0.5) * 2
            if cloud > 0.3:
                alpha = int(255 * min(1.0, cloud))
                img.putpixel((x, y), (*gold[:3], alpha))

    # Corners - distinct cloud curls
    corner_size = edge
    for cy, cx in [(0, 0), (0, size - corner_size), (size - corner_size, 0), (size - corner_size, size - corner_size)]:
        for y in range(corner_size):
            for x in range(corner_size):
                # Spiral cloud pattern
                dx = x - corner_size // 2
                dy = y - corner_size // 2
                dist = (dx*dx + dy*dy) ** 0.5
                angle = (dx == 0 and dy == 0) and 0 or __import__('math').atan2(dy, dx)
                spiral = (dist * 0.3 + angle * 2) % (2 * __import__('math').pi)
                if spiral < 1.0:
                    alpha = int(255 * (1.0 - spiral))
                    px, py = cx + x, cy + y
                    if 0 <= px < size and 0 <= py < size:
                        img.putpixel((px, py), (*gold[:3], alpha))

    # Edges - cloud wave continuation
    for x in range(edge, size - edge):
        # Top edge
        wave = (x * 0.15) % (2 * __import__('math').pi)
        cloud_h = int(8 + 6 * __import__('math').sin(wave))
        for y in range(edge - cloud_h, edge):
            if 0 <= y < size:
                alpha = int(255 * (1 - (edge - y) / cloud_h))
                img.putpixel((x, y), (*gold[:3], alpha))

        # Bottom edge
        for y in range(size - edge, size - edge + cloud_h):
            if 0 <= y < size:
                alpha = int(255 * (1 - (y - (size - edge)) / cloud_h))
                img.putpixel((x, y), (*gold[:3], alpha))

    for y in range(edge, size - edge):
        # Left edge
        wave = (y * 0.15) % (2 * __import__('math').pi)
        cloud_w = int(8 + 6 * __import__('math').sin(wave))
        for x in range(edge - cloud_w, edge):
            if 0 <= x < size:
                alpha = int(255 * (1 - (edge - x) / cloud_w))
                img.putpixel((x, y), (*gold[:3], alpha))

        # Right edge
        for x in range(size - edge, size - edge + cloud_w):
            if 0 <= x < size:
                alpha = int(255 * (1 - (x - (size - edge)) / cloud_w))
                img.putpixel((x, y), (*gold[:3], alpha))

    img.save(OUTPUT_DIR / "cloud_border.png")
    print(f"Created cloud_border.png ({size}x{size})")

def create_seal_cinnabar():
    """Cinnabar seal imprint - 64x64"""
    size = 64
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Seal base - circular cinnabar
    center = size // 2
    radius = size // 2 - 2
    for y in range(size):
        for x in range(size):
            dx = x - center
            dy = y - center
            if dx*dx + dy*dy <= radius*radius:
                # Cinnabar with subtle variation
                dist = (dx*dx + dy*dy) ** 0.5
                factor = 1.0 - (dist / radius) * 0.3
                r = int(CINNABAR[0] * factor)
                g = int(CINNABAR[1] * factor)
                b = int(CINNABAR[2] * factor)
                # Add some texture noise
                import random
                random.seed(x * 1000 + y)
                noise = (random.random() - 0.5) * 20
                r = min(255, max(0, r + int(noise)))
                g = min(255, max(0, g + int(noise * 0.5)))
                b = min(255, max(0, b + int(noise * 0.5)))
                img.putpixel((x, y), (r, g, b, 0xFF))

    # White border (paper showing through)
    for y in range(size):
        for x in range(size):
            dx = x - center
            dy = y - center
            dist = (dx*dx + dy*dy) ** 0.5
            if radius < dist <= radius + 1:
                img.putpixel((x, y), (0xF5, 0xF0, 0xF5, 0xCC))

    img.save(OUTPUT_DIR / "seal_cinnabar.png")
    print(f"Created seal_cinnabar.png ({size}x{size})")

def create_dragon_pearl():
    """Dragon pearl - 32x32, glowing orb"""
    size = 32
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    center = size // 2
    max_radius = size // 2 - 1

    for y in range(size):
        for x in range(size):
            dx = x - center
            dy = y - center
            dist = (dx*dx + dy*dy) ** 0.5
            if dist <= max_radius:
                # Radial gradient: spirit cyan core -> transparent edge
                factor = 1.0 - (dist / max_radius)
                # Core is bright cyan, outer is softer
                if factor > 0.7:
                    r, g, b = SPIRIT_CYAN[:3]
                    alpha = int(255 * factor)
                elif factor > 0.4:
                    r = int(SPIRIT_CYAN[0] * 0.7 + IMPERIAL_GOLD[0] * 0.3)
                    g = int(SPIRIT_CYAN[1] * 0.7 + IMPERIAL_GOLD[1] * 0.3)
                    b = int(SPIRIT_CYAN[2] * 0.7 + IMPERIAL_GOLD[2] * 0.3)
                    alpha = int(200 * factor)
                else:
                    r, g, b = IMPERIAL_GOLD[:3]
                    alpha = int(150 * factor)

                # Add sparkle
                import random
                random.seed((x + y * 32) * 7)
                if random.random() < 0.02 * factor:
                    r, g, b = 255, 255, 255
                    alpha = 255

                img.putpixel((x, y), (r, g, b, alpha))

    img.save(OUTPUT_DIR / "dragon_pearl.png")
    print(f"Created dragon_pearl.png ({size}x{size})")

def create_lotus_divider():
    """Lotus divider - 64x8"""
    w, h = 64, 8
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Lotus flower shape (diamond with center)
    center_x = w // 2
    center_y = h // 2

    for y in range(h):
        for x in range(w):
            dx = abs(x - center_x)
            dy = abs(y - center_y)
            # Diamond shape
            if dx + dy * 2 <= 12:
                # Gold petals
                factor = 1.0 - (dx + dy * 2) / 12
                if dx == 0 and dy == 0:
                    # Center - cinnabar
                    img.putpixel((x, y), (*CINNABAR[:3], 0xFF))
                else:
                    alpha = int(255 * factor)
                    img.putpixel((x, y), (*IMPERIAL_GOLD[:3], alpha))

    img.save(OUTPUT_DIR / "lotus_divider.png")
    print(f"Created lotus_divider.png ({w}x{h})")

def create_trigram_set():
    """8 Bagua trigrams - 256x32 (8x32 each)"""
    w, h = 256, 32
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # 8 trigrams: Qian, Dui, Li, Zhen, Xun, Kan, Gen, Kun
    # Each trigram: 3 lines (solid or broken)
    trigrams = [
        [1, 1, 1],  # ☰ Qian (Heaven)
        [1, 1, 0],  # ☱ Dui (Lake)
        [1, 0, 1],  # ☲ Li (Fire)
        [1, 0, 0],  # ☳ Zhen (Thunder)
        [0, 1, 1],  # ☴ Xun (Wind)
        [0, 1, 0],  # ☵ Kan (Water)
        [0, 0, 1],  # ☶ Gen (Mountain)
        [0, 0, 0],  # ☷ Kun (Earth)
    ]

    trigram_w = 32
    line_h = 6
    gap = 3
    total_h = 3 * line_h + 2 * gap
    start_y = (h - total_h) // 2

    for i, trigram in enumerate(trigrams):
        tx = i * trigram_w
        cx = tx + trigram_w // 2
        line_w = 20

        for line_idx, is_solid in enumerate(trigram):
            ly = start_y + line_idx * (line_h + gap)
            if is_solid:
                # Solid line (yang)
                draw.rectangle([cx - line_w//2, ly, cx + line_w//2, ly + line_h],
                               fill=IMPERIAL_GOLD)
            else:
                # Broken line (yin) - two segments
                seg_w = (line_w - 4) // 2
                draw.rectangle([cx - line_w//2, ly, cx - line_w//2 + seg_w, ly + line_h],
                               fill=IMPERIAL_GOLD)
                draw.rectangle([cx + line_w//2 - seg_w, ly, cx + line_w//2, ly + line_h],
                               fill=IMPERIAL_GOLD)

    img.save(OUTPUT_DIR / "trigram_set.png")
    print(f"Created trigram_set.png ({w}x{h})")

def create_jade_frame():
    """Jade frame for portrait - 128x128 with 16px edges"""
    size = 128
    edge = 16
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    # Dark jade base with gold carved channels
    jade_base = DARK_JADE
    gold = IMPERIAL_GOLD

    # Fill all with jade
    for y in range(size):
        for x in range(size):
            img.putpixel((x, y), jade_base)

    # Carved gold channels (inset border)
    channel_w = 3
    # Top channel
    for y in range(edge):
        for x in range(size):
            if y >= edge - channel_w:
                img.putpixel((x, y), gold)
    # Bottom channel
    for y in range(size - edge, size):
        if y < size - edge + channel_w:
            for x in range(size):
                img.putpixel((x, y), gold)
    # Left channel
    for x in range(edge):
        for y in range(size):
            if x >= edge - channel_w:
                img.putpixel((x, y), gold)
    # Right channel
    for x in range(size - edge, size):
        if x < size - edge + channel_w:
            for y in range(size):
                img.putpixel((x, y), gold)

    # Corner decorations (cloud motifs)
    corner_size = edge
    for cy, cx in [(0, 0), (0, size - corner_size), (size - corner_size, 0), (size - corner_size, size - corner_size)]:
        for y in range(corner_size):
            for x in range(corner_size):
                dx = x - corner_size // 2
                dy = y - corner_size // 2
                dist = (dx*dx + dy*dy) ** 0.5
                if dist < corner_size // 2:
                    angle = __import__('math').atan2(dy, dx) if (dx != 0 or dy != 0) else 0
                    spiral = (dist * 0.5 + angle * 3) % (2 * __import__('math').pi)
                    if spiral < 0.8:
                        px, py = cx + x, cy + y
                        if 0 <= px < size and 0 <= py < size:
                            img.putpixel((px, py), gold)

    img.save(OUTPUT_DIR / "jade_frame.png")
    print(f"Created jade_frame.png ({size}x{size})")


def create_corner_ornament():
    """Corner ornament - 32x32, elegant gold flourish for panel corners"""
    size = 32
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    gold = IMPERIAL_GOLD

    # Draw an elegant corner flourish (L-shape with curl)
    # Two perpendicular bars meeting at corner with decorative curl
    bar_w = 2
    bar_len = 12

    # Top-left corner ornament (base)
    # Horizontal bar
    for x in range(bar_len):
        for y in range(bar_w):
            # Fade out towards end
            alpha = int(255 * (1 - x / bar_len * 0.6))
            img.putpixel((x, y), (*gold[:3], alpha))

    # Vertical bar
    for x in range(bar_w):
        for y in range(bar_len):
            alpha = int(255 * (1 - y / bar_len * 0.6))
            img.putpixel((x, y), (*gold[:3], alpha))

    # Decorative curl at junction
    for r in range(3, 8):
        for angle_deg in range(0, 91, 5):
            angle = __import__('math').radians(angle_deg)
            x = int(r * __import__('math').cos(angle))
            y = int(r * __import__('math').sin(angle))
            if 0 <= x < size and 0 <= y < size:
                alpha = int(200 * (1 - r / 8))
                img.putpixel((x, y), (*gold[:3], alpha))

    # Save as 32x32 - will be used for all 4 corners (rotated by UV)
    img.save(OUTPUT_DIR / "corner_ornament.png")
    print(f"Created corner_ornament.png ({size}x{size})")


def main():
    ensure_dir()
    print("Generating Cultivation Panel textures...")
    create_scroll_paper()
    create_cloud_border()
    create_seal_cinnabar()
    create_dragon_pearl()
    create_lotus_divider()
    create_trigram_set()
    create_jade_frame()
    create_corner_ornament()
    print("All textures generated successfully!")

if __name__ == "__main__":
    main()