"""
Делает фон темы «Змея» из арта art/src/theme_serpent.webp: стирает кнопки, надписи и рамки
и сохраняет верх (змея, листья, дым) и низ (листья по углам) с плавным краем.

Запуск из корня репозитория:  python art/tools/clean_theme.py
"""
from pathlib import Path

import cv2
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi"
TOP_H = 350      # верхняя полоса: до кнопок разделов
BOTTOM_Y = 1460  # нижняя полоса: ниже последних постеров
SCALE = 1.5      # чуть увеличиваем, чтобы на телефоне не было заметно пикселей


def erase(img, mask, radius=5):
    return cv2.inpaint(img, mask, radius, cv2.INPAINT_TELEA)


def save(img, name, fade_top=0, fade_bottom=0):
    h, w = img.shape[:2]
    img = cv2.resize(img, (round(w * SCALE), round(h * SCALE)), interpolation=cv2.INTER_LANCZOS4)
    h, w = img.shape[:2]
    alpha = np.ones(h, np.float32)
    if fade_top:
        n = round(fade_top * SCALE)
        alpha[:n] = np.linspace(0, 1, n)
    if fade_bottom:
        n = round(fade_bottom * SCALE)
        alpha[-n:] = np.linspace(1, 0, n)
    a = np.repeat((alpha[:, None] * 255).astype(np.uint8), w, axis=1)
    Image.fromarray(np.dstack([img, a])).save(RES / name, "WEBP", quality=88, method=6)
    print(name, (w, h), (RES / name).stat().st_size // 1024, "KB")


def main():
    img = np.asarray(Image.open(ROOT / "art" / "src" / "theme_serpent.webp").convert("RGB")).copy()
    mask = np.zeros(img.shape[:2], np.uint8)

    def rect(x0, y0, x1, y1):
        mask[y0:y1, x0:x1] = 255

    # Верх: строка состояния и значки.
    rect(52, 16, 276, 60)
    rect(546, 16, 792, 60)
    rect(648, 92, 708, 152)
    rect(752, 92, 812, 152)
    # Низ: рамка меню, звёздочка, подписи, кнопки телефона.
    cv2.rectangle(mask, (84, 1602), (760, 1602), 255, 9)
    cv2.rectangle(mask, (84, 1734), (760, 1734), 255, 9)
    cv2.ellipse(mask, (84, 1668), (66, 66), 0, 90, 270, 255, 10)
    cv2.ellipse(mask, (760, 1668), (66, 66), 0, -90, 90, 255, 10)
    rect(402, 1578, 440, 1626)
    rect(160, 1785, 680, 1845)
    out = erase(img, mask)
    # Внутри меню всё равно будет своя панель — заливаем ровным тёмным.
    inner = np.zeros(img.shape[:2], np.float32)
    cv2.rectangle(inner, (84, 1606), (760, 1730), 1, -1)
    cv2.circle(inner, (84, 1668), 62, 1, -1)
    cv2.circle(inner, (760, 1668), 62, 1, -1)
    inner = cv2.GaussianBlur(inner, (0, 0), 4)[..., None]
    out = (out * (1 - inner) + np.array([3, 6, 4]) * inner).astype(np.uint8)

    save(out[:TOP_H], "serpent_top.webp", fade_bottom=45)
    save(out[BOTTOM_Y:], "serpent_bottom.webp", fade_top=40)


if __name__ == "__main__":
    main()
