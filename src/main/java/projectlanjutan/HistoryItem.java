package projectlanjutan;

import javafx.beans.property.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoryItem {
    private final IntegerProperty idPesanan;
    private final StringProperty tanggal;
    private final DoubleProperty totalBayar;
    private final StringProperty status;

    public HistoryItem(int idPesanan, LocalDateTime tanggal, double totalBayar, String status) {
        this.idPesanan = new SimpleIntegerProperty(idPesanan);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        this.tanggal = new SimpleStringProperty(tanggal.format(formatter));
        
        this.totalBayar = new SimpleDoubleProperty(totalBayar);
        this.status = new SimpleStringProperty(status);
    }

    public int getIdPesanan() {
        return idPesanan.get();
    }

    public IntegerProperty idPesananProperty() {
        return idPesanan;
    }

    public String getTanggal() {
        return tanggal.get();
    }

    public StringProperty tanggalProperty() {
        return tanggal;
    }

    public double getTotalBayar() {
        return totalBayar.get();
    }

    public DoubleProperty totalBayarProperty() {
        return totalBayar;
    }

    public String getStatus() {
        return status.get();
    }

    public StringProperty statusProperty() {
        return status;
    }
}