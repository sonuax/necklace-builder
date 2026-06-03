package dto;

public class StoneRequest {
    private String name;
    private String color;
    private double weight;
    private double pricePerCarat;
    private double transparency;
    private boolean isPrecious;
    
    // Precious-specific
    private String clarity;
    private String certificateId;
    
    // SemiPrecious-specific
    private int decorativeGrade;
    
    // Common optional
    private String cut;

    public StoneRequest(String name, String color, double weight, double pricePerCarat, double transparency, boolean isPrecious) {
        this.name = name;
        this.color = color;
        this.weight = weight;
        this.pricePerCarat = pricePerCarat;
        this.transparency = transparency;
        this.isPrecious = isPrecious;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public double getPricePerCarat() { return pricePerCarat; }
    public void setPricePerCarat(double pricePerCarat) { this.pricePerCarat = pricePerCarat; }

    public double getTransparency() { return transparency; }
    public void setTransparency(double transparency) { this.transparency = transparency; }

    public boolean isPrecious() { return isPrecious; }
    public void setPrecious(boolean precious) { isPrecious = precious; }

    public String getClarity() { return clarity; }
    public void setClarity(String clarity) { this.clarity = clarity; }

    public String getCertificateId() { return certificateId; }
    public void setCertificateId(String certificateId) { this.certificateId = certificateId; }

    public int getDecorativeGrade() { return decorativeGrade; }
    public void setDecorativeGrade(int decorativeGrade) { this.decorativeGrade = decorativeGrade; }

    public String getCut() { return cut; }
    public void setCut(String cut) { this.cut = cut; }
}
