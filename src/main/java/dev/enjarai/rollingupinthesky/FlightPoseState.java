package dev.enjarai.rollingupinthesky;

/// Shared between client and server code (the integrated server runs in the client's JVM).
public final class FlightPoseState {
    /// Written by the local client every tick; stays true on a dedicated server.
    public static volatile boolean enabled = true;

    private FlightPoseState() {
    }
}
