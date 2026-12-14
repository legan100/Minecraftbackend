package de.niconagel.minecraftbackend.monitoring;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServerMetrics {
    private int onlinePlayers;
    private int maxPlayers;
    private double tps = 20.0;
    private double ramUsed;
    private double ramMax;
    private double cpuUsage;
    private long latency;
    private long uptime;
    private long lastUpdate;

    public void update(int onlinePlayers, int maxPlayers,double tps,double ramUsed,double ramMax,double cpuUsage,long uptime) {
        this.onlinePlayers = Math.max(0, onlinePlayers);
        this.maxPlayers = Math.max(0, maxPlayers);
        this.tps = Math.max(0, tps);
        this.ramUsed = Math.max(0, ramUsed);
        this.ramMax = Math.max(0, ramMax);
        this.cpuUsage = Math.max(0, Math.min(100, cpuUsage));
        this.uptime = Math.max(0, uptime);
        this.lastUpdate = System.currentTimeMillis();
    }

    public void updateLatency(long latency) {
        this.latency = Math.max(0, latency);
    }

    public boolean isOutdated(long timeout) {
        return lastUpdate == 0 || System.currentTimeMillis() - lastUpdate > timeout;
    }
}
