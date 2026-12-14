package botwithus

import com.botwithus.bot.api.config.ScriptConfig
import com.botwithus.bot.api.event.TickEvent
import com.botwithus.bot.api.snapshot.LocalPlayer
import com.botwithus.bot.test.CannedSnapshot
import com.botwithus.bot.test.MockScriptContext
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class KotlinSkeletonTest {
    private val script = KotlinSkeleton()
    private val context = MockScriptContext.builder().build()

    @Test
    fun `loop handles missing player and stops cleanly`() {
        assertEquals(-1, script.onLoop())
        script.onStart(context)
        assertEquals(1000, script.onLoop())
        assertEquals(ScriptState.WAITING, script.session?.state)
        script.onStop()
        assertNull(script.session)
        assertEquals(-1, script.onLoop())
    }

    @Test
    fun `player presence changes state without actions`() {
        val actions = mutableListOf<String>()
        val player = LocalPlayer(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, 0, 0, 0, emptyList())
        var snapshot = CannedSnapshot.withSelf(player)
        script.onStart(MockScriptContext.builder().withSnapshot { snapshot }.recordingActionsInto(actions).build())
        script.onLoop()
        assertEquals(ScriptState.OBSERVING, script.session?.state)
        snapshot = CannedSnapshot.empty()
        script.onLoop()
        assertEquals(ScriptState.WAITING, script.session?.state)
        assertTrue(actions.isEmpty())
        script.onStop()
    }

    @Test
    fun `subscription follows the session and respects checkbox`() {
        val bus = context.eventBus()
        script.onStart(context)
        val first = requireNotNull(script.session)
        bus.publish(TickEvent(1))
        first.counting = false
        bus.publish(TickEvent(2))
        assertEquals(1L, first.ticks.get())
        first.counting = true
        script.onStop()
        script.onStart(context)
        assertEquals(0L, script.session?.ticks?.get())
        bus.publish(TickEvent(3))
        assertEquals(1L, first.ticks.get())
        assertEquals(1L, script.session?.ticks?.get())
        script.onStop()
    }

    @Test
    fun `live configuration clamps delay and tolerates invalid input`() {
        val key = script.configFields.single().key()
        script.onStart(context)
        for ((raw, expected) in mapOf("-1" to 100, "450" to 450, "99999" to 5000, "bad" to 1000)) {
            script.onConfigUpdate(ScriptConfig(mapOf(key to raw)))
            assertEquals(expected, script.onLoop())
        }
        script.onStop()
    }
}
