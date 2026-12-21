pluginManagement {
	repositories {
		gradlePluginPortal()
		maven("https://maven.fabricmc.net/")
		mavenCentral()
	}

	plugins {
		id("net.fabricmc.fabric-loom") version providers.gradleProperty("loom.version")
	}
}

plugins {
	id("dev.kikugie.stonecutter") version providers.gradleProperty("stonecutter.version")
}

stonecutter {
	create(rootProject) {
		versions("26.2", "26.4")
	}
}

rootProject.name = providers.gradleProperty("mod.id").get()
