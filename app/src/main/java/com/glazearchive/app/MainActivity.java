package com.glazearchive.app;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.text.*;
import android.text.InputFilter;
import android.util.AtomicFile;
import android.view.*;
import android.widget.*;
import androidx.viewpager.widget.*;
import androidx.core.content.FileProvider;
import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;
import org.json.*;
import static com.glazearchive.app.Archive.*;

public class MainActivity extends Activity {
 static final int WHITE=-1,INK=0xff292b2d,FOG=0xffeff0f6,BLUE=0xff4558c8;
 static final int[] COLORS={0xffd9b8f3,0xffdff37d,BLUE,0xffee5e37};
 static final String[] TITLES={"我的试片","泥料库","釉料库","烧制记录","设置"},TABS={"试片","泥料","釉料","烧制","设置"};
 static final String[] HUES="白 灰 黑 红 橙 黄 绿 青 蓝 紫 棕 花 透明".split(" ");
 static final int[] TINT={0xfff7f5ef,0xff989ca3,0xff383941,0xffbc6265,0xffd88b60,0xffdcb958,0xff76966d,0xff62a6a0,0xff647fba,0xff987baf,0xff906653,FOG,FOG};
 int bg,fg,field,muted,tab; boolean en,dark,editing,busy;
 SharedPreferences prefs; Archive db; JSONObject words;
 ViewPager pager; LinearLayout root; AtomicFile store;
 String[] filter={"","","","",""}; int sort;
 interface Action<T>{void run(T value);}
 int d(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
 String tr(String s){return en?words.optString(s,s):s;}
 String t(String zh,String eng){return en?eng:zh;}
 public void onCreate(Bundle state){
  super.onCreate(state);
  prefs=getSharedPreferences("display",0);
  store=new AtomicFile(new File(getFilesDir(),"archive.json"));
  try{
   words=new JSONObject(read(getResources().openRawResource(R.raw.words)));
   try{db=new Archive(read(store.openRead()));}catch(FileNotFoundException ex){if(store.getBaseFile().exists())throw ex;db=new Archive();}
   home();
  }catch(Exception e){new AlertDialog.Builder(this).setMessage("读取档案失败，已停止写入。Archive read error.").setCancelable(false).setPositiveButton("OK",(a,b)->finish()).show();}
 }
 String read(InputStream input)throws IOException{
  try(Reader r=new InputStreamReader(input,"UTF-8")){StringBuilder s=new StringBuilder();char[] b=new char[8192];int n;while((n=r.read(b))!=-1)s.append(b,0,n);return s.toString().replaceFirst("^\ufeff","");}
 }
 void commit(Archive next){commit(next,this::home);}
 AtomicFile previous(){return new AtomicFile(new File(getFilesDir(),"before-import.json"));}
 boolean hasRecords(){for(int i=0;i<4;i++)if(db.table(i).length()>0)return true;return array(db.root,"curvePresets").length()>0;}
 void restore(Archive next){
  if(busy)return;
  if(!hasRecords()){commit(next);return;}
  busy=true;
  new Thread(()->{
   AtomicFile backup=previous();FileOutputStream out=null;
   try(InputStream in=store.openRead()){
    out=backup.startWrite();byte[] buf=new byte[32768];int n;
    while((n=in.read(buf))!=-1)out.write(buf,0,n);
    backup.finishWrite(out);
    runOnUiThread(()->{busy=false;commit(next);});
   }catch(Exception e){if(out!=null)backup.failWrite(out);runOnUiThread(()->{busy=false;msg("保存失败，存储空间可能不足");});}
  }).start();
 }
 void commit(Archive next,Runnable after){
  if(busy)return;busy=true;
  new Thread(()->{
   FileOutputStream out=null;
   try{
    String json=next.root.toString();if(json==null)throw new IOException();
    out=store.startWrite();out.write(json.getBytes("UTF-8"));store.finishWrite(out);
    runOnUiThread(()->{busy=false;db=next;after.run();});
   }catch(Exception e){if(out!=null)store.failWrite(out);runOnUiThread(()->{busy=false;msg("保存失败，存储空间可能不足");});}
  }).start();
 }
 void msg(String s){Toast.makeText(this,tr(s),Toast.LENGTH_SHORT).show();}
 void ask(String title,Runnable yes){new AlertDialog.Builder(this,dark?4:5).setMessage(tr(title)).setNegativeButton(tr("取消"),null).setPositiveButton(tr("完成"),(a,b)->yes.run()).show();}
 GradientDrawable round(int c,int radius,int stroke){
  GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(d(radius));if(stroke!=0)g.setStroke(Math.max(1,d(1)),stroke);return g;
 }
 LinearLayout box(boolean row){LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);if(row)l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 LinearLayout col(){return box(false);}
 LinearLayout row(){return box(true);}
 <V extends View> V add(LinearLayout l,V v,int width,int height,float weight,int gap){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(width,height,weight);
  if(l.getOrientation()==0)p.leftMargin=d(gap);else p.topMargin=d(gap);
  l.addView(v,p);return v;
 }
 <V extends View> V full(LinearLayout l,V v,int gap){return add(l,v,-1,-2,0,gap);}
 <V extends View> V flex(LinearLayout l,V v,int gap){return add(l,v,0,-2,1,gap);}
 TextView txt(String s,int size,int color){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setIncludeFontPadding(false);
  v.setTypeface(Typeface.create(size>=19?"sans-serif-medium":"sans-serif",0));return v;
 }
 void line(TextView v){v.setSingleLine();v.setEllipsize(TextUtils.TruncateAt.END);}
 TextView btn(String s,boolean solid,Runnable action){
  TextView v=txt(tr(s),14,solid?bg:fg);v.setGravity(17);v.setPadding(d(12),d(8),d(12),d(8));v.setMinHeight(d(38));
  v.setBackground(round(solid?fg:0,32,solid?0:fg));v.setOnClickListener(x->action.run());return v;
 }
 TextView label(LinearLayout l,String s){return full(l,txt(tr(s),15,fg),18);}
 EditText input(String v,String hint){
  EditText e=new EditText(this);e.setSingleLine();e.setText(v);e.setHint(tr(hint));e.setTextSize(16);e.setTextColor(fg);e.setHintTextColor(muted);e.setMinHeight(d(48));
  e.setPadding(d(17),d(10),d(17),d(10));e.setBackground(round(field,26,0));e.setOnFocusChangeListener((x,b)->x.setBackground(round(field,26,b?dark?FOG:BLUE:0)));return e;
 }
 void watch(EditText e,Action<String> f){e.addTextChangedListener(new TextWatcher(){
  public void beforeTextChanged(CharSequence a,int b,int c,int d){}
  public void onTextChanged(CharSequence a,int b,int c,int d){f.run(a.toString());}
  public void afterTextChanged(Editable e){}
 });}
 ScrollView scroll(View v){ScrollView s=new ScrollView(this);s.setOverScrollMode(2);s.setVerticalScrollBarEnabled(false);s.addView(v);return s;}
 void popup(String title,View content){
  Dialog dialog=new Dialog(this);LinearLayout l=col();l.setPadding(d(20),d(18),d(20),d(18));l.setBackground(round(bg,28,0));
  if(!title.isEmpty())full(l,txt(tr(title),21,fg),0);
  full(l,content,14);dialog.setContentView(scroll(l));dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));dialog.show();dialog.getWindow().setLayout(getResources().getDisplayMetrics().widthPixels-d(32),-2);
  content.setTag(dialog);
 }
 void dismiss(View v){((Dialog)v.getTag()).dismiss();}
 TextView choice(String value,List<String> items,Action<String> change){
  TextView v=btn("",false,()->{});v.setGravity(19);v.setMinHeight(d(48));v.setBackground(round(field,26,0));line(v);
  Action<String> update=s->{v.setTag(s);v.setText((s.isEmpty()?tr("请选择"):tr(s))+"   ⌄");};update.run(value);
  v.setOnClickListener(x->{LinearLayout menu=col();for(String s:items){
   TextView item=btn(s.isEmpty()?"请选择":s,s.equals(v.getTag()),()->{dismiss(menu);update.run(s);change.run(s);});
   full(menu,item,6);
  }popup("",menu);});return v;
 }
 Switch toggle(String name,boolean on,Action<Boolean> action){
  Switch s=new Switch(this);s.setText(tr(name));s.setTextColor(fg);s.setPadding(d(18),0,d(18),0);s.setMinHeight(d(50));s.setBackground(round(field,28,0));s.setChecked(on);
  s.setTrackTintList(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{BLUE,0xffb9bac1}));s.setThumbTintList(android.content.res.ColorStateList.valueOf(WHITE));s.setOnCheckedChangeListener((x,b)->action.run(b));return s;
 }
 public void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);if(!editing)home();}
 void home(){
  editing=false;photoResult=null;
  en=prefs.getBoolean("en",false);String mode=prefs.getString("theme","跟随系统");
  dark=mode.equals("深色")||mode.equals("跟随系统")&&(getResources().getConfiguration().uiMode&48)==32;
  fg=dark?FOG:INK;bg=dark?0xff1c1e22:WHITE;field=dark?0xff333539:FOG;muted=dark?0xffb9bdc7:0xff686b74;
  root=col();root.setBackgroundColor(bg);root.setFitsSystemWindows(true);getWindow().setStatusBarColor(prefs.getBoolean("immersive",true)?bg:INK);getWindow().setNavigationBarColor(bg);
  getWindow().getDecorView().setSystemUiVisibility(dark?0:(prefs.getBoolean("immersive",true)?8192:0)|(Build.VERSION.SDK_INT>=26?16:0));
  pager=new ViewPager(this);pager.setOverScrollMode(2);
  pager.setAdapter(new PagerAdapter(){
   public int getCount(){return 5;}
   public boolean isViewFromObject(View v,Object o){return v==o;}
   public Object instantiateItem(ViewGroup group,int i){View v=i==4?settings():new Page(i).layout;group.addView(v);return v;}
   public void destroyItem(ViewGroup g,int i,Object o){g.removeView((View)o);}
  });
  pager.setCurrentItem(tab,false);add(root,pager,-1,0,1,0);dock();setContentView(root);
 }
 void dock(){
  LinearLayout bar=new LinearLayout(this){
   protected void onDraw(Canvas c){
    super.onDraw(c);float w=(getWidth()-2*d(6))/5f,x=d(6)+w*(pos+.5f),r=(float)Math.sin(Math.PI*(pos%1))*w*.16f;
    Paint p=new Paint(1);p.setColor(0xff46484b);c.drawRoundRect(x-w*.49f-r,d(6),x+w*.49f+r,getHeight()-d(6),d(30),d(30),p);
   }
  };
  bar.setWillNotDraw(false);bar.setBackground(round(INK,40,0));bar.setPadding(d(6),d(6),d(6),d(6));pos=tab;
  for(int j=0;j<5;j++){
   int i=j;LinearLayout slot=col();slot.setGravity(17);slot.setAlpha(tab==i?1:.62f);
   add(slot,new Art(i,"",WHITE),d(26),d(26),0,0);full(slot,txt(tr(TABS[i]),11,WHITE),2).setGravity(17);
   slot.setOnClickListener(x->{if(editing)ask("放弃未保存的修改并返回？",()->{tab=i;home();});else pager.setCurrentItem(i,true);});
   add(bar,slot,0,-1,1,0);
  }
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,d(70));p.setMargins(d(15),d(5),d(15),d(10));root.addView(bar,p);
  if(!editing)pager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener(){
   public void onPageSelected(int i){tab=i;}
   public void onPageScrolled(int i,float f,int px){pos=i+f;bar.invalidate();for(int j=0;j<5;j++)bar.getChildAt(j).setAlpha(1-.38f*Math.min(1,Math.abs(j-pos)));}
  });
 }
 float pos;
 public void onBackPressed(){if(busy)return;if(editing)ask("放弃未保存的修改并返回？",this::home);else if(tab!=0)pager.setCurrentItem(0);else super.onBackPressed();}

 void guide(LinearLayout layout){
  full(layout,txt(tr("我的试片"),34,fg),0);
  LinearLayout steps=col();add(layout,scroll(steps),-1,0,1,20);
  int missing=0,ready=0;
  for(int p=1;p<=3;p++)if(db.table(p).length()>0)ready++;else if(missing==0)missing=p;
  int next=missing;
  full(steps,txt(t("首块试片建档准备","Prepare your first tile")+"    "+ready+" / 3",18,fg),5);
  full(steps,txt(tr(next==0?"材料与窑次已齐备，可以创建第一块试片。":"建档前，先准备泥料、釉料和烧制记录。"),15,muted),10);
  for(int j=1;j<=3;j++){
   int p=j,ink=p==3?WHITE:INK;
   LinearLayout card=full(steps,row(),12);card.setPadding(d(20),d(20),d(20),d(20));
   card.setBackground(round(COLORS[p==1?1:p==2?0:3],28,0));
   LinearLayout body=flex(card,col(),0);
   full(body,txt("0"+p+"    /    "+db.table(p).length()+t(" 条"," records"),14,ink),0);
   full(body,txt(tr(TITLES[p]),24,ink),8);
   add(card,new Art(p,"",ink),d(50),d(50),0,0);card.setOnClickListener(x->pager.setCurrentItem(p));
  }
  full(steps,btn(next==0?"创建试片":t("新增","Add ")+tr(TABS[next]),true,()->{if(next==0)batch();else{tab=next;edit(next,null);}}),20);
  full(steps,btn(t("从旧版 JSON 备份导入","Import legacy JSON backup"),false,()->launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),11)),12);
 }
 class Page {
  int p;LinearLayout layout=col(),tools=row();ListView list=new ListView(MainActivity.this);
  Set<String> selected=new HashSet<>();boolean manage;String query="";
  Page(int page){
   p=page;layout.setPadding(d(18),d(16),d(18),0);
   if(p==0&&db.table(0).length()==0){guide(layout);return;}
   LinearLayout head=full(layout,row(),0);flex(head,txt(tr(TITLES[p]),34,fg),0);
   TextView plus=add(head,btn("＋",true,()->{if(p==0)batch();else edit(p,null);}),d(48),d(48),0,0);
   plus.setPadding(0,0,0,0);plus.setTextSize(26);plus.setContentDescription(tr("新增档案"));
   if(p==2)plus.setOnTouchListener(new View.OnTouchListener(){
    boolean fired;Runnable run=()->{fired=true;bulk();};
    public boolean onTouch(View v,MotionEvent e){
     if(e.getAction()==0){fired=false;v.postDelayed(run,1400);}
     if(e.getAction()==1||e.getAction()==3){v.removeCallbacks(run);if(!fired&&e.getAction()==1)v.performClick();}return true;
    }
   });
   LinearLayout search=full(layout,row(),16);EditText q=flex(search,input("",p==0?"搜索编号、泥料或釉料":"搜索名称或编号"),0);
   watch(q,s->{query=s.trim().toLowerCase(Locale.ROOT);refresh();});
   if(p==0){Art icon=add(search,new Art(5,"",fg),d(34),d(38),0,10);icon.setContentDescription(tr("筛选与排序"));icon.setOnClickListener(x->filters());}
   full(layout,tools,14);list.setDivider(null);list.setSelector(new ColorDrawable(0));list.setOverScrollMode(2);list.setVerticalScrollBarEnabled(false);
   add(layout,list,-1,0,1,10);refresh();
  }
  void filters(){
   LinearLayout l=col();
   for(int j=1;j<=4;j++){
    int i=j;ArrayList<String> opts=new ArrayList<>();opts.add("全部");
    if(i==4)opts.addAll(Arrays.asList(HUES));else{
     TreeSet<String> ids=new TreeSet<>();for(String k:keys(db.table(0)))ids.addAll(Arrays.asList(k.split("-",-1)[i-1].split("\\+")));opts.addAll(ids);
    }
    label(l,i==4?"釉料色调":TABS[i]);full(l,choice(filter[i].isEmpty()?"全部":filter[i],opts,s->{filter[i]=s.equals("全部")?"":s;refresh();}),5);
   }
   List<String> sorts=Arrays.asList("创建时间 ↓","创建时间 ↑","编号 A–Z","编号 Z–A");label(l,"排序");full(l,choice(sorts.get(sort),sorts,s->{sort=sorts.indexOf(s);refresh();}),5);
   full(l,btn("完成",true,()->dismiss(l)),20);popup("筛选与排序",l);
  }
  boolean match(String k){
   JSONObject r=db.get(p,k);StringBuilder text=new StringBuilder(k);
   for(String f:FIELDS[p].split(" "))text.append(' ').append(r.optString(f));
   if(p==0){
    String[] a=k.split("-",-1);
    for(int i=1;i<=3;i++){
     List<String> ids=Arrays.asList(a[i-1].split("\\+"));
     if(!filter[i].isEmpty()&&!ids.contains(filter[i]))return false;
     boolean tone=false;
     for(String id:ids){JSONObject v=db.get(i,id);text.append(" ").append(v.optString("名称")).append(" ").append(v.optString("日期"));tone|=filter[4].equals(v.optString("色调"));}
     if(i==2&&!filter[4].isEmpty()&&!tone)return false;
    }
   }
   return text.toString().toLowerCase(Locale.ROOT).contains(query);
  }
  void controls(int n){
   tools.removeAllViews();
   flex(tools,txt(manage?t("已选 ","Selected ")+selected.size():tr(p==0?"全部试片":"全部档案")+"  "+n,17,fg),0);
   if(manage)add(tools,btn("删除",false,()->{
    if(selected.isEmpty())return;
    for(String k:selected)if(db.linked(p,k)){msg(k+t(" 仍被试片引用"," is in use"));return;}
    ask(tr("删除")+" "+selected.size()+" ?",()->{Archive a=db.fork();for(String k:selected)a.table(p).remove(k);commit(a);});
   }),-2,-2,0,4);
   add(tools,btn(manage?"完成":"管理",false,()->{manage=!manage;selected.clear();controls(n);list.invalidateViews();}),-2,-2,0,6);
  }
  void refresh(){
   ArrayList<String> ids=new ArrayList<>();for(String k:keys(db.table(p)))if(match(k))ids.add(k);
   if(p==0&&sort>=2)Collections.sort(ids);
   else if(p==0)Collections.sort(ids,(a,b)->Long.compare(db.get(0,a).optLong("createdAt"),db.get(0,b).optLong("createdAt")));
   if(p!=0||sort==0||sort==3)Collections.reverse(ids);
   int rank=0;Map<String,Integer> ranks=new HashMap<>();
   if(p==0)for(String k:ids)ranks.put(k,recorded(db.get(p,k))?rank++:-1);
   controls(ids.size());
   list.setAdapter(new BaseAdapter(){
    public int getCount(){return Math.max(1,ids.size());}
    public Object getItem(int i){return ids.isEmpty()?null:ids.get(i);}
    public long getItemId(int i){return i;}
    public View getView(int i,View old,ViewGroup parent){
     if(ids.isEmpty()){
      LinearLayout blank=col();full(blank,txt(tr(db.table(p).length()==0?"还没有档案":"没有匹配的档案"),22,fg),52);
      full(blank,txt(tr(db.table(p).length()==0?"点右上角的加号，建立第一条记录。":"试试其他关键词或筛选条件。"),15,muted),10);return blank;
     }
     String k=ids.get(i);LinearLayout outer=col();outer.setPadding(d(3),d(3),d(3),d(9));
     LinearLayout card=full(outer,card(p,k,p==0?ranks.get(k):new int[]{0,1,0,3}[p]),0);
     if(selected.contains(k))outer.setBackground(round(0,30,fg));
     Runnable select=()->{manage=true;if(!selected.add(k))selected.remove(k);controls(ids.size());list.invalidateViews();};
     card.setOnLongClickListener(x->{select.run();return true;});card.setOnClickListener(x->{if(manage)select.run();else edit(p,k);});return outer;
    }
   });
  }
 }
 String join(String... parts){ArrayList<String> a=new ArrayList<>();for(String s:parts)if(!s.trim().isEmpty())a.add(s);return TextUtils.join("  ·  ",a);}
 String glazing(String ids){
  ArrayList<String> names=new ArrayList<>();for(String id:ids.split("\\+")){String name=db.get(2,id).optString("名称");names.add(id.equals("W00")?tr("不施釉"):name.isEmpty()?id:name);}return TextUtils.join(" → ",names);
 }
 LinearLayout card(int p,String k,int rank){
  int shade=rank<0?field:COLORS[rank%4],ink=rank<0?fg:rank%4>=2?WHITE:INK;
  JSONObject v=db.get(p,k);LinearLayout l=col();l.setPadding(d(19),d(18),d(19),d(18));l.setBackground(round(shade,28,0));
  LinearLayout top=full(l,row(),0),body=flex(top,col(),0);
  TextView title=full(body,txt(k,k.length()>14?21:26,ink),0);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);
  if(p==0){
   l.setMinimumHeight((int)(getResources().getDisplayMetrics().heightPixels*.30));
   String[] a=k.split("-",-1);JSONObject m=db.get(1,a[0]),f=db.get(3,a[2]);
   full(body,txt(join(m.optString("名称",a[0]),glazing(a[1])),16,ink),8);
   add(top,new Art(6,k,ink),d(74),d(88),0,5);
   String temp=f.optString("釉烧温度");if(temp.matches("\\d+(\\.\\d+)?"))temp+=" °C";
   String fi=join(f.optString("日期").split("T")[0],temp,tr(v.optString("窑内位置"))),detail=join(v.optString("施釉方式及厚度"),v.optString("缺陷"));
   for(String s:new String[]{fi,detail})if(!s.isEmpty())line(full(l,txt(s,14,ink),5));
   add(l,new View(this),-1,d(12),1,0);
   LinearLayout tags=full(l,row(),0);String flow=v.optString("流动性");
   for(String s:new String[]{v.optString("色调"),v.optString("光泽"),v.optString("表面质感"),flow.isEmpty()?"":tr("流动性")+t("",": ")+tr(flow)}){
    if(s.isEmpty())continue;tag(tags,tr(s),ink);
   }
   if(tags.getChildCount()==0)tag(tags,tr(rank<0?"待记录":"已记录"),ink);
   tags.addOnLayoutChangeListener((x,a1,b,c,e,f1,g,h,i)->{
    if(tags.getWidth()==0)return;
    int sum=0;for(int j=0;j<tags.getChildCount();j++){
     TextView chip=(TextView)tags.getChildAt(j);
     if(sum+chip.getMeasuredWidth()>tags.getWidth()-(j<tags.getChildCount()-1?28:0)){
      chip.setText("…");chip.setBackground(null);chip.setPadding(0,0,0,0);
      while(tags.getChildCount()>j+1)tags.removeViewAt(j+1);break;
     }sum+=chip.getMeasuredWidth()+d(5);
    }
   });
  }else{
   full(body,txt(p==3?v.optString("日期").replace('T',' '):v.optString("名称"),19,ink),5);
   add(top,new Art(p,"",ink),d(54),d(54),0,8);
   String data=p==3?join(v.optString("窑炉"),tr(v.optString("烧制氛围")),v.optString("釉烧温度")):join(v.optString("品牌",v.optString(p==1?"品牌型号":"来源")),tr(v.optString(p==1?"类型":"色调")),tr(v.optString(p==1?"泥胎颜色":"流动性")));
   full(l,txt(data,15,ink),16);
  }
  return l;
 }
 void tag(LinearLayout l,String s,int ink){TextView a=add(l,txt(s,13,ink),-2,-2,0,l.getChildCount()==0?0:5);line(a);a.setPadding(d(10),d(5),d(10),d(5));a.setBackground(round(0,25,ink));}

 class Art extends View {
  int kind,color;String key;
  Art(int n,String k,int c){super(MainActivity.this);kind=n;color=c;key=k;}
  protected void onDraw(Canvas c){
   float s=Math.min(getWidth(),getHeight())/100f;c.translate((getWidth()-100*s)/2,(getHeight()-100*s)/2);c.scale(s,s);
   Paint p=new Paint(1);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);
   Path a=new Path();
   switch(kind){
    case 0:c.drawRoundRect(22,8,78,92,10,10,p);c.drawCircle(50,24,5,p);c.drawLine(23,67,77,67,p);break;
    case 1:a.moveTo(14,73);a.quadTo(6,64,15,53);a.lineTo(41,22);a.quadTo(51,10,66,26);a.lineTo(88,56);a.quadTo(98,71,80,79);a.quadTo(46,90,14,73);c.drawPath(a,p);c.drawLine(31,55,47,36,p);break;
    case 2:a.moveTo(50,7);a.cubicTo(33,31,17,46,17,60);a.cubicTo(17,104,83,104,83,60);a.quadTo(83,47,50,7);c.drawPath(a,p);c.drawArc(31,43,69,79,90,80,false,p);break;
    case 3:a.moveTo(48,93);a.cubicTo(-5,78,24,37,38,29);a.lineTo(38,48);a.quadTo(62,34,52,7);a.cubicTo(93,34,101,82,48,93);c.drawPath(a,p);break;
    case 4:c.drawCircle(50,50,16,p);for(int i=0;i<8;i++){c.drawArc(15,15,85,85,12,21,false,p);c.drawArc(42,6,58,26,180,180,false,p);c.rotate(45,50,50);}break;
    case 5:for(int i=0;i<2;i++){int x=31+i*38,y=36+i*28;c.drawLine(x,14,x,y-10,p);c.drawCircle(x,y,10,p);c.drawLine(x,y+10,x,86,p);}break;
    default:
     String hue=key;int clay=0xffd5bba0;
     if(kind==6){
      String[] parts=key.split("-",-1),layers=parts[1].split("\\+");String base=db.get(1,parts[0]).optString("泥胎颜色");
      clay=base.equals("深色")?0xff80665b:base.equals("浅色")?0xffeee0cd:0xffc8a38a;
      hue=db.get(0,key).optString("色调");if(hue.isEmpty())hue=db.get(2,layers[layers.length-1]).optString("色调");
      c.rotate(9,50,50);a.addRoundRect(new RectF(17,2,83,98),9,9,Path.Direction.CW);a.addCircle(50,14,5,Path.Direction.CCW);c.clipPath(a);c.drawColor(clay);if(parts[1].equals("W00"))return;c.clipRect(17,26,83,98);c.translate(0,11);
     }
     int index=Arrays.asList(HUES).indexOf(hue);p.setStyle(Paint.Style.FILL);
     if(index!=12)c.drawColor(index<0?0xffede8df:TINT[index]);
     if(index==11){
      int[] xx={50,38,50,62},yy={38,50,62,50};
      for(int j=3;j>=0;j--){p.setColor(COLORS[j]);c.drawCircle(xx[j],yy[j],13,p);}
     }else if(index==12){
      if(kind==7)c.drawColor(FOG);
      for(int x=-400;x<500;x+=12)for(int y=-24;y<120;y+=12){
       p.setColor(((x+400+y)/12&1)==0?WHITE:kind==7?0xffbec0c6:0xff61574e);p.setAlpha(kind==7?95:(int)(255*(.40+.35*Math.max(0,Math.min(1,(x+y-32)/138f)))*.52));c.drawRect(x,y,x+12,y+12,p);
      }
     }
   }
  }
 }
 LinearLayout editor(String title){
  editing=true;root=col();root.setFitsSystemWindows(true);root.setBackgroundColor(bg);
  LinearLayout body=col();body.setPadding(d(20),d(12),d(20),d(30));TextView back=add(body,btn("←",true,this::onBackPressed),d(42),d(42),0,0);back.setPadding(0,0,0,0);back.setTextSize(22);back.setContentDescription(tr("返回档案"));
  full(body,txt(tr(title),30,fg),14);add(root,scroll(body),-1,0,1,0);dock();setContentView(root);return body;
 }
 void bulk(){
  LinearLayout l=col();EditText e=full(l,input("K",tr("编号")),0);e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1),new InputFilter.AllCaps()});
  NumberPicker wheel=full(l,new NumberPicker(new ContextThemeWrapper(this,dark?android.R.style.Theme_Material:android.R.style.Theme_Material_Light)),8);wheel.setMinValue(2);wheel.setMaxValue(10);wheel.setValue(3);
  full(l,btn("完成",true,()->{String prefix=e.getText().toString().toUpperCase(Locale.ROOT);if(!prefix.matches("[A-Z]")){msg("A–Z");return;}Archive n=db.fork();n.bulk(prefix,wheel.getValue());dismiss(l);commit(n);}),8);popup("批量建档",l);
 }
 TextView ref(int p,boolean bare){
  List<String> opts=new ArrayList<>();opts.add("");if(bare)opts.add("W00");
  for(String k:keys(db.table(p)))opts.add(k+"  "+db.get(p,k).optString(p==3?"日期":"名称"));
  TextView v=choice("",opts,s->{});v.setText(tr(p==2?"请选择釉料":"请选择")+"   ⌄");return v;
 }
 String id(TextView v){return v.getTag().toString().split(" ")[0];}
 void batch(){
  LinearLayout l=editor("批量建档");label(l,"01　固定实验条件");label(l,"泥料");TextView mud=full(l,ref(1,false),6);label(l,"烧制批次");TextView fire=full(l,ref(3,false),6);label(l,"02　选择釉料");LinearLayout groups=full(l,col(),5);
  class Groups{
   void layer(boolean newTile){
    if(!newTile&&groups.getChildCount()==0)newTile=true;
    LinearLayout group=newTile?full(groups,col(),10):(LinearLayout)groups.getChildAt(groups.getChildCount()-1);
    LinearLayout r=full(group,row(),6);flex(r,ref(2,newTile),0);add(r,btn("×",false,()->{group.removeView(r);if(group.getChildCount()==0)groups.removeView(group);}),-2,-2,0,6);
    r.setContentDescription(t("釉层 ","Layer ")+group.getChildCount());
    if(!newTile)((TextView)r.getChildAt(0)).setText(t("↑ 面釉","↑ Top glaze"));
   }
  }
  Groups g=new Groups();g.layer(true);
  LinearLayout actions=full(l,row(),16);flex(actions,btn("添加另一种釉料",false,()->g.layer(true)),0);flex(actions,btn(t("叠加另一种釉料","Layer glaze"),false,()->g.layer(false)),8);
  full(l,txt(tr("已有的试片编号会自动跳过，不覆盖历史记录。"),14,muted),15);
  full(l,btn("生成试片档案",true,()->{
   Archive n=db.fork();int count=0;
   if(id(mud).isEmpty()||id(fire).isEmpty()||groups.getChildCount()==0){msg("请选择泥料、烧制批次和釉料");return;}
   for(int i=0;i<groups.getChildCount();i++){
    LinearLayout list=(LinearLayout)groups.getChildAt(i);ArrayList<String> layers=new ArrayList<>();
    for(int j=0;j<list.getChildCount();j++){
     String k=id((TextView)((LinearLayout)list.getChildAt(j)).getChildAt(0));
     if(k.isEmpty()||k.equals("W00")&&list.getChildCount()>1){msg("请选择釉料");return;}layers.add(k);
    }
    if(n.create(id(mud),TextUtils.join("+",layers),id(fire)))count++;
   }
   msg(t("新增 ","Created: ")+count);commit(n);
  }),20);
 }
 void palette(LinearLayout l,JSONObject r){
  LinearLayout grid=full(l,col(),5);LinearLayout line=null;
  for(int i=0;i<HUES.length;i++){
   if(i%4==0)line=full(grid,row(),6);
   String h=HUES[i];FrameLayout cell=add(line,new FrameLayout(this),0,d(i==12?60:70),1,i%4==0?0:6);
   cell.setBackground(round(TINT[i],21,0));cell.setClipToOutline(true);
   if(i>=11)cell.addView(new Art(7,h,INK));
   TextView text=txt(tr(h),13,i==2||i==3||i==8||i==10?WHITE:INK);text.setPadding(d(9),0,0,d(7));text.setGravity(Gravity.BOTTOM);cell.addView(text);
   if(r.optString("色调").equals(h))cell.setForeground(round(0,21,dark?WHITE:INK));
   cell.setOnClickListener(x->{put(r,"色调",r.optString("色调").equals(h)?"":h);l.removeView(grid);palette(l,r);});
  }
 }
 void edit(int p,String old){
  JSONObject r=copy(db.get(p,old==null?"":old));
  LinearLayout l=editor(old==null?tr("新增档案"):old);
  EditText key=input(old==null?db.next(p):old,"编号");
  if(p!=0){label(l,"编号");full(l,key,6);}
  else full(l,txt((old.contains("+")?t("底釉 → 面釉：","Base → top: "):"")+glazing(old.split("-",-1)[1]),16,muted),6);
  if(p==3&&old==null){put(r,"窑炉","SHIMPO DUB-07");put(r,"烧制氛围","氧化");}
  Curve[] curve={null};
  for(String f:FIELDS[p].split(" ")){
   String value=r.optString(f);
   if(f.equals("品牌")&&!r.has(f))value=r.optString(p==1?"品牌型号":"来源");
   if(f.equals("光泽")&&value.equals("腊光"))put(r,f,value="蜡光");
   LinearLayout area=full(l,col(),0);label(area,f.equals("日期")?"烧制日期与时间":f.equals("施釉方式及厚度")?"施釉":f);
   String options="";
   switch(f){
    case "色调":palette(area,r);continue;
    case "烧制氛围":
     Switch atmosphere=full(area,toggle(value,!value.equals("还原"),b->{}),7);atmosphere.setOnCheckedChangeListener((x,b)->{put(r,f,b?"氧化":"还原");x.setText(tr(r.optString(f)));});continue;
    case "升温曲线":curve[0]=new Curve(area,r);continue;
    case "施釉方式及厚度":application(area,r);continue;
    case "泥胎颜色":options=" 浅色 中性 深色";break;
    case "流动性":options=" 无 弱 中 强";break;
    case "遮盖力":options=" 强 中 弱";break;
    case "窑内位置":options=" 上层 中层 下层";break;
    case "光泽":options=" 无光 蜡光 丝光 柔光 亮光";break;
   }
   if(!options.isEmpty())full(area,choice(value,Arrays.asList(options.split(" ")),s->put(r,f,s)),6);
   else{
    EditText e=full(area,input(value,f.equals("日期")?"YYYY-MM-DDTHH:mm":""),6);watch(e,s->put(r,f,s));
    if(f.equals("日期")){e.setFocusable(false);e.setOnClickListener(x->{Calendar c=Calendar.getInstance();
     try{c.setTime(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm",Locale.ROOT).parse(e.getText().toString()));}catch(Exception ignored){}
     new DatePickerDialog(this,(a,y,m,d)->new TimePickerDialog(this,(z,h,min)->e.setText(String.format(Locale.ROOT,"%04d-%02d-%02dT%02d:%02d",y,m+1,d,h,min)),c.get(11),c.get(12),true).show(),c.get(1),c.get(2),c.get(5)).show();});}
    if("备注 配方及比例 烧成特性".contains(f)){e.setSingleLine(false);e.setMinLines(3);e.setGravity(51);}
    if(f.equals("缺陷"))full(area,txt(t("针孔：细小开口凹孔 · 起泡：鼓包或破泡坑 · 缩釉：局部露胎 · 开片：细密裂纹 · 剥釉：边缘崩釉 · 流釉：下淌积釉 · 橘皮：密布浅凹","Pinholes: open pits · Blisters: bubbles · Crawling: bare patches · Crazing: fine cracks · Shivering: flaking · Running: drips · Orange peel: dimples"),13,muted),8);
    if(f.equals("备注"))photos(area,r);
   }
  }
  full(l,btn("保存记录",true,()->{
   String id=p==0?old:key.getText().toString().trim().toUpperCase(Locale.ROOT);
   if(!db.valid(p,old,id)){msg("编号格式不正确、已存在或为保留编号");return;}
   if(curve[0]!=null&&!curve[0].save())return;
   Action<Boolean> save=sync->{Archive n=db.fork();try{n.save(p,old,id,r,sync);commit(n);}catch(IllegalArgumentException ex){msg(t("编号冲突：","Conflict: ")+ex.getMessage());}};
   if(old!=null&&!old.equals(id)&&db.linked(p,old))new AlertDialog.Builder(this,dark?4:5).setMessage(t("同步修改所有相关试片编号？","Update all linked sample IDs?")).setPositiveButton(t("同步","Sync"),(a,b)->save.run(true)).setNegativeButton(t("仅改档案","Record only"),(a,b)->save.run(false)).setNeutralButton(tr("取消"),null).show();
   else save.run(false);
  }),24);full(l,btn("取消",false,this::onBackPressed),10);
 }
 void application(LinearLayout l,JSONObject r){
  TextView value=txt("",15,fg);SeekBar bar=new SeekBar(this);bar.setMax(4);bar.setProgress(Math.max(0,r.optInt("厚度",1)-1));
  Runnable update=()->{String m=r.optString("施釉方式");bar.setEnabled(!m.isEmpty());String amt=(bar.getProgress()+1)+(m.equals("刷釉")?" 层":" mm");value.setText(m.isEmpty()?tr("请选择方式"):tr("厚度")+"  "+amt.replace("层",t("层","coats")));};
  Runnable apply=()->{String m=r.optString("施釉方式");put(r,"厚度",m.isEmpty()?"":bar.getProgress()+1);put(r,"施釉方式及厚度",m.isEmpty()?"":m+" "+r.optString("厚度")+(m.equals("刷釉")?" 层":" mm"));update.run();};
  full(l,choice(r.optString("施釉方式"),Arrays.asList("","浸釉","淋釉","刷釉","喷釉"),s->{put(r,"施釉方式",s);apply.run();}),6);full(l,value,10);full(l,bar,8);update.run();
  bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar v,int n,boolean from){if(from)apply.run();}public void onStartTrackingTouch(SeekBar v){}public void onStopTrackingTouch(SeekBar v){}});
 }

 class Curve {
  JSONObject record;LinearLayout stages,preview;ArrayList<JSONObject> rows=new ArrayList<>();ArrayList<TextView> arrows=new ArrayList<>();
  Curve(LinearLayout l,JSONObject r){
   record=r;LinearLayout buttons=full(l,row(),10);
   flex(buttons,btn("应用预设",false,this::presets),0);flex(buttons,btn("另存为预设",false,this::preset),6);
   stages=full(l,col(),8);
   full(l,btn("＋ 添加阶段",false,()->{if(!rows.isEmpty()&&rows.get(rows.size()-1).optBoolean("room"))rows.add(rows.size()-1,new JSONObject());else rows.add(new JSONObject());render();}),12);
   preview=full(l,col(),10);loadRows(array(r,"stages"));
  }
  void loadRows(JSONArray a){rows.clear();for(int i=0;i<a.length();i++)rows.add(copy(a.optJSONObject(i)));render();}
  JSONArray data(){
   JSONArray a=new JSONArray();double prev=0;
   for(JSONObject r:rows){
    int m=r.optInt("minutes");double temp=r.optDouble("temp");
    if(m<1||r.optDouble("minutes")!=m||Double.isNaN(temp)||Double.isInfinite(temp)||temp<0||temp>10000||r.optBoolean("room")&&(prev<=50||r!=rows.get(rows.size()-1)))return null;
    JSONObject s=copy(r);put(s,"minutes",m);put(s,"temp",temp);a.put(s);prev=temp;
   }return a;
  }
  boolean save(){
   JSONArray a=data();if(a==null){msg("请填写每段时长（正整数分钟）和温度");return false;}
   if(a.length()>0||record.has("stages")){
    put(record,"stages",a);ArrayList<String> text=new ArrayList<>();
    for(JSONObject r:rows)text.add(hours(r.optInt("minutes"),false)+" → "+(r.optBoolean("room")?"室温":r.optString("temp")+"℃"));
    put(record,"升温曲线",TextUtils.join("；",text));
   }return true;
  }
  void presets(){
   LinearLayout l=col();JSONArray a=array(db.root,"curvePresets");
   for(int i=0;i<a.length();i++){
    int j=i;JSONObject p=a.optJSONObject(i);LinearLayout row=full(l,row(),6);
    flex(row,btn(p.optString("name"),false,()->ask("替换当前升温曲线？",()->{dismiss(l);loadRows(array(p,"stages"));})),0);
    add(row,btn("×",false,()->ask("删除此预设？已保存的烧制记录不会改变。",()->{JSONArray b=new JSONArray();for(int k=0;k<a.length();k++)if(k!=j)b.put(a.opt(k));Archive n=db.fork();put(n.root,"curvePresets",b);commit(n,()->dismiss(l));})),-2,-2,0,6);
   }
   if(a.length()==0){msg(t("暂无预设","No presets"));return;}popup("应用预设",l);
  }
  void preset(){
   JSONArray a=data();if(a==null||a.length()==0){msg("请先填写完整的升温阶段。");return;}
   LinearLayout l=col();EditText e=full(l,input("","预设名称"),0);
   full(l,btn("保存预设",true,()->{
    String name=e.getText().toString().trim();if(name.isEmpty())return;
    JSONArray before=array(db.root,"curvePresets"),after=new JSONArray();
    for(int i=0;i<before.length();i++)if(!before.optJSONObject(i).optString("name").equals(name))after.put(before.opt(i));
    boolean exists=after.length()!=before.length();after.put(put(put(new JSONObject(),"name",name),"stages",a));
    Runnable store=()->{Archive n=db.fork();put(n.root,"curvePresets",after);commit(n,()->dismiss(l));};
    if(exists)ask("覆盖同名预设？",store);else store.run();
   }),10);popup("保存预设",l);
  }
  void render(){
   stages.removeAllViews();arrows.clear();
   for(int i=0;i<rows.size();i++){
    JSONObject r=rows.get(i);LinearLayout h=full(stages,row(),16);TextView number=add(h,txt(t("第"+(i+1)+"段","Stage "+(i+1)),16,fg),-2,-2,0,0);
    number.setMinWidth((int)number.getPaint().measureText(t("第"+rows.size()+"段","Stage "+rows.size())));
    TextView arrow=add(h,txt("",19,fg),d(24),-2,0,4);arrow.setGravity(17);arrows.add(arrow);
    LinearLayout line=full(stages,row(),6);
    for(String key:new String[]{"minutes","temp"}){
     boolean temp=key.equals("temp"),room=temp&&r.optBoolean("room");LinearLayout field=flex(line,col(),temp?6:0);
     full(field,txt(tr(temp?"终温（℃）":"时长（分）"),14,fg),0);EditText v=full(field,input(room?tr("室温"):r.optString(key),""),6);
     v.setEnabled(!room);if(!room)v.setInputType(temp?8194:2);watch(v,s->{put(r,key,s);draw();});
    }
    add(line,btn("×",false,()->{rows.remove(r);render();}),-2,-2,0,6);
    if(i==rows.size()-1&&i>0)full(stages,toggle("室温",r.optBoolean("room"),on->{put(r,"room",on);put(r,"temp",on?50:"");render();}),8);
   }draw();
  }
  void draw(){
   preview.removeAllViews();double last=40;
   for(int i=0;i<rows.size();i++){double current=rows.get(i).optDouble("temp");arrows.get(i).setText(current>last?"↑":current<last?"↓":"→");last=current;}
   if(rows.isEmpty()||data()==null)return;
   add(preview,new Plot(rows),-1,d(236),0,12);cells(tr("阶段"),tr("终温"),tr("时长"),tr("累计"));
   int sum=0;for(int i=0;i<rows.size();i++){
    JSONObject r=rows.get(i);int m=r.optInt("minutes");sum+=m;
    cells((i+1)+"  "+arrows.get(i).getText(),r.optBoolean("room")?tr("室温"):r.optString("temp")+"°",hours(m,en),hours(sum,en));
   }
  }
  void cells(String... values){
   LinearLayout line=full(preview,row(),0);
   for(String s:values){TextView e=add(line,txt(s,13,fg),0,-1,1,0);e.setGravity(17);e.setPadding(0,d(10),0,d(10));}
   add(preview,new View(MainActivity.this),-1,1,0,0).setBackgroundColor(field);
  }
 }
 class Plot extends View {
  List<JSONObject> stages;
  Plot(List<JSONObject> list){super(MainActivity.this);stages=list;}
  protected void onDraw(Canvas c){
   float total=0,max=0;
   for(JSONObject r:stages){total+=r.optInt("minutes");max=Math.max(max,(float)r.optDouble("temp"));}
   int hours=Math.max(1,(int)Math.ceil(total/60)),tick=Math.max(1,(int)Math.ceil(hours/8.0)),step=Math.max(50,50*(int)Math.ceil(max/350));max=step*(float)Math.ceil((max+1)/step);
   float x0=d(36),y0=getHeight()-d(36),w=getWidth()-x0-d(14),h=y0-d(34);
   Paint p=new Paint(1);p.setTextSize(d(10));p.setColor(muted);p.setTextAlign(Paint.Align.RIGHT);
   c.drawText("°C",x0-d(6),d(16),p);
   for(int n=0;n<=max;n+=step)c.drawText(""+n,x0-d(5),y0-n*h/max+d(3),p);
   p.setTextAlign(Paint.Align.CENTER);for(int n=0;n<=hours;n+=tick)c.drawText(""+n,x0+n*w/hours,y0+d(14),p);
   c.drawText(tr("累计时间 · 小时"),x0+w/2,y0+d(30),p);
   c.drawLine(x0,y0-h,x0,y0,p);c.drawLine(x0,y0,x0+w,y0,p);
   Path path=new Path();path.moveTo(x0,y0);float prev=x0,py=y0,min=0;List<RectF> boxes=new ArrayList<>();
   for(JSONObject r:stages){
    min+=r.optInt("minutes");float temp=(float)r.optDouble("temp"),x=x0+min*w/(hours*60f),y=y0-temp*h/max;
    boolean room=r.optBoolean("room");
    if(room)path.cubicTo(prev+(x-prev)*.14f,py+(y-py)*.68f,prev+(x-prev)*.55f,y-(y-py)*.09f,x,y);else path.lineTo(x,y);
    if(y<py||room){
     p.setColor(muted);p.setAlpha(80);c.drawLine(x0,y,x,y,p);c.drawLine(x,y,x,y0,p);p.setColor(fg);
     String text=room?tr("室温"):Math.round(temp)+"°C";float width=p.measureText(text)+d(12);
     float right=room?x:Math.max(x0+width,x-d(3)),bottom=y-d(room?28:7);
     RectF rect=new RectF(right-width,bottom-d(17),right,bottom);
     for(int pass=0;pass<boxes.size();pass++)for(RectF other:boxes)if(RectF.intersects(rect,other))rect.offset(0,other.top-rect.bottom-d(2));
     if(rect.top>0){
      boxes.add(rect);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d(1));c.drawRoundRect(rect,d(9),d(9),p);p.setStyle(Paint.Style.FILL);c.drawText(text,rect.centerX(),rect.centerY()+d(3),p);
     }
    }
    prev=x;py=y;
   }
   p.setColor(fg);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d(2));c.drawPath(path,p);
   path.lineTo(prev,y0);path.close();p.setStyle(Paint.Style.FILL);p.setColor(0x234558c8);c.drawPath(path,p);
  }
 }

 View settings(){
  LinearLayout l=col();l.setPadding(d(20),d(16),d(20),d(16));full(l,txt(tr("设置"),34,fg),0);
  LinearLayout panel=col();add(l,scroll(panel),-1,0,1,26);
  full(panel,txt(tr("外观"),21,fg),0);
  label(panel,"语言");full(panel,choice(en?"English":"简体中文",Arrays.asList("简体中文","English"),s->{prefs.edit().putBoolean("en",s.equals("English")).apply();home();}),6);
  label(panel,"显示模式");full(panel,choice(prefs.getString("theme","跟随系统"),Arrays.asList("跟随系统","浅色","深色"),s->{prefs.edit().putString("theme",s).apply();home();}),6);
  full(panel,toggle("沉浸式状态栏",prefs.getBoolean("immersive",true),b->{prefs.edit().putBoolean("immersive",b).apply();home();}),12);
  full(panel,txt(tr("备份与导出"),21,fg),28);
  for(String name:new String[]{"JSON 备份","恢复备份","CSV 导出"}){
   TextView b=full(panel,btn(name,false,()->{
    if(name.equals("恢复备份"))launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),11);
    else export(name.contains("CSV"));
   }),10);b.setMinHeight(d(50));b.setBackground(round(field,28,0));
  }
  if(previous().getBaseFile().exists())full(panel,btn(t("恢复导入前的档案","Undo last import"),false,()->ask("恢复将覆盖当前全部档案，继续？",()->{
   try{restore(new Archive(read(previous().openRead())));}catch(Exception e){msg("备份格式无效");}
  })),10);
  full(panel,txt(tr("卸载应用可能丢失记录。建议在应用升级或更换手机前导出 JSON 备份。"),14,muted),12);
  full(panel,btn("关于试·片",false,()->{
   LinearLayout info=col();ImageView logo=add(info,new ImageView(this),d(80),d(80),0,0);logo.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));logo.setBackground(round(dark?INK:WHITE,20,0));
   full(info,txt("CeramicArchives · v1.1.0\n"+t("独属于陶瓷艺术家的离线试片档案管理APP","An offline test tile archive for ceramic artists"),16,fg),12);popup("关于试·片",info);
  }),24);return l;
 }
 void export(boolean csv){
  String stamp=new SimpleDateFormat("yyyyMMddHHmmss",Locale.ROOT).format(new Date());
  launch(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(csv?"text/csv":"application/json").putExtra(Intent.EXTRA_TITLE,"Ceramic-Archives-backup-"+stamp+(csv?".csv":".json")),csv?13:12);
 }
 Action<String> photoResult; Uri capture;
 void launch(Intent i,int request){try{startActivityForResult(i,request);}catch(Exception e){msg(t("未能打开系统应用","No handler available"));}}
 Bitmap decode(String s){
  try{byte[] bytes=android.util.Base64.decode(s.substring(JPEG.length()),0);return BitmapFactory.decodeByteArray(bytes,0,bytes.length);}catch(Exception e){return null;}
 }
 void photos(LinearLayout area,JSONObject record){
  LinearLayout gallery=full(area,col(),8);JSONArray a=array(record,"photos");
  class Photos{
   void show(){
    gallery.removeAllViews();
    for(int i=0;i<a.length();i++){
     int j=i;LinearLayout item=full(gallery,row(),8);ImageView img=add(item,new ImageView(MainActivity.this),0,d(115),1,0);
     String s=a.optString(i);Bitmap image=decode(s);img.setImageBitmap(image);img.setOnClickListener(x->{ImageView big=new ImageView(MainActivity.this);big.setImageBitmap(image);big.setAdjustViewBounds(true);popup("试片照片",big);});
     add(item,btn("移除照片",false,()->{a.remove(j);put(record,"photos",a);show();}),-2,-2,0,8);
    }
   }
  }
  Photos photos=new Photos();photos.show();photoResult=s->{a.put(s);put(record,"photos",a);photos.show();};
  LinearLayout actions=full(area,row(),8);
  flex(actions,btn("从图库添加",true,()->launch(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true),14)),0);
  flex(actions,btn("拍照",false,()->{
   try{File dir=new File(getCacheDir(),"capture");dir.mkdirs();capture=FileProvider.getUriForFile(this,getPackageName()+".photos",new File(dir,"shot.jpg"));
    launch(new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT,capture).addFlags(3),15);
   }catch(Exception e){msg("未能打开相机，请检查权限或从图库添加。");}
  }),8);
 }
 String jpeg(Uri uri)throws Exception{
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
  try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,o);}
  o.inJustDecodeBounds=false;o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>1920)o.inSampleSize*=2;
  Bitmap b;try(InputStream in=getContentResolver().openInputStream(uri)){b=BitmapFactory.decodeStream(in,null,o);}
  if(b==null)throw new IOException();ByteArrayOutputStream out=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.JPEG,86,out);b.recycle();return JPEG+android.util.Base64.encodeToString(out.toByteArray(),2);
 }
 protected void onActivityResult(int code,int result,Intent intent){
  super.onActivityResult(code,result,intent);if(result!=RESULT_OK)return;
  Uri uri=code==15?capture:intent==null?null:intent.getData();Action<String> receive=photoResult;
  new Thread(()->{
   try{
    if(code==11){
     Archive next=new Archive(read(getContentResolver().openInputStream(uri)));
     for(String k:keys(next.table(0))){
      JSONArray a=array(next.get(0,k),"photos");for(int i=0;i<a.length();i++){
       Bitmap bm=decode(a.getString(i));if(bm==null)throw new IOException();bm.recycle();
      }
     }
     StringBuilder info=new StringBuilder();for(int p=0;p<4;p++)info.append(tr(TABS[p])).append(": ").append(next.table(p).length()).append("  ");
     int photos=0;for(String k:keys(next.table(0)))photos+=array(next.get(0,k),"photos").length();
     info.append("\n").append(tr("试片照片")).append(": ").append(photos).append("   ").append(t("预设","Presets")).append(": ").append(array(next.root,"curvePresets").length());
     runOnUiThread(()->ask(info+"\n"+tr("恢复将覆盖当前全部档案，继续？"),()->restore(next)));
    }else if(code==12||code==13){
     try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){out.write((code==12?db.root.toString():db.csv()).getBytes("UTF-8"));}
     runOnUiThread(()->msg("完成"));
    }else if(receive!=null){
     ClipData clip=code==14?intent.getClipData():null;
     for(int j=0;j<(clip==null?1:clip.getItemCount());j++){
      String image=jpeg(clip==null?uri:clip.getItemAt(j).getUri());
      runOnUiThread(()->{if(receive==photoResult)receive.run(image);});
     }
    }
   }catch(Exception e){runOnUiThread(()->msg(code==11?"备份格式无效":code>=14?"部分照片读取失败":"保存失败，存储空间可能不足"));}
  }).start();
 }
}

