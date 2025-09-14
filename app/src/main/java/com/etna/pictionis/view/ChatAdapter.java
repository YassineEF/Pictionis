package com.etna.pictionis.view;

import android.content.Context;
import android.view.*;
import android.widget.*;
import com.etna.pictionis.R;

import java.util.List;
import java.util.Map;

public class ChatAdapter extends BaseAdapter {

    private final Context context;
    private final List<Map<String, String>> messages;
    private final String currentUsername;

    public ChatAdapter(Context context, List<Map<String, String>> messages, String currentUsername) {
        this.context = context;
        this.messages = messages;
        this.currentUsername = currentUsername;
    }

    @Override public int getCount() { return messages.size(); }
    @Override public Object getItem(int position) { return messages.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Map<String, String> msg = messages.get(position);
        String sender = msg.get("sender");
        String text = msg.get("text");

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_chat_message, parent, false);
        }

        TextView tvSender = convertView.findViewById(R.id.tvSender);
        TextView tvMessage = convertView.findViewById(R.id.tvMessage);
        LinearLayout messageContainer = convertView.findViewById(R.id.messageContainer);

        tvSender.setText(sender != null ? sender : "Inconnu");
        tvMessage.setText(text);

        if (sender != null && sender.equals(currentUsername)) {
            messageContainer.setBackgroundResource(R.drawable.bg_message_self);
            tvSender.setText("Vous");
        } else {
            messageContainer.setBackgroundResource(R.drawable.bg_message_other);
        }

        return convertView;
    }
}
