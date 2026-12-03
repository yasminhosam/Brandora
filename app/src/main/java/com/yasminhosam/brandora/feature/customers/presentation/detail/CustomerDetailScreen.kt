package com.yasminhosam.brandora.feature.customers.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraAvatar
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraSkeleton
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.inbox.domain.model.Customer
import com.yasminhosam.brandora.feature.inbox.presentation.displayTitle
import com.yasminhosam.brandora.feature.inbox.presentation.openWhatsApp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Identity only: the customers endpoint exposes name, phone and creation time, so the screen
 * shows exactly those plus the one action the phone number enables.
 */
@Composable
fun CustomerDetailScreen(
    state: CustomerDetailUiState,
    onEvent: (CustomerDetailEvent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BrandoraTopBar(
            title = stringResource(R.string.customers_detail_title),
            onBack = onBackClick,
            showDivider = true
        )

        val customer = state.customer
        val errorRes = state.errorRes
        when {
            state.isLoading -> DetailSkeleton()

            customer == null -> BrandoraErrorState(
                title = stringResource(errorRes ?: R.string.inbox_unknown_customer),
                onRetry = { onEvent(CustomerDetailEvent.RetryClicked) }
            )

            else -> CustomerDetailContent(customer)
        }
    }
}

@Composable
private fun CustomerDetailContent(customer: Customer) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }
    val since = customer.createdAt
        ?.atZone(ZoneId.systemDefault())
        ?.format(dateFormatter)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = BrandoraSpacing.phoneGutter)
    ) {
        Spacer(Modifier.height(BrandoraSpacing.space8))
        BrandoraAvatar(name = customer.name ?: customer.phone, size = 88.dp)
        Spacer(Modifier.height(BrandoraSpacing.space5))
        Text(
            text = customer.displayTitle(),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        if (customer.displayPhone.isNotBlank()) {
            Spacer(Modifier.height(BrandoraSpacing.space1))
            Text(
                text = customer.displayPhone,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (since != null) {
            Spacer(Modifier.height(BrandoraSpacing.space3))
            Text(
                text = stringResource(R.string.customers_since, since),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(BrandoraSpacing.space8))
        BrandoraButton(
            text = stringResource(R.string.chat_open_whatsapp),
            onClick = { openWhatsApp(context, customer.phone) },
            leadingIcon = Icons.Filled.Phone,
            enabled = customer.phone.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DetailSkeleton() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = BrandoraSpacing.phoneGutter)
    ) {
        Spacer(Modifier.height(BrandoraSpacing.space8))
        BrandoraSkeleton(Modifier.size(88.dp), CircleShape)
        Spacer(Modifier.height(BrandoraSpacing.space5))
        BrandoraSkeleton(Modifier.fillMaxWidth(0.5f).height(24.dp))
        Spacer(Modifier.height(BrandoraSpacing.space3))
        BrandoraSkeleton(Modifier.fillMaxWidth(0.35f).height(16.dp))
    }
}

@Preview(name = "Customer detail", showBackground = true)
@Composable
private fun CustomerDetailScreenPreview() {
    BrandoraTheme {
        CustomerDetailScreen(
            state = CustomerDetailUiState(
                isLoading = false,
                customer = Customer(
                    id = "u1",
                    phone = "201000000001",
                    name = "Mona",
                    createdAt = Instant.parse("2026-05-12T09:00:00Z")
                )
            ),
            onEvent = {},
            onBackClick = {}
        )
    }
}
