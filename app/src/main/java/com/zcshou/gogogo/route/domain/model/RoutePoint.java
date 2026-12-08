package com.acooldog.toolbox.route.domain.model;

public final class RoutePoint {
    private final double bdLongitude;
    private final double bdLatitude;
    private final double wgsLongitude;
    private final double wgsLatitude;
    private final double altitude;

    public RoutePoint(double bdLongitude, double bdLatitude, double wgsLongitude, double wgsLatitude) {
        this(bdLongitude, bdLatitude, wgsLongitude, wgsLatitude, Double.NaN);
    }

    public RoutePoint(double bdLongitude, double bdLatitude, double wgsLongitude, double wgsLatitude, double altitude) {
        this.bdLongitude = bdLongitude;
        this.bdLatitude = bdLatitude;
        this.wgsLongitude = wgsLongitude;
        this.wgsLatitude = wgsLatitude;
        this.altitude = Double.isFinite(altitude) ? altitude : Double.NaN;
    }

    public double getBdLongitude() {
        return bdLongitude;
    }

    public double getBdLatitude() {
        return bdLatitude;
    }

    public double getWgsLongitude() {
        return wgsLongitude;
    }

    public double getWgsLatitude() {
        return wgsLatitude;
    }

    public boolean hasAltitude() {
        return Double.isFinite(altitude);
    }

    public double getAltitudeOr(double fallback) {
        return hasAltitude() ? altitude : fallback;
    }

    public double interpolateAltitude(RoutePoint end, double ratio) {
        if (!hasAltitude()) {
            return end.altitude;
        }
        if (!end.hasAltitude()) {
            return altitude;
        }
        return altitude + (end.altitude - altitude) * ratio;
    }

    public double getAltitude() {
        return altitude;
    }
}
