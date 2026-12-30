package tampilan;

import exception.HotelException;
import layanan.SistemHotel;
import model.Kamar;
import model.Pembayaran;
import model.Reservasi;
import model.Tamu;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Antarmuka grafis minimalis putih (Java Swing murni) tanpa logika bisnis.
 */
public final class TampilanUtama extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color PUTIH = Color.WHITE;
    private static final Color LATAR = new Color(250, 250, 250);
    private static final Color TEKS = new Color(17, 17, 17);
    private static final Color REDUP = new Color(113, 113, 122);
    private static final Color GARIS = new Color(228, 228, 231);
    private static final Color GARIS_MASUKAN = new Color(212, 212, 216);
    private static final Color PILIH = new Color(244, 244, 245);

    private static final Font FONT_JUDUL = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_BAGIAN = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_RINGKASAN = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 11);
    private static final Font FONT_BIASA = new Font("Segoe UI", Font.PLAIN, 12);

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private final transient SistemHotel sistem;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final CardLayout tataLetakKartu = new CardLayout();
    private final JPanel panelKonten = new JPanel(tataLetakKartu);
    private final JButton tombolNavKamar = buatTombol("Kamar", true);
    private final JButton tombolNavTamu = buatTombol("Tamu", false);
    private final JButton tombolNavReservasi = buatTombol("Reservasi & Pembayaran", false);

    private final JLabel labelTotalKamar = buatLabelNilai();
    private final JLabel labelKamarTersedia = buatLabelNilai();
    private final JLabel labelTingkatHunian = buatLabelNilai();
    private final JLabel labelPendapatan = buatLabelNilai();
    private final JLabel labelStatus = new JLabel("Siap.");

    private final ModelTabelBacaSaja modelKamar = new ModelTabelBacaSaja(
            new String[]{"No.", "Tipe", "Lantai", "Kapasitas", "Harga/Malam", "Fasilitas", "Status"});
    private final ModelTabelBacaSaja modelTamu = new ModelTabelBacaSaja(
            new String[]{"ID", "Nama Tamu", "Nomor KTP", "Email", "Keanggotaan", "Diskon"});
    private final ModelTabelBacaSaja modelReservasi = new ModelTabelBacaSaja(
            new String[]{"Kode", "Tamu", "Kamar", "Tgl Masuk", "Tgl Keluar", "Malam", "Total", "Status"});

    private final JTable tabelKamar = buatTabel(modelKamar, new int[]{55, 85, 55, 75, 115, 220, 85});
    private final JTable tabelTamu = buatTabel(modelTamu, new int[]{70, 175, 130, 175, 90, 65});
    private final JTable tabelReservasi = buatTabel(modelReservasi, new int[]{75, 155, 65, 90, 90, 55, 110, 95});

    private final JTextField masukanNomorKamar = buatMasukan("");
    private final JComboBox<String> pilihanTipeKamar = new JComboBox<>(new String[]{"Standar", "VIP"});
    private final JComboBox<Integer> masukanLantai = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
    private final JTextField masukanHargaKamar = buatMasukan("450000");
    private final JTextField masukanKapasitas = buatMasukan("2");
    private final JCheckBox kotakSarapan = new JCheckBox("Termasuk Sarapan Pagi (+Rp75.000)", true);

    private final JTextField masukanNamaTamu = buatMasukan("");
    private final JTextField masukanKtpTamu = buatMasukan("");
    private final JTextField masukanEmailTamu = buatMasukan("");
    private final JComboBox<String> pilihanJenisAnggota = new JComboBox<>(
            new String[]{Tamu.JENIS_REGULER, Tamu.JENIS_MEMBER, Tamu.JENIS_VIP});

    private final JComboBox<String> pilihanTamu = new JComboBox<>();
    private final JComboBox<String> pilihanKamar = new JComboBox<>();
    private final JTextField masukanJumlahTamu = buatMasukan("1");
    private final JTextField masukanTglMasuk = buatMasukan(LocalDate.now().format(FORMAT_TANGGAL));
    private final JTextField masukanTglKeluar = buatMasukan(LocalDate.now().plusDays(1).format(FORMAT_TANGGAL));
    private final JLabel labelInfoKamarTersedia = new JLabel(" ");

    private final JLabel labelKodeTerpilih = new JLabel("- (Pilih baris reservasi)");
    private final JComboBox<String> pilihanMetode = new JComboBox<>(
            new String[]{Pembayaran.METODE_TUNAI, Pembayaran.METODE_TRANSFER, Pembayaran.METODE_KARTU});
    private final JTextField masukanNominal = buatMasukan("");

    private final Timer pengaturWaktuStatus = new Timer(4000, e -> labelStatus.setText("Siap."));

    public TampilanUtama(SistemHotel sistem) {
        this.sistem = sistem;
        pengaturWaktuStatus.setRepeats(false);

        setTitle("Sistem Reservasi Hotel - " + sistem.getHotel().getNamaHotel());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 780);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(LATAR);
        setLayout(new BorderLayout());

        add(buatBagianAtas(), BorderLayout.NORTH);

        JPanel badan = new JPanel(new BorderLayout(0, 12));
        badan.setBackground(LATAR);
        badan.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        badan.add(buatJalurRingkasan(), BorderLayout.NORTH);

        panelKonten.setBackground(LATAR);
        panelKonten.add(buatHalamanKamar(), "kamar");
        panelKonten.add(buatHalamanTamu(), "tamu");
        panelKonten.add(buatHalamanReservasi(), "reservasi");
        badan.add(panelKonten, BorderLayout.CENTER);
        add(badan, BorderLayout.CENTER);

        add(buatBagianBawah(), BorderLayout.SOUTH);

        tombolNavKamar.addActionListener(e -> tampilkanHalaman("kamar"));
        tombolNavTamu.addActionListener(e -> tampilkanHalaman("tamu"));
        tombolNavReservasi.addActionListener(e -> tampilkanHalaman("reservasi"));

        segarkanSemuaData();
        tampilkanHalaman("kamar");
    }

    public void tampilkanHalaman(String kunci) {
        tataLetakKartu.show(panelKonten, kunci);
        terapkanGayaNav(tombolNavKamar, "kamar".equals(kunci));
        terapkanGayaNav(tombolNavTamu, "tamu".equals(kunci));
        terapkanGayaNav(tombolNavReservasi, "reservasi".equals(kunci));
    }

    public void segarkanSemuaData() {
        modelKamar.setRowCount(0);
        for (Kamar k : sistem.ambilSemuaKamar()) {
            modelKamar.addRow(new Object[]{
                k.getNomorKamar(), k.getTipeKamar(), "Lt. " + k.getLantai(),
                k.getKapasitas() + " org", rupiah.format(k.hitungHargaPerMalam()),
                k.getFasilitas(), k.getStatus()
            });
        }

        modelTamu.setRowCount(0);
        pilihanTamu.removeAllItems();
        for (Tamu t : sistem.ambilSemuaTamu()) {
            modelTamu.addRow(new Object[]{
                t.getIdTamu(), t.getNama(), t.getNomorKtp(),
                t.getEmail(), t.getJenisAnggota(), (int) (t.getDiskonAnggota() * 100) + "%"
            });
            pilihanTamu.addItem(t.getIdTamu() + " - " + t.getNama());
        }

        modelReservasi.setRowCount(0);
        for (Reservasi r : sistem.ambilSemuaReservasi()) {
            modelReservasi.addRow(new Object[]{
                r.getKodeReservasi(), r.getTamu().getNama(), r.getKamar().getNomorKamar(),
                r.getTanggalMasuk().format(FORMAT_TANGGAL), r.getTanggalKeluar().format(FORMAT_TANGGAL),
                r.hitungJumlahMalam() + " mlm", rupiah.format(r.hitungTotalBiaya()), r.getStatus()
            });
        }

        perbaruiPilihanKamarTersedia();

        int total = sistem.ambilSemuaKamar().size();
        int tersedia = sistem.getHotel().cariKamarTersedia().size();
        labelTotalKamar.setText(total + " Kamar");
        labelKamarTersedia.setText(tersedia + " Kamar");
        labelTingkatHunian.setText(String.format(Locale.US, "%.1f%%", sistem.getHotel().hitungTingkatHunian()));
        labelPendapatan.setText(rupiah.format(sistem.hitungTotalPendapatan()));
    }

    private JPanel buatBagianAtas() {
        JPanel atas = new JPanel(new BorderLayout(16, 0));
        atas.setBackground(PUTIH);
        atas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));

        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 2));
        kiri.setBackground(PUTIH);
        JLabel nama = new JLabel(sistem.getHotel().getNamaHotel());
        nama.setFont(FONT_JUDUL);
        nama.setForeground(TEKS);
        nama.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        JLabel alamat = new JLabel(sistem.getHotel().getAlamat());
        alamat.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        alamat.setForeground(REDUP);
        alamat.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        kiri.add(nama);
        kiri.add(alamat);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        nav.setBackground(PUTIH);
        nav.add(tombolNavKamar);
        nav.add(tombolNavTamu);
        nav.add(tombolNavReservasi);

        atas.add(kiri, BorderLayout.WEST);
        atas.add(nav, BorderLayout.EAST);
        return atas;
    }

    private JPanel buatJalurRingkasan() {
        JPanel jalur = new JPanel(new GridLayout(1, 4, 12, 0));
        jalur.setBackground(LATAR);
        jalur.add(buatKartuRingkasan("TOTAL KAMAR", labelTotalKamar));
        jalur.add(buatKartuRingkasan("KAMAR TERSEDIA", labelKamarTersedia));
        jalur.add(buatKartuRingkasan("TINGKAT HUNIAN", labelTingkatHunian));
        jalur.add(buatKartuRingkasan("PENDAPATAN LUNAS", labelPendapatan));
        return jalur;
    }

    private JPanel buatKartuRingkasan(String judul, JLabel nilai) {
        JPanel kartu = buatKartu(new GridLayout(2, 1, 0, 4), 10, 14);
        JLabel lbl = new JLabel(judul);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(REDUP);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        kartu.add(lbl);
        kartu.add(nilai);
        return kartu;
    }

    private JPanel buatHalamanKamar() {
        JPanel halaman = new JPanel(new BorderLayout(14, 0));
        halaman.setBackground(LATAR);

        JPanel formulir = buatKartu(new GridBagLayout(), 16, 16);
        formulir.setPreferredSize(new Dimension(340, 0));
        GridBagConstraints g = buatGbc();

        tambahJudulKartu(formulir, g, "Tambah / Kelola Kamar");
        tambahBarisFormulir(formulir, g, "Nomor Kamar", masukanNomorKamar);
        tambahBarisFormulir(formulir, g, "Tipe Kamar", pilihanTipeKamar);
        tambahBarisFormulir(formulir, g, "Lantai", masukanLantai);
        tambahBarisFormulir(formulir, g, "Harga Dasar (Rp)", masukanHargaKamar);
        tambahBarisFormulir(formulir, g, "Kapasitas (Orang)", masukanKapasitas);

        g.gridy++;
        kotakSarapan.setBackground(PUTIH);
        formulir.add(kotakSarapan, g);

        JButton tombolSimpan = buatTombol("Simpan Kamar", true);
        JButton tombolHapus = buatTombol("Hapus Kamar Terpilih", false);
        tambahTombolFormulir(formulir, g, tombolSimpan);
        tambahTombolFormulir(formulir, g, tombolHapus);
        tambahRuangBawah(formulir, g);

        pilihanTipeKamar.addActionListener(e -> {
            boolean standar = "Standar".equals(pilihanTipeKamar.getSelectedItem());
            kotakSarapan.setEnabled(standar);
            if (!standar) {
                kotakSarapan.setSelected(true);
            }
        });
        tombolSimpan.addActionListener(e -> aksiTambahKamar());
        tombolHapus.addActionListener(e -> aksiHapusKamar());

        halaman.add(formulir, BorderLayout.WEST);
        halaman.add(buatPanelTabel("Daftar Kamar Hotel", tabelKamar, modelKamar), BorderLayout.CENTER);
        return halaman;
    }

    private JPanel buatHalamanTamu() {
        JPanel halaman = new JPanel(new BorderLayout(14, 0));
        halaman.setBackground(LATAR);

        JPanel formulir = buatKartu(new GridBagLayout(), 16, 16);
        formulir.setPreferredSize(new Dimension(340, 0));
        GridBagConstraints g = buatGbc();

        tambahJudulKartu(formulir, g, "Registrasi & Keanggotaan");
        tambahBarisFormulir(formulir, g, "Nama Lengkap", masukanNamaTamu);
        tambahBarisFormulir(formulir, g, "Nomor KTP (16 Digit)", masukanKtpTamu);
        tambahBarisFormulir(formulir, g, "Email", masukanEmailTamu);
        tambahBarisFormulir(formulir, g, "Jenis Keanggotaan", pilihanJenisAnggota);

        JButton tombolDaftar = buatTombol("Daftarkan Tamu", true);
        JButton tombolUbah = buatTombol("Ubah Keanggotaan Terpilih", false);
        JButton tombolHapus = buatTombol("Hapus Tamu Terpilih", false);
        tambahTombolFormulir(formulir, g, tombolDaftar);
        tambahTombolFormulir(formulir, g, tombolUbah);
        tambahTombolFormulir(formulir, g, tombolHapus);
        tambahRuangBawah(formulir, g);

        tombolDaftar.addActionListener(e -> aksiDaftarTamu());
        tombolUbah.addActionListener(e -> aksiUbahKeanggotaan());
        tombolHapus.addActionListener(e -> aksiHapusTamu());

        halaman.add(formulir, BorderLayout.WEST);
        halaman.add(buatPanelTabel("Direktori Tamu", tabelTamu, modelTamu), BorderLayout.CENTER);
        return halaman;
    }

    private JPanel buatHalamanReservasi() {
        JPanel halaman = new JPanel(new BorderLayout(14, 0));
        halaman.setBackground(LATAR);

        JPanel kiri = new JPanel(new GridBagLayout());
        kiri.setBackground(LATAR);
        kiri.setPreferredSize(new Dimension(360, 0));
        GridBagConstraints gk = buatGbc();
        gk.insets = new Insets(0, 0, 10, 0);

        JPanel kartuPesan = buatKartu(new GridBagLayout(), 14, 14);
        GridBagConstraints gb = buatGbc();
        tambahJudulKartu(kartuPesan, gb, "Buat Reservasi Baru");
        tambahBarisFormulir(kartuPesan, gb, "Pilih Tamu", pilihanTamu);
        tambahPasanganFormulir(kartuPesan, gb, "Tgl Masuk (DD-MM-YYYY)", masukanTglMasuk, "Tgl Keluar", masukanTglKeluar);
        tambahPasanganFormulir(kartuPesan, gb, "Pilih Kamar", pilihanKamar, "Jml Tamu", masukanJumlahTamu);

        labelInfoKamarTersedia.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelInfoKamarTersedia.setForeground(REDUP);
        labelInfoKamarTersedia.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 8));
        gb.gridy++;
        gb.insets = new Insets(0, 0, 4, 0);
        kartuPesan.add(labelInfoKamarTersedia, gb);

        DocumentListener pendengarTanggal = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiPilihanKamarTersedia();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiPilihanKamarTersedia();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiPilihanKamarTersedia();
            }
        };
        masukanTglMasuk.getDocument().addDocumentListener(pendengarTanggal);
        masukanTglKeluar.getDocument().addDocumentListener(pendengarTanggal);

        JButton tombolPesan = buatTombol("Buat Reservasi", true);
        tambahTombolFormulir(kartuPesan, gb, tombolPesan);
        kiri.add(kartuPesan, gk);

        JPanel kartuBayar = buatKartu(new GridBagLayout(), 14, 14);
        GridBagConstraints gp = buatGbc();
        tambahJudulKartu(kartuBayar, gp, "Pembayaran & Status");

        labelKodeTerpilih.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelKodeTerpilih.setForeground(TEKS);
        labelKodeTerpilih.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 8));
        gp.gridy++;
        kartuBayar.add(buatLabelIsian("Reservasi Terpilih"), gp);
        gp.gridy++;
        kartuBayar.add(labelKodeTerpilih, gp);

        JButton tombolPas = buatTombol("Pas", false);
        JPanel pembungkusNominal = new JPanel(new BorderLayout(6, 0));
        pembungkusNominal.setBackground(PUTIH);
        pembungkusNominal.add(masukanNominal, BorderLayout.CENTER);
        pembungkusNominal.add(tombolPas, BorderLayout.EAST);
        tambahPasanganFormulir(kartuBayar, gp, "Metode Bayar", pilihanMetode, "Nominal Bayar", pembungkusNominal);

        JPanel kisiAksi = new JPanel(new GridLayout(2, 2, 6, 6));
        kisiAksi.setBackground(PUTIH);
        JButton tombolBayar = buatTombol("Bayar & Kwitansi", true);
        JButton tombolCheckIn = buatTombol("Check-In", false);
        JButton tombolCheckOut = buatTombol("Check-Out", false);
        JButton tombolBatal = buatTombol("Batalkan", false);
        kisiAksi.add(tombolBayar);
        kisiAksi.add(tombolCheckIn);
        kisiAksi.add(tombolCheckOut);
        kisiAksi.add(tombolBatal);
        gp.gridy++;
        gp.insets = new Insets(6, 0, 0, 0);
        kartuBayar.add(kisiAksi, gp);

        gk.gridy++;
        kiri.add(kartuBayar, gk);
        gk.gridy++;
        gk.weighty = 1.0;
        JPanel pengisi = new JPanel();
        pengisi.setBackground(LATAR);
        kiri.add(pengisi, gk);

        tabelReservasi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiNominalDariBarisTerpilih();
            }
        });
        pilihanMetode.addActionListener(e -> isiNominalDariBarisTerpilih());
        tombolPas.addActionListener(e -> isiNominalDariBarisTerpilih());
        tombolPesan.addActionListener(e -> aksiBuatReservasi());
        tombolBayar.addActionListener(e -> aksiBayar());
        tombolCheckIn.addActionListener(e -> aksiUbahStatus("checkin"));
        tombolCheckOut.addActionListener(e -> aksiUbahStatus("checkout"));
        tombolBatal.addActionListener(e -> aksiUbahStatus("batal"));

        halaman.add(kiri, BorderLayout.WEST);
        halaman.add(buatPanelTabel("Daftar Reservasi & Transaksi", tabelReservasi, modelReservasi), BorderLayout.CENTER);
        return halaman;
    }

    private JPanel buatPanelTabel(String judul, JTable tabel, ModelTabelBacaSaja model) {
        JPanel kartu = buatKartu(new BorderLayout(0, 10), 14, 16);

        JPanel atas = new JPanel(new BorderLayout(8, 0));
        atas.setBackground(PUTIH);
        JLabel labelJudul = new JLabel(judul);
        labelJudul.setFont(FONT_BAGIAN);
        labelJudul.setForeground(TEKS);
        labelJudul.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        panelCari.setBackground(PUTIH);
        JTextField masukanCari = buatMasukan("");
        masukanCari.setPreferredSize(new Dimension(180, 30));
        masukanCari.setToolTipText("Ketik kata kunci lalu tekan Enter atau klik Cari");
        JButton tombolCari = buatTombol("Cari", false);
        JButton tombolReset = buatTombol("Reset", false);
        TableRowSorter<ModelTabelBacaSaja> penyortir = new TableRowSorter<>(model);
        tabel.setRowSorter(penyortir);

        tombolCari.addActionListener(e -> terapkanSaringan(penyortir, masukanCari.getText()));
        masukanCari.addActionListener(e -> terapkanSaringan(penyortir, masukanCari.getText()));
        tombolReset.addActionListener(e -> {
            masukanCari.setText("");
            penyortir.setRowFilter(null);
        });

        panelCari.add(masukanCari);
        panelCari.add(tombolCari);
        panelCari.add(tombolReset);
        atas.add(labelJudul, BorderLayout.WEST);
        atas.add(panelCari, BorderLayout.EAST);

        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(GARIS));
        gulir.getViewport().setBackground(PUTIH);

        kartu.add(atas, BorderLayout.NORTH);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatBagianBawah() {
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(PUTIH);
        bawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, GARIS),
                BorderFactory.createEmptyBorder(6, 18, 6, 18)));
        labelStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelStatus.setForeground(TEKS);
        labelStatus.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));

        JLabel info = new JLabel("Aplikasi Reservasi Hotel \u2022 13 Berkas Java");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        info.setForeground(REDUP);
        info.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        bawah.add(labelStatus, BorderLayout.WEST);
        bawah.add(info, BorderLayout.EAST);
        return bawah;
    }

    private void aksiTambahKamar() {
        try {
            String nomor = masukanNomorKamar.getText().trim();
            String tipe = String.valueOf(pilihanTipeKamar.getSelectedItem());
            Integer lantaiTerpilih = (Integer) masukanLantai.getSelectedItem();
            int lantai = lantaiTerpilih != null ? lantaiTerpilih : 1;
            double harga = Double.parseDouble(masukanHargaKamar.getText().trim());
            int kapasitas = Integer.parseInt(masukanKapasitas.getText().trim());
            if ("Standar".equals(tipe)) {
                sistem.tambahKamarStandar(nomor, lantai, harga, kapasitas, kotakSarapan.isSelected());
            } else {
                sistem.tambahKamarVIP(nomor, lantai, harga, kapasitas);
            }
            masukanNomorKamar.setText("");
            segarkanSemuaData();
            tampilkanStatus("Kamar " + nomor + " (" + tipe + ") berhasil ditambahkan.");
        } catch (NumberFormatException ex) {
            tampilkanKesalahan("Harga dan kapasitas harus berupa angka valid.");
        } catch (HotelException ex) {
            tampilkanKesalahan(ex.getMessage());
        }
    }

    private void aksiHapusKamar() {
        String nomor = ambilNilaiTerpilih(tabelKamar, 0);
        if (nomor == null) {
            tampilkanKesalahan("Pilih baris kamar di tabel terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus Kamar " + nomor + "?",
                "Konfirmasi Hapus Kamar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            sistem.hapusKamar(nomor);
            segarkanSemuaData();
            tampilkanStatus("Kamar " + nomor + " dihapus.");
        } catch (HotelException ex) {
            tampilkanKesalahan(ex.getMessage());
        }
    }

    private void aksiDaftarTamu() {
        try {
            Tamu t = sistem.daftarTamu(
                    masukanNamaTamu.getText().trim(),
                    masukanKtpTamu.getText().trim(),
                    masukanEmailTamu.getText().trim(),
                    String.valueOf(pilihanJenisAnggota.getSelectedItem()));
            masukanNamaTamu.setText("");
            masukanKtpTamu.setText("");
            masukanEmailTamu.setText("");
            segarkanSemuaData();
            tampilkanStatus("Tamu " + t.getNama() + " (" + t.getIdTamu() + ") terdaftar.");
        } catch (HotelException ex) {
            tampilkanKesalahan(ex.getMessage());
        }
    }

    private void aksiUbahKeanggotaan() {
        String idTamu = ambilNilaiTerpilih(tabelTamu, 0);
        if (idTamu == null) {
            tampilkanKesalahan("Pilih baris tamu di tabel terlebih dahulu.");
            return;
        }
        try {
            String jenis = String.valueOf(pilihanJenisAnggota.getSelectedItem());
            sistem.ubahJenisAnggota(idTamu, jenis);
            segarkanSemuaData();
            tampilkanStatus("Keanggotaan tamu " + idTamu + " diubah menjadi " + jenis + ".");
        } catch (HotelException ex) {
            tampilkanKesalahan(ex.getMessage());
        }
    }

    private void aksiHapusTamu() {
        String idTamu = ambilNilaiTerpilih(tabelTamu, 0);
        if (idTamu == null) {
            tampilkanKesalahan("Pilih baris tamu di tabel terlebih dahulu.");
            return;
        }
        String namaTamu = ambilNilaiTerpilih(tabelTamu, 1);
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus tamu " + idTamu + " (" + namaTamu + ")?",
                "Konfirmasi Hapus Tamu",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            sistem.hapusTamu(idTamu);
            segarkanSemuaData();
            tampilkanStatus("Data tamu " + idTamu + " dihapus.");
        } catch (HotelException ex) {
            tampilkanKesalahan(ex.getMessage());
        }
    }

    private void perbaruiPilihanKamarTersedia() {
        String kamarSebelumnya = pilihanKamar.isEnabled() && pilihanKamar.getSelectedItem() != null
                ? ambilIdAwal(pilihanKamar.getSelectedItem())
                : null;
        pilihanKamar.removeAllItems();

        String teksMasuk = masukanTglMasuk.getText().trim();
        String teksKeluar = masukanTglKeluar.getText().trim();
        if (teksMasuk.isEmpty() || teksKeluar.isEmpty()) {
            pilihanKamar.addItem("-- Isi tanggal valid --");
            pilihanKamar.setEnabled(false);
            labelInfoKamarTersedia.setForeground(REDUP);
            labelInfoKamarTersedia.setText("Masukkan Tgl Masuk & Tgl Keluar (DD-MM-YYYY).");
            return;
        }

        LocalDate masuk;
        LocalDate keluar;
        try {
            masuk = LocalDate.parse(teksMasuk, FORMAT_TANGGAL);
            keluar = LocalDate.parse(teksKeluar, FORMAT_TANGGAL);
        } catch (DateTimeParseException ex) {
            pilihanKamar.addItem("-- Isi tanggal valid --");
            pilihanKamar.setEnabled(false);
            labelInfoKamarTersedia.setForeground(REDUP);
            labelInfoKamarTersedia.setText("Masukkan Tgl Masuk & Tgl Keluar (DD-MM-YYYY).");
            return;
        }

        List<Kamar> tersedia;
        try {
            tersedia = sistem.cariKamarTersedia(masuk, keluar);
        } catch (HotelException ex) {
            pilihanKamar.addItem("-- Tanggal tidak valid --");
            pilihanKamar.setEnabled(false);
            labelInfoKamarTersedia.setForeground(new Color(185, 28, 28));
            labelInfoKamarTersedia.setText(ex.getMessage());
            return;
        }

        if (tersedia.isEmpty()) {
            pilihanKamar.addItem("-- Tidak ada kamar tersedia --");
            pilihanKamar.setEnabled(false);
            labelInfoKamarTersedia.setForeground(new Color(185, 28, 28));
            labelInfoKamarTersedia.setText("Tidak ada kamar tersedia pada " + teksMasuk + " s.d. " + teksKeluar + ".");
            return;
        }

        pilihanKamar.setEnabled(true);
        int indeksPilih = 0;
        for (int i = 0; i < tersedia.size(); i++) {
            Kamar k = tersedia.get(i);
            pilihanKamar.addItem(k.getNomorKamar() + " - " + k.getTipeKamar() + " (Maks " + k.getKapasitas() + " org)");
            if (kamarSebelumnya != null && k.getNomorKamar().equals(kamarSebelumnya)) {
                indeksPilih = i;
            }
        }
        pilihanKamar.setSelectedIndex(indeksPilih);
        labelInfoKamarTersedia.setForeground(REDUP);
        labelInfoKamarTersedia.setText(tersedia.size() + " kamar tersedia untuk tanggal tersebut.");
    }

    private void aksiBuatReservasi() {
        try {
            LocalDate masuk = LocalDate.parse(masukanTglMasuk.getText().trim(), FORMAT_TANGGAL);
            LocalDate keluar = LocalDate.parse(masukanTglKeluar.getText().trim(), FORMAT_TANGGAL);
            if (pilihanTamu.getSelectedItem() == null) {
                tampilkanKesalahan("Belum ada tamu terdaftar. Daftarkan tamu terlebih dahulu.");
                return;
            }
            if (!pilihanKamar.isEnabled() || pilihanKamar.getSelectedItem() == null) {
                List<Kamar> tersedia = sistem.cariKamarTersedia(masuk, keluar);
                if (tersedia.isEmpty()) {
                    tampilkanKesalahan("Tidak ada kamar tersedia pada rentang tanggal tersebut.");
                    return;
                }
                perbaruiPilihanKamarTersedia();
                tampilkanKesalahan("Silakan pilih kamar yang tersedia terlebih dahulu.");
                return;
            }
            String idTamu = ambilIdAwal(pilihanTamu.getSelectedItem());
            String nomorKamar = ambilIdAwal(pilihanKamar.getSelectedItem());
            int jumlah = Integer.parseInt(masukanJumlahTamu.getText().trim());
            Reservasi r = sistem.buatReservasi(idTamu, nomorKamar, masuk, keluar, jumlah);
            segarkanSemuaData();
            tampilkanStatus("Reservasi " + r.getKodeReservasi() + " berhasil dibuat.");
        } catch (NumberFormatException ex) {
            tampilkanKesalahan("Jumlah tamu harus berupa angka.");
        } catch (DateTimeParseException ex) {
            tampilkanKesalahan("Format tanggal harus DD-MM-YYYY.");
        } catch (HotelException ex) {
            tampilkanKesalahan(ex.getMessage());
        }
    }

    private void aksiBayar() {
        String kode = ambilNilaiTerpilih(tabelReservasi, 0);
        if (kode == null) {
            tampilkanKesalahan("Pilih baris reservasi di tabel terlebih dahulu.");
            return;
        }
        try {
            double nominal = Double.parseDouble(masukanNominal.getText().trim());
            Pembayaran p = sistem.prosesPembayaran(kode, String.valueOf(pilihanMetode.getSelectedItem()), nominal);
            segarkanSemuaData();
            tampilkanStatus("Pembayaran " + p.getIdPembayaran() + " berhasil.");
            JTextArea area = new JTextArea(p.cetakKwitansi());
            area.setEditable(false);
            area.setFont(new Font("Consolas", Font.PLAIN, 12));
            area.setBackground(PUTIH);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Kwitansi - " + p.getIdPembayaran(), JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            tampilkanKesalahan("Nominal pembayaran harus berupa angka valid.");
        } catch (HotelException ex) {
            tampilkanKesalahan(ex.getMessage());
        }
    }

    private void aksiUbahStatus(String aksi) {
        String kode = ambilNilaiTerpilih(tabelReservasi, 0);
        if (kode == null) {
            tampilkanKesalahan("Pilih baris reservasi di tabel terlebih dahulu.");
            return;
        }
        try {
            if ("checkin".equals(aksi)) {
                sistem.lakukanCheckIn(kode);
                tampilkanStatus("Check-in berhasil untuk " + kode + ".");
            } else if ("checkout".equals(aksi)) {
                sistem.lakukanCheckOut(kode);
                tampilkanStatus("Check-out berhasil untuk " + kode + ".");
            } else {
                int konfirmasi = JOptionPane.showConfirmDialog(
                        this,
                        "Apakah Anda yakin ingin membatalkan reservasi " + kode + "?",
                        "Konfirmasi Pembatalan Reservasi",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (konfirmasi != JOptionPane.YES_OPTION) {
                    return;
                }
                sistem.batalkanReservasi(kode);
                tampilkanStatus("Reservasi " + kode + " dibatalkan.");
            }
            segarkanSemuaData();
        } catch (HotelException ex) {
            tampilkanKesalahan(ex.getMessage());
        }
    }

    private void isiNominalDariBarisTerpilih() {
        String kode = ambilNilaiTerpilih(tabelReservasi, 0);
        if (kode == null) {
            labelKodeTerpilih.setText("- (Pilih baris reservasi)");
            return;
        }
        labelKodeTerpilih.setText(kode);
        try {
            double total = sistem.hitungTotalDenganAdmin(kode, String.valueOf(pilihanMetode.getSelectedItem()));
            masukanNominal.setText(String.format(Locale.US, "%.0f", total));
        } catch (HotelException ignored) {
            // Biarkan nominal manual jika reservasi belum valid untuk dibayar
        }
    }

    private String ambilNilaiTerpilih(JTable tabel, int kolom) {
        int barisTampilan = tabel.getSelectedRow();
        if (barisTampilan < 0) {
            return null;
        }
        int barisModel = tabel.convertRowIndexToModel(barisTampilan);
        return String.valueOf(tabel.getModel().getValueAt(barisModel, kolom));
    }

    private static String ambilIdAwal(Object item) {
        if (item == null) {
            return "";
        }
        String teks = String.valueOf(item);
        int idx = teks.indexOf(" - ");
        return idx > 0 ? teks.substring(0, idx).trim() : teks.trim();
    }

    private static void terapkanSaringan(TableRowSorter<ModelTabelBacaSaja> penyortir, String kata) {
        String q = kata == null ? "" : kata.trim();
        penyortir.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
    }

    private void tampilkanStatus(String pesan) {
        labelStatus.setText(pesan);
        pengaturWaktuStatus.restart();
    }

    private void tampilkanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.WARNING_MESSAGE);
    }

    private static JPanel buatKartu(LayoutManager tataLetak, int jarakV, int jarakH) {
        JPanel panel = new JPanel(tataLetak);
        panel.setBackground(PUTIH);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(jarakV, jarakH, jarakV, jarakH)));
        return panel;
    }

    private static GridBagConstraints buatGbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(0, 0, 6, 0);
        return g;
    }

    private static void tambahJudulKartu(JPanel panel, GridBagConstraints g, String judul) {
        JLabel lbl = new JLabel(judul);
        lbl.setFont(FONT_BAGIAN);
        lbl.setForeground(TEKS);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 8));
        panel.add(lbl, g);
    }

    private static void tambahBarisFormulir(JPanel panel, GridBagConstraints g, String label, JComponent masukan) {
        g.gridy++;
        g.insets = new Insets(2, 0, 2, 0);
        panel.add(buatLabelIsian(label), g);
        g.gridy++;
        g.insets = new Insets(0, 0, 8, 0);
        masukan.setPreferredSize(new Dimension(0, 32));
        panel.add(masukan, g);
    }

    private static void tambahPasanganFormulir(JPanel panel, GridBagConstraints g,
                                               String label1, JComponent masukan1,
                                               String label2, JComponent masukan2) {
        g.gridy++;
        g.insets = new Insets(2, 0, 2, 0);
        JPanel kumpulanLabel = new JPanel(new GridLayout(1, 2, 8, 0));
        kumpulanLabel.setBackground(PUTIH);
        kumpulanLabel.add(buatLabelIsian(label1));
        kumpulanLabel.add(buatLabelIsian(label2));
        panel.add(kumpulanLabel, g);

        g.gridy++;
        g.insets = new Insets(0, 0, 8, 0);
        JPanel kumpulanMasukan = new JPanel(new GridLayout(1, 2, 8, 0));
        kumpulanMasukan.setBackground(PUTIH);
        masukan1.setPreferredSize(new Dimension(0, 32));
        masukan2.setPreferredSize(new Dimension(0, 32));
        kumpulanMasukan.add(masukan1);
        kumpulanMasukan.add(masukan2);
        panel.add(kumpulanMasukan, g);
    }

    private static void tambahTombolFormulir(JPanel panel, GridBagConstraints g, JButton tombol) {
        g.gridy++;
        g.insets = new Insets(4, 0, 2, 0);
        panel.add(tombol, g);
    }

    private static void tambahRuangBawah(JPanel panel, GridBagConstraints g) {
        g.gridy++;
        g.weighty = 1.0;
        JPanel ruang = new JPanel();
        ruang.setBackground(PUTIH);
        panel.add(ruang, g);
    }

    private static JLabel buatLabelIsian(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(REDUP);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        return lbl;
    }

    private static JLabel buatLabelNilai() {
        JLabel lbl = new JLabel("-");
        lbl.setFont(FONT_RINGKASAN);
        lbl.setForeground(TEKS);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        return lbl;
    }

    private static JTextField buatMasukan(String awal) {
        JTextField tf = new JTextField(awal);
        tf.setFont(FONT_BIASA);
        tf.setBackground(PUTIH);
        tf.setForeground(TEKS);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS_MASUKAN),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return tf;
    }

    private static JButton buatTombol(String teks, boolean utama) {
        JButton btn = new JButton(teks);
        btn.setUI(new BasicButtonUI());
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        terapkanGayaTombol(btn, utama);
        return btn;
    }

    private static void terapkanGayaNav(JButton btn, boolean aktif) {
        terapkanGayaTombol(btn, aktif);
    }

    private static void terapkanGayaTombol(JButton btn, boolean utama) {
        Border luar = BorderFactory.createLineBorder(utama ? TEKS : GARIS_MASUKAN);
        Border dalam = BorderFactory.createEmptyBorder(7, 12, 7, 12);
        btn.setBackground(utama ? TEKS : PUTIH);
        btn.setForeground(utama ? PUTIH : TEKS);
        btn.setBorder(BorderFactory.createCompoundBorder(luar, dalam));
    }

    private static JTable buatTabel(ModelTabelBacaSaja model, int[] lebarMin) {
        JTable tabel = new JTable(model);
        tabel.setRowHeight(32);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(GARIS);
        tabel.setIntercellSpacing(new Dimension(10, 0));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFillsViewportHeight(true);
        tabel.setBackground(PUTIH);
        tabel.setForeground(TEKS);
        tabel.setSelectionBackground(PILIH);
        tabel.setSelectionForeground(TEKS);

        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(LATAR);
        header.setForeground(REDUP);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setPreferredSize(new Dimension(0, 34));

        TableColumnModel cm = tabel.getColumnModel();
        for (int i = 0; i < lebarMin.length && i < cm.getColumnCount(); i++) {
            cm.getColumn(i).setMinWidth(lebarMin[i]);
            cm.getColumn(i).setPreferredWidth(lebarMin[i]);
        }
        return tabel;
    }

    private static final class ModelTabelBacaSaja extends DefaultTableModel {
        private static final long serialVersionUID = 1L;

        private ModelTabelBacaSaja(String[] kolom) {
            super(kolom, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }
}
