package com.example

import io.ktor.server.response.respond
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.*
import kotlin.collections.mapOf

@Serializable
data class Message(
    val text: String,
    @SerialName("sender_id")
    val senderId: String,
    @SerialName("receiver_id")
    val receiverId: String,
    val delivered: Boolean = false,
    val read: Boolean = false,
)

val DMDB = mutableMapOf<String, MutableList<Message>>()


fun Routing.webSocketRoutes() {

    webSocket("echo") {
        val myMessage = receiveDeserialized<Message>()
        sendSerialized(myMessage)
    }

    webSocket("/broadcast") { // websocketSession
        val connectionToMe = UUID.randomUUID().toString()
        Broadcast.addConnection(connectionToMe, this)

        // broadcast all my messages
        try {
            while (true) {
                val message = receiveDeserialized<Message>()
                Broadcast.broadcast(message = message.toString())
            }
        } finally {
            Broadcast.removeConnection(connectionToMe)
        }
    }

    // direct message
    webSocket("/dm/{myId}") {
        val myId = call.parameters["myId"] ?: error("myId is required")
        DirectMessaging.addConnection(myId, this)

        // send just to one
        try {
            while (true) {
                val message = receiveDeserialized<Message>()
                val delivered = DirectMessaging.trySendSerialized(message.receiverId, message)
                // add to a database, so then when the client opens the app, can connect again or first request the messages via rest
                DMDB.computeIfAbsent(message.receiverId) { mutableListOf() }.add(message.copy(delivered = delivered))
            }
        } finally {
            Broadcast.removeConnection(myId)
        }

    }

    get("/unread/{myId}"){ // get my unread messages
        // in this case with postman I would see all, tomorrow I try with the other laptop
        val myId = call.parameters["myId"] ?: error("myId is required")
        val myMessages = DMDB[myId] ?: emptyList()
        call.respond(mapOf("myMessages" to myMessages))
    }

}