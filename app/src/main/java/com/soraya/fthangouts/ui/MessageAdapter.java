package com.soraya.fthangouts.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.soraya.fthangouts.R;
import com.soraya.fthangouts.data.Message;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Burbujas de la conversación. Los mensajes enviados van a la derecha
 * con el color de la cabecera; los recibidos, a la izquierda en blanco.
 */
class MessageAdapter extends BaseAdapter {

    private static final int TYPE_INCOMING = 0;
    private static final int TYPE_OUTGOING = 1;

    private final LayoutInflater inflater;
    private final String meLabel;
    private final List<Message> messages = new ArrayList<>();
    private String contactName = "";
    private int accentColor;

    MessageAdapter(Context context) {
        inflater = LayoutInflater.from(context);
        meLabel = context.getString(R.string.sender_me);
    }

    void setConversation(String contactName, List<Message> newMessages) {
        this.contactName = contactName;
        messages.clear();
        messages.addAll(newMessages);
        notifyDataSetChanged();
    }

    void setAccentColor(int color) {
        accentColor = color;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return messages.size();
    }

    @Override
    public Message getItem(int position) {
        return messages.get(position);
    }

    @Override
    public long getItemId(int position) {
        return messages.get(position).getId();
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).isOutgoing() ? TYPE_OUTGOING : TYPE_INCOMING;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Message message = getItem(position);
        boolean outgoing = message.isOutgoing();

        if (convertView == null) {
            int layout = outgoing ? R.layout.item_message_out : R.layout.item_message_in;
            convertView = inflater.inflate(layout, parent, false);
        }

        TextView sender = convertView.findViewById(R.id.message_sender);
        TextView body = convertView.findViewById(R.id.message_body);
        TextView time = convertView.findViewById(R.id.message_time);

        // Se indica siempre quién envía cada mensaje
        sender.setText(outgoing ? meLabel : contactName);
        body.setText(message.getBody());
        time.setText(formatDate(message.getDate()));

        ColorStateList accent = ColorStateList.valueOf(accentColor);
        if (outgoing) {
            convertView.findViewById(R.id.message_bubble).setBackgroundTintList(accent);
        } else {
            sender.setTextColor(accent);
        }
        return convertView;
    }

    // Hoy solo se muestra la hora; otros días, fecha y hora
    private static String formatDate(long millis) {
        DateFormat format = DateUtils.isToday(millis)
                ? DateFormat.getTimeInstance(DateFormat.SHORT)
                : DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
        return format.format(new Date(millis));
    }
}
