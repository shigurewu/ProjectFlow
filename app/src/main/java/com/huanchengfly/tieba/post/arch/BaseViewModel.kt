package com.huanchengfly.tieba.post.arch

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onSubscription
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

interface PartialChangeProducer<Intent : UiIntent, PC : PartialChange<State>, State : UiState> {
    fun toPartialChangeFlow(intentFlow: Flow<Intent>): Flow<PC>
}

@Stable
abstract class BaseViewModel<
        Intent : UiIntent,
        PC : PartialChange<State>,
        State : UiState,
        Event : UiEvent
        > :
    ViewModel() {

    var initialized = false

    private val _internalUiEventFlow: MutableSharedFlow<UiEvent> = MutableSharedFlow()

    val uiEventFlow: Flow<UiEvent> = _internalUiEventFlow

    private val intents = PageIntents<Intent>()

    private val initialState: State by lazy { createInitialState() }

    private val partialChangeProducer: PartialChangeProducer<Intent, PC, State> by lazy { createPartialChangeProducer() }

    protected abstract fun createInitialState(): State
    protected abstract fun createPartialChangeProducer(): PartialChangeProducer<Intent, PC, State>

    val uiState = partialChangeProducer.toPartialChangeFlow(intents.flow)
        .onEach {
            val event = dispatchEvent(it)
            if (event != null) {
                _internalUiEventFlow.emit(event)
            }
        }
        .scan(initialState) { oldState, partialChange ->
            partialChange.reduce(oldState)
        }
        .distinctUntilChanged()
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialState)

    protected open fun dispatchEvent(partialChange: PC): UiEvent? = null

    fun send(intent: Intent) {
        viewModelScope.launch { intents.send(intent) }
    }

    fun initialize(initial: List<Intent>) {
        if (initialized || initial.isEmpty()) return
        initialized = true
        if (!intents.initialize(initial)) initial.forEach(::send)
    }
}

// A producer may merge several independently subscribed intent filters. Only
// declarative first loads are delivered to late filters. Never replay user actions.
internal class PageIntents<I> {
    private val initial = CompletableDeferred<List<I>>()
    private val events = MutableSharedFlow<I>()
    val flow: Flow<I> = events.onSubscription {
        initial.await().forEach { emit(it) }
    }

    fun initialize(values: List<I>) = initial.complete(values.toList())

    suspend fun send(value: I) {
        initial.complete(emptyList())
        events.subscriptionCount.first { it > 0 }
        events.emit(value)
    }
}
