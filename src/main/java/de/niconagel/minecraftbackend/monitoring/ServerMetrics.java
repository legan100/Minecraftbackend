package de.niconagel.minecraftbackend.monitoring;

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

    public synchronized void update(int onlinePlayers, int maxPlayers, double tps, double ramUsed, double ramMax, double cpuUsage, long uptime) {
        this.maxPlayers = Math.max(0, maxPlayers);
        this.onlinePlayers = Math.min(Math.max(0, onlinePlayers), this.maxPlayers);
        this.tps = sanitize(tps, 0, 20);
        this.ramMax = sanitize(ramMax, 0, Double.MAX_VALUE);
        this.ramUsed = this.ramMax > 0
                ? sanitize(ramUsed, 0, this.ramMax)
                : sanitize(ramUsed, 0, Double.MAX_VALUE);
        this.cpuUsage = sanitize(cpuUsage, 0, 100);
        this.uptime = Math.max(0, uptime);
        this.lastUpdate = System.currentTimeMillis();
    }

    public synchronized void updateLatency(long latency) {
        this.latency = Math.max(0, latency);
    }

    public synchronized boolean isOutdated(long timeout) {
        return lastUpdate == 0 || System.currentTimeMillis() - lastUpdate > timeout;
    }

    private double sanitize(double value, double min, double max) {
        if (!Double.isFinite(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    public synchronized int getOnlinePlayers() {
        return onlinePlayers;
    }

    public synchronized int getMaxPlayers() {
        return maxPlayers;
    }

    public synchronized double getTps() {
        return tps;
    }

    public synchronized double getRamUsed() {
        return ramUsed;
    }

    public synchronized double getRamMax() {
        return ramMax;
    }

    public synchronized double getCpuUsage() {
        return cpuUsage;
    }

    public synchronized long getLatency() {
        return latency;
    }

    public synchronized long getUptime() {
        return uptime;
    }

    public synchronized long getLastUpdate() {
        return lastUpdate;
    }
}
