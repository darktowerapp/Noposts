package com.noposts.blocker;
import android.accessibilityservice.AccessibilityService; import android.view.accessibility.*; import android.os.SystemClock; import java.util.Locale;
public class PostBlocker extends AccessibilityService {
 private long lastBack=-2000;
 @Override public void onInterrupt(){}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){
 if(e==null || !"com.google.android.youtube".contentEquals(e.getPackageName()==null?"":e.getPackageName()) || !getSharedPreferences("settings",0).getBoolean("enabled",true))return;
 if(SystemClock.elapsedRealtime()-lastBack<1200)return;
 AccessibilityNodeInfo root=getRootInActiveWindow(); if(root==null)return;
 boolean found=false; try {if("com.google.android.youtube".contentEquals(root.getPackageName()==null?"":root.getPackageName())) found=scan(root,0,new int[]{0});} finally {root.recycle();}
 if(found){lastBack=SystemClock.elapsedRealtime(); performGlobalAction(GLOBAL_ACTION_BACK);}
 }
 private boolean label(CharSequence s){if(s==null)return false; String t=s.toString().trim().toLowerCase(Locale.ROOT); return t.equals("posts")||t.equals("community")||t.equals("posts, selected")||t.equals("community, selected")||t.startsWith("posts, tab")||t.startsWith("community, tab");}
 private boolean scan(AccessibilityNodeInfo n,int depth,int[] count){if(depth>35||++count[0]>1800)return false;
 if(n.isVisibleToUser()&&(label(n.getText())||label(n.getContentDescription()))){ if(n.isSelected())return true; AccessibilityNodeInfo p=n.getParent(); try {if(p!=null && p.isSelected())return true;}finally{if(p!=null)p.recycle();} String d=String.valueOf(n.getContentDescription()).toLowerCase(Locale.ROOT); if(d.equals("posts, selected")||d.equals("community, selected"))return true; }
 for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i); if(c!=null){try{if(scan(c,depth+1,count))return true;}finally{c.recycle();}}}return false; }
}