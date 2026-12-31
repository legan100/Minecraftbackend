
package de.niconagel.minecraftbackend.network;

public enum PacketType {

    // Connection
    REGISTER,
    REGISTER_SUCCESS,
    REGISTER_FAILED,
    DISCONNECT,

    // Heartbeat
    HEARTBEAT,
    HEARTBEAT_RESPONSE,

    // Server
    SERVER_STATUS,
    SERVER_INFO,
    SERVER_RESTART,
    SERVER_STOP,
    SERVER_START,

    // Broadcast
    GLOBAL_BROADCAST,
    GROUP_BROADCAST,
    SERVER_BROADCAST,
    BROADCAST_RECEIVED,

    // Maintenance
    MAINTENANCE_GLOBAL,
    MAINTENANCE_GROUP,
    MAINTENANCE_SERVER,
    MAINTENANCE_BYPASS,

    // Monitoring
    METRICS_UPDATE,
    METRICS_REQUEST,
    METRICS_RESPONSE,

    // Backend
    BACKEND_RESTART,
    BACKEND_SHUTDOWN,

    // General
    COMMAND,
    RESPONSE,
    ERROR,
    PING,
    PONG
}
