package omstu.pin252t.ryazanov

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import minecraftmodlist.shared.generated.resources.Res
import minecraftmodlist.shared.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = stringResource(Res.string.app_name),
        state = rememberWindowState(width = 1280.dp, height = 860.dp)
    ) {
        App()
    }
}
