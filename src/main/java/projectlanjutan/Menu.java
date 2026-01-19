package projectlanjutan;

public class Menu {
    protected int idMenu;
    protected String namaMenu;
    protected double harga;
    protected int jumlah;
    protected String kategori;

    public int getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(int idMenu) {
        this.idMenu = idMenu;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public double getHarga() {
        return harga;
    }

    public int getJumlah() {
        return jumlah;
    }

    public String getKategori() {
        return kategori;
    }

    public double getSubtotal() {
        return harga * jumlah;
    }
}