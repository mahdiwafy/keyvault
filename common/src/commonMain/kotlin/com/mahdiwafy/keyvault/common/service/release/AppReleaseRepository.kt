package com.mahdiwafy.keyvault.common.service.release

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AppRelease

/**
 * Lists the public releases of the app.
 */
interface AppReleaseRepository {
    /** Fetches the recent releases, skipping the drafts and the prereleases. */
    fun getReleases(): IO<List<AppRelease>>
}
