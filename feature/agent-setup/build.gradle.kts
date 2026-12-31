plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
}

kotlin {
    sourceSets {
        getByName("commonMain") {
            dependencies {
                implementation(project(":feature:cli"))
            }
        }
    }
}
