package com.mahdiwafy.keyvault.wear.credential

import com.mahdiwafy.keyvault.android.CredentialProviderPlatformConfig
import com.mahdiwafy.keyvault.wear.WearPasskeyGetActivity
import com.mahdiwafy.keyvault.wear.WearPasskeyGetUnlockActivity
import com.mahdiwafy.keyvault.wear.WearPasswordGetActivity

object WearCredentialProviderPlatformConfig : CredentialProviderPlatformConfig {
    override val getPasswordActivityClass = WearPasswordGetActivity::class.java

    override val getPasskeyActivityClass = WearPasskeyGetActivity::class.java

    override val getUnlockCredentialActivityClass = WearPasskeyGetUnlockActivity::class.java

    override val createCredentialActivityClass = null
}
