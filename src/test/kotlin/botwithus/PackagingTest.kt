package botwithus

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File
import java.lang.module.ModuleFinder
import java.nio.file.Path
import java.util.ServiceLoader
import java.util.jar.JarFile

class PackagingTest {
    private val jar = File(System.getProperty("script.jar"))

    @Test
    fun `archive contains only script and Kotlin classes`() {
        JarFile(jar).use { archive ->
            val names = archive.entries().asSequence().map { it.name }.toList()
            assertEquals(names.distinct().size, names.size)
            assertTrue("kotlin/jvm/internal/Intrinsics.class" in names)
            assertTrue("module-info.class" in names)
            assertTrue(names.filter { it.endsWith(".class") }.all {
                it == "module-info.class" || it.startsWith("botwithus/") || it.startsWith("kotlin/")
            })
        }
    }

    @Test
    fun `host discovers a provider without Kotlin on the parent path`() {
        // The platform parent excludes the Gradle test classpath, including its stdlib.
        val paths = System.getProperty("host.path").split(File.pathSeparator).map { Path.of(it) }
        val host = layer(ModuleLayer.boot(), ModuleFinder.of(*paths.toTypedArray()))
        val scripts = layer(host, ModuleFinder.of(jar.toPath()))
        val api = host.findLoader("com.botwithus.bot.api")
        val spi = api.loadClass("com.botwithus.bot.api.BotScript")
        val provider = ServiceLoader.load(scripts, spi).single()
        val type = provider.javaClass
        assertEquals(KotlinSkeleton::class.java.name, type.name)
        assertSame(scripts, type.module.layer)
        assertSame(type.module, type.classLoader.loadClass("kotlin.Unit").module)
        val manifest = type.annotations.single { it.annotationClass.java.simpleName == "ScriptManifest" }
        assertTrue(manifest.annotationClass.java.getMethod("name").invoke(manifest).toString().isNotBlank())
        assertNotNull(spi.getMethod("getUI").invoke(provider))
        assertEquals(1, (spi.getMethod("getConfigFields").invoke(provider) as List<*>).size)
        assertEquals(-1, spi.getMethod("onLoop").invoke(provider))
    }

    private fun layer(parent: ModuleLayer, finder: ModuleFinder): ModuleLayer {
        val names = finder.findAll().map { it.descriptor().name() }
        val config = parent.configuration().resolve(finder, ModuleFinder.of(), names)
        return parent.defineModulesWithOneLoader(config, ClassLoader.getPlatformClassLoader())
    }
}
