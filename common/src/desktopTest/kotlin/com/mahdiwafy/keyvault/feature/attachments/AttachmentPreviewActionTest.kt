package com.mahdiwafy.keyvault.feature.attachments

import com.mahdiwafy.keyvault.feature.attachmentpreview.AttachmentPreviewRoute
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRouteFactoryDefault
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.keyvault.test.TestTranslator
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.FlatItemAction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AttachmentPreviewActionTest {
    @Test
    fun `preview action appears before download for not downloaded previewable attachments`() {
        val route = route()
        val navigations = mutableListOf<NavigationIntent>()

        val actions = foo(
            translatorScope = TestTranslator,
            vaultViewRouteFactory = VaultViewRouteFactoryDefault,
            fileName = "preview.png",
            status = FooStatus.None,
            launchViewCipherData = null,
            previewRoute = route,
            downloadIo = {},
            removeIo = {},
            navigate = navigations::add,
        ).actions()

        assertEquals(2, actions.size)
        assertEquals(FlatItemAction.Type.VIEW, actions[0].type)
        assertEquals(FlatItemAction.Type.DOWNLOAD, actions[1].type)

        actions[0].onClick?.invoke()
        val intent = assertIs<NavigationIntent.NavigateToRoute>(navigations.single())
        assertEquals(route, intent.route)
    }

    @Test
    fun `preview action appears before external open for already downloaded previewable attachments`() {
        val route = route()
        val navigations = mutableListOf<NavigationIntent>()

        val actions = foo(
            translatorScope = TestTranslator,
            vaultViewRouteFactory = VaultViewRouteFactoryDefault,
            fileName = "preview.txt",
            status = FooStatus.Downloaded(localUrl = "file:///tmp/preview.txt"),
            launchViewCipherData = null,
            previewRoute = route,
            downloadIo = {},
            removeIo = {},
            navigate = navigations::add,
        ).actions()

        assertEquals(FlatItemAction.Type.VIEW, actions[0].type)
        actions[0].onClick?.invoke()
        val intent = assertIs<NavigationIntent.NavigateToRoute>(navigations.single())
        assertEquals(route, intent.route)
    }

    private fun route() = AttachmentPreviewRoute(
        args = AttachmentPreviewRoute.Args(
            localCipherId = "local-cipher",
            remoteCipherId = "remote-cipher",
            attachmentId = "attachment",
            fileName = "preview.png",
        ),
    )

    private fun List<ContextItem>.actions() = filterIsInstance<FlatItemAction>()
}
