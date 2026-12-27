package ro.psihono.app

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.os.Build
import android.os.PersistableBundle
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation

@Composable
internal fun BackupPanel(state: SessionState, session: SessionViewModel, choose: (BackupMode) -> Unit) {
    PageTitle("Backup și restaurare", "Copia include clienții, ședințele, jurnalele, fișele, notițele și anexele BOYA.")
    state.notice?.let { Text(it) }
    if (state.busy) Text("Se verifică datele…")
    when (state.backupMode) {
        null -> {
            Action("Creează o copie criptată", { choose(BackupMode.EXPORT) }, enabled = !state.busy)
            Action("Alege o copie de restaurat", { choose(BackupMode.IMPORT) }, outlined = true, enabled = !state.busy)
        }
        BackupMode.EXPORT -> ExportPanel(state.busy, session)
        BackupMode.IMPORT -> RestorePanel(state.busy, session)
    }
    if (state.backupMode != null) {
        Action("Anulează alegerea fișierului", session::clearBackupDocument, outlined = true, enabled = !state.busy)
    }
    Action("Înapoi la Cabinet", session::returnFromBackup, outlined = true, enabled = !state.busy)
}

@Composable
private fun ExportPanel(busy: Boolean, session: SessionViewModel) {
    val recoveryKey = session.exportRecoveryKey ?: return
    val clipboard = LocalContext.current.getSystemService(ClipboardManager::class.java)
    ContentCard {
        Heading("Cheie de recuperare")
        Text("Păstrează cheia separat de fișier. Vei avea nevoie de ambele la restaurare.")
        Text(recoveryKey, fontFamily = FontFamily.Monospace)
        Action("Copiază cheia", {
            val clip = ClipData.newPlainText("Cheie de recuperare Psiho Studio", recoveryKey)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                clip.description.extras = PersistableBundle().apply {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                }
            }
            clipboard.setPrimaryClip(clip)
        }, outlined = true, enabled = !busy)
        Action("Am păstrat cheia. Salvează copia", { session.runBackup() }, enabled = !busy)
    }
}

@Composable
private fun RestorePanel(busy: Boolean, session: SessionViewModel) {
    var keyInput by remember { mutableStateOf("") }
    ContentCard {
        Heading("Restaurează copia")
        Text("Restaurarea adaugă datele din copie. Dacă aceleași date diferă de cele din Cabinet, operația se oprește.")
        OutlinedTextField(
            value = keyInput,
            onValueChange = { keyInput = it.trim().take(BackupEnvelope.KEY_LENGTH) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Cheie de recuperare") },
            singleLine = true,
            enabled = !busy,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
        )
        Action("Restaurează în Cabinet", { session.runBackup(keyInput) }, enabled = !busy && keyInput.length == BackupEnvelope.KEY_LENGTH)
    }
}
