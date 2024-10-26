package com.freeapp.cashbird.activity;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;

//import com.facebook.ads.AdError;
import com.freeapp.cashbird.Interface.DisconnectCallBack;
import com.freeapp.cashbird.R;

public class CustomDialog3 {

    private Context context;

    public CustomDialog3(Context context)
    {
        this.context = context;
    }

    public void customDialog3(DisconnectCallBack callBack) {
        final Dialog dialog3 = new Dialog(context);
        dialog3.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog3.setContentView(R.layout.custom_dialog3);
        WindowManager.LayoutParams params = dialog3.getWindow().getAttributes();
        params.width = WindowManager.LayoutParams.WRAP_CONTENT;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog3.getWindow().setAttributes((WindowManager.LayoutParams)params);
        dialog3.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        dialog3.show();

        final Button btn_cancel = (Button) dialog3.findViewById(R.id.btn_cancel);
        final Button btn_updateCheck = (Button) dialog3.findViewById(R.id.btn_updateCheck);

        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog3.dismiss();
                //LoadInterstitialAd();

            }
        });
        btn_updateCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callBack != null) {
                    callBack.onDisconnect();
                    dialog3.dismiss();
                }
               // ((Dark_uiActivity)Dark_uiActivity.mContext).rateUs();

            }
        });

    }

}
