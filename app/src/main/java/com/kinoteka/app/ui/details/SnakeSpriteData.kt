package com.kinoteka.app.ui.details

import com.kinoteka.app.R

// Сгенерировано art/tools/slice_snake.py — не править руками.

/** Картинки стадии змейки и вертикальная середина стыка (px) в каждой из них. */
class SnakeSpriteSet(val tail: Int, val body: Int, val head: Int, val tailJoint: Float, val bodyJoint: Float, val headJoint: Float)

const val SNAKE_SPRITE_THICKNESS = 128f
const val SNAKE_SPRITE_FADE = 36f

/** Стадии 1–5; null — картинок для стадии ещё нет. */
val snakeSpriteSets: List<SnakeSpriteSet?> = listOf(
    SnakeSpriteSet(R.drawable.snake_s1_tail, R.drawable.snake_s1_body, R.drawable.snake_s1_head, 65.0f, 65.0f, 152.4f),
    SnakeSpriteSet(R.drawable.snake_s2_tail, R.drawable.snake_s2_body, R.drawable.snake_s2_head, 71.9f, 66.9f, 242.3f),
    null,
    null,
    null,
)
