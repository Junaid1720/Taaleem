package com.example.loginpageforproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ChatRoomActivity extends AppCompatActivity {

    private String receiverId, receiverName, senderId;
    private TextView titleName;
    private RecyclerView recyclerView;
    private EditText messageInput;
    private ImageButton sendButton;
    
    private MessageAdapter adapter;
    private List<Message> messageList;
    private DatabaseReference mDatabase;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_room);

        receiverId = getIntent().getStringExtra("RECEIVER_ID");
        receiverName = getIntent().getStringExtra("RECEIVER_NAME");
        senderId = FirebaseAuth.getInstance().getUid();

        mDatabase = FirebaseDatabase.getInstance("https://taaleem-40fa6-default-rtdb.firebaseio.com/").getReference();

        titleName = findViewById(R.id.chat_title_name);
        titleName.setText(receiverName);

        recyclerView = findViewById(R.id.message_recycler);
        messageInput = findViewById(R.id.message_input);
        sendButton = findViewById(R.id.send_button);

        findViewById(R.id.chat_back_button).setOnClickListener(v -> finish());

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        setupNavigation();
        fetchUserRoleAndSetupNav();
        readMessages();

        findViewById(R.id.btn_report_chat).setOnClickListener(v -> {
            ReportUtils.showReportDialog(this, receiverId, receiverName);
        });

        sendButton.setOnClickListener(v -> {
            String msg = messageInput.getText().toString().trim();
            if (!msg.isEmpty()) {
                sendMessage(senderId, receiverId, msg);
                messageInput.setText("");
            }
        });
    }

    private void fetchUserRoleAndSetupNav() {
        if (senderId == null) return;
        mDatabase.child("Users").child(senderId).child("role")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        userRole = snapshot.getValue(String.class);
                        setupNavigation();
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.teacher_bottom_navigation);
        if (nav == null) return;

        nav.getMenu().clear();
        if ("teacher".equals(userRole)) {
            nav.inflateMenu(R.menu.teacher_nav_menu);
        } else {
            nav.inflateMenu(R.menu.bottom_nav_menu);
        }

        nav.setVisibility(View.VISIBLE);
        nav.setSelectedItemId(R.id.nav_chat);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Intent i = new Intent(this, "teacher".equals(userRole) ? DashboardActivity.class : CategoriesActivity.class);
                startActivity(i);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                Intent i = new Intent(this, "teacher".equals(userRole) ? TeacherProfileActivity.class : ViewStudentProfileActivity.class);
                startActivity(i);
                finish();
                return true;
            } else if (id == R.id.nav_lessons) {
                if ("student".equals(userRole)) {
                    startActivity(new Intent(this, MyLessonsActivity.class));
                    finish();
                    return true;
                }
            }
            return id == R.id.nav_chat;
        });
    }

    private void sendMessage(String sender, String receiver, String message) {
        DatabaseReference reference = mDatabase.child("Chats");
        long timestamp = System.currentTimeMillis();
        Message chatMessage = new Message(sender, receiver, message, timestamp);
        reference.push().setValue(chatMessage);
    }

    private void readMessages() {
        mDatabase.child("Chats").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messageList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Message msg = ds.getValue(Message.class);
                    if (msg != null) {
                        if ((msg.getReceiverId().equals(receiverId) && msg.getSenderId().equals(senderId)) ||
                                (msg.getReceiverId().equals(senderId) && msg.getSenderId().equals(receiverId))) {
                            messageList.add(msg);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                recyclerView.scrollToPosition(messageList.size() - 1);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int MSG_TYPE_SENT = 1;
        private static final int MSG_TYPE_RECEIVED = 2;
        private List<Message> list;

        public MessageAdapter(List<Message> list) { this.list = list; }

        @Override
        public int getItemViewType(int position) {
            if (list.get(position).getSenderId().equals(senderId)) {
                return MSG_TYPE_SENT;
            } else {
                return MSG_TYPE_RECEIVED;
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == MSG_TYPE_SENT) {
                View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_sent, parent, false);
                return new SentViewHolder(v);
            } else {
                View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_received, parent, false);
                return new ReceivedViewHolder(v);
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            Message m = list.get(position);
            if (holder instanceof SentViewHolder) {
                ((SentViewHolder) holder).msgText.setText(m.getMessage());
            } else {
                ((ReceivedViewHolder) holder).msgText.setText(m.getMessage());
            }
        }

        @Override
        public int getItemCount() { return list.size(); }

        class SentViewHolder extends RecyclerView.ViewHolder {
            TextView msgText;
            public SentViewHolder(@NonNull View itemView) {
                super(itemView);
                msgText = itemView.findViewById(R.id.text_message_sent);
            }
        }

        class ReceivedViewHolder extends RecyclerView.ViewHolder {
            TextView msgText;
            public ReceivedViewHolder(@NonNull View itemView) {
                super(itemView);
                msgText = itemView.findViewById(R.id.text_message_received);
            }
        }
    }
}
