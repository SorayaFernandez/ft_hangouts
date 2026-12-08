package com.soraya.fthangouts.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.soraya.fthangouts.R;
import com.soraya.fthangouts.data.Contact;
import com.soraya.fthangouts.data.ContactRepository;
import com.soraya.fthangouts.util.AvatarUtils;

/**
 * Ficha de un contacto con todos sus datos y acciones rápidas.
 */
public class ContactDetailActivity extends BaseActivity {

    private static final String EXTRA_CONTACT_ID = "contact_id";
    private static final float AVATAR_TEXT_SP = 40f;

    private ContactRepository repository;
    private long contactId;
    private Contact contact;

    private View avatar;
    private TextView nameView;
    private TextView phoneHeaderView;
    private Button messageButton;
    private Button callButton;

    public static Intent newIntent(Context context, long contactId) {
        return new Intent(context, ContactDetailActivity.class)
                .putExtra(EXTRA_CONTACT_ID, contactId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_detail);
        enableUpButton();

        repository = new ContactRepository(this);
        contactId = getIntent().getLongExtra(EXTRA_CONTACT_ID, Contact.NO_ID);

        avatar = findViewById(R.id.detail_avatar);
        nameView = findViewById(R.id.detail_name);
        phoneHeaderView = findViewById(R.id.detail_phone_header);
        messageButton = findViewById(R.id.btn_message);
        callButton = findViewById(R.id.btn_call);

        messageButton.setOnClickListener(v ->
                startActivity(ConversationActivity.newIntent(this, contactId)));
        callButton.setOnClickListener(v -> callNumber(contact.getPhone()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadContact();
    }

    @Override
    protected void onDataChanged() {
        loadContact();
    }

    @Override
    protected void onHeaderColorApplied(int color) {
        ColorStateList tint = ColorStateList.valueOf(color);
        messageButton.setBackgroundTintList(tint);
        callButton.setBackgroundTintList(tint);
    }

    private void loadContact() {
        contact = repository.getById(contactId);
        if (contact == null) {
            finish();
            return;
        }

        setTitle(contact.getDisplayName());
        AvatarUtils.bind(avatar, contact, AVATAR_TEXT_SP);
        nameView.setText(contact.getDisplayName());
        phoneHeaderView.setText(contact.getPhone());

        bindField(R.id.row_phone, R.string.label_phone, contact.getPhone());
        bindField(R.id.row_email, R.string.label_email, contact.getEmail());
        bindField(R.id.row_address, R.string.label_address, contact.getAddress());
        bindField(R.id.row_notes, R.string.label_notes, contact.getNotes());
    }

    /** Rellena una fila de datos o la oculta si el campo está vacío. */
    private void bindField(int rowId, int labelRes, String value) {
        View row = findViewById(rowId);
        if (value == null || value.isEmpty()) {
            row.setVisibility(View.GONE);
            return;
        }
        row.setVisibility(View.VISIBLE);
        ((TextView) row.findViewById(R.id.field_label)).setText(labelRes);
        ((TextView) row.findViewById(R.id.field_value)).setText(value);
    }

    // ---------- Menú ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_contact_detail, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            startActivity(ContactEditActivity.newIntent(this, contactId));
            return true;
        }
        if (id == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, contact.getDisplayName()))
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    repository.delete(contact);
                    Toast.makeText(this, R.string.contact_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
