package com.ghuychess.app
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
class AnalysisActivity:Activity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=Color.rgb(255,246,249);window.navigationBarColor=Color.rgb(255,246,249)
 val web=WebView(this);web.setBackgroundColor(Color.rgb(255,246,249));web.settings.javaScriptEnabled=true;web.settings.domStorageEnabled=true;web.settings.allowFileAccess=false;web.settings.allowContentAccess=false
 web.webViewClient=object:WebViewClient(){
 override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest)=request.url.host!="ghuychess.local"
 override fun shouldInterceptRequest(view:WebView,request:WebResourceRequest):WebResourceResponse?{val u=request.url;if(u.host!="ghuychess.local")return empty();val p=u.path.orEmpty().removePrefix("/")
 val a=when(p){ "","analysis.html"->"engine/analysis.html";"stockfish.wasm.js"->"engine/stockfish.wasm.js";"stockfish.wasm"->"engine/stockfish.wasm";else->return empty()}
 return try{val m=when{a.endsWith(".html")->"text/html";a.endsWith(".wasm")->"application/wasm";else->"application/javascript"};WebResourceResponse(m,"UTF-8",assets.open(a))}catch(_:Exception){empty()}}
 };setContentView(web);web.loadUrl("https://ghuychess.local/analysis.html")}
 private fun empty()=WebResourceResponse("text/plain","UTF-8",ByteArrayInputStream(ByteArray(0)))
}
