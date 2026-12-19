package app.sateya.v2sat.ui.mobile

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.sateya.v2sat.AppConfig
import app.sateya.v2sat.R
import app.sateya.v2sat.handler.AngConfigManager
import app.sateya.v2sat.handler.MmkvManager
import app.sateya.v2sat.ui.mobile.base.BaseComponentActivity
import app.sateya.v2sat.ui.mobile.compose.FormTextField
import app.sateya.v2sat.util.LogUtil
import app.sateya.v2sat.util.Utils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * First-run screen: paste a subscription link (or a single config link) and the app is ready.
 * Iran routing, ad blocking and sensible defaults are already on, so there is nothing else to set up.
 * Result is RESULT_OK when something was imported, so the main screen refreshes its lists.
 */
class OnboardingActivity : BaseComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    private fun finishOnboarding(imported: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_ONBOARDING_DONE, true)
        setResult(if (imported) RESULT_OK else RESULT_CANCELED)
        finish()
    }

    @Composable
    override fun ScreenContent() {
        BackHandler { finishOnboarding(false) }
        OnboardingScreen(onFinished = ::finishOnboarding)
    }
}

@Composable
private fun OnboardingScreen(onFinished: (Boolean) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var input by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_v2sat_logo),
                contentDescription = null,
                modifier = Modifier.size(96.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.onboarding_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.onboarding_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(24.dp))

            FormTextField(
                label = stringResource(R.string.onboarding_input_label),
                value = input,
                onValueChange = {
                    input = it
                    failed = false
                },
                placeholder = "https://…",
                maxLines = 4,
                isError = failed,
                supportingText = if (failed) stringResource(R.string.onboarding_error) else null
            )
            OutlinedButton(
                onClick = {
                    input = Utils.getClipboard(context).trim()
                    failed = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(stringResource(R.string.onboarding_paste))
            }
            Spacer(Modifier.height(8.dp))
            Button(
                enabled = input.isNotBlank() && !loading,
                onClick = {
                    loading = true
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { importInput(input.trim()) }
                        loading = false
                        if (ok) onFinished(true) else failed = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.onboarding_continue))
                }
            }
            TextButton(onClick = { onFinished(false) }) {
                Text(stringResource(R.string.onboarding_skip))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.onboarding_iran_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

/** Imports a subscription link or config link(s); returns true when something usable was added. */
private fun importInput(text: String): Boolean {
    return try {
        val (count, countSub) = AngConfigManager.importBatchConfig(text, "", false)
        var ok = count > 0
        if (countSub > 0) {
            ok = AngConfigManager.updateConfigViaSubAll().successCount > 0 || ok
        }
        if (ok && MmkvManager.getSelectServer().isNullOrEmpty()) {
            MmkvManager.decodeAllServerList().firstOrNull()?.let { MmkvManager.setSelectServer(it) }
        }
        ok
    } catch (e: Exception) {
        LogUtil.e(AppConfig.TAG, "Onboarding import failed", e)
        false
    }
}
