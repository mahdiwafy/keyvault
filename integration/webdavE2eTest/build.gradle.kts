import com.mahdiwafy.keyvault.buildplugins.testing.E2eToolchain

plugins {
    id("keyvault.quality")
    id("keyvault.jvm-e2e")
}

keyvaultE2e {
    toolchain = E2eToolchain.WEBDAV
}

dependencies {
    webdavE2eTestImplementation(project(":integration:testProcess"))
    webdavE2eTestImplementation(project(":util:webdav"))
    webdavE2eTestImplementation(libs.kotlinx.coroutines.test)
    webdavE2eTestImplementation(libs.ktor.ktor.client.cio)
}

tasks.named<Test>("webdavE2eTest") {
    description = "Runs WebDAV E2E tests against a real hacdias/webdav server from PATH."
}
