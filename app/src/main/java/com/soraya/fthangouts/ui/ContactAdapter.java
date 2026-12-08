package com.soraya.fthangouts.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.soraya.fthangouts.R;
import com.soraya.fthangouts.data.Contact;
import com.soraya.fthangouts.util.AvatarUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador de la lista de contactos: avatar, nombre y último mensaje.
 */
class ContactAdapter extends BaseAdapter {

    private static final float AVATAR_TEXT_SP = 18f;

    private final LayoutInflater inflater;
    private final List<Contact> contacts = new ArrayList<>();

    ContactAdapter(Context context) {
        inflater = LayoutInflater.from(context);
    }

    void setContacts(List<Contact> newContacts) {
        contacts.clear();
        contacts.addAll(newContacts);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return contacts.size();
    }

    @Override
    public Contact getItem(int position) {
        return contacts.get(position);
    }

    @Override
    public long getItemId(int position) {
        return contacts.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_contact, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Contact contact = getItem(position);
        AvatarUtils.bind(holder.avatar, contact, AVATAR_TEXT_SP);
        holder.name.setText(contact.getDisplayName());

        // Resumen: el último mensaje si lo hay; si no, el teléfono
        String lastMessage = contact.getLastMessage();
        holder.summary.setText(lastMessage != null ? lastMessage : contact.getPhone());
        return convertView;
    }

    private static final class ViewHolder {
        final View avatar;
        final TextView name;
        final TextView summary;

        ViewHolder(View root) {
            avatar = root.findViewById(R.id.contact_avatar);
            name = root.findViewById(R.id.contact_name);
            summary = root.findViewById(R.id.contact_summary);
        }
    }
}
