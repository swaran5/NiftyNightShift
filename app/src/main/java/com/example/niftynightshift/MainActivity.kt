package com.example.niftynightshift

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import com.example.niftynightshift.ui.theme.NiftyNightShiftTheme
import com.zerodhatech.kiteconnect.KiteConnect
import com.zerodhatech.kiteconnect.kitehttp.exceptions.KiteException
import com.zerodhatech.kiteconnect.kitehttp.exceptions.TokenException
import com.zerodhatech.models.Profile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    val kiteSdk = KiteConnect("h01delcw7uj1uw7w")
    lateinit var server: LocalServer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        server = LocalServer(application)
        server.start()

        kiteSdk.setUserId("RRA302");
        val url: String = kiteSdk.loginURL
        Log.d("swaran", url)

//        val okHttpClient = OkHttpClient.Builder()
//            .connectTimeout(30, TimeUnit.SECONDS)
//            .readTimeout(30, TimeUnit.SECONDS)
//            .build()
//
//        val retrofit =  Retrofit.Builder()
//            .baseUrl("http://localhost:8000/")
//            .client(okHttpClient) // Use the client with the interceptor
//            .addConverterFactory(GsonConverterFactory.create())
//            .build()
//            .create(ApiService::class.java)

        setContent {
            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
//                   val res = retrofit.getUserById()
//                    Log.d("swaran", "Parsed data: $res")
//                    apiService.getUserById(10)
                    createCession()
                }
            }

            NiftyNightShiftTheme {
                MyWebView(url)
//                Scaffold(modifier = Modifier.fillMaxSize()) {
//                    innerPadding ->
//                    Greeting(
//                        name = "$url",
//                        modifier = Modifier.padding(innerPadding)
//                    )
//                }
            }
        }
    }

    private fun createCession() {
        try {
//            val userModel = kiteSdk.generateSession("94L83cFc2XRpRTeESR3gbixcMLbCZ6aS", "ch7wkg28brqwwu46hwf0btp9miabbkf7")

            val accessToken = Prefs.getRequestToken(this).toString()

            Log.d("Swaran", "accessToken : "+accessToken)

            kiteSdk.setAccessToken(accessToken)

            // Set request token and public token which are obtained from login process.
//            kiteSdk.setPublicToken(userModel.publicToken);


            // Set session expiry callback.
            kiteSdk.setSessionExpiryHook { println("session expired") }
            val profile: Profile = kiteSdk.getProfile()
            Log.d("swaran", "User ID: " + profile.userName)

//            val margins = kiteSdk.getMargins("equity")
//            Log.d("swaran", "cash " + margins.available.cash)
//            Log.d("swaran", "debits " + margins.utilised.debits)

        } catch (e : KiteException) {
            Log.e("swaran", "Invalid or expired token: " + e.message)
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        buildAnnotatedString {
            append("Visit the $name ")
            withLink(
                LinkAnnotation.Url(
                    url = name,
                    styles = TextLinkStyles(
                        style = SpanStyle(color = Color.Blue)
                    )
                )
            ) {
                append("Android Developers")
            }
            append(" website.")
        }
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    NiftyNightShiftTheme {
        Greeting("Android")
    }
}

@Composable
fun MyWebView(url: String) {
    AndroidView(factory = { context ->
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, url: String): Boolean {
                    if (url.contains("status=success")) {
//                        val intent = Intent(context, NextActivity::class.java)
//                        context.startActivity(intent)
                        return true
                    }
                    return false
                }
            }// Handle page loading within the WebView
            settings.javaScriptEnabled = true // Enable JavaScript if needed
            loadUrl(url)
        }
    }, update = { webView ->
        webView.loadUrl(url) // Update the URL if it changes
    })
}
