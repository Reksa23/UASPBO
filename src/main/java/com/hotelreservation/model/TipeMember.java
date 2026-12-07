package com.hotelreservation.model;

/**
 * Tingkatan keanggotaan tamu hotel beserta persentase diskon biaya kamar.
 */
public enum TipeMember {
    REGULER("Reguler", 0.00),
    MEMBER("Member", 0.10),
    VIP("VIP", 0.20);

    private final String label;
    private final double diskon;

    TipeMember(String label, double diskon) {
        this.label = label;
        this.diskon = diskon;
    }

    public String getLabel() {
        return label;
    }

    public double getDiskon() {
        return diskon;
    }

    public String getLabelBadge() {
        return switch (this) {
            case VIP -> "★ VIP (20%)";
            case MEMBER -> "Member (10%)";
            case REGULER -> "Reguler";
        };
    }

    @Override
    public String toString() {
        return String.format("%s (Diskon %.0f%%)", label, diskon * 100);
    }
}
