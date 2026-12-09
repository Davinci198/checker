package ro.davinci.checker

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import ro.davinci.checker.ui.CheckerApp
import ro.davinci.checker.ui.ClayThemePrefs
import ro.davinci.checker.ui.CheckerTheme
import ro.davinci.checker.watch.CpuWatch

class MainActivity : ComponentActivity() {

    private val viewModel: CheckerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dacă paznicul CPU era pornit, procesul poate fi fost omorât între timp;
        // pornirea se face din activitate, deci e permisă.
        ClayThemePrefs.init(applicationContext)
        if (CpuWatch.isEnabled(this)) {
            runCatching { CpuWatch.setEnabled(this, true) }
        }
        setContent {
            // Barele de sistem urmează varianta de fundal (deschis/negru):
            // iconițe închise pe fundal deschis, deschise pe negru.
            val side = ClayThemePrefs.side
            val activity = this
            SideEffect {
                val style = if (side == ClayThemePrefs.SIDE_BLACK) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                // Fundalul ferestrei (splash, spatele activității, ecranul
                // recent) urmează culoarea aleasă de utilizator pentru partea
                // activă, nu #F3F0FF-ul fix din themes.xml.
                activity.window.setBackgroundDrawable(
                    android.graphics.drawable.ColorDrawable(
                        ClayThemePrefs.backgroundFor(side).toArgb(),
                    ),
                )
            }
            CheckerTheme {
                CheckerApp(viewModel)
            }
        }
    }
}