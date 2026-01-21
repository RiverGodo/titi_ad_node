package com.yhj.titiadnode.views;

import android.app.Presentation;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Display;
import android.widget.ImageView;

import com.yhj.common.Utils.QRCodeBitmapUtils;
import com.yhj.titiadnode.R;

public class SecondPresentation extends Presentation {

    public SecondPresentation(Context outerContext, Display display) {
        super(outerContext, display);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_presentation);
        initView();

    }

    private void initView() {
        ImageView imageView = findViewById(R.id.qrcode);
        String content = "yhj.elevator";
        Drawable drawable = getResources().getDrawable(R.mipmap.ic_launcher_round);
        Bitmap logoBitmap = QRCodeBitmapUtils.getBitmapFormDrawable(getContext(), drawable);
        Bitmap qrBitmap = QRCodeBitmapUtils.createQRCodeBitmap(content, 800, 800, "UTF-8", "H", "1", Color.BLACK, Color.WHITE, logoBitmap, 0.2F);
        imageView.setImageBitmap(qrBitmap);
    }


}
