package com.noposts.blocker;
import android.accessibilityservice.AccessibilityService; import android.view.accessibility.*; import android.os.SystemClock; import java.util.Locale;
public class PostBlocker extends AccessibilityService {
 private long lastBack=-2000;
 @Override public void onInterrupt(){}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){
 if(e==null || !"com.google.android.youtube".contentEquals(e.getPackageName()==null?"":e.getPackageName()) || !getSharedPreferences("settings",0).getBoolean("enabled",true))return;
 if(SystemClock.elapsedRealtime()-lastBack<1200)return;
 AccessibilityNodeInfo root=getRootInActiveWindow(); if(root==null)return;
 boolean found=false; try {if("com.google.android.youtube".contentEquals(root.getPackageName()==null?"":root.getPackageName())) found=dedicatedFeed(root)||scan(root,0,new int[]{0});} finally {root.recycle();}
 if(found){lastBack=SystemClock.elapsedRealtime(); performGlobalAction(GLOBAL_ACTION_BACK);}
 }
 private boolean dedicatedFeed(AccessibilityNodeInfo root){
 android.graphics.Rect bounds=new android.graphics.Rect(); root.getBoundsInScreen(bounds);
 if(bounds.width()<=0||bounds.height()<=0)return false;
 boolean[] flags=new boolean[2]; header(root,bounds,flags,0,new int[]{0}); return flags[0]&&flags[1];
 }
 private void header(AccessibilityNodeInfo n,android.graphics.Rect screen,boolean[] flags,int depth,int[] count){
 if(depth>35||++count[0]>1800||(flags[0]&&flags[1]))return;
 android.graphics.Rect b=new android.graphics.Rect();n.getBoundsInScreen(b);
 if(n.isVisibleToUser()&&b.top>=screen.top&&b.centerY()<screen.top+screen.height()*0.15&&b.height()<screen.height()*0.15){
 String t=String.valueOf(n.getText()).trim();String d=String.valueOf(n.getContentDescription()).trim().toLowerCase(Locale.ROOT);
 if((t.equalsIgnoreCase("Posts")||d.equals("posts"))&&b.left<screen.left+screen.width()*0.5&&!n.isClickable())flags[0]=true;
 if(b.centerX()<screen.left+screen.width()*0.2&&(d.equals("back")||d.equals("navigate up")||d.equals("go back")||d.equals("back button")))flags[1]=true;
 }
 for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){try{header(c,screen,flags,depth+1,count);}finally{c.recycle();}}}
 }
 private boolean label(CharSequence s){if(s==null)return false; String t=s.toString().trim().toLowerCase(Locale.ROOT); return t.equals("posts")||t.equals("community")||t.equals("posts, selected")||t.equals("community, selected")||t.startsWith("posts, tab")||t.startsWith("community, tab");}
 private boolean scan(AccessibilityNodeInfo n,int depth,int[] count){if(depth>35||++count[0]>1800)return false;
 if(n.isVisibleToUser()&&(label(n.getText())||label(n.getContentDescription()))){ if(n.isSelected())return true; AccessibilityNodeInfo p=n.getParent(); try {if(p!=null && p.isSelected())return true;}finally{if(p!=null)p.recycle();} String d=String.valueOf(n.getContentDescription()).toLowerCase(Locale.ROOT); if(d.equals("posts, selected")||d.equals("community, selected"))return true; }
 for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i); if(c!=null){try{if(scan(c,depth+1,count))return true;}finally{c.recycle();}}}return false; }
}