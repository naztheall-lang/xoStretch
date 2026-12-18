package com.xostretch.app;
import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.*;
import android.view.*;
import android.graphics.Color;
import androidx.media3.common.*;
import androidx.media3.effect.Presentation;
import androidx.media3.transformer.*;
import java.io.*;
import java.util.Collections;

public class MainActivity extends Activity {
 Uri video; EditText width,height; TextView status; Button export; Transformer transformer; File output;
 LinearLayout root;
 Button button(String label,Runnable action){ Button b=new Button(this); b.setText(label); b.setAllCaps(false); root.addView(b); b.setOnClickListener(v->action.run()); return b; }
 TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);root.addView(t);return t;}
 EditText number(String value){EditText e=new EditText(this);e.setInputType(2);e.setText(value);root.addView(e);return e;}
 public void onCreate(Bundle b){super.onCreate(b); ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(32,40,32,32);root.setBackgroundColor(0xff141414);scroll.addView(root);setContentView(scroll);
 text("xoStretch",32);text("Video resolution",16);
 button("Import video",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("video/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
 text("Width",14);width=number("1440");text("Height",14);height=number("1080");
 for(int[] p:new int[][]{{1080,1080},{1440,1080},{1920,1080},{3840,2160}}){button(p[0]+" × "+p[1],()->{width.setText(""+p[0]);height.setText(""+p[1]);});}
 status=text("Select a video",16);export=button("Export MP4",()->startExport());button("Cancel export",()->{if(transformer!=null){transformer.cancel();transformer=null;export.setEnabled(true);status.setText("Cancelled");if(output!=null)output.delete();}});
 }
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==1&&c==RESULT_OK&&d!=null){video=d.getData();status.setText("Video ready");}if(r==2&&c==RESULT_OK&&d!=null&&output!=null){Uri dest=d.getData();File source=output;new Thread(()->{try(InputStream in=new FileInputStream(source);OutputStream out=getContentResolver().openOutputStream(dest)){byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);runOnUiThread(()->status.setText("Saved"));source.delete();}catch(Exception e){runOnUiThread(()->status.setText("Save failed: "+e.getMessage()));}}).start();}}
 void startExport(){if(video==null){status.setText("Import a video first");return;}try{int w=Integer.parseInt(width.getText().toString()),h=Integer.parseInt(height.getText().toString());if(w<2||h<2||w%2!=0||h%2!=0||w>7680||h>7680){status.setText("Use even dimensions between 2 and 7680");return;}
 output=File.createTempFile("stretch",".mp4",getCacheDir());output.delete();
 Effects effects=new Effects(Collections.emptyList(),Collections.singletonList(Presentation.createForWidthAndHeight(w,h,Presentation.LAYOUT_STRETCH_TO_FIT)));
 EditedMediaItem item=new EditedMediaItem.Builder(MediaItem.fromUri(video)).setEffects(effects).build();
 transformer=new Transformer.Builder(this).setVideoMimeType(MimeTypes.VIDEO_H264).addListener(new Transformer.Listener(){public void onCompleted(Composition c,ExportResult result){transformer=null;export.setEnabled(true);status.setText("Export complete — choose save location");Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("video/mp4");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"xoStretch-"+w+"x"+h+".mp4");startActivityForResult(i,2);}public void onError(Composition c,ExportResult result,ExportException e){transformer=null;export.setEnabled(true);status.setText("Export failed: "+e.getMessage());}}).build();
 export.setEnabled(false);status.setText("Exporting…");transformer.start(item,output.getAbsolutePath());Handler handler=new Handler(Looper.getMainLooper());handler.postDelayed(new Runnable(){public void run(){if(transformer==null)return;ProgressHolder p=new ProgressHolder();if(transformer.getProgress(p)==Transformer.PROGRESS_STATE_AVAILABLE)status.setText("Exporting "+p.progress+"%");handler.postDelayed(this,500);}},500);
 }catch(Exception e){export.setEnabled(true);status.setText("Error: "+e.getMessage());}}
 protected void onDestroy(){if(transformer!=null)transformer.cancel();super.onDestroy();}
}
