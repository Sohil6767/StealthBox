package com.kapil.stealthbox;

import android.app.Application;
import android.content.Context;

public class StealthApp extends Application {

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        VirtualEngineHelper.attach(base);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        VirtualEngineHelper.init(this);
    }
}
