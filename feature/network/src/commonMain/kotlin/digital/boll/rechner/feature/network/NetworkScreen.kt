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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.remote.PublicIpServiceImpl
import digital.boll.rechner.core.ui.DrawerButton
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.FilterChip
import digital.boll.rechner.core.ui.HeaderTitle
import digital.boll.rechner.core.ui.LocalChoiceSheet
import digital.boll.rechner.core.ui.ScaffoldWithTopBar
import digital.boll.rechner.core.ui.ToolTabDivider
import digital.boll.rechner.core.ui.textfield.formatExpression
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.network_6to4
import rechner.core.common.generated.resources.network_address_type
import rechner.core.common.generated.resources.network_binary
import rechner.core.common.generated.resources.network_binary_legend
import rechner.core.common.generated.resources.network_broadcast
import rechner.core.common.generated.resources.network_broadcast_none
import rechner.core.common.generated.resources.network_class
import rechner.core.common.generated.resources.network_class_type
import rechner.core.common.generated.resources.network_compatible
import rechner.core.common.generated.resources.network_eui64_prefix
import rechner.core.common.generated.resources.network_first_host
import rechner.core.common.generated.resources.network_full_address
import rechner.core.common.generated.resources.network_host_route
import rechner.core.common.generated.resources.network_interface_id
import rechner.core.common.generated.resources.network_invalid_ipv4
import rechner.core.common.generated.resources.network_invalid_ipv6
import rechner.core.common.generated.resources.network_invalid_mac
import rechner.core.common.generated.resources.network_invalid_prefix
import rechner.core.common.generated.resources.network_ip_address
import rechner.core.common.generated.resources.network_ipv4_address
import rechner.core.common.generated.resources.network_ipv6_address
import rechner.core.common.generated.resources.network_last_host
import rechner.core.common.generated.resources.network_long_form
import rechner.core.common.generated.resources.network_mac_address
import rechner.core.common.generated.resources.network_mapped
import rechner.core.common.generated.resources.network_mapping
import rechner.core.common.generated.resources.network_network
import rechner.core.common.generated.resources.network_network_address
import rechner.core.common.generated.resources.network_network_prefix
import rechner.core.common.generated.resources.network_no_ipv6
import rechner.core.common.generated.resources.network_public_ip_error
import rechner.core.common.generated.resources.network_scope
import rechner.core.common.generated.resources.network_scope_host
import rechner.core.common.generated.resources.network_scope_internet
import rechner.core.common.generated.resources.network_scope_link
import rechner.core.common.generated.resources.network_scope_local_global
import rechner.core.common.generated.resources.network_scope_organization
import rechner.core.common.generated.resources.network_scope_provider
import rechner.core.common.generated.resources.network_scope_system
import rechner.core.common.generated.resources.network_scope_unassigned
import rechner.core.common.generated.resources.network_short_form
import rechner.core.common.generated.resources.network_shorten
import rechner.core.common.generated.resources.network_show_more
import rechner.core.common.generated.resources.network_split
import rechner.core.common.generated.resources.network_split_by_count
import rechner.core.common.generated.resources.network_split_by_hosts
import rechner.core.common.generated.resources.network_split_count
import rechner.core.common.generated.resources.network_split_hosts
import rechner.core.common.generated.resources.network_split_summary
import rechner.core.common.generated.resources.network_split_too_many
import rechner.core.common.generated.resources.network_split_too_many_hosts
import rechner.core.common.generated.resources.network_subnet_mask
import rechner.core.common.generated.resources.network_title
import rechner.core.common.generated.resources.network_total_addresses
import rechner.core.common.generated.resources.network_type_6to4
import rechner.core.common.generated.resources.network_type_benchmark
import rechner.core.common.generated.resources.network_type_broadcast
import rechner.core.common.generated.resources.network_type_cgn
import rechner.core.common.generated.resources.network_type_current
import rechner.core.common.generated.resources.network_type_documentation
import rechner.core.common.generated.resources.network_type_global_unicast
import rechner.core.common.generated.resources.network_type_ietf
import rechner.core.common.generated.resources.network_type_link_local
import rechner.core.common.generated.resources.network_type_loopback
import rechner.core.common.generated.resources.network_type_multicast
import rechner.core.common.generated.resources.network_type_nat64
import rechner.core.common.generated.resources.network_type_private
import rechner.core.common.generated.resources.network_type_public
import rechner.core.common.generated.resources.network_type_relay
import rechner.core.common.generated.resources.network_type_reserved
import rechner.core.common.generated.resources.network_type_teredo
import rechner.core.common.generated.resources.network_type_ula
import rechner.core.common.generated.resources.network_type_ula_local
import rechner.core.common.generated.resources.network_type_unspecified
import rechner.core.common.generated.resources.network_usable_hosts
import rechner.core.common.generated.resources.network_wildcard_mask

private const val SUBNET_PAGE = 32
private const val DEFAULT_IPV4 = "192.168.1.100"
private const val DEFAULT_IPV6 = "2001:db8::1"

@Composable
internal fun NetworkRoute(openDrawer: () -> Unit) {
  val viewModel: NetworkViewModel = koinViewModel()
  val formatterSymbols =
    viewModel.formatterSymbols.collectAsStateWithLifecycleKMP().value
      ?: return EmptyScreen()
  val choiceSheet = viewModel.choiceSheet.collectAsStateWithLifecycleKMP().value ?: return EmptyScreen()
  val consentGiven = viewModel.consentGiven.collectAsStateWithLifecycleKMP().value ?: return EmptyScreen()
  CompositionLocalProvider(LocalChoiceSheet provides choiceSheet) {
    NetworkScreen(
      viewModel = viewModel,
      formatterSymbols = formatterSymbols,
      consentGiven = consentGiven,
      openDrawer = openDrawer,
    )
  }
}

@Composable
private fun NetworkScreen(
  viewModel: NetworkViewModel,
  formatterSymbols: FormatterSymbols,
  consentGiven: Boolean,
  openDrawer: () -> Unit,
) {
  val pagerState = rememberPagerState { 2 }
  val coroutineScope = rememberCoroutineScope()
  val loading by viewModel.loading.collectAsStateWithLifecycleKMP()

  // Address fields live here so a fetched public address reaches the right tab.
  var ipv4Text by rememberSaveable { mutableStateOf(DEFAULT_IPV4) }
  var ipv6Text by rememberSaveable { mutableStateOf(DEFAULT_IPV6) }
  val issues by viewModel.issues.collectAsStateWithLifecycleKMP()
  var consentFor by rememberSaveable { mutableStateOf<Boolean?>(null) }

  val errorText = stringResource(Res.string.network_public_ip_error)
  val ipv4Message = errorText.takeIf { issues.ipv4 }
  val ipv6Message =
    issues.fallback?.let { stringResource(Res.string.network_no_ipv6, it) } ?: errorText.takeIf { issues.ipv6 }
  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      if (event.isIpv6) ipv6Text = event.address else ipv4Text = event.address
    }
  }

  val requestPublicIp: (Boolean) -> Unit = { isIpv6 ->
    if (consentGiven) viewModel.fetchPublicIp(isIpv6) else consentFor = isIpv6
  }

  ScaffoldWithTopBar(
    title = { HeaderTitle(stringResource(Res.string.network_title)) },
    navigationIcon = { DrawerButton(openDrawer) },
  ) { paddingValues ->
    Column(Modifier.consumeWindowInsets(paddingValues).padding(paddingValues)) {
      PrimaryTabRow(
        selectedTabIndex = pagerState.currentPage,
        divider = { ToolTabDivider() },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.primary,
      ) {
        listOf("IPv4", "IPv6").forEachIndexed { index, label ->
          Tab(
            selected = index == pagerState.currentPage,
            onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
            text = { Text(label) },
          )
        }
      }

      HorizontalPager(state = pagerState, verticalAlignment = Alignment.Top) { page ->
        when (page) {
          0 ->
            Ipv4Page(
              text = ipv4Text,
              onTextChange = {
                if (ipv4Text != it) {
                  viewModel.editAddress(false)
                  ipv4Text = it
                }
              },
              message = ipv4Message,
              loading = loading,
              onPublicIpClick = { requestPublicIp(false) },
              formatterSymbols = formatterSymbols,
            )
          else ->
            Ipv6Page(
              text = ipv6Text,
              onTextChange = {
                if (ipv6Text != it) {
                  viewModel.editAddress(true)
                  ipv6Text = it
                }
              },
              message = ipv6Message,
              loading = loading,
              onPublicIpClick = { requestPublicIp(true) },
              formatterSymbols = formatterSymbols,
            )
        }
      }
    }
  }

  consentFor?.let { isIpv6 ->
    PublicIpConsentDialog(
      host = if (isIpv6) PublicIpServiceImpl.IPV6_HOST else PublicIpServiceImpl.IPV4_HOST,
      onConfirm = {
        viewModel.giveConsent()
        viewModel.fetchPublicIp(isIpv6)
        consentFor = null
      },
      onDismiss = { consentFor = null },
    )
  }
}

@Composable
private fun PageColumn(content: @Composable () -> Unit) {
  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Sizes.large),
    verticalArrangement = Arrangement.spacedBy(Sizes.small),
  ) {
    Spacer(modifier = Modifier.height(Sizes.large))
    content()
    Spacer(modifier = Modifier.height(Sizes.large))
  }
}

internal fun networkColumns(widthDp: Float, addressDp: Float, keyboard: Boolean, fontScale: Float): Boolean =
  !keyboard && widthDp >= 360f * fontScale.coerceAtLeast(1f) && widthDp >= addressDp + 88f

@Composable
private fun NetworkPanels(address: String, input: @Composable () -> Unit, result: @Composable () -> Unit) {
  BoxWithConstraints(Modifier.fillMaxWidth()) {
    val density = LocalDensity.current
    val half = with(density) { ((constraints.maxWidth - Sizes.large.roundToPx()) / 2).toDp() }
    val addressWidth =
      rememberTextMeasurer().measure(
        address,
        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
        softWrap = false,
      ).size.width / density.density
    val keyboard = WindowInsets.ime.getBottom(density) > 0
    val width = if (networkColumns(half.value, addressWidth, keyboard, density.fontScale)) half else maxWidth
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(Sizes.large),
      verticalArrangement = Arrangement.spacedBy(Sizes.small),
    ) {
      Column(Modifier.width(width), verticalArrangement = Arrangement.spacedBy(Sizes.small)) { input() }
      Column(Modifier.width(width), verticalArrangement = Arrangement.spacedBy(Sizes.small)) { result() }
    }
  }
}

private fun Long.grouped(formatterSymbols: FormatterSymbols): String =
  toString().formatExpression(formatterSymbols)

@Composable
private fun Ipv4Page(
  text: String,
  onTextChange: (String) -> Unit,
  message: String?,
  loading: Boolean,
  onPublicIpClick: () -> Unit,
  formatterSymbols: FormatterSymbols,
) {
  var pickedPrefix by rememberSaveable { mutableIntStateOf(24) }
  val parsed = remember(text) { parseIpv4WithPrefix(text) }
  val prefix = parsed?.second ?: pickedPrefix
  val info = remember(parsed, prefix) { parsed?.let { ipv4Info(it.first, prefix) } }

  PageColumn {
    NetworkPanels(
      address = text,
      input = {
        AddressRow {
          AddressField(
            modifier = Modifier.weight(1f),
            value = text,
            onValueChange = { input -> onTextChange(input.filter { it.isDigit() || it in "./" }) },
            label = stringResource(Res.string.network_ipv4_address),
            error = if (info == null && text.isNotBlank()) stringResource(Res.string.network_invalid_ipv4) else null,
            message = message,
            loading = loading,
            onPublicIpClick = onPublicIpClick,
          )
        }
        PrefixPicker(
          prefix = prefix,
          range = 0..IPV4_BITS,
          onPrefixChange = { picked ->
            pickedPrefix = picked
            if (parsed?.second != null) onTextChange(text.substringBefore('/'))
          },
          entryLabel = { "/$it · ${ipv4Mask(it).toIpv4()}" },
        )
      },
      result = {
        if (info != null) {
          Ipv4Results(info, formatterSymbols)
        }
      },
    )
    if (info != null) {
      Ipv4Binary(info)
      SubnetSplit(info, formatterSymbols)
    }
  }
}

@Composable
private fun Ipv4Results(info: Ipv4Info, formatterSymbols: FormatterSymbols) {
  val broadcast =
    when (info.prefix) {
      31 -> stringResource(Res.string.network_broadcast_none)
      32 -> stringResource(Res.string.network_host_route)
      else -> info.broadcast.toIpv4()
    }
  val typeLabel = stringResource(info.type.label)
  val type = info.type.range?.let { "$typeLabel ($it)" } ?: typeLabel
  InfoCard(
    title = stringResource(Res.string.network_network),
    rows =
      listOf(
        InfoRow(stringResource(Res.string.network_network_address), info.network.toIpv4()),
        InfoRow(stringResource(Res.string.network_broadcast), broadcast),
        InfoRow(stringResource(Res.string.network_first_host), info.firstHost?.toIpv4() ?: "—"),
        InfoRow(stringResource(Res.string.network_last_host), info.lastHost?.toIpv4() ?: "—"),
        InfoRow(stringResource(Res.string.network_usable_hosts), info.usableHosts.grouped(formatterSymbols)),
        InfoRow(
          stringResource(Res.string.network_total_addresses),
          info.totalAddresses.grouped(formatterSymbols),
        ),
        InfoRow(stringResource(Res.string.network_subnet_mask), info.mask.toIpv4()),
        InfoRow(stringResource(Res.string.network_wildcard_mask), info.wildcard.toIpv4()),
        InfoRow(
          stringResource(Res.string.network_class_type),
          stringResource(Res.string.network_class, info.netClass.toString()) + " · " + type,
        ),
      ),
  )
}

@Composable
private fun Ipv4Binary(info: Ipv4Info) {
  val networkColor = MaterialTheme.colorScheme.primary
  val hostColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
  fun bits(value: Long) = buildAnnotatedString {
    value.toBinary32().forEachIndexed { index, bit ->
      if (index > 0 && index % 8 == 0) append('.')
      val color: Color = if (index < info.prefix) networkColor else hostColor
      withStyle(SpanStyle(color = color)) { append(bit) }
    }
  }
  val (network, host) =
    stringResource(Res.string.network_binary_legend).split('·').map { it.trim() } + listOf("", "")
  InfoCard(
    title = stringResource(Res.string.network_binary),
    rows =
      listOf(
        InfoRow(stringResource(Res.string.network_ip_address), bits(info.address)),
        InfoRow(stringResource(Res.string.network_subnet_mask), bits(info.mask)),
      ),
    footer =
      buildAnnotatedString {
        withStyle(SpanStyle(color = networkColor)) { append(network) }
        append(" · ")
        withStyle(SpanStyle(color = hostColor)) { append(host) }
      },
  )
}

@Composable
private fun SubnetSplit(info: Ipv4Info, formatterSymbols: FormatterSymbols) {
  var byHosts by rememberSaveable { mutableStateOf(false) }
  var amountText by rememberSaveable { mutableStateOf("4") }
  var shown by rememberSaveable(info.network, info.prefix) { mutableIntStateOf(SUBNET_PAGE) }

  SectionTitle(stringResource(Res.string.network_split))
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    FilterChip(
      isSelected = !byHosts,
      onClick = { byHosts = false },
      label = stringResource(Res.string.network_split_by_count),
    )
    FilterChip(
      isSelected = byHosts,
      onClick = { byHosts = true },
      label = stringResource(Res.string.network_split_by_hosts),
    )
  }

  val amount = amountText.toLongOrNull()
  val subnetPrefix =
    amount?.let { if (byHosts) splitByHosts(info.prefix, it) else splitByCount(info.prefix, it) }
  val tooMany =
    when {
      amount == null || subnetPrefix != null -> null
      byHosts ->
        stringResource(Res.string.network_split_too_many_hosts, usableHosts(info.prefix).grouped(formatterSymbols))
      else ->
        stringResource(
          Res.string.network_split_too_many,
          subnetCount(info, IPV4_BITS).grouped(formatterSymbols),
        )
    }

  OutlinedTextField(
    modifier = Modifier.fillMaxWidth(),
    value = amountText,
    onValueChange = { input -> amountText = input.filter { it.isDigit() }.take(10) },
    label = {
      Text(stringResource(if (byHosts) Res.string.network_split_hosts else Res.string.network_split_count))
    },
    singleLine = true,
    isError = tooMany != null,
    supportingText = if (tooMany == null) null else ({ Text(tooMany) }),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
  )

  if (subnetPrefix == null) return
  val count = subnetCount(info, subnetPrefix)
  val current = currentSubnetIndex(info, subnetPrefix)
  InfoCard(
    title =
      stringResource(
        Res.string.network_split_summary,
        count.grouped(formatterSymbols),
        subnetPrefix,
        usableHosts(subnetPrefix).grouped(formatterSymbols),
      ),
    rows =
      (0 until minOf(count, shown.toLong())).map { index ->
        val subnet = subnet(info, subnetPrefix, index)
        val range = "${subnet.firstHost.toIpv4()} – ${subnet.lastHost.toIpv4()}"
        val label = "${index + 1} · ${subnet.network.toIpv4()}/$subnetPrefix"
        if (index == current) {
          InfoRow(
            "$label ◀",
            buildAnnotatedString { withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(range) } },
          )
        } else {
          InfoRow(label, range)
        }
      },
  )
  if (count > shown) {
    TextButton(onClick = { shown += SUBNET_PAGE }) { Text(stringResource(Res.string.network_show_more)) }
  }
}

@Composable
private fun Ipv6Page(
  text: String,
  onTextChange: (String) -> Unit,
  message: String?,
  loading: Boolean,
  onPublicIpClick: () -> Unit,
  formatterSymbols: FormatterSymbols,
) {
  var pickedPrefix by rememberSaveable { mutableIntStateOf(64) }
  var macText by rememberSaveable { mutableStateOf("00:1A:2B:3C:4D:5E") }
  var euiPrefixText by rememberSaveable { mutableStateOf("fe80::") }
  var mappingText by rememberSaveable { mutableStateOf("192.168.1.100") }

  val parsed = remember(text) { parseIpv6WithPrefix(text) }
  val prefix = parsed?.second ?: pickedPrefix

  PageColumn {
    NetworkPanels(
      address = text,
      input = {
        AddressRow {
          AddressField(
            modifier = Modifier.weight(1f),
            value = text,
            onValueChange = { input ->
              onTextChange(input.filter { it.isLetterOrDigit() || it in ":/." }.take(49))
            },
            label = stringResource(Res.string.network_ipv6_address),
            error = if (parsed == null && text.isNotBlank()) stringResource(Res.string.network_invalid_ipv6) else null,
            message = message,
            loading = loading,
            onPublicIpClick = onPublicIpClick,
          )
        }
        PrefixPicker(
          prefix = prefix,
          range = 0..IPV6_BITS,
          onPrefixChange = { picked ->
            pickedPrefix = picked
            if (parsed?.second != null) onTextChange(text.substringBefore('/'))
          },
          entryLabel = { "/$it" },
        )
      },
      result = {
        parsed?.first?.let { groups ->
          val type = ipv6Type(groups)
          val networkGroups = groups.withHostBits(prefix, fill = false)
          InfoCard(
            title = stringResource(Res.string.network_network),
            rows =
              listOf(
                InfoRow(
                  stringResource(Res.string.network_network_prefix),
                  "${networkGroups.toIpv6Short()}/$prefix",
                ),
                InfoRow(
                  stringResource(Res.string.network_total_addresses),
                  ipv6TotalAddresses(prefix).formatExpression(formatterSymbols),
                ),
                InfoRow(stringResource(Res.string.network_address_type), stringResource(type.label)),
                InfoRow(stringResource(Res.string.network_scope), stringResource(type.scope.label)),
              ),
          )
          InfoCard(
            title = stringResource(Res.string.network_shorten),
            rows =
              listOf(
                InfoRow(stringResource(Res.string.network_short_form), groups.toIpv6Short()),
                InfoRow(stringResource(Res.string.network_long_form), groups.toIpv6Long()),
              ),
          )
        }
      },
    )
    SectionTitle("EUI-64")
    val interfaceId = remember(macText) { eui64(macText) }
    val euiAddress =
      remember(euiPrefixText, interfaceId) {
        interfaceId?.let { id -> eui64Address(euiPrefixText, id) }
      }
    val euiPrefixInvalid = euiPrefixText.isNotBlank() && interfaceId != null && euiAddress == null
    OutlinedTextField(
      modifier = Modifier.fillMaxWidth(),
      value = macText,
      onValueChange = { input -> macText = input.take(17) },
      label = { Text(stringResource(Res.string.network_mac_address)) },
      singleLine = true,
      isError = interfaceId == null && macText.isNotBlank(),
      supportingText =
        if (interfaceId == null && macText.isNotBlank()) ({ Text(stringResource(Res.string.network_invalid_mac)) })
        else null,
    )
    OutlinedTextField(
      modifier = Modifier.fillMaxWidth(),
      value = euiPrefixText,
      onValueChange = { input -> euiPrefixText = input.take(39) },
      label = { Text(stringResource(Res.string.network_eui64_prefix)) },
      singleLine = true,
      isError = euiPrefixInvalid,
      supportingText =
        if (euiPrefixInvalid) ({ Text(stringResource(Res.string.network_invalid_prefix)) }) else null,
    )
    interfaceId?.let { id ->
      InfoCard(
        title = "EUI-64",
        rows =
          listOfNotNull(
            InfoRow(
              stringResource(Res.string.network_interface_id),
              id.joinToString(":") { it.toString(16).padStart(4, '0') },
            ),
            euiAddress?.let { InfoRow(stringResource(Res.string.network_full_address), it) },
          ),
      )
    }

    SectionTitle(stringResource(Res.string.network_mapping))
    val mappingAddress = remember(mappingText) { parseIpv4(mappingText) }
    OutlinedTextField(
      modifier = Modifier.fillMaxWidth(),
      value = mappingText,
      onValueChange = { input -> mappingText = input.filter { it.isDigit() || it == '.' }.take(15) },
      label = { Text(stringResource(Res.string.network_ipv4_address)) },
      singleLine = true,
      isError = mappingAddress == null && mappingText.isNotBlank(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    mappingAddress?.let { address ->
      val mapping = ipv4InIpv6(address)
      InfoCard(
        title = stringResource(Res.string.network_mapping),
        rows =
          listOf(
            InfoRow(stringResource(Res.string.network_mapped), mapping.mapped),
            InfoRow(stringResource(Res.string.network_compatible), mapping.compatible),
            InfoRow(stringResource(Res.string.network_6to4), mapping.sixToFour),
          ),
      )
    }
  }
}

private val Ipv4Type.label: StringResource
  get() =
    when (this) {
      Ipv4Type.CURRENT_NETWORK -> Res.string.network_type_current
      Ipv4Type.PRIVATE_10,
      Ipv4Type.PRIVATE_172,
      Ipv4Type.PRIVATE_192 -> Res.string.network_type_private
      Ipv4Type.CGN -> Res.string.network_type_cgn
      Ipv4Type.LOOPBACK -> Res.string.network_type_loopback
      Ipv4Type.LINK_LOCAL -> Res.string.network_type_link_local
      Ipv4Type.IETF_PROTOCOL -> Res.string.network_type_ietf
      Ipv4Type.DOCUMENTATION_192,
      Ipv4Type.DOCUMENTATION_198,
      Ipv4Type.DOCUMENTATION_203 -> Res.string.network_type_documentation
      Ipv4Type.RELAY_6TO4 -> Res.string.network_type_relay
      Ipv4Type.BENCHMARK -> Res.string.network_type_benchmark
      Ipv4Type.MULTICAST -> Res.string.network_type_multicast
      Ipv4Type.BROADCAST -> Res.string.network_type_broadcast
      Ipv4Type.RESERVED -> Res.string.network_type_reserved
      Ipv4Type.PUBLIC -> Res.string.network_type_public
    }

private val Ipv6Type.label: StringResource
  get() =
    when (this) {
      Ipv6Type.UNSPECIFIED -> Res.string.network_type_unspecified
      Ipv6Type.LOOPBACK -> Res.string.network_type_loopback
      Ipv6Type.IPV4_MAPPED -> Res.string.network_mapped
      Ipv6Type.NAT64 -> Res.string.network_type_nat64
      Ipv6Type.DOCUMENTATION -> Res.string.network_type_documentation
      Ipv6Type.TEREDO -> Res.string.network_type_teredo
      Ipv6Type.SIX_TO_FOUR -> Res.string.network_type_6to4
      Ipv6Type.ULA_LOCAL -> Res.string.network_type_ula_local
      Ipv6Type.ULA -> Res.string.network_type_ula
      Ipv6Type.LINK_LOCAL -> Res.string.network_type_link_local
      Ipv6Type.MULTICAST -> Res.string.network_type_multicast
      Ipv6Type.GLOBAL_UNICAST -> Res.string.network_type_global_unicast
      Ipv6Type.RESERVED -> Res.string.network_type_reserved
    }

private val Ipv6Scope.label: StringResource
  get() =
    when (this) {
      Ipv6Scope.HOST -> Res.string.network_scope_host
      Ipv6Scope.SYSTEM_INTERNAL -> Res.string.network_scope_system
      Ipv6Scope.PROVIDER -> Res.string.network_scope_provider
      Ipv6Scope.DOCUMENTATION -> Res.string.network_type_documentation
      Ipv6Scope.INTERNET -> Res.string.network_scope_internet
      Ipv6Scope.ORGANIZATION -> Res.string.network_scope_organization
      Ipv6Scope.LINK -> Res.string.network_scope_link
      Ipv6Scope.LOCAL_TO_GLOBAL -> Res.string.network_scope_local_global
      Ipv6Scope.UNASSIGNED -> Res.string.network_scope_unassigned
    }
