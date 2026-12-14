package botwithus

import com.botwithus.bot.api.ui.ScriptUI
import imgui.ImGui
import imgui.type.ImBoolean

internal class KotlinSkeletonGraphicsContext(private val script: KotlinSkeleton) : ScriptUI {
    private val counting = ImBoolean()

    override fun render() {
        val run = script.session
        if (run == null) {
            ImGui.text("Stopped")
            return
        }

        ImGui.text("Running | ${run.state}")
        ImGui.text("Elapsed: ${run.elapsedSeconds}s | Loop delay: ${script.delayMs} ms")
        ImGui.text("Ticks: ${run.ticks.get()}")
        counting.set(run.counting)
        if (ImGui.checkbox("Count ticks", counting)) run.counting = counting.get()
        if (ImGui.button("Reset ticks")) run.ticks.set(0)
    }
}
