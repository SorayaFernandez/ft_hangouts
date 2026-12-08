package com.soraya.fthangouts.ui;

import android.Manifest;
import android.app.ActionBar;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import com.soraya.fthangouts.R;
import com.soraya.fthangouts.data.Contact;
import com.soraya.fthangouts.data.ContactRepository;
import com.soraya.fthangouts.data.MessageRepository;
import com.soraya.fthangouts.sms.SmsSender;

/**
 * Historial de SMS con un contacto y caja para escribir mensajes nuevos.
 */
public class ConversationActivity extends BaseActivity {

    private static final String EXTRA_CONTACT_ID = "contact_id";
    private static final int REQUEST_SEND_SMS = 2;

    private ContactRepository contactRepository;
    private MessageRepository messageRepository;
    private long contactId;
    private Contact contact;

    private MessageAdapter adapter;
    private ListView messageList;
    private EditText messageInput;
    private ImageButton sendButton;

    public static Intent newIntent(Context context, long contactId) {
        return new Intent(context, ConversationActivity.class)
                .putExtra(EXTRA_CONTACT_ID, contactId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conversation);
        enableUpButton();

        contactRepository = new ContactRepository(this);
        messageRepository = new MessageRepository(this);
        contactId = getIntent().getLongExtra(EXTRA_CONTACT_ID, Contact.NO_ID);

        adapter = new MessageAdapter(this);
        messageList = findViewById(R.id.message_list);
        messageList.setEmptyView(findViewById(R.id.conversation_empty));
        messageList.setAdapter(adapter);

        messageInput = findViewById(R.id.message_input);
        sendButton = findViewById(R.id.btn_send);
        sendButton.setOnClickListener(v -> sendMessage());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadConversation();
    }

    @Override
    protected void onDataChanged() {
        loadConversation();
    }

    @Override
    protected void onHeaderColorApplied(int color) {
        sendButton.setBackgroundTintList(ColorStateList.valueOf(color));
        adapter.setAccentColor(color);
    }

    private void loadConversation() {
        contact = contactRepository.getById(contactId);
        if (contact == null) {
            finish();
            return;
        }

        setTitle(contact.getDisplayName());
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setSubtitle(contact.getPhone());
        }

        adapter.setConversation(contact.getDisplayName(), messageRepository.getConversation(contactId));
        scrollToBottom();
    }

    private void scrollToBottom() {
        if (adapter.getCount() > 0) {
            messageList.setSelection(adapter.getCount() - 1);
        }
    }

    // ---------- Enviar ----------

    private void sendMessage() {
        String body = messageInput.getText().toString().trim();
        if (body.isEmpty()) {
            return;
        }
        if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            // El texto se queda escrito y se envía al conceder el permiso
            requestPermissions(new String[]{Manifest.permission.SEND_SMS}, REQUEST_SEND_SMS);
            return;
        }

        if (!SmsSender.send(this, contact.getPhone(), body)) {
            Toast.makeText(this, R.string.error_sms_send, Toast.LENGTH_SHORT).show();
            return;
        }

        messageRepository.insert(contactId, body, true, System.currentTimeMillis());
        messageInput.setText("");
        loadConversation();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_SEND_SMS) {
            return;
        }
        if (isGranted(grantResults)) {
            sendMessage();
        } else {
            Toast.makeText(this, R.string.error_sms_permission, Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Menú ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_conversation, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_call) {
            callNumber(contact.getPhone());
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
