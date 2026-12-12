package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.screen.Font8x8
import io.github.michelelopsdev.agirebirth.engine.screen.parseFont8x8

// Il carattere 8x8 dei testi del gioco, dalle risorse della libreria.
fun loadGameFont(): Font8x8 = parseFont8x8(readResourceText("font8x8.txt"))
