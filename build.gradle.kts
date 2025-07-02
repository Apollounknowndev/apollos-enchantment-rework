plugins {
    kotlin("jvm") version "2.1.0"
    id("earth.terrarium.cloche") version "0.10.16"
    id("me.modmuss50.mod-publish-plugin") version "0.8.4"
}

repositories {
    cloche {
        mavenNeoforgedMeta()
        mavenNeoforged()
        mavenForge()
        mavenFabric()
        mavenParchment()
        librariesMinecraft()
        main()
    }
    mavenCentral()
    maven("https://api.modrinth.com/maven")
}

group = "dev.worldgen.aaer"
version = "0.1.0"

cloche {
    mappings {
        official()
    }

    metadata {
        modId = "aaer"
        name = "Armor & Enchantment Rebalance"
        description = "A rebalance to the vanilla armor and enchantment systems."
        license = "MIT"
        icon = "assets/aaer/icon.png"

        author("Apollo")
    }

    singleTarget {
        fabric {
            loaderVersion = "0.16.14"
            minecraftVersion = "1.21.7"
            mixins.from(file("src/main/aaer.mixins.json"))

            dependencies {
                fabricApi("0.128.1")
                annotationProcessor("io.github.llamalad7:mixinextras-common:0.5.0-rc.1")
                compileOnly("io.github.llamalad7:mixinextras-fabric:0.5.0-rc.1")
                modRuntimeOnly("maven.modrinth:lithostitched:1.4.10-fabric-1.21.6")
            }

            includedClient()
            runs {
                client()
                server()
            }

            metadata {
                dependencies {
                    dependency {
                        modId = "lithostitched"
                        required = true
                    }
                }

                entrypoint("main") {
                    value = "dev.worldgen.aaer.AAER"
                }
            }
        }
    }
}