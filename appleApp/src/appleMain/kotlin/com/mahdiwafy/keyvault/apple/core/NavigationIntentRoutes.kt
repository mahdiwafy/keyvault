package com.mahdiwafy.keyvault.apple.core

import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter

/** The route of a [NavigationIntent.NavigateToRoute] intent, if it is an [R]. */
internal inline fun <reified R : Any> NavigationIntent.routeOrNull(): R? =
    (this as? NavigationIntent.NavigateToRoute)?.route as? R

/**
 * Unwraps a route that `registerRouteResultReceiver` wrapped: the inner [R] route
 * and the transmitter that delivers its result back to the registered receiver.
 */
internal inline fun <reified R : RouteForResult<T>, T> NavigationIntent.resultRouteOrNull(): Pair<
    R,
    RouteResultTransmitter<T>,
>? {
    val holder = routeOrNull<RouteResultReceiver<*>>()
    val inner = holder?.innerRoute as? R ?: return null
    // Sound: the holder's transmitter shares the inner route's result type.
    @Suppress("UNCHECKED_CAST")
    return inner to (holder.resultTransmitter as RouteResultTransmitter<T>)
}
