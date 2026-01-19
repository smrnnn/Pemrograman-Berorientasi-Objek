package projectlanjutan;

import javafx.beans.property.*;

public class PesananItem {
    private final Menu menu;
    private final IntegerProperty jumlah;
    private final DoubleProperty subtotal;

    public PesananItem(Menu menu) {
        this.menu = menu;
        this.jumlah = new SimpleIntegerProperty(menu.getJumlah());
        this.subtotal = new SimpleDoubleProperty(menu.getSubtotal());
    }

    public Menu getMenu() {
        return menu;
    }

    public int getJumlah() {
        return jumlah.get();
    }

    public void setJumlah(int value) {
        jumlah.set(value);
        updateSubtotal();
    }

    public IntegerProperty jumlahProperty() {
        return jumlah;
    }

    public double getSubtotal() {
        return subtotal.get();
    }

    public DoubleProperty subtotalProperty() {
        return subtotal;
    }

    private void updateSubtotal() {
        subtotal.set(menu.getHarga() * jumlah.get());
    }

    public String getNamaMenu() {
        return menu.getNamaMenu();
    }
}