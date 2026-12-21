package com.example.arctemplate.android;

import android.os.Bundle;
import arc.backend.android.AndroidApplication;
import com.example.arctemplate.MainClass;

/** Android entry point. Extends Arc's Activity-based Android backend. */
public class AndroidLauncher extends AndroidApplication{
    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        initialize(new MainClass());
    }
}
