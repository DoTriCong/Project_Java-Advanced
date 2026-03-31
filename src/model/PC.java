package model;

// Mô hình dữ liệu cho PC trong quán net
public class PC {
    private int pcId;
    private String pcName;            // Ví dụ: PC-01, PC-02
    private String region;            // STANDARD, VIP, STREAM_ROOM
    private String configuration;     // Cấu hình máy (CPU, RAM, GPU...)
    private double pricePerHour;      // Giá tiền/giờ
    private String status;            // AVAILABLE, IN_USE, MAINTENANCE
    private long createdAt;
    private long updatedAt;

    // Constructor không tham số
    public PC() {
    }

    // Constructor đầy đủ
    public PC(int pcId, String pcName, String region, String configuration,
              double pricePerHour, String status, long createdAt, long updatedAt) {
        this.pcId = pcId;
        this.pcName = pcName;
        this.region = region;
        this.configuration = configuration;
        this.pricePerHour = pricePerHour;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Constructor cho tạo mới
    public PC(String pcName, String region, String configuration, double pricePerHour) {
        this.pcName = pcName;
        this.region = region;
        this.configuration = configuration;
        this.pricePerHour = pricePerHour;
        this.status = "AVAILABLE";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // Getters và Setters
    public int getPcId() {
        return pcId;
    }

    public void setPcId(int pcId) {
        this.pcId = pcId;
    }

    public String getPcName() {
        return pcName;
    }

    public void setPcName(String pcName) {
        this.pcName = pcName;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getConfiguration() {
        return configuration;
    }

    public void setConfiguration(String configuration) {
        this.configuration = configuration;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(double pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "PC{" +
                "pcId=" + pcId +
                ", pcName='" + pcName + '\'' +
                ", region='" + region + '\'' +
                ", pricePerHour=" + pricePerHour +
                ", status='" + status + '\'' +
                '}';
    }
}
