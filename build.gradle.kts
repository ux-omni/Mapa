import com.smushytaco.lwjgl_gradle.Preset
plugins {
	alias(libs.plugins.loom)
	alias(libs.plugins.lwjgl)
	java
}

val modVersion: Provider<String> = providers.gradleProperty("mod_version")
val modGroup: Provider<String> = providers.gradleProperty("mod_group")
val modName: Provider<String> = providers.gradleProperty("mod_name")
val javaVersion: Provider<Int> = libs.versions.java.map { it.toInt() }

val btaParam = project.findProperty("btaVersion")?.toString()
val currentBta = btaParam ?: libs.versions.bta.get()
val currentHalplibe = project.findProperty("halplibeVersion")?.toString() ?: libs.versions.halplibe.get()

group = modGroup.get()
version = modVersion.get()

loom {
	customMinecraftMetadata.set("https://downloads.betterthanadventure.net/bta-client/${libs.versions.btaChannel.get()}/${currentBta}/manifest.json")
}

repositories {
	flatDir { dirs("libs") }
	mavenCentral()
	maven("https://maven.fabricmc.net/") { name = "Fabric" }
	maven("https://maven.thesignalumproject.net/infrastructure") { name = "SignalumMavenInfrastructure" }
	maven("https://maven.thesignalumproject.net/releases") { name = "SignalumMavenReleases" }
	maven("https://maven.thesignalumproject.net/nightly") { name = "SignalumMavenNightly" }
	ivy("https://github.com/Better-than-Adventure") {
		patternLayout { artifact("[organisation]/releases/download/[revision]/[module]-bta-[revision].jar") }
		metadataSources { artifact() }
	}
	ivy("https://downloads.betterthanadventure.net/bta-client/${libs.versions.btaChannel.get()}/") {
		patternLayout { artifact("/v[revision]/client.jar") }
		metadataSources { artifact() }
	}
	ivy("https://downloads.betterthanadventure.net/bta-server/${libs.versions.btaChannel.get()}/") {
		patternLayout { artifact("/v[revision]/server.jar") }
		metadataSources { artifact() }
	}
	ivy("https://piston-data.mojang.com") {
		patternLayout { artifact("v1/[organisation]/[revision]/[module].jar") }
		metadataSources { artifact() }
	}
}

lwjgl {
	version = libs.versions.lwjgl
	implementation(Preset.MINIMAL_OPENGL)
}

dependencies {
	minecraft("::${currentBta}")
	runtimeOnly(libs.clientJar)
	implementation(libs.loader)
	implementation("turniplabs:halplibe:${currentHalplibe}")
	implementation(libs.modMenu)
	implementation(libs.legacyLwjgl)
	implementation(libs.slf4jApi)
	implementation(libs.guava)
	implementation(libs.log4j.slf4j2.impl)
	implementation(libs.log4j.core)
	implementation(libs.log4j.api)
	implementation(libs.log4j.api12)
	implementation(libs.gson)
	implementation(libs.commonsLang3)
}

java {
	toolchain {
		languageVersion = javaVersion.map { JavaLanguageVersion.of(it) }
		vendor = JvmVendorSpec.ADOPTIUM
	}
	sourceCompatibility = JavaVersion.toVersion(javaVersion.get())
	targetCompatibility = JavaVersion.toVersion(javaVersion.get())
	withSourcesJar()
}

tasks {
	withType<JavaCompile>().configureEach {
		options.encoding = "UTF-8"
		if (javaVersion.get() > 8) options.release = javaVersion
	}

	processResources {
		val resourceMap = mapOf(
			"version" to modVersion.get(),
			"fabricloader" to libs.versions.loader.get(),
			"halplibe" to currentHalplibe,
			"java" to ">=${libs.versions.java.get()}",
			"modmenu" to libs.versions.modMenu.get()
		)
		inputs.properties(resourceMap)
		filesMatching("fabric.mod.json") { expand(resourceMap) }
		filesMatching("**/*.mixins.json") { expand(resourceMap.filterKeys { it == "java" }) }
	}

	// Применяем общую папку для всех JAR-файлов
	withType<Jar>().configureEach {
		destinationDirectory.set(layout.buildDirectory.dir("libs/${modVersion.get()}"))
	}

	jar {
		archiveBaseName.set(modName.get())
		archiveVersion.set(modVersion.get())
		archiveClassifier.set(currentBta)

		val licenseFile = layout.projectDirectory.file("LICENSE").asFile
		if (licenseFile.exists()) {
			from(licenseFile) { rename { original -> "${original}_${archiveBaseName.get()}" } }
		}
	}
}

// Словарь версий
val buildTargets = mapOf(
	"v8.0-pre2" to "6.0.2",
	"v8.0-pre3" to "6.1.1+8.0-pre3",
	"v8.0" to "6.1.3+8.0",
	"v8.0.1" to "6.1.4+8.0"
)

val subTasks = buildTargets.map { (bta, halplibe) ->
	val taskName = "buildFor_${bta.replace(".", "_").replace("-", "_")}"
	tasks.register<Exec>(taskName) {
		group = "build"
		workingDir = projectDir
		val isWindows = System.getProperty("os.name").lowercase().contains("windows")
		val gradlew = if (isWindows) ".\\gradlew.bat" else "./gradlew"
		commandLine(gradlew, "jar", "-PbtaVersion=$bta", "-PhalplibeVersion=$halplibe")
	}
}

for (i in 1 until subTasks.size) {
	subTasks[i].configure { mustRunAfter(subTasks[i-1]) }
}

tasks.register("buildAll") {
	group = "build"
	description = "Builds all versions quickly and sorts by version folder"
	dependsOn(subTasks)
}

configurations.configureEach { exclude(group = "org.lwjgl.lwjgl") }
