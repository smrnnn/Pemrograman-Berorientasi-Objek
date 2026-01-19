package projectlanjutan;

public class Minuman extends Menu {

    public Minuman(int idMenu, String namaMenu, double harga, int jumlah) {
        this.idMenu = idMenu;
        this.namaMenu = namaMenu;
        this.harga = harga;
        this.jumlah = jumlah;
        this.kategori = "Minuman";
    }

    public String infoKategori() {
        return "Minuman";
    }
}