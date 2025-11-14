package com.example.niftynightshift

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.niftynightshift.ui.theme.NiftyNightShiftTheme
import com.zerodhatech.kiteconnect.KiteConnect
import com.zerodhatech.kiteconnect.kitehttp.exceptions.KiteException
import com.zerodhatech.models.Profile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NextActivity : ComponentActivity() {
    val kiteSdk = KiteConnect("h01delcw7uj1uw7w")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val bundle : Bundle? = intent.extras

        setContent {
            val accessToken = Prefs.getAccessToken(context = this)
            val publicToken = Prefs.getPublicToken(context = this)

            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    if(accessToken != null && publicToken != null) {
                        Log.d("Swaran", "accessToken : " + accessToken)

                        kiteSdk.setAccessToken(accessToken)
                        kiteSdk.setPublicToken(publicToken)

                        kiteSdk.setSessionExpiryHook { println("session expired") }
                        val profile: Profile = kiteSdk.getProfile()
                        Log.d("swaran", "User ID: " + profile.userName)
                        
                    } else {
                        val requestToken = bundle?.getString(Prefs.KEY_REQUEST_TOKEN).toString()
                        if (requestToken != "null" && requestToken.isNotEmpty()) {
                            createCession(requestToken)
                        }
                    }
                }
            }
            NiftyNightShiftTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting2(
                        name = "requestToken",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    private fun createCession(requestToken: String) {
        try {
            val userModel =
                kiteSdk.generateSession(requestToken, "ch7wkg28brqwwu46hwf0btp9miabbkf7")

            Log.d("Swaran", "accessToken : " + userModel.accessToken)

            kiteSdk.setAccessToken(userModel.accessToken)
            kiteSdk.setPublicToken(userModel.publicToken)

            Prefs.saveAccessToken(context = this, userModel.accessToken)
            Prefs.savePublicToken(context = this, userModel.publicToken)

            // Set session expiry callback.
            kiteSdk.setSessionExpiryHook { println("session expired") }
            val profile: Profile = kiteSdk.getProfile()
            Log.d("swaran", "User ID: " + profile.userName)

//            val margins = kiteSdk.getMargins("equity")
//            Log.d("swaran", "cash " + margins.available.cash)
//            Log.d("swaran", "debits " + margins.utilised.debits)

        } catch (e: KiteException) {
            Log.e("swaran", "Invalid or expired token: " + e.message)
        }
    }
}

@Composable
fun Greeting2(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview2() {
    NiftyNightShiftTheme {
        Greeting2("Android")
    }
}