import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private JTextField txtKode, txtNama, txtHarga, txtStok;
    private JButton btnSimpan, btnUpdate, btnHapus, btnReset;
    private JLabel lblStatus;
    private JTable table;
    private DefaultTableModel tableModel;
    private ProdukDAO dao = new ProdukDAO();

    public MainFrame() {
        setTitle("Manajemen Stok Barang Warung");
        setSize(650, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel Form Input
        JPanel panelForm = new JPanel(new GridLayout(5, 2, 8, 8));
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

        panelForm.add(new JLabel("Kode Barang:"));
        txtKode = new JTextField();
        panelForm.add(txtKode);

        panelForm.add(new JLabel("Nama Barang:"));
        txtNama = new JTextField();
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Harga (Rp):"));
        txtHarga = new JTextField();
        panelForm.add(txtHarga);

        panelForm.add(new JLabel("Stok:"));
        txtStok = new JTextField();
        panelForm.add(txtStok);

        // Panel Tombol
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnSimpan = new JButton("Simpan");
        btnUpdate = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Reset");
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUpdate);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        panelForm.add(new JLabel("Aksi:"));
        panelForm.add(panelTombol);

        add(panelForm, BorderLayout.NORTH);

        // Tabel Data
        tableModel = new DefaultTableModel(new String[]{"Kode", "Nama Barang", "Harga", "Stok"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Status Bar di Bawah
        lblStatus = new JLabel("Status: Ready");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatus.setBorder(BorderFactory.createEmptyBorder(5, 15, 10, 15));
        add(lblStatus, BorderLayout.SOUTH);

        // Event Klik Tabel untuk mengisi form otomatis
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    txtKode.setText(tableModel.getValueAt(row, 0).toString());
                    txtKode.setEnabled(false); // Kode primary key dikunci saat edit
                    txtNama.setText(tableModel.getValueAt(row, 1).toString());
                    txtHarga.setText(tableModel.getValueAt(row, 2).toString());
                    txtStok.setText(tableModel.getValueAt(row, 3).toString());
                }
            }
        });

        // Action Listeners
        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());

        // Muat data awal menggunakan Thread
        loadData();
    }

    private void setTombolEnabled(boolean status) {
        btnSimpan.setEnabled(status);
        btnUpdate.setEnabled(status);
        btnHapus.setEnabled(status);
    }

    // Pola: DB on Thread -> invokeLater -> GUI
    private void loadData() {
        lblStatus.setText("Status: Loading data...");
        new Thread(() -> {
            try {
                List<Produk> list = dao.getAllProduk();
                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (Produk p : list) {
                        tableModel.addRow(new Object[]{
                            p.getKodeBarang(), p.getNamaBarang(), p.getHarga(), p.getStok()
                        });
                    }
                    lblStatus.setText("Status: Data berhasil dimuat.");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> 
                    lblStatus.setText("Error Load: " + ex.getMessage())
                );
            }
        }).start();
    }

    private void simpanData() {
        try {
            Produk p = new Produk(
                txtKode.getText().trim(),
                txtNama.getText().trim(),
                Integer.parseInt(txtHarga.getText().trim()),
                Integer.parseInt(txtStok.getText().trim())
            );

            // 1. Disable tombol & tampilkan status "Saving..."
            setTombolEnabled(false);
            lblStatus.setText("Status: Saving...");

            // 2. Jalankan operasi DB di Thread terpisah
            new Thread(() -> {
                try {
                    Thread.sleep(1000); // Simulasi delay agar status "Saving..." mudah di-screenshot
                    dao.tambahProduk(p);

                    // 3. Update UI kembali lewat invokeLater
                    SwingUtilities.invokeLater(() -> {
                        lblStatus.setText("Status: Data berhasil disimpan!");
                        setTombolEnabled(true);
                        resetForm();
                        loadData();
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        lblStatus.setText("Status: Gagal menyimpan - " + ex.getMessage());
                        setTombolEnabled(true);
                    });
                }
            }).start();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!");
        }
    }

    private void updateData() {
        try {
            Produk p = new Produk(
                txtKode.getText().trim(),
                txtNama.getText().trim(),
                Integer.parseInt(txtHarga.getText().trim()),
                Integer.parseInt(txtStok.getText().trim())
            );

            setTombolEnabled(false);
            lblStatus.setText("Status: Updating...");

            new Thread(() -> {
                try {
                    Thread.sleep(800);
                    dao.updateProduk(p);

                    SwingUtilities.invokeLater(() -> {
                        lblStatus.setText("Status: Data berhasil diperbarui!");
                        setTombolEnabled(true);
                        resetForm();
                        loadData();
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        lblStatus.setText("Status: Gagal update - " + ex.getMessage());
                        setTombolEnabled(true);
                    });
                }
            }).start();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!");
        }
    }

    private void hapusData() {
        String kode = txtKode.getText().trim();
        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel terlebih dahulu!");
            return;
        }

        setTombolEnabled(false);
        lblStatus.setText("Status: Deleting...");

        new Thread(() -> {
            try {
                Thread.sleep(800);
                dao.hapusProduk(kode);

                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Data berhasil dihapus!");
                    setTombolEnabled(true);
                    resetForm();
                    loadData();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Gagal hapus - " + ex.getMessage());
                    setTombolEnabled(true);
                });
            }
        }).start();
    }

    private void resetForm() {
        txtKode.setText("");
        txtKode.setEnabled(true);
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}