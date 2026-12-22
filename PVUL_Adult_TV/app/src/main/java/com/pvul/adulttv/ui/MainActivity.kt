package com.pvul.adulttv.ui
import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import com.pvul.adulttv.data.*
import java.util.concurrent.Executors

class MainActivity:Activity() {
 private val worker=Executors.newSingleThreadExecutor()
 private val provider=HtmlCatalogProvider()
 private lateinit var content:LinearLayout
 private var selected=AdultSources.all.first()
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  if(!getPreferences(0).getBoolean("age_confirmed",false)) {
   AlertDialog.Builder(this).setTitle("PASHA FLIX · 18+")
    .setMessage("Это приложение предназначено только для совершеннолетних пользователей. Продолжая, вы подтверждаете, что вам исполнилось 18 лет.")
    .setCancelable(false).setNegativeButton("Выход"){_,_->finish()}
    .setPositiveButton("Мне есть 18 лет"){_,_->getPreferences(0).edit().putBoolean("age_confirmed",true).apply();showHome()}.show()
  } else showHome()
 }
 private fun showHome() {
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(36),dp(24),dp(36),dp(24));setBackgroundColor(Color.rgb(10,14,24))}
  root.addView(TextView(this).apply{text="PASHA FLIX";textSize=30f;setTextColor(Color.WHITE);setTypeface(null,1)})
  root.addView(TextView(this).apply{text="Каталог · выберите источник";textSize=16f;setTextColor(0xffaab7ca);setPadding(0,dp(6),0,dp(18))})
  val tabs=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  AdultSources.all.forEach{source->
   val b=Button(this).apply{text=source.name;isAllCaps=false;isFocusable=true;setOnClickListener{selected=source;loadSource()}}
   tabs.addView(b,LinearLayout.LayoutParams(0,dp(54),1f))
  }
  root.addView(tabs)
  val scroll=ScrollView(this)
  content=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
  scroll.addView(content);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  setContentView(root);loadSource()
 }
 private fun loadSource() {
  content.removeAllViews();content.addView(label("Загрузка ${selected.name}…"))
  worker.execute {
   val result=runCatching{provider.load(selected)}
   runOnUiThread {
    content.removeAllViews()
    val cards=result.getOrNull().orEmpty()
    if(cards.isEmpty()) content.addView(label(result.exceptionOrNull()?.let{"Не удалось загрузить каталог: ${it.message}"} ?: "Карточки каталога не найдены."))
    cards.chunked(3).forEach{group->
     val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
     group.forEach{card->
      val b=Button(this).apply{text=card.title;isAllCaps=false;isFocusable=true;minHeight=dp(90);setOnClickListener{openCard(card)}}
      row.addView(b,LinearLayout.LayoutParams(0,dp(100),1f).apply{setMargins(dp(5),dp(5),dp(5),dp(5))})
     }
     content.addView(row)
    }
   }
  }
 }
 private fun openCard(card:VideoCard) {
  content.removeAllViews();content.addView(label("Открываю: ${card.title}"))
  worker.execute {
   val result=runCatching{provider.loadDetail(card)}
   runOnUiThread {
    val stream=result.getOrNull()?.second
    if(stream!=null) startActivity(android.content.Intent(this,VideoPlayerActivity::class.java).putExtra("title",result.getOrNull()?.first).putExtra("url",stream))
    else AlertDialog.Builder(this).setTitle(card.title).setMessage("Не найден прямой MP4/HLS-поток, доступный встроенному плееру. DRM и ограничения доступа приложение не обходит.").setPositiveButton("Понятно"){_,_->loadSource()}.show()
   }
  }
 }
 private fun label(value:String)=TextView(this).apply{text=value;textSize=18f;setTextColor(Color.WHITE);setPadding(dp(10),dp(18),dp(10),dp(18))}
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 override fun onDestroy(){worker.shutdownNow();super.onDestroy()}
}