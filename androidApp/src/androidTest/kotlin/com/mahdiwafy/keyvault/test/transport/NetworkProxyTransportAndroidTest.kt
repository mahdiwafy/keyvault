package com.mahdiwafy.keyvault.keyvault.test.transport

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.mahdiwafy.keyvault.common.service.http.proxy.NetworkProxyTransportContract
import org.junit.runner.RunWith

/**
 * The network proxy contract of the desktop tests on the Android socket
 * stack, which implements the SOCKS5 handshake, its username and password,
 * and the host names that the proxy resolves on its own.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class NetworkProxyTransportAndroidTest : NetworkProxyTransportContract()
