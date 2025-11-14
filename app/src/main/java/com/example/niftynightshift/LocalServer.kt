package com.example.niftynightshift

import android.app.Application
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.util.Log
import fi.iki.elonen.NanoHTTPD
import org.json.JSONObject

class LocalServer(private val appContext: Context) : NanoHTTPD(8000) {

    override fun serve(session: IHTTPSession): Response {
        val params = session.parameters   // <-- Query parameters map
        val uri = session.uri


        val requestToken : String = params["request_token"]?.firstOrNull().toString()

        if(requestToken != "null") {
            Log.d("swaran", "requestToken: $requestToken")
            Prefs.saveRequestToken(appContext, requestToken)
        }


        return when (uri) {

            "/" -> {
                val type = params["type"]?.firstOrNull()
                val status = params["status"]?.firstOrNull()
                val requestToken = params["request_token"]?.firstOrNull()
                val action = params["action"]?.firstOrNull()

                // Create JSON response
                val jsonResponse = """
                    {
                        "success": true,
                        "type": "$type",
                        "status": "$status",
                        "request_token": "$requestToken",
                        "action": "$action"
                    }
                """.trimIndent()

                newFixedLengthResponse(
                    Response.Status.OK,
                    "application/json",
                    jsonResponse
                )
            }

            else -> newFixedLengthResponse(
                Response.Status.NOT_FOUND,
                "application/json",
                """{"error":"Unknown route"}"""
            )
        }
    }
}
