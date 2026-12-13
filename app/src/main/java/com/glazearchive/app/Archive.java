package com.glazearchive.app;

import java.util.*;
import java.math.BigInteger;
import java.util.regex.*;
import org.json.*;

final class Archive {
 static final String[] TYPES={"tiles","mud","glaze","fire"};
 static final String[] FIELDS={
 "色调 光泽 流动性 遮盖力 表面质感 缺陷 施釉方式及厚度 窑内位置 备注",
 "名称 品牌 类型 泥料批号 泥胎颜色 烧成特性",
 "名称 色调 流动性 品牌 配方及比例 釉浆比重",
 "日期 窑炉 烧制氛围 素烧温度 釉烧温度 保温时间 升温曲线 冷却方式 测温锥结果"};
 static final String JPEG="data:image/jpeg;base64,";
 final JSONObject root;
 Archive(){root=new JSONObject();for(String t:TYPES)put(root,t,new JSONObject());}
 Archive(String json)throws JSONException{
  root=new JSONObject(json);
  for(String t:TYPES){
   JSONObject table=root.getJSONObject(t);
   for(String k:keys(table)){
    JSONObject r=table.getJSONObject(k);
    if(k.trim().isEmpty()||t.equals("tiles")&&k.split("-",-1).length!=3)throw new JSONException(k);
    if(r.has("images")||r.has("photoIds")&&r.getJSONArray("photoIds").length()>0)throw new JSONException("Missing photos");
    if(r.has("photos")){
     JSONArray a=r.getJSONArray("photos");
     for(int i=0;i<a.length();i++)if(!a.getString(i).startsWith(JPEG)||a.getString(i).length()<=JPEG.length())throw new JSONException("JPEG");
    }
    if(r.has("stages"))validate(r.getJSONArray("stages"));
   }
  }
  if(root.has("curvePresets")){
   JSONArray a=root.getJSONArray("curvePresets");
   for(int i=0;i<a.length();i++){JSONObject p=a.getJSONObject(i);p.getString("name");validate(p.getJSONArray("stages"));}
  }
 }
 static void validate(JSONArray a)throws JSONException{
  for(int i=0;i<a.length();i++){JSONObject s=a.getJSONObject(i);if(s.getInt("minutes")<=0||s.getDouble("minutes")!=s.getInt("minutes")||Double.isInfinite(s.getDouble("temp"))||Double.isNaN(s.getDouble("temp")))throw new JSONException("stage");}
 }
 static JSONObject put(JSONObject o,String k,Object v){try{return o.put(k,v);}catch(JSONException e){throw new IllegalArgumentException(e);}}
 static ArrayList<String> keys(JSONObject o){ArrayList<String>a=new ArrayList<>();for(Iterator<String>it=o.keys();it.hasNext();)a.add(it.next());return a;}
 static JSONObject copy(JSONObject src){JSONObject r=new JSONObject();for(String k:keys(src))put(r,k,src.opt(k));return r;}
 static JSONArray array(JSONObject o,String k){JSONArray a=o.optJSONArray(k);return a==null?new JSONArray():a;}
 Archive fork(){
  Archive n=new Archive();
  for(String k:keys(root))put(n.root,k,root.opt(k));
  for(int i=0;i<4;i++)put(n.root,TYPES[i],copy(table(i)));
  return n;
 }
 JSONObject table(int p){return root.optJSONObject(TYPES[p]);}
 JSONObject get(int p,String id){JSONObject r=table(p).optJSONObject(id);return r==null?new JSONObject():r;}
 String next(int p){
  ArrayList<String> ids=keys(table(p));
  String last=ids.isEmpty()?" MKF".charAt(p)+"00":ids.get(ids.size()-1);
  Matcher m=Pattern.compile("([A-Z](?:\\d{2,}V)?)(\\d+)").matcher(last);
  if(!m.matches())return " MKF".charAt(p)+"01";
  BigInteger n=new BigInteger(m.group(2));String k;
  do{n=n.add(BigInteger.ONE);k=m.group(1)+String.format(Locale.ROOT,"%0"+m.group(2).length()+"d",n);}while(table(p).has(k));
  return k;
 }
 void bulk(String prefix,int count){
  if(!prefix.matches("[A-Z]")||count<2||count>10)throw new IllegalArgumentException();
  BigInteger n=BigInteger.ZERO;
  for(String id:keys(table(2)))if(id.matches(prefix+"\\d+(V\\d+)?"))n=n.max(new BigInteger(id.substring(1).split("V")[0]));
  for(int i=0;i<count;i++){n=n.add(BigInteger.ONE);put(table(2),prefix+String.format(Locale.ROOT,"%02d",n),new JSONObject());}
 }
 boolean valid(int p,String old,String id){
  return id.equals(old)||p>0&&!id.equals("W00")&&!table(p).has(id)&&id.matches(new String[]{"","M\\d{2,}","[A-Z]\\d{2,}(V\\d{2,})?","F\\d{2,}"}[p]);
 }
 String remap(String id,int p,String old,String to){
  String[] parts=id.split("-",-1),layers=parts[p-1].split("\\+",-1);
  StringBuilder result=new StringBuilder();
  for(String k:layers){if(result.length()>0)result.append("+");result.append(old.equals(k)?to:k);}
  parts[p-1]=result.toString();return parts[0]+"-"+parts[1]+"-"+parts[2];
 }
 boolean linked(int p,String key){
  if(p>0)for(String id:keys(table(0)))if(!id.equals(remap(id,p,key,"!")))return true;
  return false;
 }
 void save(int p,String old,String id,JSONObject value,boolean sync){
  if(!valid(p,old,id))throw new IllegalArgumentException(id);
  if(old!=null&&!old.equals(id)){
   if(sync){
    JSONObject tiles=new JSONObject();
    for(String k:keys(table(0))){
     String target=remap(k,p,old,id);
     if(tiles.has(target))throw new IllegalArgumentException(target);
     put(tiles,target,get(0,k));
    }
    put(root,"tiles",tiles);
   }
   table(p).remove(old);
  }
  put(table(p),id,value);
 }
 boolean create(String m,String layers,String f){
  String id=m+"-"+layers+"-"+f;
  if(table(0).has(id))return false;
  put(table(0),id,put(new JSONObject(),"createdAt",System.currentTimeMillis()));return true;
 }
 static boolean recorded(JSONObject v){
  for(String f:(FIELDS[0]+" 施釉方式 厚度").split(" "))if(!v.optString(f).trim().isEmpty())return true;
  return array(v,"photos").length()>0;
 }
 static String hours(int min,boolean en){return (min>=60?min/60+(en?"h":"小时"):"")+(min%60!=0||min==0?min%60+(en?"m":"分钟"):"");}
 String csv(){
  StringBuilder out=new StringBuilder("\ufeff编号,"+FIELDS[0].replace(" ",",")+",釉层（底→面）\r\n");
  for(String id:keys(table(0))){
   for(String f:("编号 "+FIELDS[0]).split(" ")){
    String s=f.equals("编号")?id:get(0,id).optString(f);
    if(!f.equals("编号"))out.append(',');
    if(!s.isEmpty()&&"=+-@\t\r".indexOf(s.charAt(0))>=0)s="'"+s;
    out.append('"').append(s.replace("\"","\"\"")).append('"');
   }
   out.append(",\"").append(id.split("-",-1)[1].replace("+"," → ").replace("\"","\"\"")).append("\"\r\n");
  }
  return out.toString();
 }
}
