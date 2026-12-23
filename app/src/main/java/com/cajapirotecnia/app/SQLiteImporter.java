package com.cajapirotecnia.app;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import java.io.*;
import java.util.*;

/** Imports a trusted, exported SQLite backup into a fresh, empty installation. */
public final class SQLiteImporter {
 private SQLiteImporter() {}
 private static boolean table(SQLiteDatabase d,String t){try(Cursor c=d.rawQuery("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?",new String[]{t})){return c.moveToFirst();}}
 private static Set<String> columns(SQLiteDatabase d,String t){Set<String> names=new HashSet<>();try(Cursor c=d.rawQuery("PRAGMA table_info("+t+")",null)){while(c.moveToNext())names.add(c.getString(1));}return names;}
 private static long count(SQLiteDatabase d,String t){try(Cursor c=d.rawQuery("SELECT COUNT(*) FROM "+t,null)){c.moveToFirst();return c.getLong(0);}}
 private static ContentValues values(Cursor c,Set<String> allowed,Set<String> omit){ContentValues v=new ContentValues();for(int j=0;j<c.getColumnCount();j++){String k=c.getColumnName(j);if(!allowed.contains(k)||omit.contains(k))continue;switch(c.getType(j)){case Cursor.FIELD_TYPE_NULL:v.putNull(k);break;case Cursor.FIELD_TYPE_INTEGER:v.put(k,c.getLong(j));break;case Cursor.FIELD_TYPE_FLOAT:v.put(k,c.getDouble(j));break;case Cursor.FIELD_TYPE_BLOB:v.put(k,c.getBlob(j));break;default:v.put(k,c.getString(j));}}return v;}
 public static String importBackup(Context context,Store store,Uri uri)throws Exception{
  File temp=File.createTempFile("caja_import_",".sqlite",context.getCacheDir());
  SQLiteDatabase source=null;
  try{
   try(InputStream in=context.getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(temp)){
    if(in==null)throw new IOException("No se puede abrir el archivo");byte[] buf=new byte[32768];int n;long size=0;while((n=in.read(buf))!=-1){size+=n;if(size>250L*1024*1024)throw new IOException("Respaldo demasiado grande");out.write(buf,0,n);}
   }
   source=SQLiteDatabase.openDatabase(temp.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY);
   try(Cursor check=source.rawQuery("PRAGMA integrity_check",null)){if(!check.moveToFirst()||!"ok".equalsIgnoreCase(check.getString(0)))throw new IOException("Integridad SQLite incorrecta");}
   for(String t:new String[]{"products","sales","sale_items"})if(!table(source,t))throw new IOException("Falta tabla "+t);
   for(String col:new String[]{"code","name","mode","piece","pack"})if(!columns(source,"products").contains(col))throw new IOException("Falta columna products."+col);
   SQLiteDatabase target=store.getWritableDatabase();
   if(count(target,"products")!=0||count(target,"sales")!=0||count(target,"sale_items")!=0)throw new IOException("La base de destino no esta vacia. No se sobrescribio nada.");
   int products=0,sales=0,details=0;Map<Long,Long> ids=new HashMap<>();
   target.beginTransaction();
   try{
    for(String t:new String[]{"products","sales"}){
     Set<String> allowed=columns(target,t);
     try(Cursor c=source.rawQuery("SELECT * FROM "+t,null)){
      while(c.moveToNext()){
       ContentValues v=values(c,allowed,Collections.singleton("id"));
       if(t.equals("products")){v.put("dirty",1);products++;}
       else{v.put("synced",0);v.putNull("remote_id");sales++;}
       long newId=target.insertOrThrow(t,null,v);
       if(t.equals("sales")){int idx=c.getColumnIndex("id");if(idx<0)throw new IOException("Falta sales.id");ids.put(c.getLong(idx),newId);}
      }
     }
    }
    Set<String> allowed=columns(target,"sale_items");
    try(Cursor c=source.rawQuery("SELECT * FROM sale_items",null)){
     int ix=c.getColumnIndex("sale_id");if(ix<0)throw new IOException("Falta sale_items.sale_id");
     while(c.moveToNext()){
      Long newId=ids.get(c.getLong(ix));if(newId==null)throw new IOException("Venta de detalle inexistente");
      ContentValues v=values(c,allowed,Collections.singleton("id"));v.put("sale_id",newId);target.insertOrThrow("sale_items",null,v);details++;
     }
    }
    target.setTransactionSuccessful();
   }finally{target.endTransaction();}
   return "Restaurados: "+products+" productos, "+sales+" ventas y "+details+" detalles.";
  }finally{if(source!=null)source.close();temp.delete();}
 }
}
