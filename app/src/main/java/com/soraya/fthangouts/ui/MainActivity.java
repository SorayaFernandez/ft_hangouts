package com.soraya.fthangouts.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import com.soraya.fthangouts.R;
import com.soraya.fthangouts.data.ContactRepository;

/**
 * Pantalla principal: lista de contactos con un resumen de cada uno.
 */
public class MainActivity extends BaseActivity {

    private static final int REQUEST_SMS_PERMISSIONS = 1;
    private static final String[] SMS_PERMISSIONS = {
            Manifest.permission.SEND_SMS,
            Manifest.permission.RECEIVE_SMS
    };

    private ContactRepository repository;
    private ContactAdapter adapter;
    private ImageButton addButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new ContactRepository(this);
        adapter = new ContactAdapter(this);

        ListView list = findViewById(R.id.contact_list);
        list.setEmptyView(findViewById(R.id.contacts_empty));
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) ->
                startActivity(ContactDetailActivity.newIntent(this, id)));

        addButton = findViewById(R.id.btn_add_contact);
        addButton.setOnClickListener(v -> startActivity(ContactEditActivity.newIntent(this)));

        if (savedInstanceState == null) {
            askSmsPermissions();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadContacts();
    }

    @Override
    protected void onDataChanged() {
        loadContacts();
    }

    @Override
    protected void onHeaderColorApplied(int color) {
        addButton.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    private void loadContacts() {
        adapter.setContacts(repository.getAll());
    }

    // Sin el permiso de recibir SMS la app no se entera de los mensajes nuevos,
    // por eso se pide nada más abrirla
    private void askSmsPermissions() {
        for (String permission : SMS_PERMISSIONS) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(SMS_PERMISSIONS, REQUEST_SMS_PERMISSIONS);
                return;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_SMS_PERMISSIONS && !isGranted(grantResults)) {
            Toast.makeText(this, R.string.sms_permissions_needed, Toast.LENGTH_LONG).show();
        }
    }
}
