"""
Режет лист змейки из ChatGPT (art/src/stageN_sheet.png) на хвост, тело и голову для приложения.

- Находит три куска по прозрачности (слева направо: хвост, тело, голова).
- Подгоняет толщину тела на срезах к THICK px.
- Подрезает срезы на TRIM px (там ChatGPT любит рисовать контур) и делает мягкий переход:
  у хвоста гаснет правый край, у головы — левый, тело зацикливается без шва.
- Пишет WebP в res/drawable-nodpi и Kotlin-файл с координатами стыков.

Запуск из корня репозитория:  python art/tools/slice_snake.py
"""
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / "art" / "src"
RES = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi"
KT = ROOT / "app" / "src" / "main" / "java" / "com" / "kinoteka" / "app" / "ui" / "details" / "SnakeSpriteData.kt"

THICK = 128  # толщина тела на срезе, px
TRIM = 5     # сколько срезать со стыка
FADE = 36    # длина мягкого перехода


def pieces(im: Image.Image):
    a = np.asarray(im)
    mask = a[..., 3] > 128
    cols = np.where(mask.any(axis=0))[0]
    segs, start, prev = [], cols[0], cols[0]
    for c in cols[1:]:
        if c - prev > 15:
            segs.append((start, prev))
            start = c
        prev = c
    segs.append((start, prev))
    segs = sorted(sorted(segs, key=lambda s: s[1] - s[0], reverse=True)[:3])
    if len(segs) != 3:
        raise SystemExit("ожидалось 3 куска, найдено %d" % len(segs))

    def band(x):
        r = np.where(mask[:, x])[0]
        return r.min(), r.max()

    out = []
    for (s, e), joint_x in zip(segs, [segs[0][1] - 3, segs[1][0] + 3, segs[2][0] + 3]):
        rows = np.where(mask[:, s:e + 1].any(axis=1))[0]
        y0, y1 = rows.min(), rows.max() + 1
        t, b = band(joint_x)
        k = THICK / (b - t)
        crop = im.crop((s, y0, e + 1, y1))
        crop = crop.resize((round(crop.width * k), round(crop.height * k)), Image.LANCZOS)
        out.append((crop, ((t + b) / 2 - y0) * k))
    return out


def fade(img: Image.Image, left: bool) -> Image.Image:
    arr = np.asarray(img).astype(np.float32).copy()
    ramp = np.linspace(0, 1, FADE)
    if left:
        arr[:, :FADE, 3] *= ramp[None, :]
    else:
        arr[:, -FADE:, 3] *= ramp[::-1][None, :]
    return Image.fromarray(arr.clip(0, 255).astype(np.uint8))


def seamless(img: Image.Image) -> Image.Image:
    """Зацикливает тело: последние FADE px плавно перетекают в первые."""
    arr = np.asarray(img).astype(np.float32)
    w = arr.shape[1]
    out = arr[:, : w - FADE].copy()
    r = np.linspace(0, 1, FADE)[None, :, None]
    out[:, :FADE] = arr[:, w - FADE:] * (1 - r) + arr[:, :FADE] * r
    return Image.fromarray(out.clip(0, 255).astype(np.uint8))


def main():
    RES.mkdir(parents=True, exist_ok=True)
    stages = []
    for n in range(1, 6):
        f = SRC / f"stage{n}_sheet.png"
        if not f.exists():
            stages.append(None)
            continue
        (tail, tj), (body, bj), (head, hj) = pieces(Image.open(f).convert("RGBA"))
        tail = fade(tail.crop((0, 0, tail.width - TRIM, tail.height)), left=False)
        body = seamless(body.crop((TRIM, 0, body.width - TRIM, body.height)))
        head = fade(head.crop((TRIM, 0, head.width, head.height)), left=True)
        for name, img in (("tail", tail), ("body", body), ("head", head)):
            img.save(RES / f"snake_s{n}_{name}.webp", "WEBP", quality=90, method=6)
        stages.append((n, tj, bj, hj))
        print(f"stage {n}: tail {tail.size} body {body.size} head {head.size}")

    lines = [
        "package com.kinoteka.app.ui.details",
        "",
        "import com.kinoteka.app.R",
        "",
        "// Сгенерировано art/tools/slice_snake.py — не править руками.",
        "",
        "/** Картинки стадии змейки и вертикальная середина стыка (px) в каждой из них. */",
        "class SnakeSpriteSet(val tail: Int, val body: Int, val head: Int, val tailJoint: Float, val bodyJoint: Float, val headJoint: Float)",
        "",
        f"const val SNAKE_SPRITE_THICKNESS = {THICK}f",
        f"const val SNAKE_SPRITE_FADE = {FADE}f",
        "",
        "/** Стадии 1–5; null — картинок для стадии ещё нет. */",
        "val snakeSpriteSets: List<SnakeSpriteSet?> = listOf(",
    ]
    for s in stages:
        if s is None:
            lines.append("    null,")
        else:
            n, tj, bj, hj = s
            lines.append(
                f"    SnakeSpriteSet(R.drawable.snake_s{n}_tail, R.drawable.snake_s{n}_body, R.drawable.snake_s{n}_head, {tj:.1f}f, {bj:.1f}f, {hj:.1f}f),"
            )
    lines.append(")")
    KT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("written", KT.relative_to(ROOT))


if __name__ == "__main__":
    main()
