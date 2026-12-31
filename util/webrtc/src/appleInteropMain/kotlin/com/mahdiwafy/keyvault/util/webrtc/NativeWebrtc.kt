@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.mahdiwafy.keyvault.util.webrtc

import com.mahdiwafy.keyvault.util.ffi.StaticLibrary
import com.mahdiwafy.keyvault.util.ffi.hasRange
import com.mahdiwafy.keyvault.util.ffi.withNativePointer
import com.mahdiwafy.keyvault.util.ffi.withStrictUtf8
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_abi_version
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_channel_buffered_amount
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_channel_send
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_peer_add_ice_candidate
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_peer_close
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_peer_create_answer
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_peer_create_channel
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_peer_create_offer
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_peer_new
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_peer_next_event
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_peer_set_remote
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_runtime_new
import com.mahdiwafy.keyvault.util.webrtc.ffi.keyvault_webrtc_runtime_shutdown
import kotlinx.cinterop.convert

@Suppress("TooManyFunctions") // One function per ABI export.
internal actual object NativeWebrtc {
    private val library = StaticLibrary {
        if (abiVersion() != NATIVE_WEBRTC_ABI_VERSION) {
            throw WebRtcException(WebRtcFailure.UNAVAILABLE)
        }
    }

    actual fun abiVersion(): Int = keyvault_webrtc_abi_version().toInt()

    actual fun runtimeNew(): Long = verified { keyvault_webrtc_runtime_new() }

    actual fun runtimeShutdown(runtime: Long): Long =
        verified { keyvault_webrtc_runtime_shutdown(runtime) }

    actual fun peerNew(runtime: Long, configJson: String): Long = verified {
        configJson.withStrictUtf8(NATIVE_WEBRTC_INVALID_ARGUMENT) { pointer, size ->
            keyvault_webrtc_peer_new(runtime, pointer, size)
        }
    }

    actual fun peerCreateOffer(peer: Long, out: ByteArray): Long = verified {
        out.withNativePointer { pointer, size -> keyvault_webrtc_peer_create_offer(peer, pointer, size) }
    }

    actual fun peerCreateAnswer(peer: Long, out: ByteArray): Long = verified {
        out.withNativePointer { pointer, size -> keyvault_webrtc_peer_create_answer(peer, pointer, size) }
    }

    actual fun peerSetRemote(peer: Long, kind: Int, sdp: String): Long = verified {
        if (kind < 0) return@verified NATIVE_WEBRTC_INVALID_ARGUMENT
        sdp.withStrictUtf8(NATIVE_WEBRTC_INVALID_ARGUMENT) { pointer, size ->
            keyvault_webrtc_peer_set_remote(peer, kind.convert(), pointer, size)
        }
    }

    actual fun peerAddIceCandidate(peer: Long, candidateJson: String): Long = verified {
        candidateJson.withStrictUtf8(NATIVE_WEBRTC_INVALID_ARGUMENT) { pointer, size ->
            keyvault_webrtc_peer_add_ice_candidate(peer, pointer, size)
        }
    }

    actual fun peerCreateChannel(peer: Long, label: String): Long = verified {
        label.withStrictUtf8(NATIVE_WEBRTC_INVALID_ARGUMENT) { pointer, size ->
            keyvault_webrtc_peer_create_channel(peer, pointer, size)
        }
    }

    actual fun channelSend(peer: Long, data: ByteArray, offset: Int, length: Int): Long = verified {
        if (!data.hasRange(offset, length)) return@verified NATIVE_WEBRTC_INVALID_ARGUMENT
        data.withNativePointer(offset, length) { pointer, size ->
            keyvault_webrtc_channel_send(peer, pointer, size)
        }
    }

    actual fun channelBufferedAmount(peer: Long): Long =
        verified { keyvault_webrtc_channel_buffered_amount(peer) }

    actual fun peerNextEvent(peer: Long, out: ByteArray, timeoutMs: Int): Long = verified {
        if (timeoutMs < 0) return@verified NATIVE_WEBRTC_INVALID_ARGUMENT
        out.withNativePointer { pointer, size ->
            keyvault_webrtc_peer_next_event(peer, pointer, size, timeoutMs.convert())
        }
    }

    actual fun peerClose(peer: Long): Long = verified { keyvault_webrtc_peer_close(peer) }

    private inline fun verified(block: () -> Long): Long {
        library.ensureVerified()
        return block()
    }
}
