package projectlanjutan;

public class Makanan extends Menu {

    public Makanan(int idMenu, String namaMenu, double harga, int jumlah) {
        this.idMenu = idMenu;
        this.namaMenu = namaMenu;
        this.harga = harga;
        this.jumlah = jumlah;
        this.kategori = "Makanan";
    }

    public String infoKategori() {
        return "Makanan";
    }
}