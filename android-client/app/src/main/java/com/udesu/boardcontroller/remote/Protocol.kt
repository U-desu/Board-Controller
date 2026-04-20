package com.udesu.boardcontroller.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object CommandType {
    const val NEXT = "next"
    const val PREV = "prev"
    const val ACK = "ack"
    const val PING = "ping"
    const val PONG = "pong"
}

@Serializable
data class CommandEnvelope(
    val type: String,
    val id: String,
    val ts: Long,
    val payload: Map<String, String> = emptyMap()
)

@Serializable
data class AckPayload(
    @SerialName("ack_id")
    val ackId: String,
    val status: String
)
