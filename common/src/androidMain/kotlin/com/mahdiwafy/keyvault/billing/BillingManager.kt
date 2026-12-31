package com.mahdiwafy.keyvault.billing

import kotlinx.coroutines.flow.Flow

/**
 * @author Wafy
 */
interface BillingManager {
    val billingConnectionFlow: Flow<BillingConnection>
}
