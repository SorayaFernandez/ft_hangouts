package com.soraya.fthangouts.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.soraya.fthangouts.R;
import com.soraya.fthangouts.data.Contact;
import com.soraya.fthangouts.data.ContactRepository;
import com.soraya.fthangouts.util.AvatarUtils;
import com.soraya.fthangouts.util.PhotoStorage;

import java.io.IOException;

/**
 * Formulario para crear un contacto nuevo o editar uno existente.
 */
public class ContactEditActivity extends BaseActivity {

    private static final String EXTRA_CONTACT_ID = "contact_id";
    private static final String STATE_PHOTO_PATH = "photo_path";
    private static final int REQUEST_PICK_PHOTO = 1;
    private static final float AVATAR_TEXT_SP = 34f;

    private ContactRepository repository;
    private Contact contact;

    // La foto original y la elegida en el formulario se guardan por separado
    // para poder borrar la que sobre al guardar o al cancelar
    private String originalPhotoPath;
    private String currentPhotoPath;
    private boolean saved;

    private View avatar;
    private TextView changePhotoButton;
    private EditText firstNameInput;
    private EditText lastNameInput;
    private EditText phoneInput;
    private EditText emailInput;
    private EditText addressInput;
    private EditText notesInput;
    private Button saveButton;

    public static Intent newIntent(Context context) {
        return new Intent(context, ContactEditActivity.class);
    }

    public static Intent newIntent(Context context, long contactId) {
        return newIntent(context).putExtra(EXTRA_CONTACT_ID, contactId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_edit);
        enableUpButton();
        bindViews();

        repository = new ContactRepository(this);
        long contactId = getIntent().getLongExtra(EXTRA_CONTACT_ID, Contact.NO_ID);

        if (contactId == Contact.NO_ID) {
            contact = new Contact();
            setTitle(R.string.title_new_contact);
        } else {
            contact = repository.getById(contactId);
            if (contact == null) {
                finish();
                return;
            }
            setTitle(R.string.title_edit_contact);
        }
        originalPhotoPath = contact.getPhotoPath();

        if (savedInstanceState == null) {
            fillForm();
            currentPhotoPath = originalPhotoPath;
        } else {
            // Al girar la pantalla los EditText se restauran solos; la foto no
            currentPhotoPath = savedInstanceState.getString(STATE_PHOTO_PATH);
        }

        // Las iniciales del avatar se actualizan mientras se escribe el nombre
        TextWatcher nameWatcher = new SimpleTextWatcher(this::refreshAvatar);
        firstNameInput.addTextChangedListener(nameWatcher);
        lastNameInput.addTextChangedListener(nameWatcher);

        avatar.setOnClickListener(v -> pickPhoto());
        changePhotoButton.setOnClickListener(v -> pickPhoto());
        saveButton.setOnClickListener(v -> save());

        refreshAvatar();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PHOTO_PATH, currentPhotoPath);
    }

    @Override
    protected void onDestroy() {
        // Si se sale sin guardar, la foto nueva ya no sirve
        if (isFinishing() && !saved) {
            discardNewPhoto();
        }
        super.onDestroy();
    }

    @Override
    protected void onHeaderColorApplied(int color) {
        saveButton.setBackgroundTintList(ColorStateList.valueOf(color));
        changePhotoButton.setTextColor(color);
    }

    private void bindViews() {
        avatar = findViewById(R.id.edit_avatar);
        changePhotoButton = findViewById(R.id.btn_change_photo);
        firstNameInput = findViewById(R.id.input_first_name);
        lastNameInput = findViewById(R.id.input_last_name);
        phoneInput = findViewById(R.id.input_phone);
        emailInput = findViewById(R.id.input_email);
        addressInput = findViewById(R.id.input_address);
        notesInput = findViewById(R.id.input_notes);
        saveButton = findViewById(R.id.btn_save);
    }

    private void fillForm() {
        firstNameInput.setText(contact.getFirstName());
        lastNameInput.setText(contact.getLastName());
        phoneInput.setText(contact.getPhone());
        emailInput.setText(contact.getEmail());
        addressInput.setText(contact.getAddress());
        notesInput.setText(contact.getNotes());
    }

    private void refreshAvatar() {
        Contact preview = new Contact();
        preview.setFirstName(text(firstNameInput));
        preview.setLastName(text(lastNameInput));
        preview.setPhotoPath(currentPhotoPath);
        AvatarUtils.bind(avatar, preview, AVATAR_TEXT_SP);
    }

    // ---------- Foto de perfil ----------

    private void pickPhoto() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT)
                .setType("image/*")
                .addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, getString(R.string.change_photo)),
                REQUEST_PICK_PHOTO);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PICK_PHOTO || resultCode != RESULT_OK
                || data == null || data.getData() == null) {
            return;
        }
        try {
            String newPath = PhotoStorage.saveFromUri(this, data.getData());
            discardNewPhoto();
            currentPhotoPath = newPath;
            refreshAvatar();
        } catch (IOException e) {
            Toast.makeText(this, R.string.error_photo, Toast.LENGTH_SHORT).show();
        }
    }

    /** Borra la foto elegida en este formulario si no es la que ya estaba guardada. */
    private void discardNewPhoto() {
        if (currentPhotoPath != null && !currentPhotoPath.equals(originalPhotoPath)) {
            PhotoStorage.delete(currentPhotoPath);
        }
    }

    // ---------- Guardar ----------

    private void save() {
        if (!isFormValid()) {
            return;
        }

        contact.setFirstName(text(firstNameInput));
        contact.setLastName(text(lastNameInput));
        contact.setPhone(text(phoneInput));
        contact.setEmail(text(emailInput));
        contact.setAddress(text(addressInput));
        contact.setNotes(text(notesInput));
        contact.setPhotoPath(currentPhotoPath);

        if (contact.isNew()) {
            repository.insert(contact);
        } else {
            repository.update(contact);
        }

        // La foto anterior se ha sustituido por otra
        if (originalPhotoPath != null && !originalPhotoPath.equals(currentPhotoPath)) {
            PhotoStorage.delete(originalPhotoPath);
        }

        saved = true;
        Toast.makeText(this, R.string.contact_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean isFormValid() {
        boolean valid = true;

        if (text(firstNameInput).isEmpty()) {
            firstNameInput.setError(getString(R.string.error_first_name_required));
            valid = false;
        }

        String phone = text(phoneInput);
        if (phone.isEmpty()) {
            phoneInput.setError(getString(R.string.error_phone_required));
            valid = false;
        } else if (!Patterns.PHONE.matcher(phone).matches()) {
            phoneInput.setError(getString(R.string.error_phone_invalid));
            valid = false;
        } else {
            // Dos contactos con el mismo número confundirían los SMS recibidos
            Contact existing = repository.findByPhone(phone);
            if (existing != null && existing.getId() != contact.getId()) {
                phoneInput.setError(getString(R.string.error_phone_duplicated, existing.getDisplayName()));
                valid = false;
            }
        }

        String email = text(emailInput);
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError(getString(R.string.error_email_invalid));
            valid = false;
        }

        return valid;
    }

    private static String text(EditText input) {
        return input.getText().toString().trim();
    }

    /** TextWatcher que solo avisa cuando el texto ya ha cambiado. */
    private static final class SimpleTextWatcher implements TextWatcher {

        private final Runnable onChanged;

        SimpleTextWatcher(Runnable onChanged) {
            this.onChanged = onChanged;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            onChanged.run();
        }
    }
}
