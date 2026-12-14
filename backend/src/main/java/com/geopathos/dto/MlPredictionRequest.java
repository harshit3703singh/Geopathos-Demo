
package com.geopathos.dto;

public class MlPredictionRequest {

    private Double bvp;
    private Double eda;
    private Double x;
    private Double y;
    private Double z;
    private Double temperature;

    public MlPredictionRequest() {
    }

    public MlPredictionRequest(
            Double bvp,
            Double eda,
            Double x,
            Double y,
            Double z,
            Double temperature) {

        this.bvp = bvp;
        this.eda = eda;
        this.x = x;
        this.y = y;
        this.z = z;
        this.temperature = temperature;
    }

    public Double getBvp() {
        return bvp;
    }

    public void setBvp(Double bvp) {
        this.bvp = bvp;
    }

    public Double getEda() {
        return eda;
    }

    public void setEda(Double eda) {
        this.eda = eda;
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getZ() {
        return z;
    }

    public void setZ(Double z) {
        this.z = z;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
}
