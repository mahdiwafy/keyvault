package com.mahdiwafy.keyvault.desktop.instance

import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.instance_service_timeout_text
import com.mahdiwafy.keyvault.res.portable_data_error_text
import com.mahdiwafy.keyvault.util.instance.InstanceException
import com.mahdiwafy.keyvault.util.instance.InstanceFailureKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class InstanceFailureTest {
    @Test
    fun portableStartupExplainsStorageRequirementsWithoutMaskingTimeouts() {
        for (kind in listOf(null, InstanceFailureKind.PERMISSION, InstanceFailureKind.IO)) {
            assertEquals(Res.string.portable_data_error_text, instanceFailureMessage(kind, portableStartup = true))
        }
        assertEquals(
            Res.string.instance_service_timeout_text,
            instanceFailureMessage(InstanceFailureKind.TIMEOUT, portableStartup = true),
        )
    }

    @Test
    fun visibleDetailsPreserveSafeNativeFieldsWithoutLeakingExceptionCauses() {
        val diagnostic = "kind=Io operation=accept_activation_client io_kind=TooManyOpenFiles os_code=24"
        val failure = InstanceException(
            kind = InstanceFailureKind.IO,
            cause = IllegalStateException("/private/user/path token=secret"),
            diagnostic = diagnostic,
        )
        assertEquals(diagnostic, instanceFailureDetails(failure))
        assertEquals("kind=PERMISSION", instanceFailureDetails(InstanceException(InstanceFailureKind.PERMISSION)))
        val unexpected = instanceFailureDetails(IllegalStateException("/private/user/path token=secret"))
        assertFalse(unexpected.contains("private"))
        assertFalse(unexpected.contains("secret"))
    }
}
