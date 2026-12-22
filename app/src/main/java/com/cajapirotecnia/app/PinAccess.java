package com.cajapirotecnia.app;
import android.content.*;import java.security.*;import javax.crypto.*;import javax.crypto.spec.*;import java.util.*;
/** Local PIN lock. Not a substitute for Firebase Authentication or server-side authorization. */
public class PinAccess {
 private final android.content.SharedPreferences prefs;
 private static final String[] USERS={"Administrador","Vendedor 1","Vendedor 2"};
 PinAccess(Context c){prefs=c.getSharedPreferences("pin_lock_v1",Context.MODE_PRIVATE);}
 boolean initialized(){return prefs.contains("pin_0");}
 boolean configured(int index){return prefs.contains("pin_"+index);}
 String label(int index){return USERS[index];}
 boolean validFormat(String pin){return pin!=null&&pin.matches("[0-9]{4}");}
 void set(int index,String pin){if(index<0||index>=3||!validFormat(pin))throw new IllegalArgumentException("PIN de 4 números requerido");try{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);byte[] digest=derive(pin,salt);prefs.edit().putString("pin_"+index,android.util.Base64.encodeToString(salt,android.util.Base64.NO_WRAP)+":"+android.util.Base64.encodeToString(digest,android.util.Base64.NO_WRAP)).apply();}catch(Exception e){throw new IllegalStateException(e);}}
 boolean check(int index,String pin){if(index<0||index>=3||!validFormat(pin))return false;try{String[] pair=prefs.getString("pin_"+index,"").split(":");if(pair.length!=2)return false;byte[] salt=android.util.Base64.decode(pair[0],android.util.Base64.NO_WRAP);byte[] expected=android.util.Base64.decode(pair[1],android.util.Base64.NO_WRAP);return MessageDigest.isEqual(expected,derive(pin,salt));}catch(Exception e){return false;}}
 private byte[] derive(String pin,byte[] salt)throws Exception{PBEKeySpec spec=new PBEKeySpec(pin.toCharArray(),salt,120000,256);try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();}finally{spec.clearPassword();}}
}
