sed -i '33,43c\
import kotlinx.coroutines.delay\
import android.Manifest\
import android.content.pm.PackageManager\
import androidx.activity.compose.rememberLauncherForActivityResult\
import androidx.activity.result.contract.ActivityResultContracts\
import androidx.core.content.ContextCompat\
import androidx.compose.ui.platform.LocalContext\
\
@OptIn(ExperimentalAnimationApi::class)\
@Composable\
fun RecordScreen(' app/src/main/java/com/example/features/screens/RecordScreen.kt
