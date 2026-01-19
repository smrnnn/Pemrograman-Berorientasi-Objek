package projectlanjutan;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

public class MainController {

    @FXML private ComboBox<String> cbMenu;
    @FXML private TextField txtJumlah;
    @FXML private Button btnTambah;
    @FXML private Button btnUpdate;
    @FXML private Label lblTotal;
    @FXML private TextArea txtStruk;
    
    // Table Pesanan
    @FXML private TableView<PesananItem> tblPesanan;
    @FXML private TableColumn<PesananItem, String> colNama;
    @FXML private TableColumn<PesananItem, Integer> colJumlah;
    @FXML private TableColumn<PesananItem, Double> colSubtotal;
    @FXML private TableColumn<PesananItem, Void> colAksi;
    
    // Table History
    @FXML private TableView<HistoryItem> tblHistory;
    @FXML private TableColumn<HistoryItem, Integer> colHistoryId;
    @FXML private TableColumn<HistoryItem, String> colHistoryTanggal;
    @FXML private TableColumn<HistoryItem, Double> colHistoryTotal;
    @FXML private TableColumn<HistoryItem, String> colHistoryStatus;
    @FXML private TableColumn<HistoryItem, Void> colHistoryAksi;

    private ObservableList<PesananItem> daftarPesanan = FXCollections.observableArrayList();
    private MenuDAO menuDAO = new MenuDAO();
    private PesananDAO pesananDAO = new PesananDAO();
    private Map<String, Menu> menuMap = new HashMap<>();
    private PesananItem selectedItem = null;
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @FXML
    public void initialize() {
        setupTablePesanan();
        setupTableHistory();
        loadMenuFromDatabase();
        refreshHistory();

        
        // Listener untuk update struk real-time
        daftarPesanan.addListener((javafx.collections.ListChangeListener.Change<? extends PesananItem> c) -> {
            updateStruk();
        });
        
        // Listener untuk seleksi tabel
        tblPesanan.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedItem = newVal;
                cbMenu.setValue(newVal.getNamaMenu() + " - " + (int)newVal.getMenu().getHarga());
                txtJumlah.setText(String.valueOf(newVal.getJumlah()));
                btnUpdate.setDisable(false);
                btnTambah.setDisable(true);
            }
        });
    }

    private void setupTablePesanan() {
        colNama.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNamaMenu()));
        
        colJumlah.setCellValueFactory(new PropertyValueFactory<>("jumlah"));
        colJumlah.setStyle("-fx-alignment: CENTER;");
        
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colSubtotal.setCellFactory(column -> new TableCell<PesananItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatCurrency(item));
                }
                setAlignment(Pos.CENTER_RIGHT);
            }
        });
        
        colAksi.setCellFactory(column -> new TableCell<PesananItem, Void>() {
            private final Button btnDelete = new Button("×");
            
            {
                btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 2 8 2 8;");
                btnDelete.setOnAction(event -> {
                    PesananItem item = getTableView().getItems().get(getIndex());
                    deletePesananItem(item);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btnDelete);
                    setAlignment(Pos.CENTER);
                }
            }
        });
        
        tblPesanan.setItems(daftarPesanan);
    }

    private void setupTableHistory() {
        colHistoryId.setCellValueFactory(new PropertyValueFactory<>("idPesanan"));
        colHistoryId.setStyle("-fx-alignment: CENTER;");
        
        colHistoryTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggal"));
        
        colHistoryTotal.setCellValueFactory(new PropertyValueFactory<>("totalBayar"));
        colHistoryTotal.setCellFactory(column -> new TableCell<HistoryItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatCurrency(item));
                }
                setAlignment(Pos.CENTER_RIGHT);
            }
        });
        
        colHistoryStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colHistoryStatus.setStyle("-fx-alignment: CENTER;");
        
        colHistoryAksi.setCellFactory(column -> new TableCell<HistoryItem, Void>() {
            private final HBox buttons = new HBox(5);
            private final Button btnView = new Button("Lihat");
            private final Button btnDelete = new Button("Hapus");
            
            {
                btnView.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 4 8;");
                btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 4 8;");
                
                btnView.setOnAction(event -> {
                    HistoryItem item = getTableView().getItems().get(getIndex());
                    viewDetailPesanan(item);
                });
                
                btnDelete.setOnAction(event -> {
                    HistoryItem item = getTableView().getItems().get(getIndex());
                    deleteHistoryItem(item);
                });
                
                buttons.getChildren().addAll(btnView, btnDelete);
                buttons.setAlignment(Pos.CENTER);
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);
                }
            }
        });
    }

    private void loadMenuFromDatabase() {
        List<Menu> menuList = menuDAO.getAllMenu();
        List<String> menuDisplay = new ArrayList<>();

        for (Menu menu : menuList) {
            String displayText = menu.getNamaMenu() + " - " + (int)menu.getHarga();
            menuDisplay.add(displayText);
            menuMap.put(displayText, menu);
        }

        cbMenu.setItems(FXCollections.observableArrayList(menuDisplay));
    }

    @FXML
    private void tambahPesanan() {
        try {
            String menuDipilih = cbMenu.getValue();
            int jumlah = Integer.parseInt(txtJumlah.getText());

            if (menuDipilih == null || jumlah <= 0) {
                showAlert("Validasi", "Pilih menu dan isi jumlah dengan benar!", Alert.AlertType.WARNING);
                return;
            }

            Menu menuFromDB = menuMap.get(menuDipilih);
            if (menuFromDB == null) {
                showAlert("Error", "Menu tidak ditemukan!", Alert.AlertType.ERROR);
                return;
            }

            Menu menu;
            if (menuFromDB.getKategori().equals("Makanan")) {
                menu = new Makanan(menuFromDB.getIdMenu(), menuFromDB.getNamaMenu(), 
                                  menuFromDB.getHarga(), jumlah);
            } else {
                menu = new Minuman(menuFromDB.getIdMenu(), menuFromDB.getNamaMenu(), 
                                  menuFromDB.getHarga(), jumlah);
            }

            daftarPesanan.add(new PesananItem(menu));
            updateTotal();
            updateStruk();
            clearForm();

        } catch (NumberFormatException e) {
            showAlert("Error", "Jumlah harus berupa angka!", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void updatePesanan() {
        if (selectedItem == null) return;

        try {
            String menuDipilih = cbMenu.getValue();
            int jumlahBaru = Integer.parseInt(txtJumlah.getText());
            
            if (menuDipilih == null || jumlahBaru <= 0) {
                showAlert("Validasi", "Pilih menu dan isi jumlah dengan benar!", Alert.AlertType.WARNING);
                return;
            }

            // Cek apakah menu berubah
            Menu menuFromDB = menuMap.get(menuDipilih);
            if (menuFromDB == null) {
                showAlert("Error", "Menu tidak ditemukan!", Alert.AlertType.ERROR);
                return;
            }

            // Jika menu berubah, ganti dengan menu baru
            if (!selectedItem.getNamaMenu().equals(menuFromDB.getNamaMenu())) {
                // Buat menu baru sesuai kategori
                Menu menuBaru;
                if (menuFromDB.getKategori().equals("Makanan")) {
                    menuBaru = new Makanan(menuFromDB.getIdMenu(), menuFromDB.getNamaMenu(), 
                                          menuFromDB.getHarga(), jumlahBaru);
                } else {
                    menuBaru = new Minuman(menuFromDB.getIdMenu(), menuFromDB.getNamaMenu(), 
                                          menuFromDB.getHarga(), jumlahBaru);
                }
                
                // Hapus item lama dan tambah item baru
                int index = daftarPesanan.indexOf(selectedItem);
                daftarPesanan.set(index, new PesananItem(menuBaru));
                
            } else {
                // Kalau cuma jumlah yang berubah
                selectedItem.setJumlah(jumlahBaru);
            }
            
            tblPesanan.refresh();
            updateTotal();
            updateStruk();
            clearForm();
            
        } catch (NumberFormatException e) {
            showAlert("Error", "Jumlah harus berupa angka!", Alert.AlertType.ERROR);
        }
    }

    private void deletePesananItem(PesananItem item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi");
        confirm.setHeaderText(null);
        confirm.setContentText("Hapus " + item.getNamaMenu() + " dari daftar pesanan?");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            daftarPesanan.remove(item);
            updateTotal();
            updateStruk();
            clearForm();
        }
    }

    @FXML
    private void simpanPesanan() {
        if (daftarPesanan.isEmpty()) {
            showAlert("Validasi", "Belum ada pesanan!", Alert.AlertType.WARNING);
            return;
        }

        double total = hitungTotalBayar();
        int idPesanan = pesananDAO.simpanPesanan(daftarPesanan, total);

        if (idPesanan > 0) {
            tampilkanStrukFinal(idPesanan, total);
            showAlert("Sukses", "Pesanan berhasil disimpan dengan ID: " + idPesanan, Alert.AlertType.INFORMATION);
            daftarPesanan.clear();
            updateTotal();
            refreshHistory();
        } else {
            showAlert("Error", "Gagal menyimpan pesanan ke database!", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void resetForm() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi");
        confirm.setHeaderText(null);
        confirm.setContentText("Reset semua pesanan?");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            daftarPesanan.clear();
            updateTotal();
            clearForm();
        }
    }

    @FXML
    private void refreshHistory() {
        List<HistoryItem> history = pesananDAO.getAllHistory();
        tblHistory.setItems(FXCollections.observableArrayList(history));
    }

    private void viewDetailPesanan(HistoryItem item) {
        List<DetailPesanan> details = pesananDAO.getDetailPesanan(item.getIdPesanan());
        
        StringBuilder struk = new StringBuilder();
        struk.append("========================================\n");
        struk.append("         DETAIL PESANAN\n");
        struk.append("========================================\n");
        struk.append("ID Pesanan  : ").append(item.getIdPesanan()).append("\n");
        struk.append("Tanggal     : ").append(item.getTanggal()).append("\n");
        struk.append("Status      : ").append(item.getStatus()).append("\n");
        struk.append("========================================\n\n");
        
        for (DetailPesanan detail : details) {
            struk.append(String.format("%-25s x%-3d\n", detail.getNamaMenu(), detail.getJumlah()));
            struk.append(String.format("%35s\n\n", formatCurrency(detail.getSubtotal())));
        }
        
        struk.append("========================================\n");
        struk.append(String.format("TOTAL BAYAR %25s\n", formatCurrency(item.getTotalBayar())));
        struk.append("========================================\n");
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detail Pesanan");
        alert.setHeaderText(null);
        
        TextArea textArea = new TextArea(struk.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setStyle("-fx-font-family: 'Courier New', monospace; -fx-font-size: 12px;");
        textArea.setPrefSize(450, 400);
        
        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }

    private void deleteHistoryItem(HistoryItem item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText(null);
        confirm.setContentText("Hapus pesanan ID " + item.getIdPesanan() + " dari database?\nTindakan ini tidak dapat dibatalkan!");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            boolean success = pesananDAO.deletePesanan(item.getIdPesanan());
            
            if (success) {
                showAlert("Sukses", "Pesanan berhasil dihapus dari database!", Alert.AlertType.INFORMATION);
                refreshHistory();
            } else {
                showAlert("Error", "Gagal menghapus pesanan!", Alert.AlertType.ERROR);
            }
        }
    }

    private void updateStruk() {
        if (daftarPesanan.isEmpty()) {
            return;
        }
        
        StringBuilder struk = new StringBuilder();
        struk.append("================================\n");
        struk.append("   SISTEM PEMESANAN MENU\n");
        struk.append("================================\n");
        struk.append("Tanggal: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        struk.append("================================\n\n");
        
        for (PesananItem item : daftarPesanan) {
            struk.append(String.format("%-25s x%-3d\n", item.getNamaMenu(), item.getJumlah()));
            struk.append(String.format("  @ %s\n", formatCurrency(item.getMenu().getHarga())));
            struk.append(String.format("%35s\n\n", formatCurrency(item.getSubtotal())));
        }
        
        struk.append("================================\n");
        double total = hitungTotalBayar();
        struk.append(String.format("TOTAL BAYAR %25s\n", formatCurrency(total)));
        struk.append("================================\n\n");
        struk.append("Tekan 'Simpan Pesanan' untuk menyimpan\n");
        
        txtStruk.setText(struk.toString());
    }

    private void tampilkanStrukFinal(int idPesanan, double total) {
        StringBuilder struk = new StringBuilder();
        struk.append("================================\n");
        struk.append("   SISTEM PEMESANAN MENU\n");
        struk.append("================================\n");
        struk.append("ID Pesanan: ").append(idPesanan).append("\n");
        struk.append("Tanggal: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        struk.append("================================\n\n");
        
        for (PesananItem item : daftarPesanan) {
            struk.append(String.format("%-25s x%-3d\n", item.getNamaMenu(), item.getJumlah()));
            struk.append(String.format("  @ %s\n", formatCurrency(item.getMenu().getHarga())));
            struk.append(String.format("%35s\n\n", formatCurrency(item.getSubtotal())));
        }
        
        struk.append("================================\n");
        struk.append(String.format("TOTAL BAYAR %25s\n", formatCurrency(total)));
        struk.append("================================\n\n");
        struk.append("✓ Pesanan berhasil disimpan!\n");
        struk.append("Terima kasih atas pesanan Anda.\n");
        
        txtStruk.setText(struk.toString());
    }

    private void updateTotal() {
        double total = hitungTotalBayar();
        lblTotal.setText(formatCurrency(total));
    }

    private double hitungTotalBayar() {
        return daftarPesanan.stream()
                           .mapToDouble(PesananItem::getSubtotal)
                           .sum();
    }

    private void clearForm() {
        cbMenu.setValue(null);
        txtJumlah.clear();
        selectedItem = null;
        btnUpdate.setDisable(true);
        btnTambah.setDisable(false);
        tblPesanan.getSelectionModel().clearSelection();
    }

    private String formatCurrency(double amount) {
        return currencyFormat.format(amount).replace("Rp", "Rp ");
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}