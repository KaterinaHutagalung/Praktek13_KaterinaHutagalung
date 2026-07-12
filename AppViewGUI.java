import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.util.List;

public class AppViewGUI {

    // DEKLARASI GLOBAL MVC
    // 1. Controller / Model Bridger
    private HeroDAO heroDAO = new HeroDAO();

    // 2. Komponen Input
    private JTextField txtNama = new JTextField(15);
    private JTextField txtLevel = new JTextField(15);
    private JButton btnSimpan = new JButton("Simpan ke DB");
    private JButton btnHapus = new JButton("Hapus Data"); // <-- Tambahan

    // 3. Komponen JTable & Modelnya (Otak Tabel)
    private DefaultTableModel tableModel;
    private JTable tableHero;

    public static void main(String[] args) {

        new AppViewGUI().buildUI();

    }

    public void buildUI() {
        JFrame frame = new JFrame("Database Guild Manager");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // PANEL ATAS: Form Input
        JPanel panelInput = new JPanel(new GridLayout(3, 2, 5, 5));
        panelInput.add(new JLabel(" Nama Hero:"));
        panelInput.add(txtNama);
        panelInput.add(new JLabel(" Level:"));
        panelInput.add(txtLevel);
        panelInput.add(btnSimpan);
        panelInput.add(btnHapus); // <-- Tambahan

        // PANEL TENGAH: JTable Configuration
        String[] kolom = {"ID", "Nama Hero", "Level"};
        tableModel = new DefaultTableModel(kolom, 0);
        tableHero = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(tableHero);

        frame.add(panelInput, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);

        initListeners();
        loadDataTabel();

        frame.setVisible(true);
    }

    // Method Refresh UI
    private void loadDataTabel() {

        tableModel.setRowCount(0);

        List<Hero> daftarData = heroDAO.ambilSemuaHero();

        for (Hero h : daftarData) {

            Object[] barisTabel = {
                    h.getId(),
                    h.getNama(),
                    h.getLevel()
            };

            tableModel.addRow(barisTabel);
        }
    }

    private void initListeners() {

        // Tombol Simpan
        btnSimpan.addActionListener(e -> {
            try {

                String nama = txtNama.getText();
                int level = Integer.parseInt(txtLevel.getText());

                Hero hBaru = new Hero(nama, level);

                heroDAO.simpanPahlawan(hBaru);

                JOptionPane.showMessageDialog(null, "Insert Database Sukses!");

                txtNama.setText("");
                txtLevel.setText("");

                loadDataTabel();

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(null, "Level Wajib Angka Bos!");

            }
        });

        // ==============================
        // Tombol Hapus Data
        // ==============================
        btnHapus.addActionListener(e -> {

            int baris = tableHero.getSelectedRow();

            if (baris == -1) {

                JOptionPane.showMessageDialog(null,
                        "Pilih baris yang mau dihapus dulu!");

            } else {

                // getValueAt() mengembalikan Object, kemudian diubah menjadi
                // String menggunakan toString(), lalu dikonversi menjadi int
                // dengan Integer.parseInt() agar bisa dikirim ke DAO.
                int idTarget = Integer.parseInt(
                        tableHero.getValueAt(baris, 0).toString());

                heroDAO.hapusHero(idTarget);

                loadDataTabel();

                JOptionPane.showMessageDialog(null,
                        "Data berhasil dihapus dari Database!");
            }

        });

    }

}