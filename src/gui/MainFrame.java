package gui;

import exception.HotelException;
import model.Kamar;
import model.Pembayaran;
import model.Reservasi;
import model.Tamu;
import service.HotelService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

/**
 * Antarmuka Java Swing minimalis: putih, garis tipis abu-abu, teks hitam (Soal 3a & 3b).
 * Seluruh event listener hanya meneruskan input ke HotelService tanpa logika bisnis.
 */
public final class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private static final Color PUTIH = Color.WHITE;
    private static final Color HITAM = new Color(0x11, 0x11, 0x11);
    private static final Color ABU_TEKS = new Color(0x6B, 0x6B, 0x6B);
    private static final Color GARIS = new Color(0xD9, 0xD9, 0xD9);
    private static final Color SELEKSI = new Color(0xEE, 0xEE, 0xEE);

    private static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_JUDUL = new Font("Segoe UI", Font.BOLD, 18);

    private final transient HotelService service;
    private final JLabel lblRingkasan = new JLabel();

    private final ReadOnlyTableModel modelKamar = new ReadOnlyTableModel(
            new String[]{"Nomor", "Tipe", "Lantai", "Kapasitas", "Harga / Malam", "Fasilitas", "Status"});
    private final ReadOnlyTableModel modelTamu = new ReadOnlyTableModel(
            new String[]{"ID", "Nama Tamu", "No. KTP", "Email", "Keanggotaan", "Diskon"});
    private final ReadOnlyTableModel modelReservasi = new ReadOnlyTableModel(
            new String[]{"Kode", "Tamu", "Kamar", "Check-In", "Check-Out", "Malam", "Total Biaya", "Status"});

    private JTable tblKamar;
    private JTable tblTamu;
    private JTable tblReservasi;

    private final JComboBox<Tamu> cbTamuBooking = new JComboBox<>();
    private final JComboBox<Kamar> cbKamarBooking = new JComboBox<>();
    private final JTextField tfCheckIn = new JTextField(LocalDate.now().toString());
    private final JTextField tfCheckOut = new JTextField(LocalDate.now().plusDays(1).toString());
    private final JTextField tfJumlahTamu = new JTextField("1");

    private final JLabel lblTerpilih = new JLabel("Pilih baris reservasi di tabel kanan.");
    private final JLabel lblTagihan = new JLabel("Total bayar (+admin): Rp0");
    private final JComboBox<String> cbMetode = new JComboBox<>(new String[]{
            Pembayaran.METODE_TUNAI, Pembayaran.METODE_TRANSFER, Pembayaran.METODE_KARTU});
    private final JTextField tfNominal = new JTextField();

    public MainFrame(HotelService service) {
        this.service = service;
        siapkanJendela();
        segarkanSemuaData();
    }

    private void siapkanJendela() {
        setTitle(service.getHotel().getNamaHotel() + " — Sistem Reservasi Hotel");
        setSize(1100, 700);
        setMinimumSize(new Dimension(940, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(PUTIH);
        setLayout(new BorderLayout());

        JLabel lblJudul = new JLabel("Grand Nusantara Hotel");
        lblJudul.setFont(FONT_JUDUL);
        lblJudul.setForeground(HITAM);
        lblRingkasan.setFont(FONT_REGULAR);
        lblRingkasan.setForeground(ABU_TEKS);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(PUTIH);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                BorderFactory.createEmptyBorder(16, 20, 14, 20)));
        header.add(lblJudul);
        header.add(lblRingkasan);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_BOLD);
        tabs.setBackground(PUTIH);
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        tabs.addTab("Kamar", buatTabKamar());
        tabs.addTab("Tamu", buatTabTamu());
        tabs.addTab("Reservasi & Pembayaran", buatTabReservasi());
        tabs.addChangeListener(e -> segarkanSemuaData());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buatTabKamar() {
        JComboBox<String> cbTipe = new JComboBox<>(new String[]{"Standard", "Suite"});
        JTextField tfNomor = new JTextField();
        JTextField tfLantai = new JTextField();
        JTextField tfHarga = new JTextField();
        JTextField tfKapasitas = new JTextField();
        JCheckBox cbSarapan = new JCheckBox("Termasuk sarapan pagi (+Rp75.000)");
        cbSarapan.setFont(FONT_REGULAR);
        cbSarapan.setBackground(PUTIH);

        cbTipe.addActionListener(e -> {
            boolean suite = "Suite".equals(cbTipe.getSelectedItem());
            cbSarapan.setEnabled(!suite);
            if (suite) {
                cbSarapan.setSelected(false);
            }
        });

        JButton btnTambah = buatTombol("Tambah Kamar");
        btnTambah.addActionListener(e -> {
            try {
                int lantai = Integer.parseInt(tfLantai.getText().trim());
                double harga = Double.parseDouble(tfHarga.getText().trim());
                int kapasitas = Integer.parseInt(tfKapasitas.getText().trim());
                if ("Standard".equals(cbTipe.getSelectedItem())) {
                    service.tambahKamarStandard(tfNomor.getText(), lantai, harga, kapasitas, cbSarapan.isSelected());
                } else {
                    service.tambahKamarSuite(tfNomor.getText(), lantai, harga, kapasitas);
                }
                tfNomor.setText("");
                tfLantai.setText("");
                tfHarga.setText("");
                tfKapasitas.setText("");
                segarkanSemuaData();
                info("Kamar berhasil ditambahkan.");
            } catch (NumberFormatException ex) {
                peringatan("Lantai, harga dasar, dan kapasitas harus berupa angka.");
            } catch (HotelException ex) {
                peringatan(ex.getMessage());
            }
        });

        JButton btnHapus = buatTombol("Hapus Terpilih");
        btnHapus.addActionListener(e -> {
            int row = tblKamar.getSelectedRow();
            if (row < 0) {
                peringatan("Pilih baris kamar pada tabel terlebih dahulu.");
                return;
            }
            String nomor = String.valueOf(modelKamar.getValueAt(row, 0));
            try {
                service.hapusKamar(nomor);
                segarkanSemuaData();
                info("Kamar " + nomor + " berhasil dihapus.");
            } catch (HotelException ex) {
                peringatan(ex.getMessage());
            }
        });

        JPanel form = buatPanelGrid();
        int r = 0;
        r = tambahField(form, r, "Tipe kamar", cbTipe);
        r = tambahField(form, r, "Nomor kamar", tfNomor);
        r = tambahField(form, r, "Lantai", tfLantai);
        r = tambahField(form, r, "Harga dasar (Rp)", tfHarga);
        r = tambahField(form, r, "Kapasitas (orang)", tfKapasitas);
        r = tambahKomponen(form, r, cbSarapan, 12);
        r = tambahKomponen(form, r, btnTambah, 8);
        tambahKomponen(form, r, btnHapus, 0);

        this.tblKamar = new JTable(modelKamar);
        rapikanTabel(tblKamar, new int[]{65, 80, 55, 80, 115, 220, 80});

        return susunKiriKanan(buatSisiKiri(300, form, "Kelola Kamar"), new JScrollPane(tblKamar));
    }

    private JPanel buatTabTamu() {
        JTextField tfNama = new JTextField();
        JTextField tfKtp = new JTextField();
        JTextField tfEmail = new JTextField();
        JComboBox<String> cbMember = new JComboBox<>(new String[]{
                Tamu.MEMBER_REGULER, Tamu.MEMBER_MEMBER, Tamu.MEMBER_VIP});

        JButton btnDaftar = buatTombol("Daftar Tamu");
        btnDaftar.addActionListener(e -> {
            try {
                String member = String.valueOf(cbMember.getSelectedItem());
                Tamu baru = service.daftarTamu(tfNama.getText(), tfKtp.getText(), tfEmail.getText(), member);
                tfNama.setText("");
                tfKtp.setText("");
                tfEmail.setText("");
                segarkanSemuaData();
                info("Tamu " + baru.getNama() + " (" + baru.getIdTamu() + ") terdaftar.");
            } catch (HotelException ex) {
                peringatan(ex.getMessage());
            }
        });

        JButton btnUbahMember = buatTombol("Ubah Keanggotaan Terpilih");
        btnUbahMember.addActionListener(e -> {
            int row = tblTamu.getSelectedRow();
            if (row < 0) {
                peringatan("Pilih baris tamu pada tabel terlebih dahulu.");
                return;
            }
            String id = String.valueOf(modelTamu.getValueAt(row, 0));
            String member = String.valueOf(cbMember.getSelectedItem());
            try {
                Tamu updated = service.ubahTipeMember(id, member);
                segarkanSemuaData();
                info("Keanggotaan " + updated.getNama() + " diubah ke " + member + ".");
            } catch (HotelException ex) {
                peringatan(ex.getMessage());
            }
        });

        JButton btnHapus = buatTombol("Hapus Terpilih");
        btnHapus.addActionListener(e -> {
            int row = tblTamu.getSelectedRow();
            if (row < 0) {
                peringatan("Pilih baris tamu pada tabel terlebih dahulu.");
                return;
            }
            String id = String.valueOf(modelTamu.getValueAt(row, 0));
            try {
                service.hapusTamu(id);
                segarkanSemuaData();
                info("Tamu " + id + " berhasil dihapus.");
            } catch (HotelException ex) {
                peringatan(ex.getMessage());
            }
        });

        JPanel form = buatPanelGrid();
        int r = 0;
        r = tambahField(form, r, "Nama lengkap", tfNama);
        r = tambahField(form, r, "Nomor KTP", tfKtp);
        r = tambahField(form, r, "Email", tfEmail);
        r = tambahField(form, r, "Keanggotaan", cbMember);
        r = tambahKomponen(form, r, btnDaftar, 8);
        r = tambahKomponen(form, r, btnUbahMember, 8);
        tambahKomponen(form, r, btnHapus, 0);

        this.tblTamu = new JTable(modelTamu);
        rapikanTabel(tblTamu, new int[]{70, 175, 130, 175, 95, 65});

        return susunKiriKanan(buatSisiKiri(300, form, "Kelola Tamu"), new JScrollPane(tblTamu));
    }

    private JPanel buatTabReservasi() {
        JButton btnCekKamar = buatTombol("Cek");
        btnCekKamar.addActionListener(e -> muatKamarTersedia(true));

        JButton btnBuat = buatTombol("Buat Reservasi");
        btnBuat.addActionListener(e -> aksiBuatReservasi());

        JPanel tglGrid = new JPanel(new GridLayout(1, 2, 8, 0));
        tglGrid.setBackground(PUTIH);
        tglGrid.add(tfCheckIn);
        tglGrid.add(tfCheckOut);

        JPanel kamarRow = new JPanel(new BorderLayout(6, 0));
        kamarRow.setBackground(PUTIH);
        kamarRow.add(cbKamarBooking, BorderLayout.CENTER);
        kamarRow.add(btnCekKamar, BorderLayout.EAST);

        JPanel formBooking = buatPanelGrid();
        int rb = 0;
        rb = tambahField(formBooking, rb, "Tamu", cbTamuBooking);
        rb = tambahField(formBooking, rb, "Check-in & check-out (YYYY-MM-DD)", tglGrid);
        rb = tambahField(formBooking, rb, "Kamar tersedia", kamarRow);
        rb = tambahField(formBooking, rb, "Jumlah tamu", tfJumlahTamu);
        tambahKomponen(formBooking, rb, btnBuat, 0);

        lblTerpilih.setFont(FONT_BOLD);
        lblTerpilih.setForeground(HITAM);
        lblTagihan.setFont(FONT_REGULAR);
        lblTagihan.setForeground(ABU_TEKS);

        cbMetode.addActionListener(e -> perbaruiInfoTerpilih());
        JButton btnBayar = buatTombol("Bayar");
        btnBayar.addActionListener(e -> aksiBayar());
        JButton btnCheckIn = buatTombol("Check-In");
        btnCheckIn.addActionListener(e -> aksiStatus("checkin"));
        JButton btnCheckOut = buatTombol("Check-Out");
        btnCheckOut.addActionListener(e -> aksiStatus("checkout"));
        JButton btnBatal = buatTombol("Batalkan");
        btnBatal.addActionListener(e -> aksiStatus("batal"));
        JButton btnKwitansi = buatTombol("Kwitansi");
        btnKwitansi.addActionListener(e -> aksiLihatKwitansi());

        JPanel aksiGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        aksiGrid.setBackground(PUTIH);
        aksiGrid.add(btnCheckIn);
        aksiGrid.add(btnCheckOut);
        aksiGrid.add(btnKwitansi);
        aksiGrid.add(btnBatal);

        JPanel formBayar = buatPanelGrid();
        int rp = 0;
        rp = tambahKomponen(formBayar, rp, lblTerpilih, 2);
        rp = tambahKomponen(formBayar, rp, lblTagihan, 10);
        rp = tambahField(formBayar, rp, "Metode pembayaran", cbMetode);
        rp = tambahField(formBayar, rp, "Nominal dibayar (Rp)", tfNominal);
        rp = tambahKomponen(formBayar, rp, btnBayar, 8);
        tambahKomponen(formBayar, rp, aksiGrid, 0);

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setBackground(PUTIH);
        JPanel bagianBooking = buatBagian("Reservasi Baru", formBooking);
        JPanel bagianBayar = buatBagian("Pembayaran & Status", formBayar);
        bagianBooking.setAlignmentX(Component.LEFT_ALIGNMENT);
        bagianBayar.setAlignmentX(Component.LEFT_ALIGNMENT);
        stack.add(bagianBooking);
        stack.add(Box.createVerticalStrut(18));
        stack.add(bagianBayar);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBackground(PUTIH);
        kiri.setPreferredSize(new Dimension(330, 100));
        kiri.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        kiri.add(stack, BorderLayout.NORTH);

        this.tblReservasi = new JTable(modelReservasi);
        rapikanTabel(tblReservasi, new int[]{75, 160, 110, 88, 88, 55, 105, 105});
        tblReservasi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiInfoTerpilih();
            }
        });

        return susunKiriKanan(kiri, new JScrollPane(tblReservasi));
    }

    // ================= HELPER UI MINIMALIS =================

    private JPanel susunKiriKanan(JPanel kiri, JScrollPane tabelScroll) {
        tabelScroll.setBorder(BorderFactory.createLineBorder(GARIS));
        tabelScroll.getViewport().setBackground(PUTIH);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PUTIH);
        root.setBorder(BorderFactory.createEmptyBorder(14, 8, 0, 8));
        root.add(kiri, BorderLayout.WEST);
        root.add(tabelScroll, BorderLayout.CENTER);
        return root;
    }

    private JPanel buatSisiKiri(int lebar, JPanel form, String judul) {
        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBackground(PUTIH);
        kiri.setPreferredSize(new Dimension(lebar, 100));
        kiri.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        kiri.add(buatBagian(judul, form), BorderLayout.NORTH);
        return kiri;
    }

    private JPanel buatBagian(String judul, JComponent isi) {
        JLabel lbl = new JLabel(judul);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(HITAM);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                BorderFactory.createEmptyBorder(0, 0, 8, 0)));

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(PUTIH);
        p.add(lbl, BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatPanelGrid() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(PUTIH);
        return p;
    }

    private int tambahField(JPanel parent, int row, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_REGULAR);
        lbl.setForeground(ABU_TEKS);
        field.setFont(FONT_REGULAR);
        row = tambahKomponen(parent, row, lbl, 3);
        return tambahKomponen(parent, row, field, 10);
    }

    private int tambahKomponen(JPanel parent, int row, JComponent comp, int bottomGap) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, bottomGap, 0);
        parent.add(comp, gbc);
        return row + 1;
    }

    private JButton buatTombol(String teks) {
        JButton btn = new JButton(teks);
        btn.setUI(new BasicButtonUI());
        btn.setFont(FONT_BOLD);
        btn.setBackground(PUTIH);
        btn.setForeground(HITAM);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HITAM, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void rapikanTabel(JTable tabel, int[] lebarKolom) {
        tabel.setFont(FONT_REGULAR);
        tabel.setRowHeight(28);
        tabel.setBackground(PUTIH);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setGridColor(GARIS);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setDefaultRenderer(Object.class, new PolosRenderer());

        JTableHeader header = tabel.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(PUTIH);
        header.setForeground(HITAM);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        header.setDefaultRenderer(new HeaderRenderer());

        for (int i = 0; i < lebarKolom.length && i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
        }
    }

    // ================= EVENT HANDLER (BEBAS LOGIKA BISNIS) =================

    private void aksiBuatReservasi() {
        Tamu tamu = (Tamu) cbTamuBooking.getSelectedItem();
        Kamar kamar = (Kamar) cbKamarBooking.getSelectedItem();
        if (tamu == null || kamar == null) {
            peringatan("Pilih tamu dan kamar tersedia terlebih dahulu.");
            return;
        }
        try {
            LocalDate checkIn = LocalDate.parse(tfCheckIn.getText().trim());
            LocalDate checkOut = LocalDate.parse(tfCheckOut.getText().trim());
            int jml = Integer.parseInt(tfJumlahTamu.getText().trim());
            Reservasi r = service.buatReservasi(tamu.getIdTamu(), kamar.getNomorKamar(), checkIn, checkOut, jml);
            segarkanSemuaData();
            info("Reservasi " + r.getKodeReservasi() + " berhasil dibuat. Total: " + rupiah(r.hitungTotalBiaya()));
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal harus YYYY-MM-DD (contoh: 2026-12-18).");
        } catch (NumberFormatException ex) {
            peringatan("Jumlah tamu harus berupa angka.");
        } catch (HotelException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void aksiBayar() {
        String kode = ambilKodeReservasiTerpilih();
        if (kode == null) {
            peringatan("Pilih baris reservasi pada tabel terlebih dahulu.");
            return;
        }
        try {
            double nominal = Double.parseDouble(tfNominal.getText().trim());
            String metode = String.valueOf(cbMetode.getSelectedItem());
            Pembayaran p = service.prosesPembayaran(kode, metode, nominal);
            tfNominal.setText("");
            segarkanSemuaData();
            info("Pembayaran " + p.getIdPembayaran() + " berhasil LUNAS. Kembalian: " + rupiah(p.hitungKembalian()));
        } catch (NumberFormatException ex) {
            peringatan("Nominal bayar harus berupa angka.");
        } catch (HotelException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void aksiStatus(String aksi) {
        String kode = ambilKodeReservasiTerpilih();
        if (kode == null) {
            peringatan("Pilih baris reservasi pada tabel terlebih dahulu.");
            return;
        }
        try {
            switch (aksi) {
                case "checkin" -> service.lakukanCheckIn(kode);
                case "checkout" -> service.lakukanCheckOut(kode);
                default -> service.batalkanReservasi(kode);
            }
            segarkanSemuaData();
            info("Status reservasi " + kode + " berhasil diperbarui.");
        } catch (HotelException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void aksiLihatKwitansi() {
        String kode = ambilKodeReservasiTerpilih();
        if (kode == null) {
            peringatan("Pilih baris reservasi pada tabel terlebih dahulu.");
            return;
        }
        Reservasi terpilih = service.ambilSemuaReservasi().stream()
                .filter(r -> r.getKodeReservasi().equals(kode))
                .findFirst()
                .orElse(null);
        if (terpilih == null || terpilih.getPembayaran() == null) {
            peringatan("Reservasi belum dibayar lunas.");
            return;
        }
        JTextArea area = new JTextArea(terpilih.getPembayaran().cetakKwitansi(), 12, 36);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Kwitansi " + kode, JOptionPane.INFORMATION_MESSAGE);
    }

    private void muatKamarTersedia(boolean tampilkanPesanJikaError) {
        cbKamarBooking.removeAllItems();
        try {
            LocalDate checkIn = LocalDate.parse(tfCheckIn.getText().trim());
            LocalDate checkOut = LocalDate.parse(tfCheckOut.getText().trim());
            List<Kamar> tersedia = service.cariKamarTersedia(checkIn, checkOut);
            for (Kamar kamar : tersedia) {
                cbKamarBooking.addItem(kamar);
            }
        } catch (DateTimeParseException ex) {
            if (tampilkanPesanJikaError) {
                peringatan("Format tanggal harus YYYY-MM-DD.");
            }
        } catch (HotelException ex) {
            if (tampilkanPesanJikaError) {
                peringatan(ex.getMessage());
            }
        }
    }

    private String ambilKodeReservasiTerpilih() {
        if (tblReservasi == null) {
            return null;
        }
        int row = tblReservasi.getSelectedRow();
        return (row < 0) ? null : String.valueOf(modelReservasi.getValueAt(row, 0));
    }

    private void perbaruiInfoTerpilih() {
        String kode = ambilKodeReservasiTerpilih();
        if (kode == null) {
            lblTerpilih.setText("Pilih baris reservasi di tabel kanan.");
            lblTagihan.setText("Total bayar (+admin): Rp0");
            return;
        }
        String status = String.valueOf(modelReservasi.getValueAt(tblReservasi.getSelectedRow(), 7));
        lblTerpilih.setText(kode + " — " + status);
        try {
            double total = service.hitungTotalDenganAdmin(kode, String.valueOf(cbMetode.getSelectedItem()));
            lblTagihan.setText("Total bayar (+admin): " + rupiah(total));
        } catch (HotelException ex) {
            lblTagihan.setText("Total bayar (+admin): Rp0");
        }
    }

    public void segarkanSemuaData() {
        modelKamar.setRowCount(0);
        for (Kamar k : service.ambilSemuaKamar()) {
            modelKamar.addRow(new Object[]{
                    k.getNomorKamar(), k.getTipeKamar(), k.getLantai(),
                    k.getKapasitas() + " org", rupiah(k.hitungHargaPerMalam()),
                    k.getFasilitas(), k.getStatus()
            });
        }

        modelTamu.setRowCount(0);
        cbTamuBooking.removeAllItems();
        for (Tamu t : service.ambilSemuaTamu()) {
            modelTamu.addRow(new Object[]{
                    t.getIdTamu(), t.getNama(), t.getNomorKtp(), t.getEmail(),
                    t.getTipeMember(), Math.round(t.getDiskonMember() * 100) + "%"
            });
            cbTamuBooking.addItem(t);
        }

        modelReservasi.setRowCount(0);
        for (Reservasi r : service.ambilSemuaReservasi()) {
            modelReservasi.addRow(new Object[]{
                    r.getKodeReservasi(), r.getTamu().getNama(),
                    r.getKamar().getNomorKamar() + " (" + r.getKamar().getTipeKamar() + ")",
                    r.getTanggalCheckIn(), r.getTanggalCheckOut(),
                    r.hitungJumlahMalam() + " mlm", rupiah(r.hitungTotalBiaya()), r.getStatus()
            });
        }

        muatKamarTersedia(false);
        perbaruiInfoTerpilih();

        lblRingkasan.setText(String.format(
                "%d kamar  •  %d tersedia  •  okupansi %.1f%%  •  pendapatan lunas %s",
                service.ambilSemuaKamar().size(),
                service.getHotel().cariKamarTersedia().size(),
                service.getHotel().hitungOkupansi(),
                rupiah(service.hitungTotalPendapatan())));
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    private String rupiah(double nilai) {
        NumberFormat idr = NumberFormat.getCurrencyInstance(ID_LOCALE);
        idr.setMaximumFractionDigits(0);
        return idr.format(nilai);
    }

    private static final class ReadOnlyTableModel extends DefaultTableModel {
        private static final long serialVersionUID = 1L;

        ReadOnlyTableModel(String[] columns) {
            super(columns, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

    private static final class PolosRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setForeground(HITAM);
            setBackground(isSelected ? SELEKSI : PUTIH);
            return this;
        }
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(FONT_BOLD);
            setForeground(HITAM);
            setBackground(PUTIH);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, HITAM),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }
}
