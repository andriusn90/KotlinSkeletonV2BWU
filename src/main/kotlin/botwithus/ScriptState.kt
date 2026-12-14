package botwithus

import com.botwithus.bot.api.event.TickEvent
import java.util.concurrent.atomic.AtomicLong
import java.util.function.Consumer
import kotlin.time.TimeSource

internal enum class ScriptState { WAITING, OBSERVING }

// A fresh session isolates late events and UI clicks from the next start.
internal class ScriptSession {
    private val started = TimeSource.Monotonic.markNow()
    val elapsedSeconds get() = started.elapsedNow().inWholeSeconds

    @Volatile
    var state = ScriptState.WAITING

    @Volatile
    var counting = true

    val ticks = AtomicLong()
    val listener = Consumer<TickEvent> {
        if (counting) ticks.incrementAndGet()
    }
}
