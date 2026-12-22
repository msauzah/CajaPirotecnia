package com.cajapirotecnia.app;
import android.content.*;import android.database.*;import android.database.sqlite.*;import java.util.*;
public class Store extends SQLiteOpenHelper {
 Store(Context c){super(c,"caja.db",null,3);}
 @Override public void onCreate(SQLiteDatabase d){
  d.execSQL("CREATE TABLE products(id INTEGER PRIMARY KEY AUTOINCREMENT,code TEXT UNIQUE NOT NULL,name TEXT NOT NULL,mode TEXT NOT NULL,piece REAL NOT NULL,pack REAL NOT NULL,photo TEXT,dirty INTEGER DEFAULT 1,photo_cloud TEXT DEFAULT '')");
  d.execSQL("CREATE TABLE sales(id INTEGER PRIMARY KEY AUTOINCREMENT,created TEXT DEFAULT CURRENT_TIMESTAMP,seller TEXT NOT NULL,total REAL NOT NULL,synced INTEGER DEFAULT 0,received REAL DEFAULT 0,change_amount REAL DEFAULT 0,remote_id TEXT,owner_uid TEXT DEFAULT '')");
  d.execSQL("CREATE TABLE sale_items(id INTEGER PRIMARY KEY AUTOINCREMENT,sale_id INTEGER,product_code TEXT,unit TEXT,price REAL,qty INTEGER DEFAULT 1)");
 }
 @Override public void onUpgrade(SQLiteDatabase d,int old,int now){
  if(old<2){d.execSQL("ALTER TABLE sales ADD COLUMN received REAL DEFAULT 0");d.execSQL("ALTER TABLE sales ADD COLUMN change_amount REAL DEFAULT 0");d.execSQL("ALTER TABLE sale_items ADD COLUMN qty INTEGER DEFAULT 1");}
  if(old<3){d.execSQL("ALTER TABLE products ADD COLUMN dirty INTEGER DEFAULT 1");d.execSQL("ALTER TABLE products ADD COLUMN photo_cloud TEXT DEFAULT ''");d.execSQL("ALTER TABLE sales ADD COLUMN remote_id TEXT");d.execSQL("ALTER TABLE sales ADD COLUMN owner_uid TEXT DEFAULT ''");}
 }
 String nextCode(){try(Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(MAX(id),0)+1 FROM products",null)){c.moveToFirst();return String.format(Locale.US,"P%04d",c.getLong(0));}}
 String product(String name,String mode,double piece,double pack,String photo){String code="P-"+UUID.randomUUID().toString();ContentValues v=values(name,mode,piece,pack,photo);v.put("code",code);if(getWritableDatabase().insertOrThrow("products",null,v)<0)throw new IllegalStateException("No se guardó");return code;}
 ContentValues values(String name,String mode,double piece,double pack,String photo){ContentValues v=new ContentValues();v.put("name",name);v.put("mode",mode);v.put("piece",piece);v.put("pack",pack);v.put("photo",photo);v.put("dirty",1);return v;}
 void edit(String code,String name,String mode,double piece,double pack,String photo){if(getWritableDatabase().update("products",values(name,mode,piece,pack,photo),"code=?",new String[]{code})!=1)throw new IllegalStateException("No encontrado");}
 Cursor lookup(String q){return getReadableDatabase().rawQuery("SELECT code,name,mode,piece,pack,photo FROM products WHERE code=? OR name LIKE ? ORDER BY id LIMIT 1",new String[]{q,"%"+q+"%"});}
 Cursor all(){return getReadableDatabase().rawQuery("SELECT code,name,mode,piece,pack,photo FROM products ORDER BY id",null);}
 long sale(String seller,List<MainActivity.Item> items,double received,String uid){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{double total=0;for(MainActivity.Item i:items)total+=i.price*i.qty;if(received+0.000001<total)throw new IllegalArgumentException("Efectivo insuficiente");ContentValues s=new ContentValues();s.put("seller",seller);s.put("total",total);s.put("received",received);s.put("change_amount",received-total);s.put("remote_id",UUID.randomUUID().toString());s.put("owner_uid",uid);long id=d.insertOrThrow("sales",null,s);for(MainActivity.Item i:items){ContentValues v=new ContentValues();v.put("sale_id",id);v.put("product_code",i.code);v.put("unit",i.unit);v.put("price",i.price);v.put("qty",i.qty);d.insertOrThrow("sale_items",null,v);}d.setTransactionSuccessful();return id;}finally{d.endTransaction();}}
 void applyRemoteProduct(String code,String name,String mode,double piece,double pack,String photoCloud,boolean remoteWins){
  SQLiteDatabase d=getWritableDatabase();ContentValues v=new ContentValues();v.put("name",name);v.put("mode",mode);v.put("piece",piece);v.put("pack",pack);v.put("photo_cloud",photoCloud);v.put("dirty",0);
  try(Cursor c=d.rawQuery("SELECT dirty FROM products WHERE code=?",new String[]{code})){
   if(c.moveToFirst()){if(remoteWins||c.getInt(0)==0)d.update("products",v,"code=?",new String[]{code});return;}}
  v.put("code",code);v.put("photo","");d.insertWithOnConflict("products",null,v,SQLiteDatabase.CONFLICT_IGNORE);
 }
 Cursor dirtyProducts(){return getReadableDatabase().rawQuery("SELECT code,name,mode,piece,pack,photo,photo_cloud FROM products WHERE dirty=1",null);}
 void markProductClean(String code){ContentValues v=new ContentValues();v.put("dirty",0);getWritableDatabase().update("products",v,"code=?",new String[]{code});}
 Cursor pendingSales(String uid){return getReadableDatabase().rawQuery("SELECT id,remote_id,seller,total,received,change_amount,created FROM sales WHERE synced=0 AND owner_uid=? AND remote_id IS NOT NULL",new String[]{uid});}
 Cursor itemsForSale(long saleId){return getReadableDatabase().rawQuery("SELECT product_code,unit,price,qty FROM sale_items WHERE sale_id=?",new String[]{String.valueOf(saleId)});}
 void markSaleSynced(long id){ContentValues v=new ContentValues();v.put("synced",1);getWritableDatabase().update("sales",v,"id=?",new String[]{String.valueOf(id)});}
}
