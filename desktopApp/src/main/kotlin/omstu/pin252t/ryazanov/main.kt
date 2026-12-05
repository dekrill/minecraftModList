package omstu.pin252t.ryazanov

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import minecraftmodlist.shared.generated.resources.Res
import minecraftmodlist.shared.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = stringResource(Res.string.app_name),
    ) {
        App()
    }
}
