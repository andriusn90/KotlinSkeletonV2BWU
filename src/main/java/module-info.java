module botwithus.skeleton {
    requires com.botwithus.bot.api;
    requires imgui.binding;
    // Available during compilation. The JAR carries its own private runtime.
    requires static kotlin.stdlib;

    provides com.botwithus.bot.api.BotScript with botwithus.KotlinSkeleton;
}
