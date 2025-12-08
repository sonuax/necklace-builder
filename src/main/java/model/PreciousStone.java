package model;

// Дорогоцінний камінь
public class PreciousStone extends Stone {
    private static final long serialVersionUID = 3L;

    private String clarity; // Чистота
    private String certificateId; // Номер сертифіката
    private String cut; // Огранка

    public PreciousStone(String name, String color, double weight, double pricePerCarat, double transparency, String clarity, String certificateId, String cut) {
        super(name, color, weight, pricePerCarat, transparency);
        this.clarity = clarity;
        this.certificateId = certificateId;
        this.cut = cut;
    }

    public String getClarity() {
        return clarity;
    }

    public String getCertificateId() {
        return certificateId;
    }

    public String getCut() {
        return cut;
    }


    public void setClarity(String clarity) {
        this.clarity = clarity;
    }

    public void setCertificateId(String certificateId) {
        this.certificateId = certificateId;
    }

    public void setCut(String cut) {
        this.cut = cut;
    }

    @Override
    public void printInfo() {
        printBaseInfo();
        System.out.printf("Тип: Дорогоцінний | Чистота: %s | Сертиф.: %s | Огранка: %s |\n", clarity, certificateId, cut);
    }
}