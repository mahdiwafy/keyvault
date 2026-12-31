package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import arrow.optics.Lens
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.address1
import com.mahdiwafy.keyvault.common.model.address2
import com.mahdiwafy.keyvault.common.model.address3
import com.mahdiwafy.keyvault.common.model.attachments
import com.mahdiwafy.keyvault.common.model.card
import com.mahdiwafy.keyvault.common.model.bookmarks
import com.mahdiwafy.keyvault.common.model.certificate
import com.mahdiwafy.keyvault.common.model.city
import com.mahdiwafy.keyvault.common.model.company
import com.mahdiwafy.keyvault.common.model.country
import com.mahdiwafy.keyvault.common.model.email
import com.mahdiwafy.keyvault.common.model.environment
import com.mahdiwafy.keyvault.common.model.favorite
import com.mahdiwafy.keyvault.common.model.fido2Credentials
import com.mahdiwafy.keyvault.common.model.fields
import com.mahdiwafy.keyvault.common.model.fingerprint
import com.mahdiwafy.keyvault.common.model.firstName
import com.mahdiwafy.keyvault.common.model.gpgKey
import com.mahdiwafy.keyvault.common.model.identity
import com.mahdiwafy.keyvault.common.model.lastName
import com.mahdiwafy.keyvault.common.model.licenseNumber
import com.mahdiwafy.keyvault.common.model.links
import com.mahdiwafy.keyvault.common.model.login
import com.mahdiwafy.keyvault.common.model.middleName
import com.mahdiwafy.keyvault.common.model.notes
import com.mahdiwafy.keyvault.common.model.passportNumber
import com.mahdiwafy.keyvault.common.model.password
import com.mahdiwafy.keyvault.common.model.phone
import com.mahdiwafy.keyvault.common.model.postalCode
import com.mahdiwafy.keyvault.common.model.privateKey
import com.mahdiwafy.keyvault.common.model.publicKey
import com.mahdiwafy.keyvault.common.model.reprompt
import com.mahdiwafy.keyvault.common.model.sshKey
import com.mahdiwafy.keyvault.common.model.ssn
import com.mahdiwafy.keyvault.common.model.state
import com.mahdiwafy.keyvault.common.model.tags
import com.mahdiwafy.keyvault.common.model.title
import com.mahdiwafy.keyvault.common.model.totp
import com.mahdiwafy.keyvault.common.model.totpUnsupported
import com.mahdiwafy.keyvault.common.model.type
import com.mahdiwafy.keyvault.common.model.uris
import com.mahdiwafy.keyvault.common.model.username
import com.mahdiwafy.keyvault.common.service.cipherlink.canonicalizeCipherLinkIds
import com.mahdiwafy.keyvault.common.usecase.CipherMerge
import com.mahdiwafy.keyvault.feature.environments.EnvironmentDefinition
import com.mahdiwafy.keyvault.feature.environments.EnvironmentFormat
import com.mahdiwafy.keyvault.feature.environments.EnvironmentPayload
import com.mahdiwafy.keyvault.feature.environments.EnvironmentResolver
import com.mahdiwafy.keyvault.feature.environments.EnvironmentValueSource
import com.mahdiwafy.keyvault.feature.environments.EnvironmentVariable
import com.mahdiwafy.keyvault.feature.environments.editableDefinition

/**
 * @author Wafy
 */
class CipherMergeImpl : CipherMerge {
    private val mergeRules = Node.Group<DSecret, DSecret>(
        lens = Lens<DSecret, DSecret, DSecret, DSecret>(
            get = { it },
            set = { _, newValue -> newValue },
        ),
        children = listOf(
            Node.Leaf(DSecret.notes),
            Node.Leaf(
                lens = DSecret.type,
                strategy = PickModeStrategy { DSecret.Type.Login },
            ),
            Node.Leaf(
                lens = DSecret.favorite,
                strategy = PickModeStrategy { false },
            ),
            Node.Leaf(
                lens = DSecret.reprompt,
                strategy = PickModeStrategy { false },
            ),
            Node.Leaf(
                lens = DSecret.uris,
                strategy = PickUriStrategy(),
            ),
            Node.Leaf(
                lens = DSecret.fields,
                strategy = PickFieldStrategy(),
            ),
            Node.Leaf(
                lens = DSecret.attachments,
                strategy = PickAttachmentStrategy(),
            ),
            Node.Leaf(
                lens = DSecret.links,
                strategy = PickLinkStrategy(),
            ),
            Node.Leaf(
                lens = DSecret.tags,
                strategy = PickTagStrategy(),
            ),
            // types
            Node.Group<DSecret, DSecret.Login>(
                lens = DSecret.login,
                children = listOf(
                    Node.Leaf(DSecret.Login.username),
                    Node.Leaf(DSecret.Login.password),
                    Node.Leaf(DSecret.Login.totp),
                    Node.Leaf(DSecret.Login.totpUnsupported),
                    Node.Leaf(
                        lens = DSecret.Login.fido2Credentials,
                        strategy = PickPasskeyStrategy(),
                    ),
                ),
            ),
            Node.Leaf(
                lens = DSecret.card,
                strategy = PickCardStrategy(),
            ),
            Node.Group<DSecret, DSecret.Identity>(
                lens = DSecret.identity,
                children = listOf(
                    Node.Leaf(DSecret.Identity.title),
                    Node.Leaf(DSecret.Identity.firstName),
                    Node.Leaf(DSecret.Identity.middleName),
                    Node.Leaf(DSecret.Identity.lastName),
                    Node.Leaf(DSecret.Identity.address1),
                    Node.Leaf(DSecret.Identity.address2),
                    Node.Leaf(DSecret.Identity.address3),
                    Node.Leaf(DSecret.Identity.city),
                    Node.Leaf(DSecret.Identity.state),
                    Node.Leaf(DSecret.Identity.postalCode),
                    Node.Leaf(DSecret.Identity.country),
                    Node.Leaf(DSecret.Identity.company),
                    Node.Leaf(DSecret.Identity.email),
                    Node.Leaf(DSecret.Identity.phone),
                    Node.Leaf(DSecret.Identity.ssn),
                    Node.Leaf(DSecret.Identity.username),
                    Node.Leaf(DSecret.Identity.passportNumber),
                    Node.Leaf(DSecret.Identity.licenseNumber),
                ),
            ),
            Node.Group<DSecret, DSecret.SshKey>(
                lens = DSecret.sshKey,
                children = listOf(
                    Node.Leaf(DSecret.SshKey.privateKey),
                    Node.Leaf(DSecret.SshKey.publicKey),
                    Node.Leaf(DSecret.SshKey.fingerprint),
                    Node.Leaf(DSecret.SshKey.certificate),
                    Node.Leaf(
                        lens = DSecret.SshKey.bookmarks,
                        strategy = PickSshBookmarkStrategy(),
                    ),
                ),
            ),
            // GPG public, private, fingerprint, and metadata fields describe
            // one cryptographic object. Picking them independently can create
            // a tuple that never existed on any replica.
            Node.Leaf<DSecret, DSecret.GpgKey>(
                lens = DSecret.gpgKey,
            ),
            Node.Leaf(
                lens = DSecret.environment,
                strategy = PickEnvironmentStrategy(),
            ),
        ),
    )

    private sealed interface Node<Input : Any> {
        val lens: Lens<Input, *>

        class Group<Input : Any, Focus : Any>(
            override val lens: Lens<Input, out Focus?>,
            val children: List<Node<Focus>> = emptyList(),
        ) : Node<Input>

        class Leaf<Input : Any, Focus : Any>(
            override val lens: Lens<Input, out Focus?>,
            val strategy: PickStrategy<Focus> = PickModeStrategy(),
        ) : Node<Input>
    }

    private fun interface PickStrategy<T> {
        fun pick(list: List<T>): T
    }

    private class PickModeStrategy<T>(
        val orElse: (() -> T)? = null,
    ) : PickStrategy<T> {
        override fun pick(list: List<T>): T {
            val candidates = kotlin.run {
                val listSorted = list
                    .groupBy { it }
                    .values
                    .sortedByDescending { it.size }
                val first = listSorted[0]
                listSorted
                    .filter { it.size == first.size }
                    .map { it.first() }
            }
            val default = orElse?.invoke()
            return default
                ?.takeIf { it in candidates }
                ?: candidates.first()
        }
    }

    private class PickUriStrategy : PickStrategy<List<DSecret.Uri>> {
        override fun pick(
            list: List<List<DSecret.Uri>>,
        ): List<DSecret.Uri> = list
            .flatten()
            .mergeUriSignatures()
    }

    private class PickFieldStrategy : PickStrategy<List<DSecret.Field>> {
        override fun pick(
            list: List<List<DSecret.Field>>,
        ): List<DSecret.Field> = list
            .flatten()
            .distinct()
    }

    private class PickPasskeyStrategy : PickStrategy<List<DSecret.Login.Fido2Credentials>> {
        override fun pick(
            list: List<List<DSecret.Login.Fido2Credentials>>,
        ): List<DSecret.Login.Fido2Credentials> = list
            .flatten()
            .distinct()
    }

    // FIXME: We do not support merging attachments, so
    //  just invalidate the list of attachments.
    private class PickAttachmentStrategy : PickStrategy<List<DSecret.Attachment>> {
        override fun pick(
            list: List<List<DSecret.Attachment>>,
        ): List<DSecret.Attachment> = emptyList()
    }

    private class PickLinkStrategy : PickStrategy<List<DSecret.Link>> {
        override fun pick(
            list: List<List<DSecret.Link>>,
        ): List<DSecret.Link> = canonicalizeCipherLinkIds(
            list
                .flatten()
                .map(DSecret.Link::remoteCipherId),
        ).map(DSecret::Link)
    }

    private class PickSshBookmarkStrategy : PickStrategy<List<DSecret.SshKey.Bookmark>> {
        override fun pick(
            list: List<List<DSecret.SshKey.Bookmark>>,
        ): List<DSecret.SshKey.Bookmark> = list
            .flatten()
            .distinctBy { it.url.trim() }
    }

    private class PickTagStrategy : PickStrategy<List<String>> {
        override fun pick(
            list: List<List<String>>,
        ): List<String> = list
            .flatten()
            .distinct()
    }

    private class PickCardStrategy : PickStrategy<DSecret.Card> {
        override fun pick(list: List<DSecret.Card>): DSecret.Card = list.first()
    }

    private class PickEnvironmentStrategy : PickStrategy<EnvironmentPayload> {
        private val payloadStrategy = PickModeStrategy<EnvironmentPayload>()
        private val sourceStrategy = PickModeStrategy<EnvironmentValueSource>()

        override fun pick(list: List<EnvironmentPayload>): EnvironmentPayload {
            val definitions = list.map { payload ->
                // Rewriting a partially understood document would discard unknown keys.
                payload.editableDefinition()
                    ?.takeIf { EnvironmentResolver.validate(it).isEmpty() }
                    ?: return payloadStrategy.pick(list)
            }
            val variables = definitions
                .flatMap { it.variables }
                .groupBy(EnvironmentVariable::name)
                .map { (name, candidates) ->
                    // Missing variables do not vote; ties keep the first source encountered.
                    EnvironmentVariable(name, sourceStrategy.pick(candidates.map { it.source }))
                }
            val definition = EnvironmentDefinition(variables)
            val merged = if (EnvironmentResolver.fitsLimits(definition)) {
                try {
                    val document = EnvironmentFormat.encode(definition)
                    // Keep the original document when the merge does not change its definition.
                    list.firstOrNull { (it as? EnvironmentPayload.Decoded)?.definition == definition }
                        ?: EnvironmentPayload.Decoded(definition, document, lossless = true)
                } catch (_: IllegalArgumentException) {
                    null
                }
            } else {
                null
            }
            return merged ?: payloadStrategy.pick(list)
        }
    }

    override fun invoke(
        ciphers: List<DSecret>,
    ): DSecret = kotlin.run {
        if (ciphers.any { it.type == DSecret.Type.Environment || it.environment != null }) {
            // References take their account context from the resulting item.
            require(ciphers.all { it.accountId == ciphers.first().accountId }) {
                "Environments can only be merged within one account"
            }
        }
        val initialCipher = ciphers.first()
            .run {
                copy(
                    login = login ?: DSecret.Login(),
                    identity = identity ?: DSecret.Identity(),
                    card = card ?: DSecret.Card(),
                    sshKey = sshKey ?: DSecret.SshKey(),
                    gpgKey = gpgKey ?: DSecret.GpgKey(),
                )
            }
        mergeRules.merge(initialCipher, ciphers) as DSecret
    }

    private fun Node<out Any>.merge(
        source: Any,
        data: List<Any>,
    ): Any {
        return when (this) {
            is Node.Group<*, *> -> {
                val lensFixed = lens as Lens<Any, Any?>
                val lensData = data
                    .mapNotNull(lensFixed::getOrNull)
                // We can not merge empty list of sources, so
                // just return the original value.
                if (lensData.isEmpty()) return source

                val lensSource = lensFixed.getOrNull(source)
                // A downside of this approach is that we
                // can not create new objects. :'( If the
                // login is null, we will not create it.
                    ?: return source

                lensFixed.set(
                    source = source,
                    focus = children
                        .fold(lensSource) { s, child ->
                            child.merge(s, lensData)
                        },
                )
            }

            is Node.Leaf<*, *> -> {
                val lensFixed = lens as Lens<Any, Any?>
                val lensData = data
                    .mapNotNull(lensFixed::getOrNull)
                if (lensData.isEmpty()) {
                    // We do not have any children, so
                    // just return the source value.
                    source
                } else {
                    val strategy = strategy as PickStrategy<Any>
                    val focus = strategy.pick(lensData)
                    lensFixed.set(source, focus)
                }
            }
        }
    }
}

private data class UriIdentity(
    val uri: String,
    val match: DSecret.Uri.MatchType?,
)

private fun List<DSecret.Uri>.mergeUriSignatures(): List<DSecret.Uri> {
    val out = mutableListOf<DSecret.Uri>()
    forEach { uri ->
        val index = out.indexOfFirst { existing ->
            existing.identity == uri.identity
        }
        if (index < 0) {
            out += uri
        } else {
            out[index] = out[index].copy(
                signatures = (out[index].signatures + uri.signatures)
                    .distinctBy { signature -> signature.certFingerprintSha256 },
            )
        }
    }
    return out
}

private val DSecret.Uri.identity: UriIdentity
    get() = UriIdentity(
        uri = uri,
        match = match,
    )
