package com.jefferson.standoffmapper;
import android.accessibilityservice.AccessibilityService;import android.accessibilityservice.GestureDescription;import android.graphics.Path;import android.graphics.Point;import android.view.KeyEvent;import android.view.accessibility.AccessibilityEvent;
public class WeaponKeyService extends AccessibilityService {
 private long lastRun=0;public void onAccessibilityEvent(AccessibilityEvent e){}public void onInterrupt(){}
 protected boolean onKeyEvent(KeyEvent e){if(e.getKeyCode()!=KeyEvent.KEYCODE_2)return super.onKeyEvent(e);if(e.getAction()!=KeyEvent.ACTION_DOWN||e.getRepeatCount()!=0)return true;long now=System.currentTimeMillis();if(now-lastRun<350)return true;lastRun=now;
 try{android.content.SharedPreferences p=getSharedPreferences("mapper",MODE_PRIVATE);float sx=Float.parseFloat(p.getString("sx","88"))/100f,sy=Float.parseFloat(p.getString("sy","82"))/100f,ex=Float.parseFloat(p.getString("ex","88"))/100f,ey=Float.parseFloat(p.getString("ey","70"))/100f;Point size=new Point();getDisplay().getRealSize(size);Path path=new Path();path.moveTo(sx*size.x,sy*size.y);path.lineTo(ex*size.x,ey*size.y);dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,180)).build(),null,null);}catch(Exception ignored){}return true;}
}
