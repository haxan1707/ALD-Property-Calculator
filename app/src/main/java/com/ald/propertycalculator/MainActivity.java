package com.ald.propertycalculator;

import android.app.Activity;
import android.os.Bundle;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.Color;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int green = Color.rgb(20,90,70), dark = Color.rgb(25,45,39), pale = Color.rgb(235,244,239);
    private LinearLayout root, content;
    private EditText client, mauza, dcRate, marla, sellerOther1, sellerOther2, inteqal, service;
    private CheckBox sellerFiler, sellerNonFiler, buyerFiler, buyerNonFiler;
    private TextView totalValue, sellerFilerTax, sellerNonFilerTax, sellerTotalF, sellerTotalNF, stamp, regFee, advanceF, advanceNF, buyerTotalF, buyerTotalNF;
    private final DecimalFormat fmt = new DecimalFormat("#,##0.00");

    @Override public void onCreate(Bundle b) { super.onCreate(b); buildUi(); }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(16),dp(14),dp(16),dp(24)); root.setBackgroundColor(Color.rgb(247,249,247));
        scroll.addView(root); setContentView(scroll);
        TextView brand = text("ALD PROPERTY CALCULATOR",22,true,Color.WHITE); brand.setGravity(Gravity.CENTER);
        LinearLayout header = new LinearLayout(this); header.setGravity(Gravity.CENTER); header.setBackgroundColor(green); header.setPadding(dp(12),dp(20),dp(12),dp(20)); header.addView(brand); root.addView(header, match());
        TextView sub = text("Property Transfer & Tax Calculation",13,false,Color.DKGRAY); sub.setGravity(Gravity.CENTER); sub.setPadding(0,dp(8),0,dp(12)); root.addView(sub);
        section("PROPERTY DETAILS");
        client = field("Client Name"); mauza = field("Mauza"); dcRate = field("DC Rate (PKR)"); marla = field("Marla");
        totalValue = valueRow("Total Property Value");
        section("SELLER CALCULATION");
        sellerFiler = check("Filer"); sellerNonFiler = check("Non-Filer");
        sellerFilerTax = valueRow("Gain Tax (Filer)  2.75%"); sellerNonFilerTax = valueRow("Gain Tax (Non-Filer)  11.5%");
        sellerOther1 = field("Other Seller Charges 1 (PKR)"); sellerOther2 = field("Other Seller Charges 2 (PKR)");
        sellerTotalF = valueRow("Seller Total (Filer)"); sellerTotalNF = valueRow("Seller Total (Non-Filer)");
        section("PURCHASER CALCULATION");
        buyerFiler = check("Filer"); buyerNonFiler = check("Non-Filer");
        stamp = valueRow("Stamp Duty  1%"); regFee = valueRow("Registration Fee");
        advanceF = valueRow("Advance Tax (Filer)  1.25%"); advanceNF = valueRow("Advance Tax (Non-Filer)  10.5%");
        inteqal = field("Inteqal Fee (PKR)"); service = field("Service Charges (PKR)");
        buyerTotalF = valueRow("Purchaser Total (Filer)"); buyerTotalNF = valueRow("Purchaser Total (Non-Filer)");
        Button share = new Button(this); share.setText("SHARE / SAVE CALCULATION AS JPEG"); share.setTextColor(Color.WHITE); share.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        LinearLayout.LayoutParams bp = match(); bp.topMargin=dp(18); root.addView(share,bp); share.setOnClickListener(v -> exportImage());
        TextView foot = text("Works offline • Enter charges manually where applicable",12,false,Color.GRAY); foot.setGravity(Gravity.CENTER); foot.setPadding(0,dp(14),0,0); root.addView(foot);
        TextWatcher watcher = new TextWatcher(){ public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int count){ calculate(); } public void afterTextChanged(Editable e){} };
        for(EditText e:new EditText[]{client,mauza,dcRate,marla,sellerOther1,sellerOther2,inteqal,service}) e.addTextChangedListener(watcher);
        CompoundButton.OnCheckedChangeListener checks=(v,is)->calculate();
        sellerFiler.setOnCheckedChangeListener(checks); sellerNonFiler.setOnCheckedChangeListener(checks); buyerFiler.setOnCheckedChangeListener(checks); buyerNonFiler.setOnCheckedChangeListener(checks);
        calculate();
    }

    private void section(String title){ TextView t=text(title,14,true,green); t.setPadding(dp(2),dp(18),0,dp(7)); root.addView(t); View line=new View(this); line.setBackgroundColor(green); root.addView(line,new LinearLayout.LayoutParams(-1,dp(1))); }
    private EditText field(String hint){ EditText e=new EditText(this); e.setSingleLine(true); e.setTextSize(15); e.setHint(hint); e.setPadding(dp(12),0,dp(12),0); e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.LTGRAY)); e.setInputType(hint.contains("Name")||hint.equals("Mauza")?android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES:android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL); LinearLayout.LayoutParams p=match(); p.topMargin=dp(5); p.bottomMargin=dp(5); root.addView(e,p); return e; }
    private CheckBox check(String label){ CheckBox c=new CheckBox(this); c.setText(label); c.setTextColor(dark); c.setPadding(dp(2),0,dp(16),0); root.addView(c); return c; }
    private TextView valueRow(String label){ LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(11),dp(10),dp(11),dp(10)); row.setBackgroundColor(pale); LinearLayout.LayoutParams p=match(); p.topMargin=dp(4); p.bottomMargin=dp(4); root.addView(row,p); TextView l=text(label,13,true,dark); row.addView(l,new LinearLayout.LayoutParams(0,-2,1)); TextView val=text("0.00",14,true,green); val.setGravity(Gravity.RIGHT); row.addView(val); return val; }
    private TextView text(String s,int size,boolean bold,int color){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t; }
    private LinearLayout.LayoutParams match(){return new LinearLayout.LayoutParams(-1,-2);} private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private double num(EditText e){try{return Double.parseDouble(e.getText().toString().replace(",","").trim());}catch(Exception ex){return 0;}}
    private String money(double v){return fmt.format(v);}
    private void calculate(){
        double total=num(dcRate)*num(marla), other1=num(sellerOther1), other2=num(sellerOther2), inteq=num(inteqal), svc=num(service);
        double sf=sellerFiler!=null&&sellerFiler.isChecked()?total*.0275:0, sn=sellerNonFiler!=null&&sellerNonFiler.isChecked()?total*.115:0;
        double st=total*.01, reg=1000, af=buyerFiler!=null&&buyerFiler.isChecked()?total*.0125:0, an=buyerNonFiler!=null&&buyerNonFiler.isChecked()?total*.105:0;
        totalValue.setText(money(total)); sellerFilerTax.setText(money(sf)); sellerNonFilerTax.setText(money(sn)); sellerTotalF.setText(money(sf+other1+other2)); sellerTotalNF.setText(money(sn+other1+other2));
        stamp.setText(money(st)); regFee.setText(money(reg)); advanceF.setText(money(af)); advanceNF.setText(money(an)); buyerTotalF.setText(money(st+reg+af+inteq+svc)); buyerTotalNF.setText(money(st+reg+an+inteq+svc));
    }

    private void exportImage(){
        ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(root.getWindowToken(),0);
        LinearLayout sheet=new LinearLayout(this); sheet.setOrientation(LinearLayout.VERTICAL); sheet.setPadding(dp(28),dp(28),dp(28),dp(28)); sheet.setBackgroundColor(Color.WHITE);
        addSheetText(sheet,"ALD PROPERTY CALCULATOR",22,true,green,Gravity.CENTER); addSheetText(sheet,"PROPERTY TRANSFER & TAX STATEMENT",13,true,dark,Gravity.CENTER);
        addSheetText(sheet,"Client: "+safe(client)+"     Mauza: "+safe(mauza),15,true,dark,Gravity.LEFT);
        addSheetText(sheet,"DC Rate: PKR "+money(num(dcRate))+"     Marla: "+money(num(marla)),14,false,dark,Gravity.LEFT);
        addSheetText(sheet,"TOTAL PROPERTY VALUE: PKR "+money(num(dcRate)*num(marla)),17,true,green,Gravity.LEFT);
        addSheetText(sheet,"SELLER CALCULATION",17,true,green,Gravity.LEFT);
        addSheetText(sheet,"Filer selected: "+yes(sellerFiler)+" | Gain Tax (2.75%): PKR "+sellerFilerTax.getText(),14,false,dark,Gravity.LEFT);
        addSheetText(sheet,"Non-Filer selected: "+yes(sellerNonFiler)+" | Gain Tax (11.5%): PKR "+sellerNonFilerTax.getText(),14,false,dark,Gravity.LEFT);
        addSheetText(sheet,"Other Seller Charges 1: PKR "+money(num(sellerOther1))+" | Charges 2: PKR "+money(num(sellerOther2)),14,false,dark,Gravity.LEFT);
        addSheetText(sheet,"Seller Total Filer: PKR "+sellerTotalF.getText()+" | Non-Filer: PKR "+sellerTotalNF.getText(),15,true,dark,Gravity.LEFT);
        addSheetText(sheet,"PURCHASER CALCULATION",17,true,green,Gravity.LEFT);
        addSheetText(sheet,"Filer selected: "+yes(buyerFiler)+" | Advance Tax (1.25%): PKR "+advanceF.getText(),14,false,dark,Gravity.LEFT);
        addSheetText(sheet,"Non-Filer selected: "+yes(buyerNonFiler)+" | Advance Tax (10.5%): PKR "+advanceNF.getText(),14,false,dark,Gravity.LEFT);
        addSheetText(sheet,"Stamp Duty (1%): PKR "+stamp.getText()+" | Registration Fee: PKR 1,000.00",14,false,dark,Gravity.LEFT);
        addSheetText(sheet,"Inteqal Fee: PKR "+money(num(inteqal))+" | Service Charges: PKR "+money(num(service)),14,false,dark,Gravity.LEFT);
        addSheetText(sheet,"Purchaser Total Filer: PKR "+buyerTotalF.getText()+" | Non-Filer: PKR "+buyerTotalNF.getText(),15,true,dark,Gravity.LEFT);
        addSheetText(sheet,"Generated offline by ALD Property Calculator",11,false,Color.GRAY,Gravity.CENTER);
        int width=getResources().getDisplayMetrics().widthPixels; int spec=View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY); sheet.measure(spec,View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED)); sheet.layout(0,0,width,sheet.getMeasuredHeight());
        Bitmap bmp=Bitmap.createBitmap(width,sheet.getHeight(),Bitmap.Config.ARGB_8888); sheet.draw(new Canvas(bmp));
        try { File file=new File(getCacheDir(),"ALD-Property-Calculation.jpg"); FileOutputStream out=new FileOutputStream(file); bmp.compress(Bitmap.CompressFormat.JPEG,95,out); out.close();
            Uri uri=FileProvider.getUriForFile(this,getPackageName()+".provider",file);
            Intent send=new Intent(Intent.ACTION_SEND); send.setType("image/jpeg"); send.putExtra(Intent.EXTRA_STREAM,uri); send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser=Intent.createChooser(send,"Share property calculation"); startActivity(chooser);
            saveGallery(bmp);
        }catch(Exception e){Toast.makeText(this,"Could not create image: "+e.getMessage(),Toast.LENGTH_LONG).show();}
    }
    private void addSheetText(LinearLayout box,String value,int size,boolean bold,int color,int gravity){TextView t=text(value,size,bold,color);t.setGravity(gravity);t.setPadding(0,dp(9),0,dp(9));box.addView(t,match()); View ln=new View(this);ln.setBackgroundColor(Color.rgb(220,228,223));box.addView(ln,new LinearLayout.LayoutParams(-1,dp(1)));}
    private String safe(EditText e){String s=e.getText().toString().trim();return s.isEmpty()?"-":s;} private String yes(CheckBox c){return c.isChecked()?"Yes":"No";}
    private void saveGallery(Bitmap bmp){try{ContentValues v=new ContentValues();v.put(MediaStore.Images.Media.DISPLAY_NAME,"ALD-Property-Calculation-"+System.currentTimeMillis()+".jpg");v.put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");v.put(MediaStore.Images.Media.RELATIVE_PATH,Environment.DIRECTORY_PICTURES+"/ALD Property Calculator");Uri u=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);if(u!=null){java.io.OutputStream os=getContentResolver().openOutputStream(u);bmp.compress(Bitmap.CompressFormat.JPEG,95,os);os.close();Toast.makeText(this,"JPEG saved to Pictures/ALD Property Calculator",Toast.LENGTH_SHORT).show();}}catch(Exception ignored){}}
}
