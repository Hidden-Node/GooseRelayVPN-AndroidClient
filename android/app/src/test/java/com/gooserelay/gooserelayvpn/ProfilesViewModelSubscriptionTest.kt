package com.gooserelay.gooserelayvpn

import com.google.common.truth.Truth.assertThat
import com.gooserelay.gooserelayvpn.R
import com.gooserelay.gooserelayvpn.data.local.ProfileDao
import com.gooserelay.gooserelayvpn.data.local.ProfileEntity
import com.gooserelay.gooserelayvpn.data.local.SubscriptionDao
import com.gooserelay.gooserelayvpn.data.local.SubscriptionEntity
import com.gooserelay.gooserelayvpn.data.repository.ProfileRepository
import com.gooserelay.gooserelayvpn.data.repository.SubscriptionRepository
import com.gooserelay.gooserelayvpn.ui.profiles.ProfilesViewModel
import com.gooserelay.gooserelayvpn.ui.profiles.SubscriptionRefreshEvent
import com.gooserelay.gooserelayvpn.ui.profiles.UpdateMessage
import com.gooserelay.gooserelayvpn.util.SubscriptionError
import com.gooserelay.gooserelayvpn.util.SubscriptionFetchException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfilesViewModelSubscriptionTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class NoopProfileDao : ProfileDao {
        override fun getAllProfiles(): Flow<List<ProfileEntity>> = emptyFlow()
        override suspend fun getProfileById(id: Long): ProfileEntity? = null
        override fun getProfileByIdFlow(id: Long): Flow<ProfileEntity?> = emptyFlow()
        override suspend fun getSelectedProfile(): ProfileEntity? = null
        override fun getSelectedProfileFlow(): Flow<ProfileEntity?> = emptyFlow()
        override suspend fun getNewestProfile(): ProfileEntity? = null
        override suspend fun insertProfile(profile: ProfileEntity): Long = 0L
        override suspend fun updateProfile(profile: ProfileEntity) {}
        override suspend fun deleteProfile(profile: ProfileEntity) {}
        override suspend fun deselectAll() {}
        override suspend fun selectProfile(id: Long) {}
        override suspend fun countProfiles(): Int = 0
        override suspend fun countSubscriptions(subId: Long): Int = 0
        override suspend fun deleteProfilesBySubscription(subId: Long) {}
        override suspend fun deleteSubscriptionRow(subId: Long) {}
        override suspend fun setSelectedProfile(id: Long) {}
    }

    private class FakeSubscriptionDao(
        private val initialSubs: List<SubscriptionEntity> = emptyList()
    ) : SubscriptionDao {
        override fun getAllSubscriptions(): Flow<List<SubscriptionEntity>> = flowOf(initialSubs)
        override suspend fun getSubscriptionById(id: Long): SubscriptionEntity? =
            initialSubs.find { it.id == id }
        override suspend fun getSubscriptionByUrl(url: String): SubscriptionEntity? =
            initialSubs.find { it.url == url }
        override suspend fun insertSubscription(sub: SubscriptionEntity): Long = 0L
        override suspend fun updateSubscription(sub: SubscriptionEntity) {}
    }

    private class FakeSubscriptionRepository(
        initialSubs: List<SubscriptionEntity> = emptyList(),
        var onAdd: suspend (name: String, url: String) -> AddResult = { _, _ ->
            AddResult(created = true, profilesApplied = 1)
        },
        var onRefresh: suspend (id: Long) -> Int = { 1 }
    ) : SubscriptionRepository(FakeSubscriptionDao(initialSubs), NoopProfileDao()) {
        override suspend fun add(name: String, url: String): AddResult = onAdd(name, url)
        override suspend fun refresh(id: Long): Int = onRefresh(id)
    }

    private fun createViewModel(repo: FakeSubscriptionRepository): ProfilesViewModel =
        ProfilesViewModel(ProfileRepository(NoopProfileDao()), repo)

    @Test
    fun `refreshSubscription success emits count and session and clears isUpdating`() = runTest {
        val repo = FakeSubscriptionRepository(onRefresh = { 4 })
        val viewModel = createViewModel(repo)
        val events = mutableListOf<SubscriptionRefreshEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.refreshEvents.collect { events.add(it) }
        }

        viewModel.refreshSubscription(id = 7L, session = 3)
        advanceUntilIdle()

        assertThat(events).containsExactly(
            SubscriptionRefreshEvent(count = 4, errorRes = null, session = 3)
        )
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `refreshSubscription fetch error emits mapped errorRes and clears isUpdating`() = runTest {
        val repo = FakeSubscriptionRepository(onRefresh = {
            throw SubscriptionFetchException(SubscriptionError.EMPTY_FEED, "empty")
        })
        val viewModel = createViewModel(repo)
        val events = mutableListOf<SubscriptionRefreshEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.refreshEvents.collect { events.add(it) }
        }

        viewModel.refreshSubscription(id = 1L, session = 2)
        advanceUntilIdle()

        assertThat(events).containsExactly(
            SubscriptionRefreshEvent(
                count = null,
                errorRes = R.string.subscriptions_error_empty,
                session = 2
            )
        )
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `refreshSubscription cancellation rethrows without emitting event and clears isUpdating`() = runTest {
        val repo = FakeSubscriptionRepository(onRefresh = {
            throw CancellationException("cancel")
        })
        val viewModel = createViewModel(repo)
        val events = mutableListOf<SubscriptionRefreshEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.refreshEvents.collect { events.add(it) }
        }

        viewModel.refreshSubscription(id = 1L, session = 5)
        advanceUntilIdle()

        assertThat(events).isEmpty()
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `refreshSubscription is ignored while another update is running`() = runTest {
        val gate = CompletableDeferred<Int>()
        val calls = mutableListOf<Long>()
        val repo = FakeSubscriptionRepository(onRefresh = { id ->
            calls.add(id)
            gate.await()
        })
        val viewModel = createViewModel(repo)
        val events = mutableListOf<SubscriptionRefreshEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.refreshEvents.collect { events.add(it) }
        }

        viewModel.refreshSubscription(id = 1L, session = 1)
        assertThat(viewModel.isUpdating.value).isTrue()
        viewModel.refreshSubscription(id = 2L, session = 2)

        gate.complete(3)
        advanceUntilIdle()

        assertThat(calls).containsExactly(1L)
        assertThat(events).containsExactly(
            SubscriptionRefreshEvent(count = 3, errorRes = null, session = 1)
        )
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `submitSubscription created emits SubscriptionAdded and hides dialog`() = runTest {
        var capturedName: String? = null
        var capturedUrl: String? = null
        val repo = FakeSubscriptionRepository(onAdd = { name, url ->
            capturedName = name
            capturedUrl = url
            SubscriptionRepository.AddResult(created = true, profilesApplied = 2)
        })
        val viewModel = createViewModel(repo)
        viewModel.openAddSubscriptionDialog(initialUrl = "https://example.com/sub")

        viewModel.submitSubscription(defaultName = "Default Sub")
        advanceUntilIdle()

        assertThat(capturedName).isEqualTo("Default Sub")
        assertThat(capturedUrl).isEqualTo("https://example.com/sub")
        assertThat(viewModel.addSubscription.value.visible).isFalse()
        assertThat(viewModel.addSubscription.value.submitting).isFalse()
        assertThat(viewModel.updateMessage.value).isEqualTo(UpdateMessage.SubscriptionAdded)
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `submitSubscription existing url emits SubscriptionUpdated with count`() = runTest {
        val repo = FakeSubscriptionRepository(onAdd = { _, _ ->
            SubscriptionRepository.AddResult(created = false, profilesApplied = 5)
        })
        val viewModel = createViewModel(repo)
        viewModel.openAddSubscriptionDialog(initialUrl = "https://example.com/existing")
        viewModel.onSubscriptionNameChange("My Feed")

        viewModel.submitSubscription(defaultName = "Default Sub")
        advanceUntilIdle()

        assertThat(viewModel.addSubscription.value.visible).isFalse()
        assertThat(viewModel.addSubscription.value.submitting).isFalse()
        assertThat(viewModel.updateMessage.value).isEqualTo(UpdateMessage.SubscriptionUpdated(5))
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `submitSubscription error while visible sets errorRes without updateMessage`() = runTest {
        val repo = FakeSubscriptionRepository(onAdd = { _, _ ->
            throw SubscriptionFetchException(SubscriptionError.HTTP_ERROR, "500")
        })
        val viewModel = createViewModel(repo)
        viewModel.openAddSubscriptionDialog(initialUrl = "https://example.com/bad")

        viewModel.submitSubscription(defaultName = "Default Sub")
        advanceUntilIdle()

        assertThat(viewModel.addSubscription.value.visible).isTrue()
        assertThat(viewModel.addSubscription.value.errorRes)
            .isEqualTo(R.string.subscriptions_error_http)
        assertThat(viewModel.addSubscription.value.submitting).isFalse()
        assertThat(viewModel.updateMessage.value).isNull()
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `submitSubscription error after dismissed emits UpdateMessage Error`() = runTest {
        val gate = CompletableDeferred<SubscriptionRepository.AddResult>()
        val repo = FakeSubscriptionRepository(onAdd = { _, _ -> gate.await() })
        val viewModel = createViewModel(repo)
        viewModel.openAddSubscriptionDialog(initialUrl = "https://example.com/slow")

        viewModel.submitSubscription(defaultName = "Default Sub")
        viewModel.dismissAddSubscriptionDialog()
        gate.completeExceptionally(
            SubscriptionFetchException(SubscriptionError.TOO_LARGE, "too large")
        )
        advanceUntilIdle()

        assertThat(viewModel.addSubscription.value.visible).isFalse()
        assertThat(viewModel.addSubscription.value.submitting).isFalse()
        assertThat(viewModel.updateMessage.value)
            .isEqualTo(UpdateMessage.Error(R.string.subscriptions_error_too_large))
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `submitSubscription cancellation clears submitting and isUpdating without emitting feedback`() = runTest {
        val repo = FakeSubscriptionRepository(onAdd = { _, _ ->
            throw CancellationException("cancel")
        })
        val viewModel = createViewModel(repo)
        viewModel.openAddSubscriptionDialog(initialUrl = "https://example.com/cancel")

        viewModel.submitSubscription(defaultName = "Default Sub")
        advanceUntilIdle()

        assertThat(viewModel.addSubscription.value.submitting).isFalse()
        assertThat(viewModel.addSubscription.value.errorRes).isNull()
        assertThat(viewModel.updateMessage.value).isNull()
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `refreshAllSubscriptions counts only positive results and ignores individual feed failures`() = runTest {
        val subs = listOf(
            SubscriptionEntity(id = 1L, name = "A", url = "https://example.com/a", lastUpdated = 0L),
            SubscriptionEntity(id = 2L, name = "B", url = "https://example.com/b", lastUpdated = 0L),
            SubscriptionEntity(id = 3L, name = "C", url = "https://example.com/c", lastUpdated = 0L)
        )
        val repo = FakeSubscriptionRepository(
            initialSubs = subs,
            onRefresh = { id ->
                when (id) {
                    1L -> 3
                    2L -> 0
                    else -> throw SubscriptionFetchException(SubscriptionError.NETWORK, "offline")
                }
            }
        )
        val viewModel = createViewModel(repo)
        backgroundScope.launch { viewModel.subscriptions.collect {} }
        advanceUntilIdle()

        viewModel.refreshAllSubscriptions()
        advanceUntilIdle()

        assertThat(viewModel.updateMessage.value)
            .isEqualTo(UpdateMessage.SubscriptionSyncSummary(successes = 1, total = 3))
        assertThat(viewModel.isUpdating.value).isFalse()
    }

    @Test
    fun `refreshAllSubscriptions cancellation stops without emitting summary and clears isUpdating`() = runTest {
        val subs = listOf(
            SubscriptionEntity(id = 1L, name = "A", url = "https://example.com/a", lastUpdated = 0L),
            SubscriptionEntity(id = 2L, name = "B", url = "https://example.com/b", lastUpdated = 0L)
        )
        val refreshedIds = mutableListOf<Long>()
        val repo = FakeSubscriptionRepository(
            initialSubs = subs,
            onRefresh = { id ->
                refreshedIds.add(id)
                throw CancellationException("cancel")
            }
        )
        val viewModel = createViewModel(repo)
        backgroundScope.launch { viewModel.subscriptions.collect {} }
        advanceUntilIdle()

        viewModel.refreshAllSubscriptions()
        advanceUntilIdle()

        assertThat(refreshedIds).containsExactly(1L)
        assertThat(viewModel.updateMessage.value).isNull()
        assertThat(viewModel.isUpdating.value).isFalse()
    }
}
