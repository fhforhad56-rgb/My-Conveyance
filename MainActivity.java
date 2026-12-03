package com.myconveyance.app;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
 @Override public void onCreate(Bundle savedInstanceState) {
  getWindow().setBackgroundDrawable(new ColorDrawable(Color.rgb(247,250,255)));
  registerPlugin(PrintPlugin.class);
  registerPlugin(BackupFilesPlugin.class);
  super.onCreate(savedInstanceState);
  getWindow().getDecorView().setBackgroundColor(Color.rgb(247,250,255));
  if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.M){WindowManager.LayoutParams p=getWindow().getAttributes();p.preferredRefreshRate=120f;getWindow().setAttributes(p);}
  WindowInsetsControllerCompat c=WindowCompat.getInsetsController(getWindow(),getWindow().getDecorView());
  c.setAppearanceLightStatusBars(true);c.setAppearanceLightNavigationBars(true);
  View root=findViewById(android.R.id.content);
  ViewCompat.setOnApplyWindowInsetsListener(root,(v,insets)->{
   Insets bars=insets.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout());
   Insets ime=insets.getInsets(WindowInsetsCompat.Type.ime());
   v.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,ime.bottom));
   return WindowInsetsCompat.CONSUMED;
  });
 }
}
