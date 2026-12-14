plugins {
    kotlin("jvm") version "2.4.20"
}

group = "botwithus"
version = "1.0.0"

repositories {
    mavenCentral()
    exclusiveContent {
        forRepository { maven("https://botwithus.github.io/maven") }
        filter { includeGroup("com.botwithus") }
    }
}

kotlin {
    jvmToolchain(25)
}

val host by configurations.creating
configurations.compileOnly { extendsFrom(host) }
configurations.testImplementation { extendsFrom(host) }
val stdlib by configurations.creating { isTransitive = false }

dependencies {
    host("com.botwithus:bot-api:1.5.0")
    host("io.github.spair:imgui-java-binding:1.90.0")
    stdlib(kotlin("stdlib"))

    testImplementation("com.botwithus:bot-test-support:1.5.0")
    testImplementation(platform("org.junit:junit-bom:5.12.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testRuntimeOnly("org.slf4j:slf4j-simple:2.0.16")
}

// javac needs the compiled Kotlin provider when it checks the module descriptor.
tasks.compileJava {
    val classes = tasks.compileKotlin.flatMap { it.destinationDirectory }
    options.compilerArgs.addAll(listOf("--patch-module", "botwithus.skeleton=${classes.get().asFile}"))
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.FAIL
    from(listOf("LICENSE", "NOTICE", "Apache-2.0.txt")) { into("META-INF") }
    from({ zipTree(stdlib.singleFile) }) {
        exclude("META-INF/MANIFEST.MF", "META-INF/versions/**/module-info.class", "module-info.class")
    }
}

tasks.test {
    useJUnitPlatform()
    dependsOn(tasks.jar)
    inputs.files(host)
    inputs.file(tasks.jar.flatMap { it.archiveFile })
    systemProperty("script.jar", tasks.jar.get().archiveFile.get().asFile)
    doFirst { systemProperty("host.path", host.asPath) }
}
