import java.awt.Color;
import java.awt.HeadlessException;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.awt.print.PrinterException;
import java.text.ParseException;
import javax.swing.JTextArea;
import java.util.HashMap;
import java.util.Map;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author ari
 */

public class FormDashboard extends javax.swing.JFrame {
    
    Connection c;
    DefaultTableModel model;
    double settingDendaAlpha = 50000; 
    double settingDendaIzin = 10000;
    String roleLogin = "";
    javax.swing.JPopupMenu popupMenuKaryawan;
    javax.swing.JPopupMenu popupMenuPengaturan;
    
    // --- 1. DEFINISI WARNA (PALETTE) ---
    // Warna Default (Sesuai background awal di designmu: 0, 102, 102)
    Color colorDefault = new Color(0, 102, 102); 
    // Warna saat Mouse Masuk (Sedikit lebih terang)
    Color colorHover = new Color(0, 140, 140);   
    // Warna saat Tab Aktif/Diklik (Paling terang/kontras)
    Color colorActive = new Color(0, 180, 180);  

    // Variabel untuk menyimpan Panel mana yang sedang aktif sekarang
    javax.swing.JPanel panelAktif;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormDashboard.class.getName());

    /**
     * Creates new form FormDashboard
     * @param role
     */

    public FormDashboard(String role) {
        initComponents();
        loadStaticCombos();
        loadDataViewOnly("");
        initDropdownKaryawan();
        initDropdownPengaturan();

        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        txtNIP.setEditable(false);
        txtNIP.setEnabled(false);
        
        this.roleLogin = role;
        applyRoleAccess();

        this.getContentPane().setLayout(new java.awt.BorderLayout());
   
        this.getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);
        
 
        jPanel2.setLayout(new java.awt.BorderLayout());
        
      
        jPanel2.add(jPanel3, java.awt.BorderLayout.WEST);
        
        
        jPanel2.add(pnlKaryawanView, java.awt.BorderLayout.CENTER);
        
        pnlKaryawanView.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected int calculateTabAreaHeight(int tabPlacement, int horizRunCount, int maxTabHeight) {
                return 0; 
            }
        });  
        
        pnlKaryawanView.setBorder(null);
        applyRoleAccess();
        loadDataDashboard();
        initTable();        // Siapkan kolom tabel
        loadDataKaryawan(); // Load data tabel
        loadComboJabatan();
        tampilkanDataJabatan();
        initFilterLaporan();
        tampilkanLogo();
        this.setLocationRelativeTo(null);
        tampilkanGrafikCustom();
        tampilkanGrafikCustom();
        setupAutoFormatRupiah(txtGapokInfo);
        setupAutoFormatRupiah(txtTunjanganInfo);
        
        // --- 3. TERAPKAN EFEK HOVER KE SEMUA PANEL MENU ---
        // (Pastikan nama variabel panel sesuai dengan di Design NetBeans-mu)
        beriEfekMenu(jPanel1); // Dashboard
        beriEfekMenu(jPanel4); // Karyawan
        beriEfekMenu(jPanel5); // Penggajian
        beriEfekMenu(jPanel6); // Laporan
        beriEfekMenu(jPanel7); // Pengaturan
        beriEfekLogout(pnlLogout);
  
        
        // --- 4. SET DEFAULT ACTIVE (Menu Dashboard Aktif Saat Buka) ---
        setMenuAktif(jPanel1);    
    }
    private void initDropdownPengaturan() {
    popupMenuPengaturan = new javax.swing.JPopupMenu();

    // --- MENU 1: MANAJEMEN USER (Panel 10 & 11) ---
    javax.swing.JMenuItem itemUser = new javax.swing.JMenuItem("Manajemen User");
    itemUser.setFont(new java.awt.Font("Segoe UI", 0, 14));
    itemUser.setBackground(new java.awt.Color(255, 255, 255));

    itemUser.addActionListener((java.awt.event.ActionEvent evt) -> {
        // 1. Masuk ke Tab Pengaturan
        pnlKaryawanView.setSelectedIndex(4); 
        setMenuAktif(jPanel7);
        
        // 2. Tampilkan Panel User, Sembunyikan yang lain
        jPanel10.setVisible(true); // Tambah User
        jPanel11.setVisible(true); // Update User
        
        jPanel9.setVisible(false);  // Denda (Sembunyi)
        jPanel12.setVisible(false); // Jabatan (Sembunyi)
    });

    // --- MENU 2: ATUR DENDA & JABATAN (Panel 9 & 12) ---
    javax.swing.JMenuItem itemLain = new javax.swing.JMenuItem("Denda & Jabatan");
    itemLain.setFont(new java.awt.Font("Segoe UI", 0, 14));
    itemLain.setBackground(new java.awt.Color(255, 255, 255));

    itemLain.addActionListener((java.awt.event.ActionEvent evt) -> {
        // 1. Masuk ke Tab Pengaturan
        pnlKaryawanView.setSelectedIndex(4);
        setMenuAktif(jPanel7);

        // 2. Tampilkan Panel Denda & Jabatan, Sembunyikan User
        jPanel10.setVisible(false); // Tambah User (Sembunyi)
        jPanel11.setVisible(false); // Update User (Sembunyi)
        
        jPanel9.setVisible(true);  // Denda
        jPanel12.setVisible(true); // Jabatan
    });

    // Masukkan ke Popup
    popupMenuPengaturan.add(itemUser);
    popupMenuPengaturan.add(itemLain);
    
    // Atur ukuran popup agar sama lebarnya dengan tombol sidebar
    popupMenuPengaturan.setPopupSize(jPanel7.getWidth(), 80);

    // --- OPSI: Agar muncul saat Mouse Hover (Seperti Menu Karyawan) ---
    java.awt.event.MouseAdapter hoverPengaturan = new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            if (!popupMenuPengaturan.isVisible()) {
                popupMenuPengaturan.show(jPanel7, 0, jPanel7.getHeight());
            }
        }
    };
    
    // Pasang listener hover (Opsional, jika ingin klik saja, hapus bagian ini)
    jPanel7.addMouseListener(hoverPengaturan);
    jLabel5.addMouseListener(hoverPengaturan);
    }
    
  private void initDropdownKaryawan() {
    // 1. Inisialisasi Popup Menu
    popupMenuKaryawan = new javax.swing.JPopupMenu();

    // --- Item 1: Form Input/Edit ---
    javax.swing.JMenuItem itemForm = new javax.swing.JMenuItem("Form Karyawan (Edit)");
    itemForm.setFont(new java.awt.Font("Segoe UI", 0, 14));
    itemForm.setBackground(new java.awt.Color(255, 255, 255)); 

    itemForm.addActionListener((java.awt.event.ActionEvent evt) -> {
        // Aksi: Buka Tab Edit
        pnlKaryawanView.setSelectedIndex(1);
        loadDataKaryawan();
        loadComboJabatan();
        setMenuAktif(jPanel4);
    });

    // --- Item 2: View Only ---
    javax.swing.JMenuItem itemView = new javax.swing.JMenuItem("Data Karyawan (View)");
    itemView.setFont(new java.awt.Font("Segoe UI", 0, 14));
    itemView.setBackground(new java.awt.Color(255, 255, 255));

    itemView.addActionListener((java.awt.event.ActionEvent evt) -> {
        // Aksi: Buka Tab View Only
        pnlKaryawanView.setSelectedIndex(5);
        loadDataViewOnly("");
        setMenuAktif(jPanel4);
    });

    // Tambahkan item ke Popup
    popupMenuKaryawan.add(itemForm);
    popupMenuKaryawan.add(itemView);
    
    // Atur ukuran popup
    popupMenuKaryawan.setPopupSize(jPanel4.getWidth(), 80); 

    // --- BAGIAN BARU: LISTENER UNTUK HOVER (MOUSE ENTER) ---
    java.awt.event.MouseAdapter hoverListener = new java.awt.event.MouseAdapter() {
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            // Cek agar popup tidak kedip-kedip (hanya muncul jika belum terlihat)
            if (!popupMenuKaryawan.isVisible()) {
                popupMenuKaryawan.show(jPanel4, 0, jPanel4.getHeight());
            }
        }
    };

    // Pasang listener ini ke Panel Karyawan DAN Label Tulisannya
    // Agar saat kena panel atau kena tulisannya, menu tetap muncul
    jPanel4.addMouseListener(hoverListener);
    jLabel2.addMouseListener(hoverListener);
    }
    
    
    private String formatRupiah(double nominal) {
    // Menggunakan Locale Indonesia agar pemisah ribuan menggunakan titik (.)
    java.text.DecimalFormat df = (java.text.DecimalFormat) java.text.DecimalFormat.getCurrencyInstance(new java.util.Locale("id", "ID"));
    java.text.DecimalFormatSymbols dfs = df.getDecimalFormatSymbols();
    
    // Memastikan simbol adalah "Rp" dan tanpa spasi
    dfs.setCurrencySymbol("Rp"); 
    df.setDecimalFormatSymbols(dfs);
    
    // Menghilangkan desimal (,00) agar angka terlihat bulat
    df.setMaximumFractionDigits(0); 
    
    return df.format(nominal);
    }
        private void setupAutoFormatRupiah(javax.swing.JTextField field) {
        field.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String originalText = field.getText();
                if (originalText.isEmpty()) return;

                // Simpan posisi kursor saat ini
                int caretPosition = field.getCaretPosition();
                int oldLen = originalText.length();

                // Ambil hanya angka saja
                String cleanString = originalText.replaceAll("[^0-9]", "");

                if (!cleanString.isEmpty()) {
                    try {
                        double parsed = Double.parseDouble(cleanString);
                        String formatted = formatRupiah(parsed);
                        field.setText(formatted);

                        // Hitung selisih panjang teks untuk menyesuaikan posisi kursor
                        int newLen = formatted.length();
                        int newCaretPos = caretPosition + (newLen - oldLen);

                        if (newCaretPos >= 0 && newCaretPos <= newLen) {
                            field.setCaretPosition(newCaretPos);
                        }
                    } catch (NumberFormatException e) {
                        // Abaikan jika terjadi kesalahan format angka
                    }
                }
            }
        });
    }
        private void applyRoleAccess() {
        // Debugging untuk melihat role apa yang masuk
        System.out.println("Login sebagai: " + this.roleLogin);

        // Di Database tabel 'user', role ada 'admin' dan 'superadmin'
        // Jika role adalah "admin", maka sembunyikan menu Pengaturan
        if (this.roleLogin.equalsIgnoreCase("Admin")) {
            
            // jPanel7 adalah panel tombol menu "Pengaturan" di Sidebar
            jPanel7.setVisible(false); 
            
            // Opsional: Pastikan tab Pengaturan tidak bisa diakses via kodingan lain
            pnlPengaturan.setEnabled(false);
        }
        // Jika superadmin, biarkan terlihat (default)
    }
    
    private void loadPengaturan() {
    try {
        c = Koneksi.configDB();
        String sql = "SELECT * FROM pengaturan WHERE id = 1";
        Statement s = c.createStatement();
        ResultSet r = s.executeQuery(sql);

        if (r.next()) {
            settingDendaAlpha = r.getDouble("denda_alpha");
            settingDendaIzin = r.getDouble("denda_izin");

            // Tampilkan di GUI Pengaturan (Tanpa koma desimal)
            NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
            
            // Cek null pointer jaga-jaga jika GUI belum di-init
            if (txtSetAlpha != null) txtSetAlpha.setText(nf.format(settingDendaAlpha));
            if (txtSetIzin != null) txtSetIzin.setText(nf.format(settingDendaIzin));
        }
    } catch (SQLException e) {
    }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblLogo = new javax.swing.JLabel();
        pnlLogout = new javax.swing.JPanel();
        lblLogout = new javax.swing.JLabel();
        pnlKaryawanView = new javax.swing.JTabbedPane();
        pnlDashoard = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        lblTotalKaryawan = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lblTotalGaji = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        lblKaryawanBaru = new javax.swing.JLabel();
        pnlWadahGrafik = new javax.swing.JPanel();
        pnlKaryawan = new javax.swing.JPanel();
        txtNIP = new javax.swing.JTextField();
        txtNama = new javax.swing.JTextField();
        txtTelepon = new javax.swing.JTextField();
        cmbJK = new javax.swing.JComboBox<>();
        cmbJabatan = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtAlamat = new javax.swing.JTextArea();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblKaryawan = new javax.swing.JTable();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jDateChooser2 = new com.toedter.calendar.JDateChooser();
        jPanel17 = new javax.swing.JPanel();
        jLabel45 = new javax.swing.JLabel();
        pnlPenggajian = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        txtNIPCari = new javax.swing.JTextField();
        txtNamaInfo = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        jLabel30 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        txtJabatanInfo = new javax.swing.JTextField();
        jLabel28 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        txtGapokInfo = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        txtTunjanganInfo = new javax.swing.JTextField();
        jLabel26 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        txtTotalGaji = new javax.swing.JTextField();
        btnHitung = new javax.swing.JButton();
        btnSimpanGaji = new javax.swing.JButton();
        txtHadir = new javax.swing.JTextField();
        txtIzin = new javax.swing.JTextField();
        txtAlpha = new javax.swing.JTextField();
        jLabel31 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jLabel29 = new javax.swing.JLabel();
        pnlLaporan = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblLaporan = new javax.swing.JTable();
        btnCetakSlip = new javax.swing.JButton();
        cmbBulanLaporan = new javax.swing.JComboBox<>();
        cmbTahunLaporan = new javax.swing.JComboBox<>();
        btnTampilLaporan = new javax.swing.JButton();
        jPanel18 = new javax.swing.JPanel();
        jLabel46 = new javax.swing.JLabel();
        pnlPengaturan = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel33 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        txtSetAlpha = new javax.swing.JTextField();
        txtSetIzin = new javax.swing.JTextField();
        btnSimpanTarif = new javax.swing.JButton();
        jLabel35 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel37 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        txtNewUser = new javax.swing.JTextField();
        txtNewPass = new javax.swing.JTextField();
        btnTambahUser = new javax.swing.JButton();
        btnHapusUser = new javax.swing.JButton();
        jLabel36 = new javax.swing.JLabel();
        txtHapusUser = new javax.swing.JTextField();
        jPanel11 = new javax.swing.JPanel();
        jLabel40 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        jLabel42 = new javax.swing.JLabel();
        txtOldUser = new javax.swing.JTextField();
        txtOldPass = new javax.swing.JTextField();
        jLabel43 = new javax.swing.JLabel();
        jLabel44 = new javax.swing.JLabel();
        txtUpdateUser = new javax.swing.JTextField();
        txtUpdatePass = new javax.swing.JTextField();
        jButton5 = new javax.swing.JButton();
        jPanel12 = new javax.swing.JPanel();
        lblNamaJabatan = new javax.swing.JLabel();
        txtNamaJabatan = new javax.swing.JTextField();
        btnSimpanJabatan = new javax.swing.JButton();
        jLabel47 = new javax.swing.JLabel();
        btnHapusJabatan = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblJabatan = new javax.swing.JTable();
        jPanel20 = new javax.swing.JPanel();
        jLabel49 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jTextField1 = new javax.swing.JTextField();
        jPanel19 = new javax.swing.JPanel();
        jLabel48 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel2.setPreferredSize(new java.awt.Dimension(1280, 720));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(0, 102, 102));
        jPanel3.setPreferredSize(new java.awt.Dimension(300, 720));

        jPanel1.setBackground(new java.awt.Color(0, 102, 102));
        jPanel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel1MouseClicked(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Dashboard");
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(136, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel5.setBackground(new java.awt.Color(0, 102, 102));
        jPanel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel5MouseClicked(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Penggajian");
        jLabel3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel3MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel3)
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(0, 102, 102));
        jPanel4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel4MouseClicked(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Karyawan");
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(0, 102, 102));
        jPanel6.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel6MouseClicked(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Laporan");
        jLabel4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel4MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel4)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(7, Short.MAX_VALUE)
                .addComponent(jLabel4)
                .addContainerGap())
        );

        jPanel7.setBackground(new java.awt.Color(0, 102, 102));
        jPanel7.setForeground(new java.awt.Color(255, 255, 255));
        jPanel7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel7MouseClicked(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Pengaturan");
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel5MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(jLabel5)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlLogout.setBackground(new java.awt.Color(0, 102, 102));
        pnlLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pnlLogoutMouseClicked(evt);
            }
        });

        lblLogout.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblLogout.setForeground(new java.awt.Color(255, 255, 255));
        lblLogout.setText("Logout");
        lblLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblLogoutMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout pnlLogoutLayout = new javax.swing.GroupLayout(pnlLogout);
        pnlLogout.setLayout(pnlLogoutLayout);
        pnlLogoutLayout.setHorizontalGroup(
            pnlLogoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLogoutLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlLogoutLayout.setVerticalGroup(
            pnlLogoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlLogoutLayout.createSequentialGroup()
                .addContainerGap(8, Short.MAX_VALUE)
                .addComponent(lblLogout)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(69, 69, 69)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(74, Short.MAX_VALUE))
            .addComponent(pnlLogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 270, Short.MAX_VALUE)
                .addComponent(pnlLogout, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39))
        );

        jPanel2.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 250, 720));

        pnlKaryawanView.setPreferredSize(new java.awt.Dimension(1280, 720));

        pnlDashoard.setBackground(new java.awt.Color(255, 255, 255));
        pnlDashoard.setPreferredSize(new java.awt.Dimension(1280, 720));

        jPanel13.setBackground(new java.awt.Color(54, 164, 235));
        jPanel13.setPreferredSize(new java.awt.Dimension(220, 150));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Total Karyawan");

        lblTotalKaryawan.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalKaryawan.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalKaryawan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotalKaryawan.setText("0");

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTotalKaryawan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap(30, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(lblTotalKaryawan)
                .addGap(45, 45, 45))
        );

        jPanel14.setBackground(new java.awt.Color(64, 204, 113));
        jPanel14.setPreferredSize(new java.awt.Dimension(220, 150));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Gaji Dibayarkan");

        lblTotalGaji.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalGaji.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalGaji.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotalGaji.setText("0");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTotalGaji, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel8)
                .addGap(25, 25, 25)
                .addComponent(lblTotalGaji)
                .addContainerGap(45, Short.MAX_VALUE))
        );

        jPanel15.setBackground(new java.awt.Color(255, 159, 64));
        jPanel15.setPreferredSize(new java.awt.Dimension(220, 150));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel10.setText("Total Karyawan Baru");

        lblKaryawanBaru.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKaryawanBaru.setForeground(new java.awt.Color(255, 255, 255));
        lblKaryawanBaru.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKaryawanBaru.setText("0");

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblKaryawanBaru, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel10)
                .addGap(28, 28, 28)
                .addComponent(lblKaryawanBaru)
                .addContainerGap(42, Short.MAX_VALUE))
        );

        pnlWadahGrafik.setPreferredSize(new java.awt.Dimension(120, 120));

        javax.swing.GroupLayout pnlWadahGrafikLayout = new javax.swing.GroupLayout(pnlWadahGrafik);
        pnlWadahGrafik.setLayout(pnlWadahGrafikLayout);
        pnlWadahGrafikLayout.setHorizontalGroup(
            pnlWadahGrafikLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        pnlWadahGrafikLayout.setVerticalGroup(
            pnlWadahGrafikLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 297, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlDashoardLayout = new javax.swing.GroupLayout(pnlDashoard);
        pnlDashoard.setLayout(pnlDashoardLayout);
        pnlDashoardLayout.setHorizontalGroup(
            pnlDashoardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDashoardLayout.createSequentialGroup()
                .addGap(113, 113, 113)
                .addGroup(pnlDashoardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlWadahGrafik, javax.swing.GroupLayout.DEFAULT_SIZE, 808, Short.MAX_VALUE)
                    .addGroup(pnlDashoardLayout.createSequentialGroup()
                        .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(72, 72, 72)
                        .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(76, 76, 76)
                        .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(380, Short.MAX_VALUE))
        );
        pnlDashoardLayout.setVerticalGroup(
            pnlDashoardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDashoardLayout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addGroup(pnlDashoardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(107, 107, 107)
                .addComponent(pnlWadahGrafik, javax.swing.GroupLayout.PREFERRED_SIZE, 297, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pnlKaryawanView.addTab("tab1", pnlDashoard);

        pnlKaryawan.setBackground(new java.awt.Color(255, 255, 255));

        txtNIP.setEditable(false);
        txtNIP.setBackground(new java.awt.Color(255, 255, 255));
        txtNIP.addActionListener(this::txtNIPActionPerformed);

        txtTelepon.addActionListener(this::txtTeleponActionPerformed);

        cmbJK.addActionListener(this::cmbJKActionPerformed);

        cmbJabatan.addActionListener(this::cmbJabatanActionPerformed);

        jLabel9.setText("Nama Lengkap");

        jLabel11.setText("Jabatan");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbStatus.addActionListener(this::cmbStatusActionPerformed);

        jLabel12.setText("Jenis Kelamin");

        jLabel13.setText("Status Pernikahan");

        jLabel14.setText("Tanggal Lahir (YYYY-MM-DD)");

        jLabel15.setText("Tanggal Masuk (YYYY-MM-DD)");

        jLabel16.setText("No. Telepon");

        jLabel17.setText("Alamat Domisili");

        txtAlamat.setColumns(20);
        txtAlamat.setRows(5);
        jScrollPane1.setViewportView(txtAlamat);

        jButton1.setText("Simpan");
        jButton1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton1MouseClicked(evt);
            }
        });
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("Ubah");
        jButton2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton2MouseClicked(evt);
            }
        });
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setText("Hapus");
        jButton3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton3MouseClicked(evt);
            }
        });
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton4.setText("Clear");
        jButton4.addActionListener(this::jButton4ActionPerformed);

        tblKaryawan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "NIP", "Nama", "Jabatan", "Gender", "Status", "Tanggal", "No. HP"
            }
        ));
        tblKaryawan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblKaryawanMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(tblKaryawan);

        jPanel17.setBackground(new java.awt.Color(0, 121, 107));
        jPanel17.setForeground(new java.awt.Color(255, 255, 255));

        jLabel45.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(255, 255, 255));
        jLabel45.setText("PERUBAHAN DATA KARYAWAN");

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addGap(83, 83, 83)
                .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel17Layout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addComponent(jLabel45, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout pnlKaryawanLayout = new javax.swing.GroupLayout(pnlKaryawan);
        pnlKaryawan.setLayout(pnlKaryawanLayout);
        pnlKaryawanLayout.setHorizontalGroup(
            pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKaryawanLayout.createSequentialGroup()
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlKaryawanLayout.createSequentialGroup()
                        .addGap(52, 52, 52)
                        .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlKaryawanLayout.createSequentialGroup()
                                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(216, 216, 216)
                                .addComponent(jLabel17))
                            .addGroup(pnlKaryawanLayout.createSequentialGroup()
                                .addComponent(cmbJK, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(143, 143, 143)
                                .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlKaryawanLayout.createSequentialGroup()
                                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(216, 216, 216)
                                .addComponent(jLabel16))
                            .addGroup(pnlKaryawanLayout.createSequentialGroup()
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(143, 143, 143)
                                .addComponent(jLabel15))
                            .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNIP, javax.swing.GroupLayout.PREFERRED_SIZE, 0, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlKaryawanLayout.createSequentialGroup()
                                    .addComponent(cmbJabatan, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(143, 143, 143)
                                    .addComponent(jDateChooser2, javax.swing.GroupLayout.DEFAULT_SIZE, 165, Short.MAX_VALUE))
                                .addGroup(pnlKaryawanLayout.createSequentialGroup()
                                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(143, 143, 143)
                                    .addComponent(jDateChooser1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(pnlKaryawanLayout.createSequentialGroup()
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(216, 216, 216)
                                .addComponent(jLabel14))))
                    .addGroup(pnlKaryawanLayout.createSequentialGroup()
                        .addGap(69, 69, 69)
                        .addComponent(jButton1)
                        .addGap(33, 33, 33)
                        .addComponent(jButton2)
                        .addGap(34, 34, 34)
                        .addComponent(jButton3)
                        .addGap(37, 37, 37)
                        .addComponent(jButton4))
                    .addGroup(pnlKaryawanLayout.createSequentialGroup()
                        .addGap(52, 52, 52)
                        .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 910, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlKaryawanLayout.createSequentialGroup()
                                .addGap(311, 311, 311)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 291, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(339, Short.MAX_VALUE))
            .addComponent(jPanel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlKaryawanLayout.setVerticalGroup(
            pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKaryawanLayout.createSequentialGroup()
                .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNIP, javax.swing.GroupLayout.PREFERRED_SIZE, 1, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(jLabel9))
                .addGap(6, 6, 6)
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(jLabel11))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(cmbJabatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jDateChooser2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(jLabel12))
                .addGap(2, 2, 2)
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbJK, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(jLabel13))
                .addGap(6, 6, 6)
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(42, 42, 42)
                .addGroup(pnlKaryawanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton4)
                    .addComponent(jButton3)
                    .addComponent(jButton2)
                    .addComponent(jButton1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlKaryawanView.addTab("tab2", pnlKaryawan);

        pnlPenggajian.setBackground(new java.awt.Color(245, 246, 250));

        jLabel19.setText("NIP");

        btnCari.setText("Cari");
        btnCari.addActionListener(this::btnCariActionPerformed);

        jLabel30.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel30.setText("Data Karyawan");

        jLabel21.setText("Nama");

        jLabel20.setText("Jabatan");

        jLabel28.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel28.setText("Pendapatan");

        jLabel22.setText("Gaji per Hari");

        jLabel23.setText("Tunjangan");

        txtTunjanganInfo.addActionListener(this::txtTunjanganInfoActionPerformed);

        jLabel26.setText("Total Hari Alpha");

        jLabel24.setText("Total Hari Bekerja");

        jLabel25.setText("Total Hari Izin");

        jLabel27.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(102, 102, 102));
        jLabel27.setText("TOTAL GAJI BERSIH");

        txtTotalGaji.addActionListener(this::txtTotalGajiActionPerformed);

        btnHitung.setBackground(new java.awt.Color(204, 255, 255));
        btnHitung.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHitung.setForeground(new java.awt.Color(102, 102, 102));
        btnHitung.setText("Hitung");
        btnHitung.addActionListener(this::btnHitungActionPerformed);

        btnSimpanGaji.setBackground(new java.awt.Color(0, 153, 153));
        btnSimpanGaji.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSimpanGaji.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanGaji.setText("Simpan Penggajian");
        btnSimpanGaji.addActionListener(this::btnSimpanGajiActionPerformed);

        txtHadir.addActionListener(this::txtHadirActionPerformed);

        txtIzin.addActionListener(this::txtIzinActionPerformed);

        txtAlpha.addActionListener(this::txtAlphaActionPerformed);

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel31.setText("Kehadiran");

        jPanel16.setBackground(new java.awt.Color(0, 121, 107));
        jPanel16.setForeground(new java.awt.Color(255, 255, 255));

        jLabel29.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(255, 255, 255));
        jLabel29.setText("FORM PENGGAJIAN KARYAWAN");

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGap(100, 100, 100)
                .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(928, Short.MAX_VALUE))
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout pnlPenggajianLayout = new javax.swing.GroupLayout(pnlPenggajian);
        pnlPenggajian.setLayout(pnlPenggajianLayout);
        pnlPenggajianLayout.setHorizontalGroup(
            pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPenggajianLayout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPenggajianLayout.createSequentialGroup()
                        .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(258, 258, 258)
                        .addComponent(jLabel31, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(786, 786, 786))
                    .addGroup(pnlPenggajianLayout.createSequentialGroup()
                        .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlPenggajianLayout.createSequentialGroup()
                                .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(txtGapokInfo, javax.swing.GroupLayout.DEFAULT_SIZE, 196, Short.MAX_VALUE)
                                    .addComponent(txtTunjanganInfo)))
                            .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(65, 65, 65)
                        .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, Short.MAX_VALUE)
                        .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtHadir, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtIzin, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtAlpha, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(610, 610, 610))
                    .addGroup(pnlPenggajianLayout.createSequentialGroup()
                        .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlPenggajianLayout.createSequentialGroup()
                                .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(38, 38, 38)
                                .addComponent(txtJabatanInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel27)
                            .addComponent(txtTotalGaji, javax.swing.GroupLayout.PREFERRED_SIZE, 306, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlPenggajianLayout.createSequentialGroup()
                                .addComponent(btnHitung)
                                .addGap(69, 69, 69)
                                .addComponent(btnSimpanGaji))
                            .addGroup(pnlPenggajianLayout.createSequentialGroup()
                                .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(38, 38, 38)
                                .addComponent(txtNIPCari, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlPenggajianLayout.createSequentialGroup()
                                .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(38, 38, 38)
                                .addComponent(txtNamaInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(952, Short.MAX_VALUE))))
            .addGroup(pnlPenggajianLayout.createSequentialGroup()
                .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlPenggajianLayout.setVerticalGroup(
            pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPenggajianLayout.createSequentialGroup()
                .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(jLabel30)
                .addGap(12, 12, 12)
                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPenggajianLayout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(jLabel19))
                    .addComponent(txtNIPCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari))
                .addGap(18, 18, 18)
                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPenggajianLayout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(jLabel21))
                    .addComponent(txtNamaInfo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPenggajianLayout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(jLabel20))
                    .addComponent(txtJabatanInfo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40)
                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel28)
                    .addComponent(jLabel31))
                .addGap(18, 18, 18)
                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtGapokInfo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel22))
                    .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtHadir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel24)))
                .addGap(12, 12, 12)
                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtIzin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel25))
                    .addGroup(pnlPenggajianLayout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel23)
                            .addComponent(txtTunjanganInfo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(txtAlpha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(68, 68, 68)
                .addComponent(jLabel27)
                .addGap(18, 18, 18)
                .addComponent(txtTotalGaji, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addGroup(pnlPenggajianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnHitung)
                    .addComponent(btnSimpanGaji))
                .addContainerGap(151, Short.MAX_VALUE))
        );

        pnlKaryawanView.addTab("tab5", pnlPenggajian);

        pnlLaporan.setBackground(new java.awt.Color(245, 246, 250));

        tblLaporan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblLaporan);

        btnCetakSlip.setText("Cetak Slip Gaji");
        btnCetakSlip.addActionListener(this::btnCetakSlipActionPerformed);

        cmbBulanLaporan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbTahunLaporan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnTampilLaporan.setText("Tampilkan");
        btnTampilLaporan.addActionListener(this::btnTampilLaporanActionPerformed);

        jPanel18.setBackground(new java.awt.Color(0, 121, 107));
        jPanel18.setForeground(new java.awt.Color(255, 255, 255));

        jLabel46.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel46.setForeground(new java.awt.Color(255, 255, 255));
        jLabel46.setText("LAPORAN GAJI KARYAWAN");

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addGap(453, 453, 453)
                .addComponent(jLabel46)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel46, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout pnlLaporanLayout = new javax.swing.GroupLayout(pnlLaporan);
        pnlLaporan.setLayout(pnlLaporanLayout);
        pnlLaporanLayout.setHorizontalGroup(
            pnlLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLaporanLayout.createSequentialGroup()
                .addGroup(pnlLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlLaporanLayout.createSequentialGroup()
                        .addGap(271, 271, 271)
                        .addComponent(cmbBulanLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(67, 67, 67)
                        .addComponent(cmbTahunLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(91, 91, 91)
                        .addComponent(btnTampilLaporan)
                        .addGap(68, 68, 68)
                        .addComponent(btnCetakSlip))
                    .addGroup(pnlLaporanLayout.createSequentialGroup()
                        .addGap(76, 76, 76)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 934, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(291, Short.MAX_VALUE))
            .addComponent(jPanel18, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlLaporanLayout.setVerticalGroup(
            pnlLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addGroup(pnlLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbBulanLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTahunLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTampilLaporan)
                    .addComponent(btnCetakSlip))
                .addGap(113, 113, 113)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 342, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(140, Short.MAX_VALUE))
        );

        pnlKaryawanView.addTab("tab3", pnlLaporan);

        pnlPengaturan.setBackground(new java.awt.Color(245, 246, 250));

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel9.setToolTipText("");

        jLabel33.setText("Denda per Hari");

        jLabel34.setText("Denda Izin per Hari");

        txtSetAlpha.addActionListener(this::txtSetAlphaActionPerformed);

        btnSimpanTarif.setText("Simpan Tarif");
        btnSimpanTarif.addActionListener(this::btnSimpanTarifActionPerformed);

        jLabel35.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel35.setText("ATUR TARIF POTONGAN GAJI");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(88, 88, 88)
                .addComponent(jLabel35, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 118, Short.MAX_VALUE))
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(44, 44, 44)
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel34, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtSetAlpha, javax.swing.GroupLayout.DEFAULT_SIZE, 209, Short.MAX_VALUE)
                            .addComponent(txtSetIzin)))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(155, 155, 155)
                        .addComponent(btnSimpanTarif)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel35)
                .addGap(48, 48, 48)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSetAlpha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel33))
                .addGap(26, 26, 26)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel34)
                    .addComponent(txtSetIzin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addComponent(btnSimpanTarif)
                .addContainerGap(40, Short.MAX_VALUE))
        );

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel37.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel37.setText("TAMBAH USER ");

        jLabel38.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel38.setText("Username");

        jLabel39.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel39.setText("Password");

        btnTambahUser.setText("Tambah User");
        btnTambahUser.addActionListener(this::btnTambahUserActionPerformed);

        btnHapusUser.setText("Hapus User");

        jLabel36.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel36.setText("User yang dihapus");

        txtHapusUser.addActionListener(this::txtHapusUserActionPerformed);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnTambahUser)
                .addGap(62, 62, 62)
                .addComponent(btnHapusUser)
                .addGap(197, 197, 197))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel38, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel39, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addComponent(jLabel36, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(31, 31, 31)))
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(txtNewPass, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                    .addComponent(txtNewUser, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtHapusUser, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel37, javax.swing.GroupLayout.Alignment.LEADING))
                .addGap(144, 144, 144))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel37)
                .addGap(18, 18, 18)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel38)
                    .addComponent(txtNewUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel39)
                    .addComponent(txtNewPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtHapusUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel36))
                .addGap(30, 30, 30)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambahUser)
                    .addComponent(btnHapusUser))
                .addGap(16, 16, 16))
        );

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel40.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel40.setText("UPDATE AKUN ");

        jLabel41.setText("User Lama");

        jLabel42.setText("Pass Lama");

        txtOldUser.addActionListener(this::txtOldUserActionPerformed);

        jLabel43.setText("User Baru");

        jLabel44.setText("Pass Baru");

        jButton5.setText("Update Akun");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap(15, Short.MAX_VALUE)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel42, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel11Layout.createSequentialGroup()
                                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                                        .addComponent(jLabel41, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(48, 48, 48))
                                    .addGroup(jPanel11Layout.createSequentialGroup()
                                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel43, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel44, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jButton5)
                                    .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(txtUpdateUser, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 235, Short.MAX_VALUE)
                                        .addComponent(txtOldPass, javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(txtOldUser, javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(txtUpdatePass)))))
                        .addGap(38, 38, 38))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                        .addComponent(jLabel40)
                        .addGap(140, 140, 140))))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel40)
                .addGap(18, 44, Short.MAX_VALUE)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel41)
                    .addComponent(txtOldUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtOldPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel42))
                .addGap(18, 18, 18)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtUpdateUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel43))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtUpdatePass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel44))
                .addGap(18, 18, 18)
                .addComponent(jButton5)
                .addGap(12, 12, 12))
        );

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel12.setToolTipText("");

        lblNamaJabatan.setText("Nama Jabatan");

        txtNamaJabatan.addActionListener(this::txtNamaJabatanActionPerformed);

        btnSimpanJabatan.setText("Simpan");
        btnSimpanJabatan.addActionListener(this::btnSimpanJabatanActionPerformed);

        jLabel47.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel47.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel47.setText("ATUR JABATAN");

        btnHapusJabatan.setText("Hapus");
        btnHapusJabatan.addActionListener(this::btnHapusJabatanActionPerformed);

        tblJabatan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblJabatan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblJabatanMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblJabatan);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel12Layout.createSequentialGroup()
                        .addGap(0, 48, Short.MAX_VALUE)
                        .addComponent(lblNamaJabatan, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(38, 38, 38)
                        .addComponent(txtNamaJabatan, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel12Layout.createSequentialGroup()
                        .addGap(103, 103, 103)
                        .addComponent(btnSimpanJabatan)
                        .addGap(52, 52, 52)
                        .addComponent(btnHapusJabatan)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(39, 39, 39))
            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(86, 86, 86)
                .addComponent(jLabel47, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addComponent(jLabel47)
                .addGap(18, 18, 18)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNamaJabatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNamaJabatan))
                .addGap(45, 45, 45)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanJabatan)
                    .addComponent(btnHapusJabatan))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );

        jPanel20.setBackground(new java.awt.Color(0, 121, 107));
        jPanel20.setForeground(new java.awt.Color(255, 255, 255));

        jLabel49.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel49.setForeground(new java.awt.Color(255, 255, 255));
        jLabel49.setText("PENGATURAN TARIF DAN MANAJEMEN PENGGUNA");

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGap(348, 348, 348)
                .addComponent(jLabel49)
                .addContainerGap(496, Short.MAX_VALUE))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel49, javax.swing.GroupLayout.DEFAULT_SIZE, 56, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlPengaturanLayout = new javax.swing.GroupLayout(pnlPengaturan);
        pnlPengaturan.setLayout(pnlPengaturanLayout);
        pnlPengaturanLayout.setHorizontalGroup(
            pnlPengaturanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPengaturanLayout.createSequentialGroup()
                .addGap(68, 68, 68)
                .addGroup(pnlPengaturanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, 407, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(43, 43, 43)
                .addGroup(pnlPengaturanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(pnlPengaturanLayout.createSequentialGroup()
                .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlPengaturanLayout.setVerticalGroup(
            pnlPengaturanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPengaturanLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(58, 58, 58)
                .addGroup(pnlPengaturanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(44, 44, 44)
                .addGroup(pnlPengaturanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(38, 38, 38))
        );

        pnlKaryawanView.addTab("tab5", pnlPengaturan);

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane5.setViewportView(jTable1);

        jTextField1.addActionListener(this::jTextField1ActionPerformed);
        jTextField1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextField1KeyReleased(evt);
            }
        });

        jPanel19.setBackground(new java.awt.Color(0, 121, 107));
        jPanel19.setForeground(new java.awt.Color(255, 255, 255));

        jLabel48.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel48.setForeground(new java.awt.Color(255, 255, 255));
        jLabel48.setText("DATA KARYAWAN");

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(417, 417, 417)
                .addComponent(jLabel48)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel48, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 56, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(100, 100, 100)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 716, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(485, Short.MAX_VALUE))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))))
            .addComponent(jPanel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(288, Short.MAX_VALUE))
        );

        pnlKaryawanView.addTab("tab6", jPanel8);

        jPanel2.add(pnlKaryawanView, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, -40, 1060, 790));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 699, Short.MAX_VALUE)
                .addGap(15, 15, 15))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
        private void tampilkanLogo() {
            try {
                // 1. Ambil gambar dari folder src/img (Sesuaikan nama file kamu)
                // Pastikan nama file sama persis (besar kecil huruf berpengaruh)
                java.net.URL imgPath = getClass().getResource("/img/logo.jpg"); 

                if (imgPath != null) {
                    javax.swing.ImageIcon iconAsli = new javax.swing.ImageIcon(imgPath);

                    // 2. Ambil ukuran JLabel yang sudah kamu buat di Design
                    int lebarLabel = lblLogo.getWidth();
                    int tinggiLabel = lblLogo.getHeight();

                    // 3. Resize Gambar agar pas di Label (SCALE_SMOOTH agar halus)
                    java.awt.Image image = iconAsli.getImage().getScaledInstance(lebarLabel, tinggiLabel, java.awt.Image.SCALE_SMOOTH);

                    // 4. Pasang ke JLabel
                    lblLogo.setIcon(new javax.swing.ImageIcon(image));
                } else {
                    System.out.println("File gambar tidak ditemukan di path /img/logo.png");
                }

            } catch (Exception e) {
        }
    }
    
    
    private void simpanTarif() {
        try {
            c = Koneksi.configDB();
            // Parse angka (bersihkan format titik/koma)
            double alphaBaru = parseCurrency(txtSetAlpha.getText());
            double izinBaru = parseCurrency(txtSetIzin.getText());

            String sql = "UPDATE pengaturan SET denda_alpha=?, denda_izin=? WHERE id=1";
            PreparedStatement p = c.prepareStatement(sql);
            p.setDouble(1, alphaBaru);
            p.setDouble(2, izinBaru);
            p.executeUpdate();

            JOptionPane.showMessageDialog(this, "Tarif Potongan Berhasil Disimpan!");
            loadPengaturan(); // Refresh variabel global
        } catch (HeadlessException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal Simpan: " + e.getMessage());
        }
    }
    private void tambahUser() {
    String user = txtNewUser.getText();
    String pass = txtNewPass.getText();

    if (user.isEmpty() || pass.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Username & Password tidak boleh kosong!");
        return;
    }

            try {
                c = Koneksi.configDB();
                String sql = "INSERT INTO user (username, password) VALUES (?, ?)";
                PreparedStatement p = c.prepareStatement(sql);
                p.setString(1, user);
                p.setString(2, pass);
                p.executeUpdate();

                JOptionPane.showMessageDialog(this, "User Baru Berhasil Ditambahkan!");
                txtNewUser.setText("");
                txtNewPass.setText("");
            } catch (HeadlessException | SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal Tambah: " + e.getMessage());
        } 
    }
    private void updateUser() {
    String oldUser = txtOldUser.getText();
    String oldPass = txtOldPass.getText();
    String updateUser = txtUpdateUser.getText();
    String updatePass = txtUpdatePass.getText();

    if (oldUser.isEmpty() || oldPass.isEmpty() || updateUser.isEmpty() || updatePass.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Semua kolom harus diisi!");
        return;
    }

    try {
            c = Koneksi.configDB();
            // 1. Cek User Lama
            String sqlCek = "SELECT * FROM user WHERE username=? AND password=?";
            PreparedStatement pCek = c.prepareStatement(sqlCek);
            pCek.setString(1, oldUser);
            pCek.setString(2, oldPass);

            if (pCek.executeQuery().next()) {
                // 2. Update User
                String sqlUp = "UPDATE user SET username=?, password=? WHERE username=?";
                PreparedStatement pUp = c.prepareStatement(sqlUp);
                pUp.setString(1, updateUser);
                pUp.setString(2, updatePass);
                pUp.setString(3, oldUser); // Where username lama
                pUp.executeUpdate();

                JOptionPane.showMessageDialog(this, "Akun Berhasil Diperbarui!");
                txtOldUser.setText(""); txtOldPass.setText("");
                txtUpdateUser.setText(""); txtUpdatePass.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Username/Password Lama Salah!");
                }
            } catch (HeadlessException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    private void cariKaryawanUntukGaji() {
    String nip = txtNIPCari.getText();
    if (nip.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Masukkan NIP terlebih dahulu!");
        return;
        
    }
    try {
        c = Koneksi.configDB();
        // Kita hanya perlu Nama dan Jabatan, karena Gaji & Tunjangan akan diinput manual
        String sql = "SELECT k.nama, j.nama_jabatan FROM karyawan k " +
                     "JOIN jabatan j ON k.id_jabatan = j.id_jabatan " +
                     "WHERE k.nip = ?";
        PreparedStatement p = c.prepareStatement(sql);
        p.setString(1, nip);
        ResultSet r = p.executeQuery();

            if (r.next()) {
                // Tampilkan Data Identitas
                txtNamaInfo.setText(r.getString("nama"));
                txtJabatanInfo.setText(r.getString("nama_jabatan"));

                txtHadir.setText("0");
                txtIzin.setText("0");
                txtAlpha.setText("0");
                txtTotalGaji.setText("0");
                txtGapokInfo.setText(formatRupiah(0));
                txtTunjanganInfo.setText(formatRupiah(0));

                // Pastikan field bisa diedit (Set Editable di Properties Netbeans atau lewat kode)
                txtGapokInfo.setEditable(true);
                txtTunjanganInfo.setEditable(true);

                // Fokus ke input Gaji Per Hari
                txtGapokInfo.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "NIP tidak ditemukan!");
                kosongkanFormGaji();
            }
            } catch (HeadlessException | SQLException e) {
        }
    }
    private void logout() {
    // 1. Tampilkan Konfirmasi
    int jawaban = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin keluar dari aplikasi?", 
            "Konfirmasi Logout", 
            JOptionPane.YES_NO_OPTION);

    if (jawaban == JOptionPane.YES_OPTION) {
        // 2. Tutup Form Dashboard saat ini
        this.dispose(); 

        // 3. Buka Form Login (Asumsi nama file loginmu adalah FormLogin)
        try {
            new formLogin().setVisible(true); 
        } catch (Exception e) {
            // Jika FormLogin belum ada/error, matikan aplikasi saja
            System.exit(0); 
        }
    }
    }
    private void hitungGajiAkhir() {
    try {
        // 1. Ambil Inputan Angka (Hadir, Izin, Alpha)
        int hadir = Integer.parseInt(txtHadir.getText());
        int izin  = Integer.parseInt(txtIzin.getText());
        int alpha = Integer.parseInt(txtAlpha.getText());

        // 2. Ambil Inputan Uang (Gaji Per Hari & Tunjangan)
        // Kita pakai method parseCurrency yang dibuat di langkah 1
        double gajiPerHari = parseCurrency(txtGapokInfo.getText());
        double tunjangan   = parseCurrency(txtTunjanganInfo.getText());

        // 3. LOGIKA PERHITUNGAN BARU
        // A. Total Gaji Kerja = Gaji Per Hari * Hari Kerja
        double totalGajiKerja = gajiPerHari * hadir;

        // B. Hitung Denda
        double dendaIzin = izin * settingDendaIzin; 
        double dendaAlpha = alpha * settingDendaAlpha; 
        double totalPotongan = dendaIzin + dendaAlpha;

        // C. Gaji Bersih = (GajiKerja + Tunjangan) - Potongan
        double gajiBersih = (totalGajiKerja + tunjangan) - totalPotongan;

        // 4. Tampilkan Hasil Format Rupiah
        java.text.NumberFormat kursIDR = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("id", "ID"));
        kursIDR.setMaximumFractionDigits(0); // Hilangkan ,00
        
        txtTotalGaji.setText(kursIDR.format(gajiBersih));
        
        // Simpan nilai asli ke tooltip (opsional, untuk debugging)
        txtTotalGaji.setToolTipText(String.valueOf(gajiBersih));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Pastikan input Hari berupa angka & Gaji tidak kosong!");
      }
    }
    private void kosongkanFormGaji() {
    txtNIP.setText("");
    txtNama.setText("");
    
    // Reset JDateChooser menjadi null (kosong) atau tanggal hari ini (new Date())
    jDateChooser1.setDate(null); 
    jDateChooser2.setDate(null);
    
    txtTelepon.setText("");
    txtAlamat.setText("");
    cmbJabatan.setSelectedIndex(0);
    cmbJK.setSelectedIndex(0);
    cmbStatus.setSelectedIndex(0);
    
    txtNIP.setEditable(true);
    }
    
    
    
private void initTable() {
    // Modifikasi DefaultTableModel dengan meng-override isCellEditable
    model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            // Mengembalikan false agar semua sel tidak bisa diedit secara manual
            return false;
        }
    };
    
    tblKaryawan.setModel(model);
    model.addColumn("NIP");
    model.addColumn("Nama");
    model.addColumn("Jabatan");
    model.addColumn("Gender");
    model.addColumn("Status");
    model.addColumn("Tgl Masuk");
    model.addColumn("No HP");
    }

    private void loadDataLaporan() {
    // Pastikan tabel di GUI variable-nya jTable1 (sesuai codinganmu)
        DefaultTableModel modelLaporan = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    modelLaporan.addColumn("No Slip");
    modelLaporan.addColumn("NIP");
    modelLaporan.addColumn("Nama");
    modelLaporan.addColumn("Jabatan");
    modelLaporan.addColumn("Tgl Gaji");
    modelLaporan.addColumn("Total Gaji");
    tblLaporan.setModel(modelLaporan);

    try {
        // Ambil nilai filter dari ComboBox
        // Index 0 = Januari, jadi harus +1 agar sesuai format SQL (1-12)
        int bulanPilih = cmbBulanLaporan.getSelectedIndex() + 1;
        String tahunPilih = cmbTahunLaporan.getSelectedItem().toString();

        c = Koneksi.configDB();
        
        // Query dengan Filter Bulan & Tahun
        String sql = "SELECT r.no_slip, r.nip, k.nama, j.nama_jabatan, r.tgl_gaji, r.gaji_bersih " +
                     "FROM riwayat_gaji r " +
                     "JOIN karyawan k ON r.nip = k.nip " +
                     "JOIN jabatan j ON k.id_jabatan = j.id_jabatan " +
                     "WHERE MONTH(r.tgl_gaji) = ? AND YEAR(r.tgl_gaji) = ? " +
                     "ORDER BY r.tgl_gaji DESC";

        PreparedStatement p = c.prepareStatement(sql);
        p.setInt(1, bulanPilih);
        p.setString(2, tahunPilih);
        
        ResultSet r = p.executeQuery();

        // Format Rupiah tanpa desimal
        NumberFormat kursIDR = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        kursIDR.setMaximumFractionDigits(0);

        while (r.next()) {
            modelLaporan.addRow(new Object[]{
                r.getString("no_slip"),
                r.getString("nip"),
                r.getString("nama"),
                r.getString("nama_jabatan"),
                r.getString("tgl_gaji"),
                kursIDR.format(r.getDouble("gaji_bersih"))
            });
        }
        
    } catch (SQLException e) {
            // Jangan tampilkan error popup jika combobox belum siap (saat init awal)
            // Cukup print stacktrace untuk debugging
        }
    }
    
    private void cetakSlipGaji() {
    // 1. Ambil Baris yang Dipilih di Tabel
    int baris = tblLaporan.getSelectedRow(); // Ganti jTable1 dengan tblLaporan jika sudah direname
    if (baris == -1) {
        JOptionPane.showMessageDialog(this, "Pilih data gaji yang ingin dicetak!");
        return;
    }

    // 2. Ambil No Slip dari Tabel
    String noSlip = tblLaporan.getValueAt(baris, 0).toString();

    try {
        c = Koneksi.configDB();
        // Ambil Data Lengkap Berdasarkan No Slip
        String sql = "SELECT r.*, k.nama, j.nama_jabatan " +
                     "FROM riwayat_gaji r " +
                     "JOIN karyawan k ON r.nip = k.nip " +
                     "JOIN jabatan j ON k.id_jabatan = j.id_jabatan " +
                     "WHERE r.no_slip = '" + noSlip + "'";
        
        Statement s = c.createStatement();
        ResultSet r = s.executeQuery(sql);

        if (r.next()) {
            // 3. Format Struk Gaji ke dalam String
            NumberFormat kursIDR = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            kursIDR.setMaximumFractionDigits(0);

            StringBuilder struk = new StringBuilder();
            struk.append("=====================================\n");
            struk.append("           SLIP GAJI KARYAWAN        \n");
            struk.append("=====================================\n");
            struk.append("No Slip      : ").append(r.getString("no_slip")).append("\n");
            struk.append("Tanggal      : ").append(r.getString("tgl_gaji")).append("\n");
            struk.append("-------------------------------------\n");
            struk.append("NIP          : ").append(r.getString("nip")).append("\n");
            struk.append("Nama         : ").append(r.getString("nama")).append("\n");
            struk.append("Jabatan      : ").append(r.getString("nama_jabatan")).append("\n");
            struk.append("=====================================\n");
            struk.append("PEMASUKAN\n");
            struk.append("Gaji Pokok   : ").append(kursIDR.format(r.getDouble("gaji_pokok"))).append("\n");
            struk.append("Tunjangan    : ").append(kursIDR.format(r.getDouble("total_tunjangan"))).append("\n");
            struk.append("-------------------------------------\n");
            struk.append("PENGELUARAN\n");
            struk.append("Potongan     : ").append(kursIDR.format(r.getDouble("total_potongan"))).append("\n");
            struk.append("=====================================\n");
            struk.append("GAJI BERSIH  : ").append(kursIDR.format(r.getDouble("gaji_bersih"))).append("\n");
            struk.append("=====================================\n");
            struk.append("\n\n");
            struk.append("       ( Tanda Tangan HRD )          \n");

            // 4. Tampilkan di JTextArea (Hidden) lalu Print
            JTextArea area = new JTextArea();
            area.setText(struk.toString());
            
            // Perintah Print Bawaan Java
            boolean printSuccess = area.print(); 
            
            if (printSuccess) {
                JOptionPane.showMessageDialog(this, "Slip Gaji Berhasil Dicetak!");
            }
            
        }
    } catch (HeadlessException | PrinterException | SQLException e) {
        JOptionPane.showMessageDialog(this, "Gagal Mencetak: " + e.getMessage());
        }
    }
    
    private void loadDataKaryawan() {
        model.getDataVector().removeAllElements();
        model.fireTableDataChanged();

        try {
            c = Koneksi.configDB();
            // Menggunakan JOIN agar nama jabatan muncul (bukan ID-nya)
            String sql = "SELECT k.nip, k.nama, j.nama_jabatan, k.jenis_kelamin, "
                    + "k.status_nikah, k.tgl_masuk, k.no_telepon "
                    + "FROM karyawan k JOIN jabatan j ON k.id_jabatan = j.id_jabatan";

            Statement s = c.createStatement();
            ResultSet r = s.executeQuery(sql);

            while (r.next()) {
                model.addRow(new Object[]{
                    r.getString("nip"),
                    r.getString("nama"),
                    r.getString("nama_jabatan"),
                    r.getString("jenis_kelamin"),
                    r.getString("status_nikah"),
                    r.getString("tgl_masuk"),
                    r.getString("no_telepon")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal Load Data: " + e.getMessage());
        }
    }

    private void loadComboJabatan() {
        try {
            String sql = "SELECT nama_jabatan FROM jabatan";
            Statement s = c.createStatement();
            ResultSet r = s.executeQuery(sql);

            cmbJabatan.removeAllItems();
            cmbJabatan.addItem("-- Pilih --");
            while (r.next()) {
                cmbJabatan.addItem(r.getString("nama_jabatan"));
            }
            } catch (SQLException e) {
        }
    }

    private int getIDJabatan(String nama) {
        int id = 0;
        try {
            String sql = "SELECT id_jabatan FROM jabatan WHERE nama_jabatan = '" + nama + "'";
            Statement s = c.createStatement();
            ResultSet r = s.executeQuery(sql);
            if (r.next()) {
                id = r.getInt("id_jabatan");
            }
        } catch (SQLException e) {
        }
        return id;
    }

    private void kosongkanForm() {
        txtNIP.setText("");
        txtNama.setText("");
        jDateChooser1.setDate(null);
        jDateChooser2.setDate(null);
        txtTelepon.setText("");
        txtAlamat.setText("");
        cmbJabatan.setSelectedIndex(0);
        cmbJK.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        txtNIP.setEditable(true); // NIP bisa diedit lagi
        txtNIP.requestFocus();
    }

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        // TODO add your handling code here:
        pnlKaryawanView.setSelectedIndex(0);
        loadDataDashboard();
        setMenuAktif(jPanel1);
    
    }//GEN-LAST:event_jLabel1MouseClicked

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        // TODO add your handling code here:
        setMenuAktif(jPanel4);      
        jPanel4MouseClicked(evt);
  
    }//GEN-LAST:event_jLabel2MouseClicked

    private void jLabel3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel3MouseClicked
        // TODO add your handling code here:
        pnlKaryawanView.setSelectedIndex(2);
        setMenuAktif(jPanel5);
    }//GEN-LAST:event_jLabel3MouseClicked

    private void jLabel4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel4MouseClicked
        // TODO add your handling code here:
        pnlKaryawanView.setSelectedIndex(3);
        loadDataLaporan();
        setMenuAktif(jPanel6);
        
    }//GEN-LAST:event_jLabel4MouseClicked

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseClicked
        // TODO add your handling code here:
        popupMenuPengaturan.show(jPanel7, 0, jPanel7.getHeight());
        setMenuAktif(jPanel7);
        tampilkanDataJabatan();
    }//GEN-LAST:event_jLabel5MouseClicked

    private void txtTeleponActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTeleponActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTeleponActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:                                     
        // Cek apakah NIP kosong
        if (txtNama.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu!");
            return;
        }

        int konfirm = JOptionPane.showConfirmDialog(this, "Yakin hapus data ini? Semua data absensi & gaji terkait juga akan hilang.", "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (konfirm == JOptionPane.YES_OPTION) {
            try {
                // --- LANGKAH 1: HAPUS DATA DI TABEL ABSENSI DULU (ANAK) ---
                String sqlAbsensi = "DELETE FROM absensi WHERE nip = ?";
                try (PreparedStatement p1 = c.prepareStatement(sqlAbsensi)) {
                    p1.setString(1, txtNIP.getText());
                    p1.executeUpdate();
                    // Tutup statement agar hemat resource
                }

                // --- LANGKAH 2: HAPUS DATA DI TABEL RIWAYAT GAJI DULU (ANAK) ---
                // (Kita lakukan ini jaga-jaga jika karyawan sudah pernah digaji)
                String sqlGaji = "DELETE FROM riwayat_gaji WHERE nip = ?";
                try (PreparedStatement p2 = c.prepareStatement(sqlGaji)) {
                    p2.setString(1, txtNIP.getText());
                    p2.executeUpdate();
                }

                // --- LANGKAH 3: BARU HAPUS DATA KARYAWAN (INDUK) ---
                String sqlKaryawan = "DELETE FROM karyawan WHERE nip = ?";
                try (PreparedStatement p3 = c.prepareStatement(sqlKaryawan)) {
                    p3.setString(1, txtNIP.getText());
                    p3.executeUpdate();
                }

                // --- SUKSES ---
                JOptionPane.showMessageDialog(this, "Data Karyawan & Data Terkait Berhasil Dihapus");
                loadDataKaryawan(); // Refresh tabel
                kosongkanForm();    // Bersihkan form

            } catch (HeadlessException | SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal Hapus: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed
    // Method untuk mengisi combo box statis (data tetap)
    private void loadStaticCombos() {
    // --- 1. Setup Jenis Kelamin (cmbJK) ---
    cmbJK.removeAllItems(); // Hapus item bawaan ("Item 1", dll)
    cmbJK.addItem("Laki-laki");
    cmbJK.addItem("Perempuan");

    // --- 2. Setup Status Pernikahan (cmbJK1) ---
    // Catatan: Di kode Anda variabelnya bernama cmbJK1
    cmbStatus.removeAllItems(); // Hapus item bawaan
    cmbStatus.addItem("Menikah");
    cmbStatus.addItem("Belum Menikah");
    }

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        kosongkanForm();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void tblKaryawanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblKaryawanMouseClicked
        // TODO add your handling code here:                                        
    try {
        // AMBIL NIP DARI BARIS YANG DIKLIK
        int row = tblKaryawan.getSelectedRow();
        String nip = tblKaryawan.getModel().getValueAt(row, 0).toString(); // Ambil NIP dari kolom 0
        txtNIP.setText(nip); // Tampilkan NIP di text field

        String sql = "SELECT * FROM karyawan JOIN jabatan ON karyawan.id_jabatan = jabatan.id_jabatan WHERE nip = '" + nip + "'";
        Statement s = c.createStatement();
        ResultSet r = s.executeQuery(sql);
        
        if (r.next()) {
            txtNama.setText(r.getString("nama"));
            
            // --- LOGIKA BARU UNTUK TANGGAL ---
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                
                Date dateLahir = sdf.parse(r.getString("tgl_lahir"));
                jDateChooser1.setDate(dateLahir); 
                
                Date dateMasuk = sdf.parse(r.getString("tgl_masuk"));
                jDateChooser2.setDate(dateMasuk); 
                
            } catch (SQLException | ParseException ex) {
                System.out.println("Error parsing date: " + ex.getMessage());
            }

            txtTelepon.setText(r.getString("no_telepon"));
            txtAlamat.setText(r.getString("alamat"));

            // Set ComboBox
            cmbJK.setSelectedItem(r.getString("jenis_kelamin"));
            cmbStatus.setSelectedItem(r.getString("status_nikah"));
            cmbJabatan.setSelectedItem(r.getString("nama_jabatan"));
        }
    } catch (SQLException e) {
        System.out.println("Error klik tabel: " + e.getMessage());
    }

    }//GEN-LAST:event_tblKaryawanMouseClicked

    private void jButton1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MouseClicked
                                                                                                          
    // 1. Validasi: Cek apakah tanggal kosong
    if (jDateChooser1.getDate() == null || jDateChooser2.getDate() == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Tanggal Lahir dan Tanggal Masuk harus diisi!");
        return;
    }

    try {
        // 2. Ambil tanggal dari JDateChooser dan ubah ke format String Database (yyyy-MM-dd)
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        String tglLahir = sdf.format(jDateChooser1.getDate());
        String tglMasuk = sdf.format(jDateChooser2.getDate());

        // Lanjut ke logika simpan database...
        String nama = txtNama.getText();
        String namaJabatan = cmbJabatan.getSelectedItem().toString();
        int idJabatan = getIDJabatan(namaJabatan); // Pastikan method ini ada

        c = Koneksi.configDB();
        String sql = "INSERT INTO karyawan (nama, tgl_lahir, alamat, no_telepon, jenis_kelamin, status_nikah, tgl_masuk, id_jabatan) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        java.sql.PreparedStatement p = c.prepareStatement(sql);
        p.setString(1, nama);
        p.setString(2, tglLahir); // Masukkan String tanggal lahir hasil konversi
        p.setString(3, txtAlamat.getText());
        p.setString(4, txtTelepon.getText());
        p.setString(5, cmbJK.getSelectedItem().toString());
        p.setString(6, cmbStatus.getSelectedItem().toString());
        p.setString(7, tglMasuk); // Masukkan String tanggal masuk hasil konversi
        p.setInt(8, idJabatan);
        
        p.executeUpdate();
        javax.swing.JOptionPane.showMessageDialog(this, "Data Berhasil Disimpan");
        loadDataKaryawan();
        kosongkanForm();

    } catch (HeadlessException | SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal Simpan: " + e.getMessage());
    }
    
    }//GEN-LAST:event_jButton1MouseClicked

    private void jButton2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton2MouseClicked
                                                                        
    // 1. Validasi Tanggal
    if (jDateChooser1.getDate() == null || jDateChooser2.getDate() == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Tanggal tidak boleh kosong!");
        return;
    }

    try {
        // 2. Format Tanggal
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        String tglLahir = sdf.format(jDateChooser1.getDate());
        String tglMasuk = sdf.format(jDateChooser2.getDate());
        
        String namaJabatan = cmbJabatan.getSelectedItem().toString();
        int idJabatan = getIDJabatan(namaJabatan);

        c = Koneksi.configDB();
        String sql = "UPDATE karyawan SET nama=?, tgl_lahir=?, alamat=?, no_telepon=?, jenis_kelamin=?, status_nikah=?, tgl_masuk=?, id_jabatan=? WHERE nip=?";
        
        java.sql.PreparedStatement p = c.prepareStatement(sql);
        p.setString(1, txtNama.getText());
        p.setString(2, tglLahir); // Gunakan variabel tglLahir
        p.setString(3, txtAlamat.getText());
        p.setString(4, txtTelepon.getText());
        p.setString(5, cmbJK.getSelectedItem().toString());
        p.setString(6, cmbStatus.getSelectedItem().toString());
        p.setString(7, tglMasuk); // Gunakan variabel tglMasuk
        p.setInt(8, idJabatan);
        p.setString(9, txtNIP.getText());
        
        p.executeUpdate();
        javax.swing.JOptionPane.showMessageDialog(this, "Data Berhasil Diubah");
        loadDataKaryawan();
        kosongkanForm();

    } catch (HeadlessException | SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal Ubah: " + e.getMessage());
    }
    }//GEN-LAST:event_jButton2MouseClicked
   
    
    private void jButton3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton3MouseClicked
        // TODO add your handling code here:                                    
    if (txtNIP.getText().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu!");
        return;
    }

    int konfirm = JOptionPane.showConfirmDialog(this, "Yakin hapus data ini? Semua data absensi & gaji terkait juga akan hilang.", "Konfirmasi", JOptionPane.YES_NO_OPTION);

    if (konfirm == JOptionPane.YES_OPTION) {
        try {
            // --- LANGKAH 1: HAPUS DATA DI TABEL ABSENSI DULU (ANAK) ---
            String sqlAbsensi = "DELETE FROM absensi WHERE nip = ?";
            try (PreparedStatement p1 = c.prepareStatement(sqlAbsensi)) {
                p1.setString(1, txtNIP.getText());
                p1.executeUpdate();
            }

            // --- LANGKAH 2: HAPUS DATA DI TABEL RIWAYAT GAJI DULU (ANAK) ---
            String sqlGaji = "DELETE FROM riwayat_gaji WHERE nip = ?";
            try (PreparedStatement p2 = c.prepareStatement(sqlGaji)) {
                p2.setString(1, txtNIP.getText());
                p2.executeUpdate();
            }

            // --- LANGKAH 3: BARU HAPUS DATA KARYAWAN (INDUK) ---
            String sqlKaryawan = "DELETE FROM karyawan WHERE nip = ?";
            try (PreparedStatement p3 = c.prepareStatement(sqlKaryawan)) {
                p3.setString(1, txtNIP.getText());
                p3.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Data Karyawan & Data Terkait Berhasil Dihapus");
            loadDataKaryawan();
            kosongkanForm();    

        } catch (HeadlessException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal Hapus: " + e.getMessage());
        }
    }
    }//GEN-LAST:event_jButton3MouseClicked
    private void initFilterLaporan() {
    // 1. Isi Combo Bulan
    cmbBulanLaporan.removeAllItems();
    String[] bulan = {"Januari", "Februari", "Maret", "April", "Mei", "Juni", 
                      "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
    for (String b : bulan) {
        cmbBulanLaporan.addItem(b);
    }

    // 2. Isi Combo Tahun (Tahun ini mundur 5 tahun ke belakang)
    cmbTahunLaporan.removeAllItems();
    java.util.Calendar cal = java.util.Calendar.getInstance();
    int tahunSekarang = cal.get(java.util.Calendar.YEAR);
    
    for (int i = 0; i < 5; i++) {
        cmbTahunLaporan.addItem(String.valueOf(tahunSekarang - i));
    }
    
    // Set default pilih bulan & tahun saat ini
    cmbBulanLaporan.setSelectedIndex(cal.get(java.util.Calendar.MONTH)); // 0 = Jan
    cmbTahunLaporan.setSelectedItem(String.valueOf(tahunSekarang));
    }
    // Method untuk mengatur aksi mouse pada panel menu
    private void beriEfekMenu(javax.swing.JPanel panel) {
        
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            
            // SAAT MOUSE MASUK (HOVER)
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                // Hanya ubah warna jika panel ini BUKAN panel yang sedang aktif
                if (panel != panelAktif) {
                    panel.setBackground(colorHover);
                }
            }

            // SAAT MOUSE KELUAR
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                // Hanya kembalikan ke warna default jika panel ini BUKAN panel yang sedang aktif
                if (panel != panelAktif) {
                    panel.setBackground(colorDefault);
                }
            }
        });
    }

    // Method untuk mengubah status Aktif saat diklik
    private void setMenuAktif(javax.swing.JPanel panelPilih) {
        // 1. Reset warna panel yang sebelumnya aktif menjadi default
        if (panelAktif != null) {
            panelAktif.setBackground(colorDefault);
        }

        // 2. Set panel yang baru dipilih menjadi active color
        panelAktif = panelPilih;
        panelAktif.setBackground(colorActive);
    }
    private void cmbJabatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbJabatanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbJabatanActionPerformed

    private void cmbJKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbJKActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbJKActionPerformed

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStatusActionPerformed
    // Method khusus untuk tombol aksi (Logout)
    // Bedanya: Tidak ada pengecekan "panelAktif", jadi murni hanya efek hover
    // Method khusus untuk tombol aksi (Logout)
    // Bedanya: Tidak ada pengecekan "panelAktif", jadi murni hanya efek hover
    private void beriEfekLogout(javax.swing.JPanel panel) {
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            
            // 1. Saat Mouse Masuk -> Ubah Warna
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                panel.setBackground(colorHover); 
                // Opsional: Jika ingin warna merah saat hover biar beda:
                // panel.setBackground(new Color(231, 76, 60)); 
            }

            // 2. Saat Mouse Keluar -> Balik ke Warna Asal
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                panel.setBackground(colorDefault);
            }

            // 3. Saat Diklik -> Jalankan Fungsi Logout
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                logout(); // Panggil method logout yang sudah kamu buat
            }
        });
    }
    private void btnCetakSlipActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakSlipActionPerformed
        // TODO add your handling code here:
        cetakSlipGaji();
    }//GEN-LAST:event_btnCetakSlipActionPerformed

    private void btnTampilLaporanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilLaporanActionPerformed
        // TODO add your handling code here:
        loadDataLaporan();
    }//GEN-LAST:event_btnTampilLaporanActionPerformed

    private void btnSimpanTarifActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanTarifActionPerformed
        // TODO add your handling code here:
        simpanTarif();
    }//GEN-LAST:event_btnSimpanTarifActionPerformed

    private void txtSetAlphaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSetAlphaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSetAlphaActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
        updateUser();
    }//GEN-LAST:event_jButton5ActionPerformed

    private void txtOldUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtOldUserActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtOldUserActionPerformed

    private void btnTambahUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahUserActionPerformed
        // TODO add your handling code here:
        tambahUser();
    }//GEN-LAST:event_btnTambahUserActionPerformed

    private void lblLogoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblLogoutMouseClicked
        // TODO add your handling code here:
        logout();
    }//GEN-LAST:event_lblLogoutMouseClicked
    private void hapusUser() {
    String targetUser = txtHapusUser.getText();

    // 1. Validasi Input Kosong
    if (targetUser.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Masukkan username yang ingin dihapus!");
        return;
    }

    // 2. Konfirmasi (PENTING AGAR TIDAK SALAH HAPUS)
    int confirm = JOptionPane.showConfirmDialog(this, 
            "Yakin ingin menghapus user: " + targetUser + "?\nAkses login user ini akan hilang permanen.", 
            "Konfirmasi Hapus", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

    if (confirm == JOptionPane.YES_OPTION) {
        try {
            c = Koneksi.configDB();
            
            // 3. Query Delete
            String sql = "DELETE FROM user WHERE username = ?";
            PreparedStatement p = c.prepareStatement(sql);
            p.setString(1, targetUser);
            
            // executeUpdate mengembalikan jumlah baris yang terhapus
            int rowsAffected = p.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "User Berhasil Dihapus!");
                txtHapusUser.setText(""); // Bersihkan field
            } else {
                JOptionPane.showMessageDialog(this, "Username tidak ditemukan di database!");
            }
            
        } catch (HeadlessException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal Hapus: " + e.getMessage());
        }
    }
    }
    private void txtHapusUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHapusUserActionPerformed
        // TODO add your handling code here:
        hapusUser();
    }//GEN-LAST:event_txtHapusUserActionPerformed

    private void jPanel7MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel7MouseClicked
        // TODO add your handling code here:
        setMenuAktif(jPanel7);
        tampilkanDataJabatan();
        popupMenuPengaturan.show(jPanel7, 0, jPanel7.getHeight());
    }//GEN-LAST:event_jPanel7MouseClicked

    private void jPanel6MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel6MouseClicked
        // TODO add your handling code here:
        pnlKaryawanView.setSelectedIndex(3);
        loadDataLaporan();
        setMenuAktif(jPanel6);
        loadDataDashboard();
    }//GEN-LAST:event_jPanel6MouseClicked

    private void jPanel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseClicked
        // TODO add your handling code here:
        pnlKaryawanView.setSelectedIndex(2);
        setMenuAktif(jPanel5);
    }//GEN-LAST:event_jPanel5MouseClicked

    private void jPanel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel1MouseClicked
        // TODO add your handling code here:
        pnlKaryawanView.setSelectedIndex(0);
        loadDataDashboard();
        setMenuAktif(jPanel1);
    }//GEN-LAST:event_jPanel1MouseClicked

    private void jPanel4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel4MouseClicked
        // TODO add your handling code here:
        setMenuAktif(jPanel4);
        popupMenuKaryawan.show(jPanel4, 0, jPanel4.getHeight());
    }//GEN-LAST:event_jPanel4MouseClicked

    private void pnlLogoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_pnlLogoutMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_pnlLogoutMouseClicked

    private void txtAlphaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAlphaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAlphaActionPerformed

    private void txtIzinActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIzinActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIzinActionPerformed

    private void txtHadirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHadirActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHadirActionPerformed

    private void btnSimpanGajiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanGajiActionPerformed
        // TODO add your handling code here:
        simpanGaji();
    }//GEN-LAST:event_btnSimpanGajiActionPerformed

    private void btnHitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHitungActionPerformed
        // TODO add your handling code here:
        hitungGajiAkhir();
    }//GEN-LAST:event_btnHitungActionPerformed

    private void txtTotalGajiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalGajiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalGajiActionPerformed

    private void txtTunjanganInfoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTunjanganInfoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTunjanganInfoActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        // TODO add your handling code here:
        cariKaryawanUntukGaji();
    }//GEN-LAST:event_btnCariActionPerformed

    private void txtNamaJabatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNamaJabatanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNamaJabatanActionPerformed

    private void btnSimpanJabatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanJabatanActionPerformed
         // TODO add your handling code here:                               
        try {
            String nama = txtNamaJabatan.getText().trim(); // Hapus spasi depan/belakang

            // 1. Validasi Kosong
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama Jabatan tidak boleh kosong!");
                return;
            }

            java.sql.Connection conn = (java.sql.Connection) Koneksi.configDB();

            // 2. CEK DUPLIKAT: Apakah nama jabatan sudah ada?
            String sqlCek = "SELECT * FROM jabatan WHERE nama_jabatan = ?";
            java.sql.PreparedStatement pstCek = conn.prepareStatement(sqlCek);
            pstCek.setString(1, nama);
            java.sql.ResultSet res = pstCek.executeQuery();

            if (res.next()) {
                // Jika resultset ada isinya, berarti data sudah ada
                JOptionPane.showMessageDialog(this, "Gagal! Jabatan '" + nama + "' sudah ada.");
                txtNamaJabatan.requestFocus();
                return; // Berhenti di sini
            }

            // 3. Jika aman (tidak duplikat), Lakukan Simpan
            String sqlSimpan = "INSERT INTO jabatan (nama_jabatan) VALUES (?)";
            java.sql.PreparedStatement pstSimpan = conn.prepareStatement(sqlSimpan);
            pstSimpan.setString(1, nama);
            pstSimpan.execute();
            
            JOptionPane.showMessageDialog(this, "Jabatan berhasil ditambahkan!");
            txtNamaJabatan.setText("");
            
            // 4. Refresh Tabel
            tampilkanDataJabatan();
            loadComboJabatan(); // Update combo box di panel lain juga
            
        } catch (HeadlessException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage());
        }
    }//GEN-LAST:event_btnSimpanJabatanActionPerformed

    private void btnHapusJabatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusJabatanActionPerformed
      // 1. Cek apakah ada baris tabel yang dipilih
        int baris = tblJabatan.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Klik salah satu jabatan di tabel untuk menghapus!");
            return;
        }

        // 2. Konfirmasi
        String nama = tblJabatan.getValueAt(baris, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Yakin ingin menghapus jabatan: " + nama + "?", 
                "Konfirmasi Hapus", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Ambil ID dari kolom ke-0 (ID tersembunyi/tampil)
                String id = tblJabatan.getValueAt(baris, 0).toString();
                
                java.sql.Connection conn = (java.sql.Connection) Koneksi.configDB();
                String sql = "DELETE FROM jabatan WHERE id_jabatan = ?";
                java.sql.PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, id);
                pst.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Jabatan berhasil dihapus!");
                
                // Reset dan Refresh
                txtNamaJabatan.setText("");
                tampilkanDataJabatan();
                loadComboJabatan();
                
            } catch (java.sql.SQLIntegrityConstraintViolationException e) {
                JOptionPane.showMessageDialog(this, "Gagal: Jabatan ini sedang dipakai oleh Karyawan!");
            } catch (HeadlessException | SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnHapusJabatanActionPerformed

    private void tblJabatanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblJabatanMouseClicked
        // TODO add your handling code here:int baris = tblJabatan.getSelectedRow();
            int baris = tblJabatan.getSelectedRow();
            if (baris != -1) {
            // Ambil data dari kolom ke-1 (Nama Jabatan)
            // Kolom 0 = ID, Kolom 1 = Nama
            String nama = tblJabatan.getValueAt(baris, 1).toString();
            txtNamaJabatan.setText(nama);
        }
    }//GEN-LAST:event_tblJabatanMouseClicked

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void txtNIPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNIPActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNIPActionPerformed

    private void jTextField1KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextField1KeyReleased
        // TODO add your handling code here:
        String key = jTextField1.getText();
        loadDataViewOnly(key);
    }//GEN-LAST:event_jTextField1KeyReleased

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
        String key = jTextField1.getText();
        loadDataViewOnly(key);
    }//GEN-LAST:event_jTextField1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
    /* Set the Nimbus look and feel */
    //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
    /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
     */
    try {
        for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) {
                javax.swing.UIManager.setLookAndFeel(info.getClassName());
                break;
            }
        }
    } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
        logger.log(java.util.logging.Level.SEVERE, null, ex);
    }
    //</editor-fold>
    new FormDashboard("superadmin").setVisible(true);
    /* Create and display the form */
    java.awt.EventQueue.invokeLater(() -> new FormDashboard("superadmin").setVisible(true));
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnCetakSlip;
    private javax.swing.JButton btnHapusJabatan;
    private javax.swing.JButton btnHapusUser;
    private javax.swing.JButton btnHitung;
    private javax.swing.JButton btnSimpanGaji;
    private javax.swing.JButton btnSimpanJabatan;
    private javax.swing.JButton btnSimpanTarif;
    private javax.swing.JButton btnTambahUser;
    private javax.swing.JButton btnTampilLaporan;
    private javax.swing.JComboBox<String> cmbBulanLaporan;
    private javax.swing.JComboBox<String> cmbJK;
    private javax.swing.JComboBox<String> cmbJabatan;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<String> cmbTahunLaporan;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private com.toedter.calendar.JDateChooser jDateChooser2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel lblKaryawanBaru;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblLogout;
    private javax.swing.JLabel lblNamaJabatan;
    private javax.swing.JLabel lblTotalGaji;
    private javax.swing.JLabel lblTotalKaryawan;
    private javax.swing.JPanel pnlDashoard;
    private javax.swing.JPanel pnlKaryawan;
    private javax.swing.JTabbedPane pnlKaryawanView;
    private javax.swing.JPanel pnlLaporan;
    private javax.swing.JPanel pnlLogout;
    private javax.swing.JPanel pnlPengaturan;
    private javax.swing.JPanel pnlPenggajian;
    private javax.swing.JPanel pnlWadahGrafik;
    private javax.swing.JTable tblJabatan;
    private javax.swing.JTable tblKaryawan;
    private javax.swing.JTable tblLaporan;
    private javax.swing.JTextArea txtAlamat;
    private javax.swing.JTextField txtAlpha;
    private javax.swing.JTextField txtGapokInfo;
    private javax.swing.JTextField txtHadir;
    private javax.swing.JTextField txtHapusUser;
    private javax.swing.JTextField txtIzin;
    private javax.swing.JTextField txtJabatanInfo;
    private javax.swing.JTextField txtNIP;
    private javax.swing.JTextField txtNIPCari;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNamaInfo;
    private javax.swing.JTextField txtNamaJabatan;
    private javax.swing.JTextField txtNewPass;
    private javax.swing.JTextField txtNewUser;
    private javax.swing.JTextField txtOldPass;
    private javax.swing.JTextField txtOldUser;
    private javax.swing.JTextField txtSetAlpha;
    private javax.swing.JTextField txtSetIzin;
    private javax.swing.JTextField txtTelepon;
    private javax.swing.JTextField txtTotalGaji;
    private javax.swing.JTextField txtTunjanganInfo;
    private javax.swing.JTextField txtUpdatePass;
    private javax.swing.JTextField txtUpdateUser;
    // End of variables declaration//GEN-END:variables
    private void tampilkanGrafikCustom() {
    pnlWadahGrafik.removeAll(); // Bersihkan panel lama
    
    // Siapkan Map Data
    Map<String, Double> dataGrafik = new HashMap<>();
    
    try {
        c = Koneksi.configDB();
        
        // 1. Hitung Total Karyawan
        String sqlTotal = "SELECT COUNT(*) FROM karyawan";
        double totalKaryawan;
        try (Statement s1 = c.createStatement(); ResultSet r1 = s1.executeQuery(sqlTotal)) {
            totalKaryawan = 0;
            if(r1.next()) {
                totalKaryawan = r1.getDouble(1);
            }          }
        
        // 2. Hitung Karyawan Sudah Digaji (Bulan Ini)
        Calendar cal = Calendar.getInstance();
        int bulanIni = cal.get(Calendar.MONTH) + 1; // Jan = 0, jadi +1
        int tahunIni = cal.get(Calendar.YEAR);
        
        String sqlSudah = "SELECT COUNT(*) FROM riwayat_gaji WHERE bulan = " + bulanIni + " AND tahun = " + tahunIni;
        double sudahGaji;
        try (Statement s2 = c.createStatement(); ResultSet r2 = s2.executeQuery(sqlSudah)) {
            sudahGaji = 0;
            if(r2.next()) {
                sudahGaji = r2.getDouble(1);
            }          }
        
        // 3. Hitung Belum Digaji
        double belumGaji = totalKaryawan - sudahGaji;
        if (belumGaji < 0) belumGaji = 0; // Jaga-jaga
        
        // Masukkan ke Map (Kunci harus urut agar warnanya pas: Total -> Sudah -> Belum)
        // Kita pakai trik spasi agar urutan Map tidak teracak (HashMap tidak menjamin urutan)
        // Atau insert manual ke LinkedHashMap jika ingin strict order.
        // Di sini kita masukkan saja:
        dataGrafik.put("Total Karyawan", totalKaryawan);
        dataGrafik.put("Sudah Gaji", sudahGaji);
        dataGrafik.put("Belum Gaji", belumGaji);
        
    } catch (SQLException e) {
    }
    
    // Panggil Class SimpleBarChart
    SimpleBarChart chart = new SimpleBarChart(dataGrafik);
    
    // Karena pnlWadahGrafik menggunakan GridLayout(1,1), chart akan memenuhi panel
    pnlWadahGrafik.setLayout(new java.awt.BorderLayout()); // Ubah layout agar lebih fleksibel
    pnlWadahGrafik.add(chart, java.awt.BorderLayout.CENTER);
    pnlWadahGrafik.revalidate();
    pnlWadahGrafik.repaint();
    }
    
        private void loadDataViewOnly(String key) {
        // 1. Setup Model Tabel Khusus jTable1
        DefaultTableModel modelView = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Agar tabel tidak bisa diedit (View Only)
            }
        };

        // 2. Set Nama Kolom
        jTable1.setModel(modelView);
        modelView.addColumn("NIP");
        modelView.addColumn("Nama");
        modelView.addColumn("Jabatan");
        modelView.addColumn("JK");
        modelView.addColumn("Status");
        modelView.addColumn("Telepon");

        // 3. Proses Query
        try {
            c = Koneksi.configDB();
            String sql = "";

            if (key != null && !key.isEmpty()) {
                // Jika sedang mencari
                sql = "SELECT k.nip, k.nama, j.nama_jabatan, k.jenis_kelamin, k.status_nikah, k.no_telepon "
                    + "FROM karyawan k JOIN jabatan j ON k.id_jabatan = j.id_jabatan "
                    + "WHERE k.nama LIKE '%" + key + "%' OR k.nip LIKE '%" + key + "%'";
            } else {
                // Jika menampilkan semua data
                sql = "SELECT k.nip, k.nama, j.nama_jabatan, k.jenis_kelamin, k.status_nikah, k.no_telepon "
                    + "FROM karyawan k JOIN jabatan j ON k.id_jabatan = j.id_jabatan";
            }

            Statement s = c.createStatement();
            ResultSet r = s.executeQuery(sql);

            while (r.next()) {
                modelView.addRow(new Object[]{
                    r.getString("nip"),
                    r.getString("nama"),
                    r.getString("nama_jabatan"),
                    r.getString("jenis_kelamin"),
                    r.getString("status_nikah"),
                    r.getString("no_telepon")
                });
            }
        } catch (SQLException e) {
            System.out.println("Error Load View: " + e.getMessage());
        }
    }
    private void loadDataDashboard() {
    try {
        // Buat koneksi baru untuk memastikan data paling update
        java.sql.Connection c = Koneksi.configDB();
        java.sql.Statement s = c.createStatement();

        // --- 1. TOTAL KARYAWAN ---
        try {
            String sqlKaryawan = "SELECT COUNT(nip) AS total FROM karyawan";
            try (java.sql.ResultSet r1 = s.executeQuery(sqlKaryawan)) {
                if (r1.next()) {
                    lblTotalKaryawan.setText(r1.getString("total"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error Hitung Karyawan: " + e.getMessage());
        }

        // --- 2. TOTAL GAJI DIBAYARKAN (PERBAIKAN UTAMA DI SINI) ---
        try {
            // Kita pakai COALESCE agar jika hasilnya NULL (tabel kosong), dianggap 0
            String sqlGaji = "SELECT COALESCE(SUM(gaji_bersih), 0) AS total_gaji FROM riwayat_gaji";
            try (java.sql.ResultSet r2 = s.executeQuery(sqlGaji)) {
                if (r2.next()) {
                    double totalGaji = r2.getDouble("total_gaji");
                    
                    // Debugging: Cek di Output NetBeans apakah angkanya masuk
                    System.out.println("Total Gaji dari DB: " + totalGaji);
                    
                    java.text.NumberFormat kursIDR = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("id", "ID"));
                    lblTotalGaji.setText(kursIDR.format(totalGaji));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error Hitung Gaji: " + e.getMessage());
            lblTotalGaji.setText("Rp0"); // Default jika error
        }

        // --- 3. KARYAWAN BARU ---
        try {
            String sqlBaru = "SELECT COUNT(nip) AS total_baru FROM karyawan "
                    + "WHERE MONTH(tgl_masuk) = MONTH(CURRENT_DATE()) "
                    + "AND YEAR(tgl_masuk) = YEAR(CURRENT_DATE())";
            try (java.sql.ResultSet r3 = s.executeQuery(sqlBaru)) {
                if (r3.next()) {
                    lblKaryawanBaru.setText(r3.getString("total_baru"));
                }
            }
        } catch (SQLException e) {
             System.err.println("Error Karyawan Baru: " + e.getMessage());
        }

        s.close(); // Tutup statement utama

    } catch (SQLException e) {
        // Error koneksi database
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal koneksi dashboard: " + e.getMessage());
    }
    }
    
    // Method untuk mengubah teks Rp/Titik/Koma menjadi angka double
        private double parseCurrency(String text) {
       if (text == null || text.isEmpty() || text.equals("0")) return 0;
       try {
           // Menghapus semua karakter kecuali angka
           String clean = text.replaceAll("[^0-9]", "");
           return Double.parseDouble(clean);
       } catch (NumberFormatException e) {
           return 0;
        }
    }
    // Method untuk menampilkan data jabatan ke tabel
        private void tampilkanDataJabatan() {
    // Override isCellEditable agar tabel tidak bisa diedit oleh user
        DefaultTableModel table = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Mengunci edit sel
            }
        };

        table.addColumn("ID"); 
        table.addColumn("Nama Jabatan"); 

        try {
            java.sql.Connection conn = (java.sql.Connection) Koneksi.configDB();
            java.sql.Statement stm = conn.createStatement();
            java.sql.ResultSet res = stm.executeQuery("SELECT * FROM jabatan");

            while (res.next()) {
                table.addRow(new Object[]{
                    res.getString("id_jabatan"), 
                    res.getString("nama_jabatan")
                });
            }

            tblJabatan.setModel(table);

            // Opsional: Sembunyikan kolom ID (kolom ke-0) agar lebih rapi, tapi datanya tetap ada
            // tblJabatan.getColumnModel().getColumn(0).setMinWidth(0);
            // tblJabatan.getColumnModel().getColumn(0).setMaxWidth(0);
            // tblJabatan.getColumnModel().getColumn(0).setWidth(0);

        } catch (SQLException e) {
            System.out.println("Error tampil data: " + e.getMessage());
        }
    }
    private void simpanGaji() {
        String nip = txtNIPCari.getText();

        if (nip.isEmpty() || txtTotalGaji.getText().equals("0") || txtTotalGaji.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lakukan perhitungan (Klik Hitung) terlebih dahulu!");
            return;
        }

        try {
            int hadir = Integer.parseInt(txtHadir.getText());
            int izin  = Integer.parseInt(txtIzin.getText());
            int alpha = Integer.parseInt(txtAlpha.getText());

            double gajiPerHari = parseCurrency(txtGapokInfo.getText());
            double tunjangan   = parseCurrency(txtTunjanganInfo.getText());
            double totalGajiKerja = gajiPerHari * hadir;
            double dendaIzin = izin * 10000;
            double dendaAlpha = alpha * 50000;
            double totalPotongan = dendaIzin + dendaAlpha;
            double gajiBersih = (totalGajiKerja + tunjangan) - totalPotongan;

            java.util.Date date = new java.util.Date();
            java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("yyyyMM");
            String noSlip = "SLIP-" + df.format(date) + "-" + nip;
            java.text.SimpleDateFormat sqlDate = new java.text.SimpleDateFormat("yyyy-MM-dd");
            String tglGaji = sqlDate.format(date);

            java.util.Calendar cal = java.util.Calendar.getInstance();
            int bulan = cal.get(java.util.Calendar.MONTH) + 1;
            int tahun = cal.get(java.util.Calendar.YEAR);

            c = Koneksi.configDB();

            // 1. Validasi Double Input
            String cekSql = "SELECT * FROM riwayat_gaji WHERE nip = ? AND bulan = ? AND tahun = ?";
            PreparedStatement pCek = c.prepareStatement(cekSql);
            pCek.setString(1, nip);
            pCek.setInt(2, bulan);
            pCek.setInt(3, tahun);
            if (pCek.executeQuery().next()) {
                JOptionPane.showMessageDialog(this, "Karyawan ini sudah digaji bulan ini!");
                return;
            }

            // --- A. SIMPAN KE RIWAYAT_GAJI (Tanpa Kolom Total_Lembur) ---
            // Jumlah kolom: 9, Jumlah '?' : 9
            String sqlGaji = "INSERT INTO riwayat_gaji (no_slip, tgl_gaji, nip, gaji_pokok, total_tunjangan, " +
                             "total_potongan, gaji_bersih, bulan, tahun) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pGaji = c.prepareStatement(sqlGaji);
            pGaji.setString(1, noSlip);
            pGaji.setString(2, tglGaji);
            pGaji.setString(3, nip);
            pGaji.setDouble(4, totalGajiKerja);
            pGaji.setDouble(5, tunjangan);
            pGaji.setDouble(6, totalPotongan);
            pGaji.setDouble(7, gajiBersih);
            pGaji.setInt(8, bulan);
            pGaji.setInt(9, tahun);
            pGaji.executeUpdate();

            // --- B. SIMPAN KE ABSENSI (Tanpa Kolom Lembur) ---
            // Jumlah kolom: 7, Jumlah '?' : 7
            String sqlAbsen = "INSERT INTO absensi (nip, bulan, tahun, hadir, sakit, izin, alpha) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pAbsen = c.prepareStatement(sqlAbsen);
            pAbsen.setString(1, nip);
            pAbsen.setInt(2, bulan);
            pAbsen.setInt(3, tahun);
            pAbsen.setInt(4, hadir);
            pAbsen.setInt(5, 0); // Sakit tetap 0
            pAbsen.setInt(6, izin);
            pAbsen.setInt(7, alpha);
            pAbsen.executeUpdate();

            JOptionPane.showMessageDialog(this, "Penggajian dan Data Absensi Berhasil Disimpan!");

            loadDataDashboard(); 
            tampilkanGrafikCustom();
            kosongkanFormGaji();

        } catch (HeadlessException | NumberFormatException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Error Simpan: " + e.getMessage());
        }
    }
}

