package com.soraya.fthangouts.ui;

import android.Manifest;
import android.app.ActionBar;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.soraya.fthangouts.R;
import com.soraya.fthangouts.util.DataNotifier;
import com.soraya.fthangouts.util.HeaderColor;

/**
 * Comportamiento común a todas las pantallas:
 * color de cabecera, menú para cambiarlo, aviso de datos nuevos y llamadas.
 */
public abstract class BaseActivity extends Activity {

    private static final int REQUEST_CALL_PERMISSION = 100;
    private static final String STATE_PENDING_CALL = "pending_call";

    private String pendingCallNumber;

    private final BroadcastReceiver dataReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            onDataChanged();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            pendingCallNumber = savedInstanceState.getString(STATE_PENDING_CALL);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PENDING_CALL, pendingCallNumber);
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyHeaderColor();

        IntentFilter filter = new IntentFilter(DataNotifier.ACTION_DATA_CHANGED);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(dataReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(dataReceiver, filter);
        }
    }

    @Override
    protected void onPause() {
        unregisterReceiver(dataReceiver);
        super.onPause();
    }

    /** Se llama cuando llega un SMS u otro cambio en la base de datos. */
    protected void onDataChanged() {
    }

    /** Permite a cada pantalla teñir sus botones con el color elegido. */
    protected void onHeaderColorApplied(int color) {
    }

    protected void enableUpButton() {
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
    }

    private void applyHeaderColor() {
        int color = HeaderColor.get(this);
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setBackgroundDrawable(new ColorDrawable(color));
        }
        getWindow().setStatusBarColor(HeaderColor.darken(color));
        onHeaderColorApplied(color);
    }

    // ---------- Menú ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_base, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        if (id == R.id.action_header_color) {
            ColorPickerDialog.show(this, HeaderColor.get(this), color -> {
                HeaderColor.set(this, color);
                applyHeaderColor();
            });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ---------- Llamadas ----------

    protected void callNumber(String phone) {
        if (phone == null || phone.isEmpty()) {
            return;
        }
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            startPhoneIntent(Intent.ACTION_CALL, phone);
        } else {
            pendingCallNumber = phone;
            requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_PERMISSION && pendingCallNumber != null) {
            // Sin permiso se abre el marcador con el número escrito
            String action = isGranted(grantResults) ? Intent.ACTION_CALL : Intent.ACTION_DIAL;
            startPhoneIntent(action, pendingCallNumber);
            pendingCallNumber = null;
        }
    }

    private void startPhoneIntent(String action, String phone) {
        try {
            startActivity(new Intent(action, Uri.parse("tel:" + Uri.encode(phone))));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_no_phone_app, Toast.LENGTH_SHORT).show();
        }
    }

    protected static boolean isGranted(int[] grantResults) {
        if (grantResults.length == 0) {
            return false;
        }
        for (int result : grantResults) {
            if (result != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }
}
