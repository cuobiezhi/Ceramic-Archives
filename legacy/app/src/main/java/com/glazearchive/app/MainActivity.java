package com.glazearchive.app;
import android.app.Activity; import android.os.Bundle; import android.webkit.WebView; import android.webkit.WebChromeClient; import android.webkit.JavascriptInterface; import android.content.Intent; import android.graphics.Color; import java.io.OutputStream; import java.nio.charset.StandardCharsets;
public class MainActivity extends Activity {
 android.widget.FrameLayout frame; long backAt; WebView web; String pending;
 @Override public void onCreate(Bundle b){super.onCreate(b); if(b!=null)pending=b.getString("pending"); web=new WebView(this); web.setOverScrollMode(android.view.View.OVER_SCROLL_NEVER); web.setBackgroundColor(Color.WHITE); web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true); web.getSettings().setAllowFileAccess(false); web.getSettings().setAllowContentAccess(false); web.setWebChromeClient(new PhotoChooser()); web.addJavascriptInterface(new Bridge(),"Native"); frame=new android.widget.FrameLayout(this); frame.setBackgroundColor(Color.rgb(45,45,46)); frame.addView(web); getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE); if(android.os.Build.VERSION.SDK_INT>=30){getWindow().setDecorFitsSystemWindows(false);frame.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets bars=i.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout()|android.view.WindowInsets.Type.ime());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return android.view.WindowInsets.CONSUMED;});getWindow().getDecorView().setSystemUiVisibility(0);} setContentView(frame);frame.requestApplyInsets();web.loadUrl("file:///android_asset/index.html"); }
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b); if(pending!=null && pending.length()<64000)b.putString("pending",pending);}
 @Override public void onBackPressed(){web.evaluateJavascript("typeof appBack==='function' && appBack()",result->{if("true".equals(result)){backAt=0;return;}long now=android.os.SystemClock.elapsedRealtime();if(backAt>0 && now-backAt<2200){backAt=0;moveTaskToBack(true);}else{backAt=now;android.widget.Toast.makeText(this,english?"Go back again to exit":"再返回一次，回到桌面",android.widget.Toast.LENGTH_SHORT).show();}});}
 @Override protected void onPause(){backAt=0;super.onPause();}
 @Override public void onConfigurationChanged(android.content.res.Configuration config){super.onConfigurationChanged(config);if(web!=null)web.evaluateJavascript("if(typeof theme==='function')theme()",null);}
 volatile boolean english; class Bridge { @JavascriptInterface public void language(boolean en){english=en;}  @JavascriptInterface public boolean nightMode(){return (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;}
 @JavascriptInterface public void bars(boolean immersive, boolean dark){runOnUiThread(()->{int paper=dark?0xff1c1e22:0xffffffff, bar=immersive?paper:0xff303136;frame.setBackgroundColor(bar);web.setBackgroundColor(paper);getWindow().setStatusBarColor(bar);getWindow().setNavigationBarColor(bar);int flags=getWindow().getDecorView().getSystemUiVisibility();int mask=android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;if(android.os.Build.VERSION.SDK_INT>=26)mask|=android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;getWindow().getDecorView().setSystemUiVisibility(immersive&&!dark?flags|mask:flags&~mask);});}
 @JavascriptInterface public void save(String data,String name){runOnUiThread(()->{pending=data; Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType(name.endsWith(".csv")?"text/csv":"application/json");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,name);startActivityForResult(i,1);});} @JavascriptInterface public void restore(){runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,2);});} }

 private android.webkit.ValueCallback<android.net.Uri[]> chooser;
 private android.net.Uri captureUri;

 private class PhotoChooser extends WebChromeClient {
  @Override public boolean onShowFileChooser(WebView view, android.webkit.ValueCallback<android.net.Uri[]> callback, FileChooserParams params){
   if(chooser!=null || !"file:///android_asset/index.html".equals(view.getUrl())){
    callback.onReceiveValue(null);
    return true;
   }
   chooser=callback;
   try{
    if(params.isCaptureEnabled()){
     java.io.File dir=new java.io.File(getCacheDir(),"capture");
     if(!dir.isDirectory()&&!dir.mkdirs())throw new java.io.IOException();
     java.io.File[] previous=dir.listFiles();
     if(previous!=null)for(java.io.File file:previous)
      if(file.lastModified()<System.currentTimeMillis()-86400000L)file.delete();
     java.io.File photo=java.io.File.createTempFile("tile-", ".jpg",dir);
     captureUri=androidx.core.content.FileProvider.getUriForFile(MainActivity.this,getPackageName()+".photos",photo);
     Intent camera=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
     camera.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,captureUri);
     camera.setClipData(android.content.ClipData.newRawUri("tile",captureUri));
     camera.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
     startActivityForResult(camera,32);
    }else{
     Intent gallery=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
     gallery.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,params.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);
     startActivityForResult(gallery,31);
    }
   }catch(Exception ex){
    finishPhoto(32,RESULT_CANCELED,null);
    android.widget.Toast.makeText(MainActivity.this,english?"Photo picker unavailable":"无法打开相机或图库",0).show();
   }
   return true;
  }
 }

 private void finishPhoto(int request,int result,Intent data){
  android.webkit.ValueCallback<android.net.Uri[]> cb=chooser;
  chooser=null;
  android.net.Uri camera=captureUri;
  captureUri=null;
  if(camera!=null)revokeUriPermission(camera,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
  if(cb==null)return;
  java.util.ArrayList<android.net.Uri> images=new java.util.ArrayList<>();
  if(result==RESULT_OK){
   if(request==32 && camera!=null)images.add(camera);
   else if(request==31 && data!=null){
    android.content.ClipData items=data.getClipData();
    for(int i=0;i<(items==null?1:items.getItemCount());i++){
     android.net.Uri uri=items==null?data.getData():items.getItemAt(i).getUri();
     if(uri==null||!"content".equals(uri.getScheme())||(getPackageName()+".photos").equals(uri.getAuthority()))continue;
     try{
      String type=getContentResolver().getType(uri);
      if(type!=null&&type.startsWith("image/"))images.add(uri);
     }catch(SecurityException ignored){}
    }
   }
  }
  cb.onReceiveValue(images.isEmpty()?null:images.toArray(new android.net.Uri[0]));
 }
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==31||r==32){finishPhoto(r,c,d);return;}if(c!=RESULT_OK||d==null)return;try{if(r==1){if(pending==null)throw new IllegalStateException();try(OutputStream o=getContentResolver().openOutputStream(d.getData())){o.write(pending.getBytes(StandardCharsets.UTF_8));} pending=null; android.widget.Toast.makeText(this,english?"Exported":"已导出",0).show();}else if(r==2){try(java.io.InputStream in=getContentResolver().openInputStream(d.getData());java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>20000000)throw new Exception("too large");}web.evaluateJavascript("restoreData("+org.json.JSONObject.quote(out.toString("UTF-8"))+")",null);}}}catch(Exception e){android.widget.Toast.makeText(this,english?"File operation failed":"文件操作失败",0).show();}}
}
