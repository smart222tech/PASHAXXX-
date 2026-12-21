package com.pvul.adulttv
import android.content.Context
import android.app.AlertDialog
import android.widget.*
class TvSettings(c:Context){
 private val p=c.getSharedPreferences("pvul_tv_settings",0)
 var url:String get()=p.getString("url","https://www.pornhub.com/")!!;set(v){p.edit().putString("url",v).apply()}
 var player:String get()=p.getString("player","internal")!!;set(v){p.edit().putString("player",v).apply()}
 var popupBlock:Boolean get()=p.getBoolean("pop",true);set(v){p.edit().putBoolean("pop",v).apply()}
 var js:Boolean get()=p.getBoolean("js",true);set(v){p.edit().putBoolean("js",v).apply()}
 var autoplay:Boolean get()=p.getBoolean("autoplay",false);set(v){p.edit().putBoolean("autoplay",v).apply()}
 var dialogs:Boolean get()=p.getBoolean("dialogs",true);set(v){p.edit().putBoolean("dialogs",v).apply()}
 var zoom:Int get()=p.getInt("zoom",100);set(v){p.edit().putInt("zoom",v.coerceIn(75,150)).apply()}
 var css:Set<String> get()=p.getStringSet("css",setOf(".ad-overlay",".popup-overlay","[class*=advertisement-overlay]"))!!;set(v){p.edit().putStringSet("css",v).apply()}
 var allow:Set<String> get()=p.getStringSet("allow",setOf("pornhub.com","xvideos.com","xhamster.com","xnxx.com","redtube.com","youporn.com","tube8.com"))!!;set(v){p.edit().putStringSet("allow",v).apply()}
 var deny:Set<String> get()=p.getStringSet("deny",setOf("doubleclick.net","googlesyndication.com","googleadservices.com","popads.net","popcash.net","exoclick.com","juicyads.com","propellerads.com","taboola.com","outbrain.com"))!!;set(v){p.edit().putStringSet("deny",v).apply()}
 fun allowed(h:String)=allow.any{h==it||h.endsWith(".$it")}
 fun blocked(h:String)=popupBlock&&deny.any{h==it||h.endsWith(".$it")}
}
class SettingsScreen(private val c:Context,private val p:TvSettings,private val clearData:()->Unit = {}){
 fun show(done:()->Unit){
  val box=LinearLayout(c).apply{orientation=1;setPadding(24,8,24,8)}
  fun field(label:String,value:String):EditText{box.addView(TextView(c).apply{text=label});return EditText(c).apply{setText(value);box.addView(this)}}
  val url=field("Start URL",p.url);val allow=field("Allowed domains",p.allow.joinToString(","));val deny=field("Blocked ad domains",p.deny.joinToString(","));val css=field("Overlay CSS selectors",p.css.joinToString(","));val zoom=field("Text zoom 75-150",p.zoom.toString());box.addView(Button(c).apply{text="Clear WebView cookies and cache";setOnClickListener{clearData()}})
  val pop=CheckBox(c).apply{text="Block pop-ups / ad hosts";isChecked=p.popupBlock;box.addView(this)}
  val js=CheckBox(c).apply{text="JavaScript enabled";isChecked=p.js;box.addView(this)}
  val auto=CheckBox(c).apply{text="Autoplay";isChecked=p.autoplay;box.addView(this)}
  val dialogs=CheckBox(c).apply{text="Native JavaScript dialogs";isChecked=p.dialogs;box.addView(this)}
  val labels=arrayOf("Built-in","VLC","MX Player","System chooser");val values=arrayOf("internal","vlc","mx","chooser");var selected=values.indexOf(p.player).coerceAtLeast(0)
  box.addView(Button(c).apply{text="Player: "+labels[selected];setOnClickListener{AlertDialog.Builder(c).setItems(labels){_,i->selected=i;text="Player: "+labels[i]}.show()}})
  AlertDialog.Builder(c).setTitle("Settings").setView(ScrollView(c).apply{addView(box)}).setPositiveButton("Save"){_,_->p.url=url.text.toString();p.css=css.text.split(",").map{it.trim()}.filter{it.isNotBlank()}.toSet();p.zoom=zoom.text.toString().toIntOrNull()?:100;p.allow=allow.text.split(",").map{it.trim().lowercase()}.filter{it.isNotBlank()}.toSet();p.deny=deny.text.split(",").map{it.trim().lowercase()}.filter{it.isNotBlank()}.toSet();p.popupBlock=pop.isChecked;p.js=js.isChecked;p.autoplay=auto.isChecked;p.dialogs=dialogs.isChecked;p.player=values[selected];done()}.setNegativeButton("Cancel",null).show()
 }
}