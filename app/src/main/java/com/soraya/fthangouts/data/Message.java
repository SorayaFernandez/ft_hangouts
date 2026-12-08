package com.soraya.fthangouts.data;

/**
 * Un SMS de una conversación. "outgoing" indica si lo he enviado yo.
 */
public class Message {

    private final long id;
    private final long contactId;
    private final String body;
    private final long date;
    private final boolean outgoing;

    public Message(long id, long contactId, String body, long date, boolean outgoing) {
        this.id = id;
        this.contactId = contactId;
        this.body = body;
        this.date = date;
        this.outgoing = outgoing;
    }

    public long getId() {
        return id;
    }

    public long getContactId() {
        return contactId;
    }

    public String getBody() {
        return body;
    }

    public long getDate() {
        return date;
    }

    public boolean isOutgoing() {
        return outgoing;
    }
}
