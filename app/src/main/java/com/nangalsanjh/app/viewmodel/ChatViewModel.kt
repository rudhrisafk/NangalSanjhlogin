package com.nangalsanjh.app.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class ChatMessage(
    val id: String = "",
    val senderUid: String = "",
    val text: String = "",
    val timeStamp: Long = 0L
)

data class ChatSummary(
    val chatId: String = "",
    val otherUid: String = "",
    val otherName: String = "",
    val lastMessage: String = "",
    val lastTimestamp: Long = 0L
)

/**
 * One-to-one chat. Firestore layout:
 *   chats/{uidA_uidB}                 -> participants, names{uid:name}, lastMessage, lastTimestamp
 *   chats/{uidA_uidB}/messages/{id}   -> senderUid, text, timeStamp
 */
class ChatViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    val myUid: String get() = auth.currentUser?.uid ?: ""

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _chats = MutableStateFlow<List<ChatSummary>>(emptyList())
    val chats: StateFlow<List<ChatSummary>> = _chats

    private val _otherName = MutableStateFlow("")
    val otherName: StateFlow<String> = _otherName

    private val _chatsLoading = MutableStateFlow(true)
    val chatsLoading: StateFlow<Boolean> = _chatsLoading

    private var messagesListener: ListenerRegistration? = null
    private var chatsListener: ListenerRegistration? = null
    private var myName: String = ""
    private var openChatId: String = ""
    private var openOtherUid: String = ""
    private var openOtherName: String = ""

    init {
        val uid = myUid
        if (uid.isNotEmpty()) {
            db.collection("users").document(uid).get()
                .addOnSuccessListener { myName = it.getString("name") ?: "" }
        }
    }

    private fun chatIdFor(otherUid: String) = listOf(myUid, otherUid).sorted().joinToString("_")

    fun openChat(otherUid: String, otherName: String) {
        if (myUid.isEmpty() || otherUid.isEmpty()) return
        openOtherUid = otherUid
        openOtherName = otherName
        openChatId = chatIdFor(otherUid)
        _otherName.value = otherName
        // Job posts store a placeholder name for seekers, so look up the real one
        db.collection("users").document(otherUid).get().addOnSuccessListener { doc ->
            val real = doc.getString("name") ?: ""
            if (real.isNotEmpty() && openOtherUid == otherUid) {
                openOtherName = real
                _otherName.value = real
            }
        }
        messagesListener?.remove()
        _messages.value = emptyList()
        messagesListener = db.collection("chats").document(openChatId)
            .collection("messages")
            .orderBy("timeStamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, e ->
                if (e != null) return@addSnapshotListener
                _messages.value = snap?.documents?.map { d ->
                    ChatMessage(
                        id = d.id,
                        senderUid = d.getString("senderUid") ?: "",
                        text = d.getString("text") ?: "",
                        timeStamp = d.getLong("timeStamp") ?: 0L
                    )
                } ?: emptyList()
            }
    }

    fun send(text: String) {
        val msg = text.trim()
        if (msg.isEmpty() || openChatId.isEmpty() || myUid.isEmpty()) return
        val now = System.currentTimeMillis()
        val chatRef = db.collection("chats").document(openChatId)
        chatRef.collection("messages").add(
            hashMapOf("senderUid" to myUid, "text" to msg, "timeStamp" to now)
        )
        chatRef.set(
            hashMapOf(
                "participants" to listOf(myUid, openOtherUid),
                "names" to hashMapOf(myUid to myName, openOtherUid to openOtherName),
                "lastMessage" to msg,
                "lastTimestamp" to now,
                "lastSenderUid" to myUid
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )
    }

    fun closeChat() {
        messagesListener?.remove()
        messagesListener = null
        openChatId = ""
    }

    fun loadInbox() {
        if (myUid.isEmpty()) {
            _chatsLoading.value = false
            return
        }
        chatsListener?.remove()
        chatsListener = db.collection("chats")
            .whereArrayContains("participants", myUid)
            .addSnapshotListener { snap, e ->
                _chatsLoading.value = false
                if (e != null) return@addSnapshotListener
                _chats.value = snap?.documents?.mapNotNull { d ->
                    @Suppress("UNCHECKED_CAST")
                    val participants = d.get("participants") as? List<String> ?: return@mapNotNull null
                    @Suppress("UNCHECKED_CAST")
                    val names = d.get("names") as? Map<String, String> ?: emptyMap()
                    val other = participants.firstOrNull { it != myUid } ?: return@mapNotNull null
                    ChatSummary(
                        chatId = d.id,
                        otherUid = other,
                        otherName = names[other] ?: "",
                        lastMessage = d.getString("lastMessage") ?: "",
                        lastTimestamp = d.getLong("lastTimestamp") ?: 0L
                    )
                }?.sortedByDescending { it.lastTimestamp } ?: emptyList()
            }
    }

    override fun onCleared() {
        messagesListener?.remove()
        chatsListener?.remove()
        super.onCleared()
    }
}
