plugins {
	id("net.fabricmc.fabric-loom")
	id("me.fallenbreath.yamlang") version "1.5.0"
}

val minecraftVersion = sc.current.version
val loaderVersion = property("loader.version") as String
val loaderVersionRange = property("loader.version.range") as String
val javaVersion = (property("java.version") as String).toInt()
val javaVersionRange = property("java.version.range") as String

val modVersion = property("mod.version") as String
val modGroup = property("mod.group") as String
val modId = property("mod.id") as String
val modName = property("mod.name") as String
val modDescription = property("mod.desc") as String

val depsFabricApi = property("deps.fabric-api") as String
val depsModmenu = property("deps.modmenu") as String
val depsYacl = property("deps.yacl") as String

val depsYaclRange = property("deps.yacl.range") as String

repositories {
	maven("https://maven.terraformersmc.com/releases")
	exclusiveContent {
		forRepository { maven("https://api.modrinth.com/maven") }
		filter { includeGroup("maven.modrinth") }
	}
}

dependencies {
	minecraft("com.mojang:minecraft:$minecraftVersion")

	implementation("net.fabricmc:fabric-loader:$loaderVersion")
	implementation("net.fabricmc.fabric-api:fabric-api:$depsFabricApi")

	implementation("com.terraformersmc:modmenu:$depsModmenu")
	implementation("maven.modrinth:yacl:$depsYacl")

	// Only for config reference
	// runtimeOnly("maven.modrinth:do-a-barrel-roll:3.8.4+26.1-fabric")
	// runtimeOnly("maven.modrinth:zoomify:2.17.2+mc26.4")
	// runtimeOnly("maven.modrinth:freelook:1.3.0")

	// Required for the reference mods
	// runtimeOnly("maven.modrinth:fabric-language-kotlin:1.13.10+kotlin.2.3.20")
	// runtimeOnly("maven.modrinth:cicada:0.15.1+26.1")
}

tasks.named<Copy>("processResources") {
	val templateProperties = mapOf(
		"id" to modId,
		"version" to modVersion,
		"name" to modName,
		"description" to modDescription,
		"fabricloader" to loaderVersionRange,
		"minecraft" to minecraftVersion,
		"java_mixin" to "JAVA_${javaVersion}",
		"java" to javaVersionRange,
		"yet_another_config_lib_v3" to depsYaclRange,
	)

	inputs.properties(templateProperties)

	filesMatching(listOf("*.mixins.json", "*.mod.json")) {
		expand(templateProperties)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release.set(javaVersion)
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(javaVersion))
	}

	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	// withSourcesJar()

	sourceCompatibility = JavaVersion.toVersion(javaVersion)
	targetCompatibility = JavaVersion.toVersion(javaVersion)
}

yamlang {
	targetSourceSets = listOf(sourceSets.main.get())
	inputDir = "assets/$modId/lang"
}
