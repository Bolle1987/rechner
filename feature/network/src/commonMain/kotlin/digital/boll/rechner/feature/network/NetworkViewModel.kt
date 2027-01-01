/*
 * Rechner
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner.feature.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.remote.PublicIpService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.job
import kotlinx.coroutines.launch

internal sealed interface PublicIpEvent {
  val isIpv6: Boolean

  data class Found(override val isIpv6: Boolean, val address: String) : PublicIpEvent

  /** The dual-stack endpoint returned an IPv4 address for the IPv6 request. */
  data class NoIpv6(val ipv4: String) : PublicIpEvent {
    override val isIpv6 = true
  }

  data class Failed(override val isIpv6: Boolean) : PublicIpEvent
}

internal data class PublicIpIssues(
  val ipv4: Boolean = false,
  val ipv6: Boolean = false,
  val fallback: String? = null,
) {
  fun clear(isIpv6: Boolean) =
    if (isIpv6) copy(ipv6 = false, fallback = null) else copy(ipv4 = false)

  fun receive(event: PublicIpEvent) =
    when (event) {
      is PublicIpEvent.Found -> clear(event.isIpv6)
      is PublicIpEvent.NoIpv6 -> copy(ipv6 = false, fallback = event.ipv4)
      is PublicIpEvent.Failed -> if (event.isIpv6) copy(ipv6 = true, fallback = null) else copy(ipv4 = true)
    }
}

internal class PublicIpRequests {
  private val current = mutableMapOf<Boolean, Job>()

  fun start(isIpv6: Boolean, job: Job) {
    current.put(isIpv6, job)?.cancel()
  }

  fun discard(isIpv6: Boolean) {
    current.remove(isIpv6)?.cancel()
  }

  fun accepts(isIpv6: Boolean, job: Job) = current[isIpv6] === job
}

internal class NetworkViewModel(
  private val publicIpService: PublicIpService,
  private val userPrefsRepository: UserPreferencesRepository,
) : ViewModel() {
  val formatterSymbols: StateFlow<FormatterSymbols?> =
    userPrefsRepository.formattingPrefs
      .map<_, FormatterSymbols?> { it.formatterSymbols }
      .stateIn(viewModelScope, null)

  val choiceSheet: StateFlow<Boolean?> =
    userPrefsRepository.settingsLookPrefs
      .map<_, Boolean?> { it.choiceSheet }
      .stateIn(viewModelScope, null)

  private val _loading = MutableStateFlow(false)
  val loading: StateFlow<Boolean> = _loading.asStateFlow()

  private val _issues = MutableStateFlow(PublicIpIssues())
  val issues = _issues.asStateFlow()

  private val requests = PublicIpRequests()

  fun editAddress(isIpv6: Boolean) {
    requests.discard(isIpv6)
    _issues.value = _issues.value.clear(isIpv6)
  }

  private val _events = Channel<Pair<Job, PublicIpEvent.Found>>(Channel.BUFFERED)
  val events: Flow<PublicIpEvent.Found> =
    _events.receiveAsFlow().mapNotNull { (job, event) ->
      event.takeIf { requests.accepts(it.isIpv6, job) }
    }

  val consentGiven: StateFlow<Boolean?> =
    userPrefsRepository.generalPrefs
      .map<_, Boolean?> { it.publicIpConsent }
      .stateIn(viewModelScope, null)

  fun giveConsent() {
    viewModelScope.launch { userPrefsRepository.updatePublicIpConsent(true) }
  }

  fun fetchPublicIp(isIpv6: Boolean) {
    if (_loading.value) return
    viewModelScope.launch {
      val job = coroutineContext.job
      requests.start(isIpv6, job)
      _issues.value = _issues.value.clear(isIpv6)
      _loading.value = true
      val event =
        try {
          val address = publicIpService.publicIp(isIpv6)
          when {
            address.isEmpty() -> PublicIpEvent.Failed(isIpv6)
            isIpv6 && ':' !in address -> PublicIpEvent.NoIpv6(address)
            else -> PublicIpEvent.Found(isIpv6, address)
          }
        } catch (e: TimeoutCancellationException) {
          PublicIpEvent.Failed(isIpv6)
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          PublicIpEvent.Failed(isIpv6)
        } finally {
          _loading.value = false
        }
      if (!requests.accepts(isIpv6, job)) return@launch
      _issues.value = _issues.value.receive(event)
      if (event is PublicIpEvent.Found) _events.send(job to event)
    }
  }
}
