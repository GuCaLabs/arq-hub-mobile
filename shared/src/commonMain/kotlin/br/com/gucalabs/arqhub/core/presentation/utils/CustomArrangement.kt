package br.com.gucalabs.arqhub.core.presentation.utils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.Density

abstract class CustomArrangement {
    object Vertical {
        val BottomLastItem =
            object : Arrangement.Vertical {
                override fun Density.arrange(
                    totalSize: Int,
                    sizes: IntArray,
                    outPositions: IntArray,
                ) {
                    var usedSpace = 0
                    sizes.forEachIndexed { index, size ->
                        outPositions[index] = usedSpace
                        usedSpace += size
                    }
                    outPositions[outPositions.lastIndex] =
                        totalSize - sizes.last()
                }
            }

        val CenterFirstAndBottomSecondItem =
            object : Arrangement.Vertical {
                override fun Density.arrange(
                    totalSize: Int,
                    sizes: IntArray,
                    outPositions: IntArray,
                ) {
                    if (sizes.isEmpty()) return

                    if (sizes.size == 1) {
                        outPositions[0] = (totalSize - sizes[0]) / 2
                        return
                    }

                    val remainingSpace = totalSize - sizes[1]

                    outPositions[1] = totalSize - sizes[1]
                    outPositions[0] = (remainingSpace - sizes[0]) / 2

                    var usedSpace = outPositions[0] + sizes[0]
                    for (i in 2 until sizes.size) {
                        outPositions[i] = usedSpace
                        usedSpace += sizes[i]
                    }
                }
            }

        val TopFirstCenterSecondBottomLastItem =
            object : Arrangement.Vertical {
                override fun Density.arrange(
                    totalSize: Int,
                    sizes: IntArray,
                    outPositions: IntArray,
                ) {
                    if (sizes.isEmpty()) return

                    // 1. Posiciona o Item 1 (Topo)
                    outPositions[0] = 0

                    if (sizes.size == 1) return

                    // Se tiver apenas 2 itens, coloca um após o outro
                    if (sizes.size == 2) {
                        outPositions[1] = sizes[0]
                        return
                    }

                    val heightFirst = sizes[0]
                    val heightSecond = sizes[1]
                    val heightThird = sizes[2]

                    // 2. Posiciona o Item 3 (Fundo) colado na base da tela
                    val topOfThird = totalSize - heightThird
                    outPositions[2] = topOfThird

                    // 3. Calcula o espaço vazio ("gap") entre o 1º e o 3º item
                    val bottomOfFirst = heightFirst
                    val gapSize = topOfThird - bottomOfFirst

                    // 4. Centraliza o Item 2 DENTRO desse gap
                    // Fórmula: (Começo do Gap) + (Metade do Gap) - (Metade do Item)
                    val centeredPosition = bottomOfFirst + (gapSize - heightSecond) / 2

                    // PROTEÇÃO:
                    // .coerceAtLeast(bottomOfFirst): Se o texto for muito grande e o gap pequeno,
                    // ele não vai subir pra cima do header. Ele vai encostar no header e empurrar pra baixo (como um Column normal).
                    outPositions[1] = centeredPosition.coerceAtLeast(bottomOfFirst)

                    // Lógica para itens extras (4+)
                    var usedSpace = outPositions[2] + sizes[2]
                    for (i in 3 until sizes.size) {
                        outPositions[i] = usedSpace
                        usedSpace += sizes[i]
                    }
                }
            }

        val TopFirstCenterSecondItem =
            object : Arrangement.Vertical {
                override fun Density.arrange(
                    totalSize: Int,
                    sizes: IntArray,
                    outPositions: IntArray,
                ) {
                    if (sizes.isEmpty()) return

                    if (sizes.size == 1) {
                        outPositions[0] = 0
                        return
                    }

                    outPositions[0] = 0
                    val centerPos = (totalSize - sizes[1]) / 2
                    outPositions[1] = maxOf(centerPos, sizes[0])

                    if (sizes.size > 2) {
                        var usedSpace = outPositions[1] + sizes[1]
                        for (i in 2 until sizes.size) {
                            outPositions[i] = usedSpace
                            usedSpace += sizes[i]
                        }
                    }
                }
            }
    }
}
