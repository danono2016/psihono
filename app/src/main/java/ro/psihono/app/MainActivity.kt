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
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class MainActivity : ComponentActivity() {
    private val session by lazy {
        val factory = viewModelFactory { initializer { SessionViewModel(ClientRegister(applicationContext)) } }
        ViewModelProvider(this, factory)[SessionViewModel::class.java]
    }
    private val keyguard by lazy { getSystemService(KeyguardManager::class.java) }
    private val credentials = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        session.authenticationFinished(result.resultCode == Activity.RESULT_OK)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        setContent { PsihonoApp(session, keyguard.isDeviceSecure, ::requestDeviceCredential) }
    }

    override fun onStop() {
        if (!isChangingConfigurations) session.protectForBackground()
        super.onStop()
    }

    override fun onStart() {
        super.onStart()
        session.resumeInForeground()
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
