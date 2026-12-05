package omstu.pin252t.ryazanov.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import minecraftmodlist.shared.generated.resources.Res
import minecraftmodlist.shared.generated.resources.error_network
import minecraftmodlist.shared.generated.resources.error_retry
import minecraftmodlist.shared.generated.resources.error_server
import minecraftmodlist.shared.generated.resources.error_unknown
import minecraftmodlist.shared.generated.resources.mod_not_found
import omstu.pin252t.ryazanov.domain.ModError
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun ErrorMessage(
    message: StringResource,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Button(onClick = onRetry) {
            Text(text = stringResource(Res.string.error_retry))
        }
    }
}

fun ModError.messageResource(): StringResource = when (this) {
    ModError.Network -> Res.string.error_network
    ModError.NotFound -> Res.string.mod_not_found
    is ModError.Server -> Res.string.error_server
    ModError.Unexpected -> Res.string.error_unknown
}

fun formatCount(value: Long): String = when {
    value >= 1_000_000 -> "${value / 1_000_000}M"
    value >= 1_000 -> "${value / 1_000}K"
    else -> value.toString()
}
