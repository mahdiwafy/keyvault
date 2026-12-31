package com.mahdiwafy.keyvault.apple.add

import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.core.collectOnMain
import com.mahdiwafy.keyvault.apple.core.filePickerResultOf
import com.mahdiwafy.keyvault.apple.core.headlessScreenId
import com.mahdiwafy.keyvault.apple.core.launchOnMainWhileActive
import com.mahdiwafy.keyvault.apple.core.newHeadlessStateFlowScope
import com.mahdiwafy.keyvault.apple.core.onFilePickerResult
import com.mahdiwafy.keyvault.apple.core.resultRouteOrNull
import com.mahdiwafy.keyvault.apple.core.sessionKoin
import com.mahdiwafy.keyvault.apple.core.toFilePickerRequest
import com.mahdiwafy.keyvault.apple.throttleLatest
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.model.GetPasswordResult
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.datedaypicker.DateDayPickerResult
import com.mahdiwafy.keyvault.feature.datedaypicker.DateDayPickerRoute
import com.mahdiwafy.keyvault.feature.datepicker.DatePickerResult
import com.mahdiwafy.keyvault.feature.datepicker.DatePickerRoute
import com.mahdiwafy.keyvault.feature.editor.model.EditorItem
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerIntent
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.feature.home.vault.add.AddRoute
import com.mahdiwafy.keyvault.feature.home.vault.add.addCipherStateProducer
import com.mahdiwafy.keyvault.feature.home.vault.add.vaultEditorDependencies
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.RouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.send.add.SendAddRoute
import com.mahdiwafy.keyvault.feature.send.add.sendAddStateProducer
import com.mahdiwafy.keyvault.feature.send.add.sendEditorDependencies
import com.mahdiwafy.keyvault.feature.timepicker.TimePickerResult
import com.mahdiwafy.keyvault.feature.timepicker.TimePickerRoute
import com.mahdiwafy.keyvault.platform.LeContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.core.scope.Scope
import kotlin.time.Clock
import kotlin.uuid.Uuid

/**
 * One observer and builder serve both the cipher and Send forms (the Send form is a strict subset).
 */
internal class AddItemController(
    private val ctx: CoreContext,
) {
    /**
     * The session's dialog interceptor (pickers and every other dialog route). `KeyVaultAddItemCore` late-binds it;
     * the default catches nothing, so only date / time pickers are handled.
     */
    var navigationInterceptorProvider: (Scope) -> ((NavigationIntent) -> Boolean)? =
        { _ -> null }

    private val ownerId = Uuid.random().toString()

    private val keyGenerator by lazy { AddKeyGeneratorController(ctx, dateTimeInterceptor) }

    fun observeKeyGenerator(
        sessionId: String,
        kind: AddItemKind,
        apply: (GetPasswordResult) -> Boolean,
        onChange: (AddKeyGeneratorSnapshot) -> Unit,
    ): KeyVaultCancellable = keyGenerator.observe(id = sessionId, kind = kind, apply = apply, onChange = onChange)

    fun invokeKeyGeneratorAction(sessionId: String, id: String) = keyGenerator.invoke(sessionId, id)
    fun setKeyGeneratorText(sessionId: String, key: String, text: String) = keyGenerator.setText(sessionId, key, text)
    fun setKeyGeneratorSwitch(sessionId: String, key: String, value: Boolean) =
        keyGenerator.setSwitch(sessionId, key, value)
    fun setKeyGeneratorCounter(sessionId: String, key: String, value: Int) =
        keyGenerator.setCounter(sessionId, key, value)
    fun useGeneratedKey(sessionId: String): Boolean = keyGenerator.use(sessionId)

    private var addFilePickerHandlers: MutableMap<String, (FilePickerResult?) -> Unit> = mutableMapOf()

    private var addFilePickerRequestCounter: Long = 0L

    private var onAddFilePickerRequest: ((AddFilePickerRequest) -> Unit)? = null

    private var editRequestCounter: Long = 0L

    /** Whole form args (edits, clones, generated keys) that can't be flattened for Swift, keyed by request id. */
    private val editCipherArgs: MutableMap<String, AddRoute.Args> = mutableMapOf()
    private val editSendArgs: MutableMap<String, SendAddRoute.Args> = mutableMapOf()

    private var onEditFormRequest: ((AddEditFormRequest) -> Unit)? = null

    private var datePickerRequestCounter: Long = 0L

    private val monthYearResultHandlers: MutableMap<String, RouteResultTransmitter<DatePickerResult>> = mutableMapOf()
    private val dateResultHandlers: MutableMap<String, RouteResultTransmitter<DateDayPickerResult>> = mutableMapOf()
    private val timeResultHandlers: MutableMap<String, RouteResultTransmitter<TimePickerResult>> = mutableMapOf()

    private var onAddDatePickerRequest: ((AddDatePickerRequest) -> Unit)? = null

    /**
     * Catches [DatePickerRoute] (a card's month / year), [DateDayPickerRoute] and [TimePickerRoute], stashes the
     * result transmitter and sends a native picker request to Swift.
     */
    private val dateTimeInterceptor: (NavigationIntent) -> Boolean = { intent ->
        val route = (intent as? NavigationIntent.NavigateToRoute)?.route
        val holder = route as? RouteResultReceiver<*>
        when (val inner = holder?.innerRoute) {
            is DatePickerRoute -> {
                @Suppress("UNCHECKED_CAST")
                val transmitter = holder.resultTransmitter as RouteResultTransmitter<DatePickerResult>
                ctx.scope.launch {
                    val requestId = "myp:${datePickerRequestCounter++}"
                    monthYearResultHandlers[requestId] = transmitter
                    val now = nowLocalDate()
                    onAddDatePickerRequest?.invoke(
                        AddDatePickerRequest(
                            requestId = requestId,
                            kind = AddDatePickerKind.MONTH_YEAR,
                            year = inner.args.year ?: now.year,
                            month = inner.args.month ?: now.monthNumber,
                            day = 1,
                            hour = 0,
                            minute = 0,
                            minYear = now.year - 32,
                            minMonth = 1,
                            minDay = 1,
                            maxYear = now.year + 64,
                            maxMonth = 12,
                            maxDay = 31,
                            hasRange = true,
                        ),
                    )
                }
                true
            }

            is DateDayPickerRoute -> {
                @Suppress("UNCHECKED_CAST")
                val transmitter = holder.resultTransmitter as RouteResultTransmitter<DateDayPickerResult>
                // The producer dispatches its navigation intents from the background
                // pipeline; the request maps + Swift sink are main-confined, so hop.
                ctx.scope.launch { presentDatePicker(inner.args, transmitter) }
                true
            }

            is TimePickerRoute -> {
                @Suppress("UNCHECKED_CAST")
                val transmitter = holder.resultTransmitter as RouteResultTransmitter<TimePickerResult>
                ctx.scope.launch { presentTimePicker(inner.args, transmitter) }
                true
            }

            else -> false
        }
    }

    /** Presents a day picker above a feature screen rather than an add form. */
    internal fun interceptDateTimePicker(intent: NavigationIntent): Boolean {
        val (route, transmitter) = intent.resultRouteOrNull<DateDayPickerRoute, DateDayPickerResult>()
            ?: return false
        ctx.scope.launch { presentDatePicker(route.args, transmitter, presentsInAddForm = false) }
        return true
    }

    /**
     * Closes the form when it pops its own [screenId], then tries [dateTimeInterceptor], then the dialog
     * interceptor from [navigationInterceptorProvider]; anything else is dropped.
     */
    private fun CoroutineScope.addInterceptor(
        sessionKoin: Scope,
        screenId: String,
        onClose: () -> Unit,
    ): (NavigationIntent) -> Boolean {
        val dialogInterceptor = navigationInterceptorProvider(sessionKoin)
        return { intent ->
            if (intent.closesAddForm(screenId)) {
                launchOnMainWhileActive(ctx.scope, onClose)
                true
            } else {
                dateTimeInterceptor(intent) || (dialogInterceptor?.invoke(intent) ?: false)
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAddCipher(
        type: String,
        name: String? = null,
        username: String? = null,
        password: String? = null,
        onClose: () -> Unit = {},
        publish: (AddItemFormSnapshot, AddFormActions) -> Unit,
    ): KeyVaultCancellable {
        val cipherType = when (type) {
            "SecureNote" -> DSecret.Type.SecureNote
            "Card" -> DSecret.Type.Card
            "Identity" -> DSecret.Type.Identity
            "BankAccount" -> DSecret.Type.BankAccount
            "DriversLicense" -> DSecret.Type.DriversLicense
            "Passport" -> DSecret.Type.Passport
            "SshKey" -> DSecret.Type.SshKey
            "GpgKey" -> DSecret.Type.GpgKey
            else -> DSecret.Type.Login
        }
        return observeCipherForm(
            args = AddRoute.Args(
                type = cipherType,
                name = name,
                username = username,
                password = password,
            ),
            publish = publish,
            onClose = onClose,
        )
    }

    fun observeEditCipher(
        requestId: String,
        onClose: () -> Unit = {},
        publish: (AddItemFormSnapshot, AddFormActions) -> Unit,
    ): KeyVaultCancellable {
        val args = editCipherArgs[requestId]
            ?: return unavailableEditForm(publish)
        return observeCipherForm(args = args, publish = publish, onClose = onClose)
    }

    private fun unavailableEditForm(
        publish: (AddItemFormSnapshot, AddFormActions) -> Unit,
    ): KeyVaultCancellable {
        // An expired edit request must never turn into a new, saveable item.
        publish(AddItemFormSnapshot.empty, AddFormActions())
        return KeyVaultCancellable {}
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeCipherForm(
        args: AddRoute.Args,
        publish: (AddItemFormSnapshot, AddFormActions) -> Unit,
        onClose: () -> Unit,
    ): KeyVaultCancellable {
        val leContext = ctx.koin.get<LeContext>()
        val screenId = headlessScreenId("cipher_add", ownerId)
        return ctx.launchSessionObserver(onLocked = onClose) { state ->
            val producerScope = this
            val interceptor = addInterceptor(state.sessionKoin, screenId, onClose)
            val producerFlow = ctx.koin
                .newHeadlessStateFlowScope("cipher_add", producerScope, interceptor, instanceId = ownerId)
                .addCipherStateProducer(args, state.sessionKoin.vaultEditorDependencies())
            val iconCatalog = createAddIconCatalog(leContext)
            observeAddForm(
                producerFlow = producerFlow.map { loadable ->
                    val s = loadable.getOrNull() ?: return@map null
                    AddFormModel(
                        title = s.title,
                        filePickerIntentFlow = s.sideEffects.filePickerIntentFlow,
                        actions = s.actions,
                        items = s.items,
                        ownership = s.ownership.ui.takeIf { s.items.isNotEmpty() },
                        favorite = s.favourite.takeIf { s.items.isNotEmpty() },
                        buildIconPicker = { handlers ->
                            s.iconPicker?.let { iconCatalog.snapshot(it, handlers) }
                        },
                        merge = s.merge,
                        editor = s.editor,
                        onClose = onClose,
                        onSave = s.onSave,
                        fileDrag = s.fileDrag,
                    )
                },
                leContext = leContext,
                publish = publish,
            )
        }
    }

    fun observeAddSend(
        type: String,
        onClose: () -> Unit = {},
        publish: (AddItemFormSnapshot, AddFormActions) -> Unit,
    ): KeyVaultCancellable {
        val sendType = when (type) {
            "File" -> DSend.Type.File
            else -> DSend.Type.Text
        }
        return observeSendForm(
            args = SendAddRoute.Args(type = sendType),
            publish = publish,
            onClose = onClose,
        )
    }

    fun observeEditSend(
        requestId: String,
        onClose: () -> Unit = {},
        publish: (AddItemFormSnapshot, AddFormActions) -> Unit,
    ): KeyVaultCancellable {
        val args = editSendArgs[requestId]
            ?: return unavailableEditForm(publish)
        return observeSendForm(args = args, publish = publish, onClose = onClose)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeSendForm(
        args: SendAddRoute.Args,
        publish: (AddItemFormSnapshot, AddFormActions) -> Unit,
        onClose: () -> Unit,
    ): KeyVaultCancellable {
        val leContext = ctx.koin.get<LeContext>()
        val screenId = headlessScreenId("send_add", ownerId)
        return ctx.launchSessionObserver(onLocked = onClose) { state ->
            val producerScope = this
            val interceptor = addInterceptor(state.sessionKoin, screenId, onClose)
            val producerFlow = ctx.koin
                .newHeadlessStateFlowScope("send_add", producerScope, interceptor, instanceId = ownerId)
                .sendAddStateProducer(args, state.sessionKoin.sendEditorDependencies())
            observeAddForm(
                producerFlow = producerFlow.map { loadable ->
                    val s = loadable.getOrNull() ?: return@map null
                    AddFormModel(
                        title = s.title,
                        filePickerIntentFlow = s.sideEffects.filePickerIntentFlow,
                        actions = s.actions,
                        items = s.items,
                        ownership = s.ownership.ui,
                        editor = s.editor,
                        onClose = onClose,
                        onSave = s.onSave,
                    )
                },
                leContext = leContext,
                publish = publish,
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun observeAddForm(
        producerFlow: Flow<AddFormModel?>,
        leContext: LeContext,
        publish: (AddItemFormSnapshot, AddFormActions) -> Unit,
    ) = coroutineScope {
        val latest = MutableStateFlow<AddFormModel?>(null)
        launch {
            producerFlow.collect { latest.value = it }
        }
        launch {
            collectFilePickerIntents(latest)
        }
        latest.filterNotNull()
            .flatMapLatest { model ->
                val flows: List<Flow<Any?>> = model.items.mapNotNull { item ->
                    (item as? EditorItem.HasState<*>)?.state
                }
                if (flows.isEmpty()) {
                    flowOf(model)
                } else {
                    combine(flows) { model }
                }
            }
            .throttleLatest()
            .map { model -> AddFormSnapshotBuilder(model, leContext).build() }
            .collectOnMain { (snapshot, actions) -> publish(snapshot, actions) }
    }

    // The producer builds one stable EventFlow for its lifetime, so a single
    // subscription off the first emitted model captures every intent.
    private suspend fun collectFilePickerIntents(models: Flow<AddFormModel?>) {
        val model = models.filterNotNull().first()
        model.filePickerIntentFlow.collect { intent ->
            ctx.publishOnMain {
                handleFilePickerIntent(intent)
            }
        }
    }

    fun handleFilePickerIntent(intent: FilePickerIntent<*>) {
        val requestId = "fp:${addFilePickerRequestCounter++}"
        addFilePickerHandlers[requestId] = intent.onFilePickerResult
        onAddFilePickerRequest?.invoke(intent.toFilePickerRequest(requestId, ::AddFilePickerRequest))
    }

    private fun presentDatePicker(
        args: DateDayPickerRoute.Args,
        transmitter: RouteResultTransmitter<DateDayPickerResult>,
        presentsInAddForm: Boolean = true,
    ) {
        val requestId = "dp:${datePickerRequestCounter++}"
        dateResultHandlers[requestId] = transmitter
        val now = nowLocalDate()
        val initial = args.initialDate ?: now
        val range = args.selectableDates
        onAddDatePickerRequest?.invoke(
            AddDatePickerRequest(
                requestId = requestId,
                kind = AddDatePickerKind.DATE,
                presentsInAddForm = presentsInAddForm,
                year = initial.year,
                month = initial.monthNumber,
                day = initial.dayOfMonth,
                hour = 0,
                minute = 0,
                minYear = range?.start?.year ?: 0,
                minMonth = range?.start?.monthNumber ?: 0,
                minDay = range?.start?.dayOfMonth ?: 0,
                maxYear = range?.endInclusive?.year ?: 0,
                maxMonth = range?.endInclusive?.monthNumber ?: 0,
                maxDay = range?.endInclusive?.dayOfMonth ?: 0,
                hasRange = range != null,
            ),
        )
    }

    private fun presentTimePicker(
        args: TimePickerRoute.Args,
        transmitter: RouteResultTransmitter<TimePickerResult>,
    ) {
        val requestId = "tp:${datePickerRequestCounter++}"
        timeResultHandlers[requestId] = transmitter
        val initial = args.initialTime ?: LocalTime(0, 0)
        onAddDatePickerRequest?.invoke(
            AddDatePickerRequest(
                requestId = requestId,
                kind = AddDatePickerKind.TIME,
                year = 0,
                month = 0,
                day = 0,
                hour = initial.hour,
                minute = initial.minute,
                minYear = 0,
                minMonth = 0,
                minDay = 0,
                maxYear = 0,
                maxMonth = 0,
                maxDay = 0,
                hasRange = false,
            ),
        )
    }

    private fun resetAddHandlers() {
        keyGenerator.close()
        addFilePickerHandlers.clear()
        monthYearResultHandlers.clear()
        dateResultHandlers.clear()
        timeResultHandlers.clear()
        editCipherArgs.clear()
        editSendArgs.clear()
    }

    fun setAddFilePickerRequestHandler(handler: ((AddFilePickerRequest) -> Unit)?) {
        onAddFilePickerRequest = handler
    }

    fun setEditFormRequestHandler(handler: ((AddEditFormRequest) -> Unit)?) {
        onEditFormRequest = handler
    }

    fun stashEditCipher(args: AddRoute.Args) {
        val requestId = "edit:${editRequestCounter++}"
        editCipherArgs[requestId] = args
        onEditFormRequest?.invoke(AddEditFormRequest(requestId = requestId, isSend = false))
    }

    fun stashEditSend(args: SendAddRoute.Args) {
        val requestId = "edit:${editRequestCounter++}"
        editSendArgs[requestId] = args
        onEditFormRequest?.invoke(AddEditFormRequest(requestId = requestId, isSend = true))
    }

    /** Copies immutable route arguments into the presentation that owns the producer. */
    fun copyEditRequest(requestId: String, destination: AddItemController) {
        editCipherArgs[requestId]?.let { destination.editCipherArgs[requestId] = it }
        editSendArgs[requestId]?.let { destination.editSendArgs[requestId] = it }
    }

    /** A closed form controller presents no more pickers: its Swift sinks are gone. */
    fun close() {
        resetAddHandlers()
        onAddFilePickerRequest = null
        onAddDatePickerRequest = null
    }

    fun clearEditForm(requestId: String) {
        editCipherArgs.remove(requestId)
        editSendArgs.remove(requestId)
    }

    fun resolveAddFilePicker(requestId: String, uri: String, name: String?, size: Long, accessToken: String? = null) {
        val handler = addFilePickerHandlers.remove(requestId) ?: return
        handler(filePickerResultOf(uri, name, size, accessToken))
    }

    fun cancelAddFilePicker(requestId: String) {
        val handler = addFilePickerHandlers.remove(requestId) ?: return
        handler(null)
    }

    fun setAddDatePickerRequestHandler(handler: ((AddDatePickerRequest) -> Unit)?) {
        onAddDatePickerRequest = handler
    }

    /**
     * Date requests read [year] / [month] / [day]; time requests read [hour] / [minute]. The producer keeps the
     * other half: a picked date keeps the field's time, and vice versa.
     */
    fun resolveAddDatePicker(requestId: String, year: Int, month: Int, day: Int, hour: Int, minute: Int) {
        monthYearResultHandlers.remove(requestId)?.let { transmitter ->
            transmitter(DatePickerResult.Confirm(month = Month.entries[month - 1], year = year))
            return
        }
        dateResultHandlers.remove(requestId)?.let { transmitter ->
            transmitter(DateDayPickerResult.Confirm(localDate = LocalDate(year, month, day)))
            return
        }
        timeResultHandlers.remove(requestId)?.let { transmitter ->
            transmitter(TimePickerResult.Confirm(localTime = LocalTime(hour, minute)))
        }
    }

    fun cancelAddDatePicker(requestId: String) {
        monthYearResultHandlers.remove(requestId)?.invoke(DatePickerResult.Deny)
        dateResultHandlers.remove(requestId)?.invoke(DateDayPickerResult.Deny)
        timeResultHandlers.remove(requestId)?.invoke(TimePickerResult.Deny)
    }

    private fun nowLocalDate(): LocalDate =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
}

/** A key item's generator target: what to generate, and how a result lands in the form. */
internal class AddKeyTarget(
    val kind: AddItemKind,
    val apply: (GetPasswordResult) -> Boolean,
)

/** One add form's callbacks, published atomically with the snapshot they were built for. */
internal class AddFormActions(
    val editor: com.mahdiwafy.keyvault.feature.editor.EditorState? = null,
    val requestExit: (() -> Unit)? = null,
    val fields: Map<String, (String) -> Unit> = emptyMap(),
    val textRevisions: Map<String, Int> = emptyMap(),
    val setText: Map<String, (String) -> Unit> = emptyMap(),
    val switches: Map<String, (Boolean) -> Unit> = emptyMap(),
    val actions: Map<String, () -> Unit> = emptyMap(),
    val totpScan: Map<String, (String) -> Unit> = emptyMap(),
    val formFileDrop: ((FilePickerResult) -> Unit)? = null,
    val itemFileDrop: Map<String, (FilePickerResult) -> Unit> = emptyMap(),
    val keyTargets: Map<String, AddKeyTarget> = emptyMap(),
    val save: (() -> Unit)? = null,
    val ownership: (() -> Unit)? = null,
)
