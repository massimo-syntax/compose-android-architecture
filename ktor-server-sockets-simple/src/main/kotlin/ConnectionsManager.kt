package com.example

import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.server.websocket.sendSerialized
import io.ktor.websocket.Frame
import kotlinx.coroutines.isActive
import java.util.concurrent.ConcurrentHashMap

interface ConnectionManager {
    val connections: ConcurrentHashMap<String, DefaultWebSocketServerSession>

    fun addConnection(id: String, session: DefaultWebSocketServerSession) {
        connections[id] = session
    }

    fun removeConnection(id: String) {
        connections.remove(id)
    }
}


object Broadcast : ConnectionManager {
    override val connections = ConcurrentHashMap<String, DefaultWebSocketServerSession>()

    suspend fun broadcast(message: String, senderId: String? = null) {
        connections.values.forEach { session ->
            if (session.isActive) {
                session.send(Frame.Text(message))
            }
        }
    }
}

object DirectMessaging : ConnectionManager {
    override val connections = ConcurrentHashMap<String, DefaultWebSocketServerSession>()

    // has to be inline reified because otherwise sendSerialized would also need the serializer
    suspend inline fun trySendSerialized(username: String, message: Message): Boolean {
        val session = connections[username]
        return if (session != null && session.isActive) {
            session.sendSerialized(message)
            true
        } else
            false
    }


}