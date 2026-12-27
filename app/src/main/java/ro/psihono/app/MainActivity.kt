package ro.psihono.app

import android.app.Activity
import android.app.KeyguardManager
import android.content.ActivityNotFoundException
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class MainActivity : ComponentActivity() {
    private val session by lazy {
        val factory = viewModelFactory {
            initializer {
                val context = applicationContext
                val resolver = context.contentResolver
                SessionViewModel(ClientRegister(context), CabinetBackup(resolver), ResourceLibrary(context),
                    writeProfessionalPdf = { uri, rows, format ->
                        checkNotNull(resolver.openOutputStream(uri, "wt")).use { ProfessionalRegisterPdf.write(rows, it, format) }
                    },
                    writeClientForm = { uri, form ->
                        checkNotNull(resolver.openOutputStream(uri, "wt")).use { ClientFormPdf.write(form, it) }
                    }) { uri ->
                    checkNotNull(resolver.openInputStream(uri)).use(BoyaTranscript::read)
                }
            }
        }
        ViewModelProvider(this, factory)[SessionViewModel::class.java]
    }
    private val keyguard by lazy { getSystemService(KeyguardManager::class.java) }
    private val credentials = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        session.authenticationFinished(result.resultCode == Activity.RESULT_OK)
    }
    private val createBackup = registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) {
        session.backupDocumentSelected(BackupMode.EXPORT, it)
    }
    private val openBackup = registerForActivityResult(ActivityResultContracts.OpenDocument()) {
        session.backupDocumentSelected(BackupMode.IMPORT, it)
    }
    private val openTranscript = registerForActivityResult(ActivityResultContracts.OpenDocument()) {
        session.boyaDocumentSelected(BoyaKind.TRANSCRIPT, it)
    }
    private val openMindMap = registerForActivityResult(ActivityResultContracts.OpenDocument()) {
        session.boyaDocumentSelected(BoyaKind.MIND_MAP, it)
    }
    private val openText = registerForActivityResult(ActivityResultContracts.OpenDocument()) {
        session.boyaDocumentSelected(BoyaKind.TEXT, it)
    }
    private val createProfessionalPdf = registerForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        session.professionalPdfDocumentSelected(uri)
    }
    private val createClientFormPdf = registerForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        session.clientFormDocumentSelected(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        setContent {
            val lightSystemBars = !session.state.screen.usesStudioPalette
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = lightSystemBars
                    isAppearanceLightNavigationBars = lightSystemBars
                }
            }
            PsihonoApp(session, keyguard.isDeviceSecure, ::requestDeviceCredential, ::chooseBackup, ::chooseBoya,
                { createProfessionalPdf.launch(it) }, { createClientFormPdf.launch(it) })
        }
    }

    override fun onStop() {
        if (!isChangingConfigurations) session.protectForBackground()
        super.onStop()
    }

    override fun onStart() {
        super.onStart()
        session.resumeInForeground()
    }

    private fun chooseBackup(mode: BackupMode) {
        when (mode) {
            BackupMode.EXPORT -> createBackup.launch("Psiho-Studio-${java.time.LocalDate.now()}.psbackup")
            BackupMode.IMPORT -> openBackup.launch(arrayOf("*/*"))
        }
    }

    private fun chooseBoya(kind: BoyaKind) {
        val picker = when (kind) {
            BoyaKind.TRANSCRIPT -> openTranscript
            BoyaKind.MIND_MAP -> openMindMap
            BoyaKind.TEXT -> openText
        }
        picker.launch(arrayOf("*/*"))
    }

    @Suppress("DEPRECATION")
    private fun requestDeviceCredential() {
        val intent = keyguard.createConfirmDeviceCredentialIntent(
            getString(R.string.unlock_session, getString(R.string.app_name)),
            "Confirmă blocarea ecranului pentru a continua."
        ) ?: return
        if (!session.startAuthentication()) return
        try {
            credentials.launch(intent)
        } catch (_: ActivityNotFoundException) {
            session.authenticationFinished(false)
        }
    }
}
