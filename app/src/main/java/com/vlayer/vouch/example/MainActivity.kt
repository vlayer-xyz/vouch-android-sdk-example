package com.vlayer.vouch.example

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.vlayer.vouch.example.ui.theme.VouchExampleTheme
import com.vlayer.vouch.sdk.NotarizationRequestSdkResult
import com.vlayer.vouch.sdk.ProveConfig
import com.vlayer.vouch.sdk.VouchSdk

class MainActivity : ComponentActivity() {

    private val vouchSdk = VouchSdk(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VouchExampleTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Hello Android!"
                        )
                        Button(onClick = ::onStartProvingClicked) {
                            Text("Start proving")
                        }
                    }
                }
            }
        }
    }

    private fun onStartProvingClicked() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            startProving()
        } else {
            Toast.makeText(this, "Notarization unsupported, Android 13 or newer is required.", Toast.LENGTH_LONG).show()
        }
    }

    private fun startProving() {
        // Empty for LoTR API datasource
        val inputs = mapOf<String, String>(
//            "inputParamName" to "inputParamValue"
        )
        val proofRequestConfig = ProveConfig(
            datasourceId = "e03b846f-58ce-4ae7-b96e-c454c5a1314e",
            customerId = "1be03be8-5014-413c-835a-feddf4020da2",
            inputs = inputs,
            webhookUrl = "" //required non-empty value
        )
        vouchSdk.prove(
            context = this,
            proveConfig = proofRequestConfig,
            callback = ::handleNotarizationResult
        )
    }

    private fun handleNotarizationResult(result: NotarizationRequestSdkResult) {
        val message =
            when (result) {
                is NotarizationRequestSdkResult.Canceled -> "Notarization canceled for request id: ${result.requestId}"
                is NotarizationRequestSdkResult.Failure -> "Notarization failed for request id: ${result.requestId} with ${result.message}"
                is NotarizationRequestSdkResult.Success -> "Notarization completed for request id: ${result.requestId}"
            }

        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        Log.i("Example", "Notarization result: $result")
    }
}
