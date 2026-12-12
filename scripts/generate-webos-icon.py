from PIL import Image, ImageDraw, ImageFilter
from pathlib import Path
import math

ROOT = Path("webos")
ROOT.mkdir(parents=True, exist_ok=True)
S = 512
im = Image.new("RGBA", (S, S), (5, 8, 30, 255))
px = im.load()
for y in range(S):
    for x in range(S):
        t = (x + y) / (2 * (S - 1))
        px[x, y] = (int(7 + 15*t), int(10 + 18*t), int(37 + 65*t), 255)

# Neon edge glow and rounded-square body.
glow = Image.new("RGBA", (S,S), (0,0,0,0))
gd = ImageDraw.Draw(glow)
gd.rounded_rectangle((20,20,492,492), radius=112, outline=(12,210,255,170), width=18)
gd.rounded_rectangle((30,30,482,482), radius=104, outline=(220,35,255,130), width=9)
glow = glow.filter(ImageFilter.GaussianBlur(18))
im = Image.alpha_composite(im, glow)
d = ImageDraw.Draw(im)
d.rounded_rectangle((28,28,484,484), radius=100, fill=(8,15,48,255), outline=(65,190,255,255), width=8)

# Crown.
d.polygon([(155,153),(126,76),(207,119),(256,42),(304,119),(386,76),(357,153)], fill=(255,185,28,255), outline=(255,235,140,255))
d.rounded_rectangle((151,139,361,170), radius=12, fill=(255,204,65,255), outline=(255,238,164,255), width=5)
for cx,cy in [(126,76),(207,119),(256,42),(304,119),(386,76)]:
    d.ellipse((cx-10,cy-10,cx+10,cy+10), fill=(255,244,190,255), outline=(255,169,25,255), width=4)

# Television.
d.rounded_rectangle((80,165,432,390), radius=48, fill=(237,245,255,255), outline=(120,194,255,255), width=6)
d.rounded_rectangle((101,185,411,369), radius=34, fill=(5,17,55,255), outline=(95,125,220,255), width=4)
# Dynamic orange/cyan orbit and play.
d.arc((133,202,389,350), start=205, end=345, fill=(255,90,34,255), width=19)
d.arc((143,208,380,346), start=20, end=160, fill=(255,196,35,255), width=12)
d.polygon([(222,221),(222,333),(320,277)], fill=(255,255,255,255))
d.polygon([(238,241),(238,313),(300,277)], fill=(20,216,230,255))

# Sports accents: cricket bat/ball and football.
d.rounded_rectangle((51,219,82,353), radius=12, fill=(238,190,120,255), outline=(255,239,205,255), width=4)
d.rounded_rectangle((57,188,76,244), radius=8, fill=(28,29,43,255), outline=(160,170,190,255), width=3)
d.ellipse((43,351,94,402), fill=(210,35,55,255), outline=(255,220,225,255), width=4)
d.arc((49,356,88,397), start=80, end=270, fill=(255,255,255,255), width=4)
d.ellipse((417,284,478,345), fill=(245,247,255,255), outline=(40,50,75,255), width=5)
d.polygon([(447,292),(460,304),(455,323),(437,325),(428,309)], fill=(20,25,45,255))
d.line((447,292,460,304,455,323,437,325,428,309,447,292), fill=(20,25,45,255), width=4)

# Small live indicator.
d.ellipse((385,190,411,216), fill=(255,49,83,255), outline=(255,255,255,255), width=4)
for name, size in [("icon.png",80),("largeicon.png",130)]:
    im.resize((size,size), Image.Resampling.LANCZOS).save(ROOT/name, "PNG", optimize=True)
