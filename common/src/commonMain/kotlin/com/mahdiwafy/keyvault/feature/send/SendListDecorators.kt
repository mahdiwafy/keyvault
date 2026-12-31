package com.mahdiwafy.keyvault.feature.send

import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.feature.decorator.ItemDecorator
import com.mahdiwafy.keyvault.feature.decorator.ItemDecoratorDate
import com.mahdiwafy.keyvault.feature.decorator.ItemDecoratorNone
import com.mahdiwafy.keyvault.feature.decorator.ItemDecoratorTitle
import com.mahdiwafy.keyvault.feature.home.vault.util.AlphabeticalSortMinItemsSize
import com.mahdiwafy.keyvault.feature.send.search.AlphabeticalSendSort
import com.mahdiwafy.keyvault.feature.send.search.LastDeletedSendSort
import com.mahdiwafy.keyvault.feature.send.search.LastExpiredSendSort
import com.mahdiwafy.keyvault.feature.send.search.LastModifiedSendSort

/**
 * Picks the section decorator that matches the active sort order.
 * Shared between the phone/desktop and Wear OS send lists.
 */
fun createSendListSortDecorator(
    orderConfig: ComparatorHolder?,
    itemCount: Int,
    dateFormatter: DateFormatter,
): ItemDecorator<SendItem, SendItem.Item> = when {
    orderConfig?.comparator is AlphabeticalSendSort &&
            // it looks ugly on small lists
            itemCount >= AlphabeticalSortMinItemsSize ->
        ItemDecoratorTitle<SendItem, SendItem.Item>(
            selector = { it.title.text },
            reversed = orderConfig.reversed,
            factory = { id, text, _ ->
                SendItem.Section(
                    id = id,
                    text = text,
                )
            },
        )

    orderConfig?.comparator is LastModifiedSendSort ->
        ItemDecoratorDate<SendItem, SendItem.Item>(
            dateFormatter = dateFormatter,
            selector = { it.revisionDate },
            factory = { id, text ->
                SendItem.Section(
                    id = id,
                    text = text,
                )
            },
        )

    orderConfig?.comparator is LastExpiredSendSort ->
        ItemDecoratorDate<SendItem, SendItem.Item>(
            dateFormatter = dateFormatter,
            selector = { it.source.expirationDate },
            factory = { id, text ->
                SendItem.Section(
                    id = id,
                    text = text,
                )
            },
        )

    orderConfig?.comparator is LastDeletedSendSort ->
        ItemDecoratorDate<SendItem, SendItem.Item>(
            dateFormatter = dateFormatter,
            selector = { it.source.deletedDate },
            factory = { id, text ->
                SendItem.Section(
                    id = id,
                    text = text,
                )
            },
        )

    else -> ItemDecoratorNone
}
