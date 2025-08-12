plugins {
    kotlin("jvm") version "2.1.0"
    id("earth.terrarium.cloche") version "0.11.6"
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
        name = "Apollo's Actual Enchantment Rebalance"
        description = "A thoughtful and thorough rebalance to the vanilla enchantments and their underlying systems."
        license = "MIT"
        icon = "assets/aaer/icon.png"

        author("Apollo")
    }

    singleTarget {
        fabric {
            loaderVersion = "0.17.0"
            minecraftVersion = "1.21.8"
            mixins.from(file("src/main/aaer.mixins.json"))

            dependencies {
                fabricApi("0.131.0")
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