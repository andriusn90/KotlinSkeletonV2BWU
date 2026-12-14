package botwithus

import com.botwithus.bot.api.BotScript
import com.botwithus.bot.api.ScriptContext
import com.botwithus.bot.api.ScriptManifest
import com.botwithus.bot.api.config.ConfigField
import com.botwithus.bot.api.config.ScriptConfig
import com.botwithus.bot.api.event.TickEvent
import com.botwithus.bot.api.ui.ScriptUI
import org.slf4j.LoggerFactory

private const val DELAY_KEY = "delayMs"
private const val DEFAULT_DELAY = 1000

@ScriptManifest(
    name = "Kotlin Skeleton",
    version = "1.0.0",
    author = "YourName",
    description = "Observes player availability and counts ticks without performing game actions."
)
class KotlinSkeleton : BotScript {
    private val log = LoggerFactory.getLogger(javaClass)
    private val ui = KotlinSkeletonGraphicsContext(this)
    private var context: ScriptContext? = null

    @Volatile
    internal var session: ScriptSession? = null
        private set

    @Volatile
    internal var delayMs = DEFAULT_DELAY
        private set

    override fun getUI(): ScriptUI = ui

    override fun getConfigFields() = listOf<ConfigField>(
        ConfigField.intField(DELAY_KEY, "Loop delay (100–5000 ms)", DEFAULT_DELAY)
    )

    override fun onConfigUpdate(config: ScriptConfig) {
        delayMs = config.getInt(DELAY_KEY, DEFAULT_DELAY).coerceIn(100, 5000)
    }

    override fun onStart(ctx: ScriptContext) {
        val run = ScriptSession()
        context = ctx
        ctx.eventBus.subscribe(TickEvent::class.java, run.listener)
        session = run
        log.info("Observation started")
    }

    override fun onLoop(): Int {
        val run = session ?: return -1
        val player = context?.gameAPI?.localPlayer
        run.state = if (player == null) ScriptState.WAITING else ScriptState.OBSERVING
        return delayMs
    }

    override fun onStop() {
        val run = session ?: return
        session = null
        context?.eventBus?.unsubscribe(TickEvent::class.java, run.listener)
        context = null
        log.info("Observation stopped")
    }
}
