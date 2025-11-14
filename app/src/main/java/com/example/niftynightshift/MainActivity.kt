package com.example.niftynightshift

import android.content.Intent
import android.net.Uri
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
import kotlin.collections.firstOrNull

class MainActivity : ComponentActivity() {
    val kiteSdk = KiteConnect("h01delcw7uj1uw7w")
    lateinit var server: LocalServer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val accessToken = Prefs.getAccessToken(context = this)

        Log.d("swaran", "accessToken : "+accessToken)

        if(accessToken != null && accessToken.isNotEmpty()){
            val intent = Intent(this, NextActivity::class.java)
            startActivity(intent)
        }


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
//                    createCession()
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
            webViewClient =
                object :
                WebViewClient()
                {
                override fun shouldOverrideUrlLoading(view: WebView?, url: String): Boolean {

                    Log.d("swaran", "url: $url")
                    if (url.contains("status=success")) {
                        val requestToken = Uri.parse(url).getQueryParameter("request_token")
                        Log.d("swaran", "Request Token = $requestToken")

                        val intent = Intent(context, NextActivity::class.java)
                        intent.putExtra(Prefs.KEY_REQUEST_TOKEN, requestToken)
                        context.startActivity(intent)
                        return true
                    }
                    return false
                }
            }
            settings.javaScriptEnabled = true // Enable JavaScript if needed
            loadUrl(url)
        }
    }, update = { webView ->
        webView.loadUrl(url) // Update the URL if it changes
    })
}
