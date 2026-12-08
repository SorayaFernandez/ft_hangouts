package com.soraya.fthangouts.sms;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsMessage;

import com.soraya.fthangouts.data.Contact;
import com.soraya.fthangouts.data.ContactRepository;
import com.soraya.fthangouts.data.MessageRepository;
import com.soraya.fthangouts.util.DataNotifier;

/**
 * Recibe los SMS entrantes y los guarda en la conversación del contacto.
 * Si el número no está guardado, se crea un contacto nuevo con el número como nombre.
 */
public class SmsReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) {
            return;
        }

        SmsMessage[] parts = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (parts == null || parts.length == 0) {
            return;
        }

        // Un SMS largo llega en varias partes: se vuelven a unir
        String sender = parts[0].getDisplayOriginatingAddress();
        StringBuilder body = new StringBuilder();
        for (SmsMessage part : parts) {
            body.append(part.getDisplayMessageBody());
        }

        ContactRepository contacts = new ContactRepository(context);
        Contact contact = contacts.findByPhone(sender);
        if (contact == null) {
            contact = new Contact();
            contact.setFirstName(sender);
            contact.setPhone(sender);
            contacts.insert(contact);
        }

        new MessageRepository(context).insert(
                contact.getId(), body.toString(), false, System.currentTimeMillis());

        DataNotifier.notifyChanged(context);
    }
}
