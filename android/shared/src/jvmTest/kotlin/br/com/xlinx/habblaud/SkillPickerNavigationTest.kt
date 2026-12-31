package br.com.xlinx.habblaud

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.Density
import br.com.xlinx.habblaud.data.Skill
import br.com.xlinx.habblaud.data.SkillCommand
import br.com.xlinx.habblaud.data.SkillHistory
import kotlin.test.Test
import kotlin.test.assertEquals

class SkillPickerNavigationTest {
    @Test
    fun arrowsCrossTheWholeListWithoutCrashing() {
        val catalog = List(40) { Skill("cmd$it", "descrição $it", command = true) }
        var onKey: (Key) -> Boolean = { false }
        val scene = ImageComposeScene(600, 400, Density(1f)) {
            MaterialTheme {
                onKey = SkillPicker(catalog, SkillHistory(), SkillCommand(0, ""), Modifier, { true }, {}, {}, { _, _ -> })
            }
        }
        var time = 0L
        fun settle(frames: Int) = repeat(frames) { time += 16_000_000; scene.render(time); Thread.sleep(2) }
        fun selected(): List<String?> {
            fun walk(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::walk)
            return scene.semanticsOwners.flatMap { walk(it.unmergedRootSemanticsNode) }
                .filter { it.config.getOrNull(SemanticsProperties.Selected) == true }
                .map { it.config.getOrNull(SemanticsProperties.TestTag) }
        }
        try {
            settle(20)
            for ((key, end) in listOf(Key.DirectionDown to 39, Key.DirectionUp to 0, Key.DirectionDown to 39)) {
                repeat(39) { onKey(key); settle(3) }
                settle(20)
                assertEquals(listOf<String?>("command:cmd$end"), selected())
            }
        } finally {
            scene.close()
        }
    }
}
