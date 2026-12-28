plugins { id("com.android.application") }

/* The page is the website's own index.html, copied in when the app is built. The app takes its version from it. */
val page = rootProject.file("../index.html")
val pageVersion = Regex("""name="version" content="([\d.]+)"""").find(page.readText())!!.groupValues[1]

android {
    namespace = "io.github.djguiaume.coffeetime"
    compileSdk = 36
    defaultConfig {
        applicationId = "io.github.djguiaume.coffeetime"
        minSdk = 29
        targetSdk = 36
        versionName = pageVersion
        versionCode = pageVersion.split(".").fold(0) { sum, n -> sum * 100 + n.toInt() }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs.getByName("debug") {
        /* A test key with the usual public passwords, kept here so that a new test app installs over the old one and keeps its coffees.
           A store release needs its own key, which must never be in this repository. */
        storeFile = file("test-only.keystore")
    }
    buildTypes.getByName("debug") {
        applicationIdSuffix = ".test"
        versionNameSuffix = "-test"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

abstract class CopyPage : DefaultTask() {
    @get:InputFile abstract val from: RegularFileProperty
    @get:OutputDirectory abstract val into: DirectoryProperty
    @TaskAction fun copy() { from.get().asFile.copyTo(into.file("index.html").get().asFile, overwrite = true) }
}
val copyPage = tasks.register<CopyPage>("copyPage") { from.set(page) }
androidComponents.onVariants { it.sources.assets?.addGeneratedSourceDirectory(copyPage, CopyPage::into) }

/* The widget must say the same as the page: Node runs the page on many made-up days, PageParityTest compares. */
val pageCases = tasks.register<Exec>("pageCases") {
    val script = rootProject.file("tools/page-cases.mjs")
    val out = layout.buildDirectory.file("page-cases.json").get().asFile
    inputs.files(page, script)
    outputs.file(out)
    doFirst { out.parentFile.mkdirs() }
    commandLine("node", script.path, page.path, out.path)
}
tasks.withType<Test>().configureEach {
    dependsOn(pageCases)
    systemProperty("pageCases", layout.buildDirectory.file("page-cases.json").get().asFile.path)
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250517")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.3.0")
}
