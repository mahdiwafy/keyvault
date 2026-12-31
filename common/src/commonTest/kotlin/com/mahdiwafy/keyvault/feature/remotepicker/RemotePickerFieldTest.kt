package com.mahdiwafy.keyvault.feature.remotepicker

import com.mahdiwafy.keyvault.common.model.S3Location
import com.mahdiwafy.keyvault.common.model.WebDavLocation
import com.mahdiwafy.keyvault.common.usecase.CheckS3Connection
import com.mahdiwafy.keyvault.common.usecase.CheckWebDavConnection
import com.mahdiwafy.keyvault.feature.home.vault.add.AddStateTestScope
import com.mahdiwafy.keyvault.feature.loading.LoadingTask
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.RouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.s3.S3PickerResult
import com.mahdiwafy.keyvault.feature.s3.S3SettingsRoute
import com.mahdiwafy.keyvault.feature.s3.s3SettingsStateProducer
import com.mahdiwafy.keyvault.feature.webdav.WebDavPickerResult
import com.mahdiwafy.keyvault.feature.webdav.WebDavSettingsRoute
import com.mahdiwafy.keyvault.feature.webdav.webDavSettingsStateProducer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class RemotePickerFieldTest {
    private fun <T> transmitter() = object : RouteResultTransmitter<T> {
        override fun invoke(unit: T) = error("Unexpected settings submission")
    }

    private fun AddStateTestScope.settingsScope() = object : RememberStateFlowScope by this {
        override fun screenExecutor() = LoadingTask(this, screenScope)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> AddStateTestScope.pick(result: T) {
        val intent = intents.single() as NavigationIntent.NavigateToRoute
        (intent.route as RouteResultReceiver<T>).resultTransmitter(result)
    }

    @Test
    fun s3OnlyChangesRevisionOnSelection() = runTest {
        val scope = AddStateTestScope(backgroundScope)
        val args = S3SettingsRoute.Args(bucket = "sample-bucket", accessKeyId = "example", secretAccessKey = "demo")
        val state = scope.settingsScope().s3SettingsStateProducer(
            S3SettingsRoute(args),
            transmitter(),
            object : CheckS3Connection {
                override fun invoke(p1: S3Location) = error("Unexpected connection")
            },
        ).first()
        state.path.value = "typed/"
        assertEquals(0, state.pathRevision.value)
        state.onBrowse()
        scope.pick(S3PickerResult("selected/"))
        assertEquals("selected/", state.path.value)
        assertEquals(1, state.pathRevision.value)
    }

    @Test
    fun webDavOnlyChangesRevisionOnSelection() = runTest {
        val scope = AddStateTestScope(backgroundScope)
        val state = scope.settingsScope().webDavSettingsStateProducer(
            WebDavSettingsRoute(),
            transmitter(),
            object : CheckWebDavConnection {
                override fun invoke(p1: WebDavLocation) = error("Unexpected connection")
            },
        ).first()
        state.onUrlChange("https://example.org/")
        assertEquals(0, state.urlRevision.value)
        state.onBrowse()
        scope.pick(WebDavPickerResult("https://example.org/selected/"))
        assertEquals("https://example.org/selected/", state.url.value)
        assertEquals(1, state.urlRevision.value)
    }
}
