# Картинки для змейки — промпты для ChatGPT

Готовые файлы кладите в папку `C:\Dev\kinoteka\art\src\` с именами из таблицы ниже и напишите мне.
Лучше именно так, а не картинкой в чат: в чате картинки пережимаются и может пропасть прозрачный фон.

## Что нужно (порядок)

| # | Файл | Что это | Где будет |
|---|------|---------|-----------|
| 1 | `stage1_sheet.png` | Малыш: хвост + кусок тела + голова | Оценка-змейка |
| 2 | `stage2_sheet.png` | Ужик | Оценка-змейка |
| 3 | `stage3_sheet.png` | Питон | Оценка-змейка |
| 4 | `stage4_sheet.png` | Кобра | Оценка-змейка |
| 5 | `stage5_sheet.png` | Дракон («Мудрый змей») | Оценка-змейка |
| 6–10 | `stage1_portrait.png` … `stage5_portrait.png` | Вся змейка целиком, свернувшись | «Статистика і змійка» |
| 11 | `background.png` | Ночной лес с луной, без змейки | Фон шапки питомца |

Сначала сделайте только **№1** и пришлите — я проверю, что всё стыкуется, прежде чем делать остальные.
Остальные окрасы (красный, синий, фиолетовый…) я сделаю из зелёного в коде. Если какой-то окрас выйдет плохо
(скорее всего золотой, ледяной, радужный) — сделаем для него отдельные картинки потом.

## Главные правила (почему так)

- **Всё в одном чате ChatGPT.** Первым сообщением прикрепите ваш арт с «Мудрым змеем» как образец стиля.
  Тогда все стадии получатся одним персонажем в одном стиле.
- **Хвост, тело и голова — на одной картинке** («лист»). Так у них гарантированно одинаковая толщина и цвет,
  и не будет швов на стыках.
- **Строго сбоку, голова смотрит вправо.** В оценке змейка ползёт слева направо, голова на правом конце.
- **Рот закрыт, без языка.** Язык, моргание и движение я добавлю в коде — иначе он будет торчать всегда.
- **Прозрачный фон.** Проверьте: ChatGPT иногда *рисует* серо-белую «шахматку» вместо настоящей прозрачности.
  Если фон не прозрачный — попросите сплошной ярко-пурпурный фон `#FF00FF`, я уберу его сам.
- Скачивайте кнопкой «Скачать» (PNG), не скриншотом.

---

## Промпт 1 — Малыш (`stage1_sheet.png`)

Первым сообщением в новом чате прикрепите арт-образец и отправьте:

```
Use the attached image only as a STYLE reference (painterly dark-fantasy game art, rich scales, soft rim light, cream belly plates).

Create a game sprite sheet of ONE snake character, cut into three separate pieces, for a mobile app where I assemble the snake in code.

Layout (very important):
- Landscape image 1536x1024, TRANSPARENT background, no shadows on the ground, no scenery, no text.
- Strict side view (profile), the snake is lying horizontally, facing RIGHT.
- Three pieces on one horizontal line, from left to right, with clear empty space (at least 100 px) between them:
  1) TAIL — a tapered tail tip pointing left; its right end is cut straight and vertical.
  2) BODY SEGMENT — a perfectly straight, horizontal piece of the body of constant thickness, about 500 px long; both left and right ends are cut straight and vertical; the scale pattern must tile seamlessly when repeated left-to-right.
  3) HEAD — the head and a short piece of neck in side profile facing right; the neck's left end is cut straight and vertical.
- All three pieces have exactly the same body thickness (about 180 px), the same colors and the same lighting from the top-left, so they join without visible seams.
- Back (dorsal side) is up, cream belly plates are along the bottom edge.
- Mouth closed, NO tongue, eye open and looking right.

Character — stage 1 "Baby": a cute young green snake, chubby and smooth, big friendly yellow eyes, light green scales with a small darker diamond pattern along the back, cream belly, no horns, no spikes.
```

## Промпт 2 — Ужик (`stage2_sheet.png`)

В том же чате:

```
Great. Now the same snake grown up to stage 2 "Grass snake". Keep EXACTLY the same layout, size, body thickness, side view facing right, transparent background, three pieces (tail, seamless straight body segment, head), mouth closed, no tongue.

Changes: slimmer and more elegant, deeper green scales with a clear diamond pattern, a small crest of leaf-like fins behind the head, slightly sharper eyes. Still no horns.
```

## Уточнение для стадий 3–5

Малыш и Ужик получились хорошими (в `art/src/`). У Ужика тело вышло немного волнистым, а на срезах — тёмный контур.
Я это сглаживаю в коде, но чтобы было чище, **в начало промптов 3, 4 и 5 добавьте этот абзац**:

```
Important: the body segment must be perfectly straight — its top and bottom edges are exact horizontal lines with the same thickness everywhere, no waves or bulges. The cut ends of all three pieces are clean knife cuts with NO outline, NO dark border, NO rim light and NO shading at the cut. The scale pattern at the left end of the body segment must continue seamlessly from its right end.
```

## Промпт 3 — Питон (`stage3_sheet.png`)

```
Now stage 3 "Python". Same layout, size, thickness, side view facing right, transparent background, three pieces, mouth closed, no tongue.

Changes: dark green scales with a bold geometric pattern, a row of small dorsal spikes along the back of the body segment, small horn buds on the head, larger leafy crest, prominent cream belly plates, confident golden eyes.
```

## Промпт 4 — Кобра (`stage4_sheet.png`)

```
Now stage 4 "Cobra". Same layout, size, thickness, side view facing right, transparent background, three pieces, mouth closed, no tongue.

Changes: almost black-green scales with deep red accents and red frills along the back, larger curved horns, fierce glowing eyes, sharper dorsal spikes, cream belly plates.
```

## Промпт 5 — Дракон (`stage5_sheet.png`)

```
Now stage 5 "Wise serpent" — the final, most epic form, like the attached reference. Same layout, size, thickness, side view facing right, transparent background, three pieces, mouth closed, no tongue.

Changes: black-green scales with glowing lime-green runes, golden branching antlers, a mane of green leaves behind the head, long thin whiskers, glowing green eyes, cream belly plates. No jewelry, no chains, no hats — accessories will be added separately.
```

---

## Промпты 6–10 — портреты стадий (`stageN_portrait.png`)

Для экрана «Статистика і змійка». Можно в том же чате, по одному на стадию (замените номер и название):

```
Now a portrait of the stage 1 "Baby" snake (exactly the same character as in the stage 1 sprite sheet): the whole snake coiled in an S-shape, head raised, three-quarter view, looking at the viewer. Square 1024x1024, TRANSPARENT background, no ground, no scenery, no text, no accessories.
```

Названия: `stage 1 "Baby"`, `stage 2 "Grass snake"`, `stage 3 "Python"`, `stage 4 "Cobra"`, `stage 5 "Wise serpent"`.

## Промпт 11 — фон (`background.png`)

```
A background for a mobile app header in the same style as the reference: a dark enchanted forest at night, full moon, ancient stone arches, glowing purple flowers and fireflies, mossy ground. Landscape 1536x1024. NO snake, NO characters, NO text, NO frames or UI. Keep the center and the bottom third calm and darker so a character and text can be placed on top.
```

---

## Потом (не сейчас)

- **Аксессуары** (рога, корона, венок, шляпа, бант, ошейник, цепочки, очки, крылья…) — отдельные картинки
  на прозрачном фоне, тоже сбоку. Промпты сделаю, когда змейка будет готова: нужно будет знать, где у неё голова.
- **Отдельные окрасы**, если перекраска в коде где-то выйдет некрасиво.
