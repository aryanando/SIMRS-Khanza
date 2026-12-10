/*
 * Kontribusi Oleh Ferry Ardiansyah - RSIAP 3326051
 *
 * Created on May 22, 2010, 11:58:21 PM
 */

package bridging;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import org.apache.commons.lang.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 *
 * @author dosen
 */
public final class BPJSAntreanPerTanggal extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private PreparedStatement ps;
    private ResultSet rs;    
    private int i=0,tot_belum=0,tot_selesai=0,jkn_capaian_angka=0,mjkn_capaian_angka=0;
    private double jkn_capaian,mjkn_capaian,jkn_belum,jkn_selesai,mjkn_belum,mjkn_selesai,umum_belum,umum_selesai,sep;
    private ApiMobileJKN api=new ApiMobileJKN();
    private String URL="",link="",utc="";
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode nameNode;
    private JsonNode response;
    
    private String requestJson,datajam="",datacari="",datatask="",datacaritask="",noresep="",cariNoRawat="";
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private Date parsedDate;
    
    private widget.Label StatusTask3;
    private widget.Label StatusTask4;
    private widget.Label StatusTask5;
    private widget.Label StatusTask6;
    private widget.Label StatusTask7;
    private widget.Label StatusTask99;
    private widget.Label LblStatusAntrol;
    private widget.Button BtnAutoSet;
    private widget.Button BtnCekBPJS;

    /** Creates new form DlgJnsPerawatanRalan
     * @param parent
     * @param modal */
    public BPJSAntreanPerTanggal(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        initCustomKirimManual();

        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
                "P","Kode Booking","Tanggal","Kode Poli","Kode Dokter","Jam Praktek","NIK","Noka","No. HP","RM","Jenis Kunjungan","No. Ref","Sumber Data","Peserta","No. Antrean","Estimasi Dilayani","Created Time","Status","Status Task Antrol"
            }){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){
                 return colIndex == 0;
             }
             Class[] types = new Class[] {
                 java.lang.Boolean.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class,
                 java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class,
                 java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class,
                 java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
             };
             @Override
             public Class getColumnClass(int columnIndex) {
                 return types[columnIndex];
             }
        };
        tbJnsPerawatan.setModel(tabMode);

        tbJnsPerawatan.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbJnsPerawatan.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 18; i++) {
            TableColumn column = tbJnsPerawatan.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(20);
            }else if(i==1){
                column.setPreferredWidth(110);
            }else if(i==2){
                column.setPreferredWidth(70);
            }else if(i==3){
                column.setPreferredWidth(70);
            }else if(i==4){
                column.setPreferredWidth(83);
            }else if(i==5){
                column.setPreferredWidth(90);
            }else if(i==6){
                column.setPreferredWidth(120);
            }else if(i==7){
                column.setPreferredWidth(100);
            }else if(i==8){
                column.setPreferredWidth(100);
            }else if(i==9){
                column.setPreferredWidth(60);
            }else if(i==10){
                column.setPreferredWidth(100);
            }else if(i==11){
                column.setPreferredWidth(140);
            }else if(i==12){
                column.setPreferredWidth(100);
            }else if(i==13){
                column.setPreferredWidth(70);
            }else if(i==14){
                column.setPreferredWidth(70);
            }else if(i==15){
                column.setPreferredWidth(120);
            }else if(i==16){
                column.setPreferredWidth(120);
            }else if(i==17){
                column.setPreferredWidth(90);
            }else if(i==18){
                column.setPreferredWidth(160);
            }
        }
        tbJnsPerawatan.setDefaultRenderer(Object.class, new javax.swing.table.TableCellRenderer() {
            private final javax.swing.table.DefaultTableCellRenderer DEFAULT = new javax.swing.table.DefaultTableCellRenderer();
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = DEFAULT.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                try {
                    Object statusTaskObj = table.getModel().getValueAt(row, 18);
                    String statusTask = (statusTaskObj != null ? statusTaskObj.toString() : "");
                    if (isSelected) {
                        c.setBackground(new java.awt.Color(180, 210, 240));
                        c.setForeground(java.awt.Color.BLACK);
                    } else if (statusTask.startsWith("BOCOR") || statusTask.contains("GAGAL")) {
                        c.setBackground(new java.awt.Color(248, 215, 218));
                        c.setForeground(new java.awt.Color(114, 28, 36));
                    } else if (statusTask.startsWith("TANPA SOAP")) {
                        c.setBackground(new java.awt.Color(255, 243, 205));
                        c.setForeground(new java.awt.Color(133, 100, 4));
                    } else {
                        c.setBackground(java.awt.Color.WHITE);
                        c.setForeground(java.awt.Color.BLACK);
                    }
                } catch (Exception e) {
                    c.setBackground(java.awt.Color.WHITE);
                    c.setForeground(java.awt.Color.BLACK);
                }
                return c;
            }
        });
        tbJnsPerawatan.setRowHeight(18);
        
        try {
            link=koneksiDB.URLAPIMOBILEJKN();
        } catch (Exception e) {
            System.out.println("E : "+e);
        }
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnPilihSemua = new javax.swing.JMenuItem();
        MnHapusPilihan = new javax.swing.JMenuItem();
        MnCekKodeBooking = new javax.swing.JMenuItem();
        MnKirimOtomatisAntrol = new javax.swing.JMenuItem();
        MnExportExcel = new javax.swing.JMenuItem();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbJnsPerawatan = new widget.Table();
        jPanel2 = new javax.swing.JPanel();
        panelGlass9 = new widget.panelisi();
        jLabel12 = new widget.Label();
        MJknBelum = new widget.Label();
        MJknCapaian = new widget.Label();
        jLabel13 = new widget.Label();
        MJknSelesai = new widget.Label();
        WindowGantiDokterParamedis = new javax.swing.JDialog();
        internalFrame5 = new widget.InternalFrame();
        FormInput = new widget.PanelBiasa();
        BtnSimpan4 = new widget.Button();
        BtnCloseIn4 = new widget.Button();
        jLabel17 = new widget.Label();
        jLabel20 = new widget.Label();
        jLabel23 = new widget.Label();
        jLabel24 = new widget.Label();
        jLabel25 = new widget.Label();
        jLabel26 = new widget.Label();
        NoRawatKirim = new widget.TextBox();
        Taskid3 = new widget.Tanggal();
        Taskid4 = new widget.Tanggal();
        Taskid5 = new widget.Tanggal();
        Taskid6 = new widget.Tanggal();
        Taskid7 = new widget.Tanggal();
        jLabel27 = new widget.Label();
        Norawat = new widget.TextBox();
        Status = new widget.TextBox();
        jLabel29 = new widget.Label();
        checkbox1 = new java.awt.Checkbox();
        checkbox2 = new java.awt.Checkbox();
        checkbox3 = new java.awt.Checkbox();
        checkbox4 = new java.awt.Checkbox();
        checkbox5 = new java.awt.Checkbox();
        jLabel22 = new widget.Label();
        Taskid99 = new widget.Tanggal();
        checkbox6 = new java.awt.Checkbox();
        JamSoapie = new widget.TextBox();
        jLabel28 = new widget.Label();
        JamResep = new widget.TextBox();
        jLabel30 = new widget.Label();
        jLabel31 = new widget.Label();
        StatusReg = new widget.TextBox();
        MnKirimManual = new javax.swing.JMenuItem();
        jLabel19 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel21 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        BtnPrint = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnKeluar1 = new widget.Button();
        panelGlass8 = new widget.panelisi();
        jLabel8 = new widget.Label();
        TotBelum = new widget.Label();
        jLabel9 = new widget.Label();
        TotSelesai = new widget.Label();
        jLabel14 = new widget.Label();
        SEPTerbit = new widget.Label();
        jLabel10 = new widget.Label();
        JknBelum = new widget.Label();
        jLabel11 = new widget.Label();
        JknSelesai = new widget.Label();
        JknCapaian = new widget.Label();
        jLabel15 = new widget.Label();
        NonJKNBelum = new widget.Label();
        jLabel16 = new widget.Label();
        NonJKNSelesai = new widget.Label();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnPilihSemua.setBackground(new java.awt.Color(255, 255, 254));
        MnPilihSemua.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnPilihSemua.setForeground(new java.awt.Color(50, 50, 50));
        MnPilihSemua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnPilihSemua.setText("Pilih Semua");
        MnPilihSemua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnPilihSemua.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnPilihSemua.setName("MnPilihSemua"); // NOI18N
        MnPilihSemua.setPreferredSize(new java.awt.Dimension(170, 26));
        MnPilihSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnPilihSemuaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnPilihSemua);

        MnHapusPilihan.setBackground(new java.awt.Color(255, 255, 254));
        MnHapusPilihan.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnHapusPilihan.setForeground(new java.awt.Color(50, 50, 50));
        MnHapusPilihan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnHapusPilihan.setText("Hapus Pilihan");
        MnHapusPilihan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnHapusPilihan.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnHapusPilihan.setName("MnHapusPilihan"); // NOI18N
        MnHapusPilihan.setPreferredSize(new java.awt.Dimension(170, 26));
        MnHapusPilihan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnHapusPilihanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnHapusPilihan);

        MnCekKodeBooking.setBackground(new java.awt.Color(255, 255, 254));
        MnCekKodeBooking.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnCekKodeBooking.setForeground(new java.awt.Color(50, 50, 50));
        MnCekKodeBooking.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnCekKodeBooking.setText("Cek Kode Booking");
        MnCekKodeBooking.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnCekKodeBooking.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnCekKodeBooking.setName("MnCekKodeBooking"); // NOI18N
        MnCekKodeBooking.setPreferredSize(new java.awt.Dimension(170, 26));
        MnCekKodeBooking.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnCekKodeBookingActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnCekKodeBooking);

        MnKirimManual.setBackground(new java.awt.Color(255, 255, 254));
        MnKirimManual.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnKirimManual.setForeground(new java.awt.Color(50, 50, 50));
        MnKirimManual.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnKirimManual.setText("Kirim Manual");
        MnKirimManual.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnKirimManual.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnKirimManual.setName("MnKirimManual"); // NOI18N
        MnKirimManual.setPreferredSize(new java.awt.Dimension(170, 26));
        MnKirimManual.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnKirimManualActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnKirimManual);

        MnKirimOtomatisAntrol.setBackground(new java.awt.Color(255, 255, 254));
        MnKirimOtomatisAntrol.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnKirimOtomatisAntrol.setForeground(new java.awt.Color(50, 50, 50));
        MnKirimOtomatisAntrol.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnKirimOtomatisAntrol.setText("Kirim Otomatis Antrol");
        MnKirimOtomatisAntrol.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnKirimOtomatisAntrol.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnKirimOtomatisAntrol.setName("MnKirimOtomatisAntrol"); // NOI18N
        MnKirimOtomatisAntrol.setPreferredSize(new java.awt.Dimension(170, 26));
        MnKirimOtomatisAntrol.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnKirimOtomatisAntrolActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnKirimOtomatisAntrol);

        MnExportExcel.setBackground(new java.awt.Color(255, 255, 254));
        MnExportExcel.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnExportExcel.setForeground(new java.awt.Color(50, 50, 50));
        MnExportExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnExportExcel.setText("Ekspor ke Excel");
        MnExportExcel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnExportExcel.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnExportExcel.setName("MnExportExcel"); // NOI18N
        MnExportExcel.setPreferredSize(new java.awt.Dimension(170, 26));
        MnExportExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnExportExcelActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnExportExcel);

        WindowGantiDokterParamedis.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        WindowGantiDokterParamedis.setName("WindowGantiDokterParamedis"); // NOI18N
        WindowGantiDokterParamedis.setUndecorated(true);
        WindowGantiDokterParamedis.setResizable(false);

        internalFrame5.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)), "::[ Kirim Manual ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame5.setName("internalFrame5"); // NOI18N
        internalFrame5.setLayout(new java.awt.BorderLayout(1, 1));

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(89, 434));
        FormInput.setLayout(null);

        BtnSimpan4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png"))); // NOI18N
        BtnSimpan4.setMnemonic('S');
        BtnSimpan4.setText("Kirim");
        BtnSimpan4.setToolTipText("Alt+S");
        BtnSimpan4.setName("BtnSimpan4"); // NOI18N
        BtnSimpan4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSimpan4ActionPerformed(evt);
            }
        });
        FormInput.add(BtnSimpan4);
        BtnSimpan4.setBounds(280, 180, 100, 30);

        BtnCloseIn4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/cross.png"))); // NOI18N
        BtnCloseIn4.setMnemonic('U');
        BtnCloseIn4.setText("Tutup");
        BtnCloseIn4.setToolTipText("Alt+U");
        BtnCloseIn4.setName("BtnCloseIn4"); // NOI18N
        BtnCloseIn4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCloseIn4ActionPerformed(evt);
            }
        });
        FormInput.add(BtnCloseIn4);
        BtnCloseIn4.setBounds(280, 220, 100, 30);

        jLabel17.setText("Status :");
        jLabel17.setName("jLabel17"); // NOI18N
        FormInput.add(jLabel17);
        jLabel17.setBounds(-40, 70, 110, 23);

        jLabel20.setText("Task ID 99 :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(0, 250, 70, 23);

        jLabel23.setText("Task ID 3 :");
        jLabel23.setName("jLabel23"); // NOI18N
        FormInput.add(jLabel23);
        jLabel23.setBounds(-20, 100, 92, 23);

        jLabel24.setText("Task ID 4 :");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(-20, 130, 92, 23);

        jLabel25.setText("Task ID 5 :");
        jLabel25.setName("jLabel25"); // NOI18N
        FormInput.add(jLabel25);
        jLabel25.setBounds(-20, 160, 92, 23);

        jLabel26.setText("Task ID 6 :");
        jLabel26.setName("jLabel26"); // NOI18N
        FormInput.add(jLabel26);
        jLabel26.setBounds(-20, 190, 92, 23);

        NoRawatKirim.setName("NoRawatKirim"); // NOI18N
        NoRawatKirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NoRawatKirimActionPerformed(evt);
            }
        });
        NoRawatKirim.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoRawatKirimKeyPressed(evt);
            }
        });
        FormInput.add(NoRawatKirim);
        NoRawatKirim.setBounds(80, 10, 140, 23);

        Taskid3.setForeground(new java.awt.Color(50, 70, 50));
        Taskid3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2026-05-13 09:05:06" }));
        Taskid3.setDisplayFormat("yyyy-MM-dd HH:mm:ss");
        Taskid3.setDoubleBuffered(true);
        Taskid3.setName("Taskid3"); // NOI18N
        Taskid3.setOpaque(false);
        Taskid3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Taskid3ActionPerformed(evt);
            }
        });
        Taskid3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Taskid3KeyPressed(evt);
            }
        });
        FormInput.add(Taskid3);
        Taskid3.setBounds(90, 100, 145, 23);

        Taskid4.setForeground(new java.awt.Color(50, 70, 50));
        Taskid4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2026-05-13 09:05:06" }));
        Taskid4.setDisplayFormat("yyyy-MM-dd HH:mm:ss");
        Taskid4.setName("Taskid4"); // NOI18N
        Taskid4.setOpaque(false);
        Taskid4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Taskid4ActionPerformed(evt);
            }
        });
        Taskid4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Taskid4KeyPressed(evt);
            }
        });
        FormInput.add(Taskid4);
        Taskid4.setBounds(90, 130, 145, 23);

        Taskid5.setForeground(new java.awt.Color(50, 70, 50));
        Taskid5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2026-05-13 09:05:06" }));
        Taskid5.setDisplayFormat("yyyy-MM-dd HH:mm:ss");
        Taskid5.setName("Taskid5"); // NOI18N
        Taskid5.setOpaque(false);
        Taskid5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Taskid5ActionPerformed(evt);
            }
        });
        Taskid5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Taskid5KeyPressed(evt);
            }
        });
        FormInput.add(Taskid5);
        Taskid5.setBounds(90, 160, 145, 23);

        Taskid6.setForeground(new java.awt.Color(50, 70, 50));
        Taskid6.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2026-05-13 09:05:06" }));
        Taskid6.setDisplayFormat("yyyy-MM-dd HH:mm:ss");
        Taskid6.setName("Taskid6"); // NOI18N
        Taskid6.setOpaque(false);
        Taskid6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Taskid6ActionPerformed(evt);
            }
        });
        Taskid6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Taskid6KeyPressed(evt);
            }
        });
        FormInput.add(Taskid6);
        Taskid6.setBounds(90, 190, 145, 23);

        Taskid7.setForeground(new java.awt.Color(50, 70, 50));
        Taskid7.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2026-05-13 09:05:06" }));
        Taskid7.setDisplayFormat("yyyy-MM-dd HH:mm:ss");
        Taskid7.setName("Taskid7"); // NOI18N
        Taskid7.setOpaque(false);
        Taskid7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Taskid7ActionPerformed(evt);
            }
        });
        Taskid7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Taskid7KeyPressed(evt);
            }
        });
        FormInput.add(Taskid7);
        Taskid7.setBounds(90, 220, 145, 23);

        jLabel27.setText("No. Booking :");
        jLabel27.setName("jLabel27"); // NOI18N
        FormInput.add(jLabel27);
        jLabel27.setBounds(-40, 10, 110, 23);

        Norawat.setName("Norawat"); // NOI18N
        Norawat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NorawatActionPerformed(evt);
            }
        });
        Norawat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NorawatKeyPressed(evt);
            }
        });
        FormInput.add(Norawat);
        Norawat.setBounds(80, 40, 140, 23);

        Status.setName("Status"); // NOI18N
        Status.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                StatusActionPerformed(evt);
            }
        });
        Status.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                StatusKeyPressed(evt);
            }
        });
        FormInput.add(Status);
        Status.setBounds(80, 70, 140, 23);

        jLabel29.setText("No. Rawat :");
        jLabel29.setName("jLabel29"); // NOI18N
        FormInput.add(jLabel29);
        jLabel29.setBounds(-40, 40, 110, 23);

        checkbox1.setBackground(new java.awt.Color(255, 255, 255));
        checkbox1.setForeground(new java.awt.Color(255, 255, 255));
        checkbox1.setName("checkbox1"); // NOI18N
        FormInput.add(checkbox1);
        checkbox1.setBounds(240, 250, 20, 20);

        checkbox2.setBackground(new java.awt.Color(255, 255, 255));
        checkbox2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        checkbox2.setForeground(new java.awt.Color(255, 255, 255));
        checkbox2.setName("checkbox2"); // NOI18N
        checkbox2.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                checkbox2PropertyChange(evt);
            }
        });
        FormInput.add(checkbox2);
        checkbox2.setBounds(240, 100, 20, 20);

        checkbox3.setBackground(new java.awt.Color(255, 255, 255));
        checkbox3.setForeground(new java.awt.Color(255, 255, 255));
        checkbox3.setName("checkbox3"); // NOI18N
        FormInput.add(checkbox3);
        checkbox3.setBounds(240, 130, 20, 20);

        checkbox4.setBackground(new java.awt.Color(255, 255, 255));
        checkbox4.setForeground(new java.awt.Color(255, 255, 255));
        checkbox4.setName("checkbox4"); // NOI18N
        FormInput.add(checkbox4);
        checkbox4.setBounds(240, 160, 20, 20);

        checkbox5.setBackground(new java.awt.Color(255, 255, 255));
        checkbox5.setForeground(new java.awt.Color(255, 255, 255));
        checkbox5.setName("checkbox5"); // NOI18N
        FormInput.add(checkbox5);
        checkbox5.setBounds(240, 190, 20, 20);

        jLabel22.setText("Task ID 7 :");
        jLabel22.setName("jLabel22"); // NOI18N
        FormInput.add(jLabel22);
        jLabel22.setBounds(-20, 220, 92, 23);

        Taskid99.setForeground(new java.awt.Color(50, 70, 50));
        Taskid99.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2026-05-13 09:05:06" }));
        Taskid99.setDisplayFormat("yyyy-MM-dd HH:mm:ss");
        Taskid99.setName("Taskid99"); // NOI18N
        Taskid99.setOpaque(false);
        Taskid99.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Taskid99ActionPerformed(evt);
            }
        });
        Taskid99.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Taskid99KeyPressed(evt);
            }
        });
        FormInput.add(Taskid99);
        Taskid99.setBounds(90, 250, 145, 23);

        checkbox6.setBackground(new java.awt.Color(255, 255, 255));
        checkbox6.setForeground(new java.awt.Color(255, 255, 255));
        checkbox6.setName("checkbox6"); // NOI18N
        FormInput.add(checkbox6);
        checkbox6.setBounds(240, 220, 20, 20);

        JamSoapie.setName("JamSoapie"); // NOI18N
        JamSoapie.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                JamSoapieActionPerformed(evt);
            }
        });
        JamSoapie.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JamSoapieKeyPressed(evt);
            }
        });
        FormInput.add(JamSoapie);
        JamSoapie.setBounds(330, 10, 140, 23);

        jLabel28.setText("SOAPIE :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(240, 10, 80, 23);

        JamResep.setName("JamResep"); // NOI18N
        JamResep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                JamResepActionPerformed(evt);
            }
        });
        JamResep.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JamResepKeyPressed(evt);
            }
        });
        FormInput.add(JamResep);
        JamResep.setBounds(330, 40, 140, 23);

        jLabel30.setText("Resep :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(240, 40, 80, 23);

        jLabel31.setText("Status Reg :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(240, 70, 80, 23);

        StatusReg.setName("StatusReg"); // NOI18N
        StatusReg.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                StatusRegActionPerformed(evt);
            }
        });
        StatusReg.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                StatusRegKeyPressed(evt);
            }
        });
        FormInput.add(StatusReg);
        StatusReg.setBounds(330, 70, 140, 23);

        internalFrame5.add(FormInput, java.awt.BorderLayout.CENTER);

        WindowGantiDokterParamedis.getContentPane().add(internalFrame5, java.awt.BorderLayout.CENTER);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Antrean Per Tanggal Mobile JKN ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbJnsPerawatan.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbJnsPerawatan.setComponentPopupMenu(jPopupMenu1);
        tbJnsPerawatan.setName("tbJnsPerawatan"); // NOI18N
        Scroll.setViewportView(tbJnsPerawatan);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel2.setName("jPanel2"); // NOI18N
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel2.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel12.setForeground(new java.awt.Color(0, 153, 0));
        jLabel12.setText("MJKN Belum :");
        jLabel12.setName("jLabel12"); // NOI18N
        jLabel12.setPreferredSize(new java.awt.Dimension(75, 23));
        panelGlass9.add(jLabel12);

        MJknBelum.setForeground(new java.awt.Color(0, 153, 0));
        MJknBelum.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MJknBelum.setText("0");
        MJknBelum.setName("MJknBelum"); // NOI18N
        MJknBelum.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass9.add(MJknBelum);

        MJknCapaian.setForeground(new java.awt.Color(0, 153, 0));
        MJknCapaian.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MJknCapaian.setText("0");
        MJknCapaian.setName("MJknCapaian"); // NOI18N
        MJknCapaian.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass9.add(MJknCapaian);

        jLabel13.setForeground(new java.awt.Color(0, 153, 0));
        jLabel13.setText("MJKN Selesai :");
        jLabel13.setName("jLabel13"); // NOI18N
        jLabel13.setPreferredSize(new java.awt.Dimension(80, 23));
        panelGlass9.add(jLabel13);

        MJknSelesai.setForeground(new java.awt.Color(0, 153, 0));
        MJknSelesai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MJknSelesai.setText("0");
        MJknSelesai.setName("MJknSelesai"); // NOI18N
        MJknSelesai.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass9.add(MJknSelesai);

        jLabel19.setText("Tanggal :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(55, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-01-2025" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari1);

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("s.d.");
        jLabel21.setName("jLabel21"); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass9.add(jLabel21);

        DTPCari2.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-01-2025" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(150, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('2');
        BtnCari.setToolTipText("Alt+2");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCariActionPerformed(evt);
            }
        });
        BtnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCariKeyPressed(evt);
            }
        });
        panelGlass9.add(BtnCari);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAllActionPerformed(evt);
            }
        });
        BtnAll.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnAllKeyPressed(evt);
            }
        });
        panelGlass9.add(BtnAll);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Excel");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new java.awt.Dimension(85, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        BtnPrint.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnPrintKeyPressed(evt);
            }
        });
        panelGlass9.add(BtnPrint);

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(55, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(LCount);

        BtnKeluar1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar1.setMnemonic('K');
        BtnKeluar1.setText("Keluar");
        BtnKeluar1.setToolTipText("Alt+K");
        BtnKeluar1.setName("BtnKeluar1"); // NOI18N
        BtnKeluar1.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeluar1ActionPerformed(evt);
            }
        });
        BtnKeluar1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluar1KeyPressed(evt);
            }
        });
        panelGlass9.add(BtnKeluar1);

        jPanel2.add(panelGlass9, java.awt.BorderLayout.CENTER);

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel8.setForeground(new java.awt.Color(255, 153, 0));
        jLabel8.setText("Total Belum :");
        jLabel8.setName("jLabel8"); // NOI18N
        jLabel8.setPreferredSize(new java.awt.Dimension(72, 23));
        panelGlass8.add(jLabel8);

        TotBelum.setForeground(new java.awt.Color(255, 153, 0));
        TotBelum.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        TotBelum.setText("0");
        TotBelum.setName("TotBelum"); // NOI18N
        TotBelum.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(TotBelum);

        jLabel9.setForeground(new java.awt.Color(102, 153, 0));
        jLabel9.setText("Total Selesai :");
        jLabel9.setName("jLabel9"); // NOI18N
        jLabel9.setPreferredSize(new java.awt.Dimension(77, 23));
        panelGlass8.add(jLabel9);

        TotSelesai.setForeground(new java.awt.Color(102, 153, 0));
        TotSelesai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        TotSelesai.setText("0");
        TotSelesai.setName("TotSelesai"); // NOI18N
        TotSelesai.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(TotSelesai);

        jLabel14.setForeground(new java.awt.Color(0, 153, 255));
        jLabel14.setText("SEP Terbit :");
        jLabel14.setName("jLabel14"); // NOI18N
        jLabel14.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass8.add(jLabel14);

        SEPTerbit.setForeground(new java.awt.Color(0, 153, 255));
        SEPTerbit.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        SEPTerbit.setText("0");
        SEPTerbit.setName("SEPTerbit"); // NOI18N
        SEPTerbit.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(SEPTerbit);

        jLabel10.setForeground(new java.awt.Color(204, 204, 0));
        jLabel10.setText("JKN Belum :");
        jLabel10.setName("jLabel10"); // NOI18N
        jLabel10.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass8.add(jLabel10);

        JknBelum.setForeground(new java.awt.Color(204, 204, 0));
        JknBelum.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        JknBelum.setText("0");
        JknBelum.setName("JknBelum"); // NOI18N
        JknBelum.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(JknBelum);

        jLabel11.setForeground(new java.awt.Color(204, 204, 0));
        jLabel11.setText("JKN Selesai :");
        jLabel11.setName("jLabel11"); // NOI18N
        jLabel11.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass8.add(jLabel11);

        JknSelesai.setForeground(new java.awt.Color(204, 204, 0));
        JknSelesai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        JknSelesai.setText("0");
        JknSelesai.setName("JknSelesai"); // NOI18N
        JknSelesai.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(JknSelesai);

        JknCapaian.setForeground(new java.awt.Color(204, 204, 0));
        JknCapaian.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        JknCapaian.setText("0 ");
        JknCapaian.setName("JknCapaian"); // NOI18N
        JknCapaian.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(JknCapaian);

        jLabel15.setForeground(new java.awt.Color(0, 153, 153));
        jLabel15.setText("Non JKN Belum :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass8.add(jLabel15);

        NonJKNBelum.setForeground(new java.awt.Color(0, 153, 153));
        NonJKNBelum.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        NonJKNBelum.setText("0");
        NonJKNBelum.setName("NonJKNBelum"); // NOI18N
        NonJKNBelum.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(NonJKNBelum);

        jLabel16.setForeground(new java.awt.Color(0, 153, 153));
        jLabel16.setText("Non JKN Selesai :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(92, 23));
        panelGlass8.add(jLabel16);

        NonJKNSelesai.setForeground(new java.awt.Color(0, 153, 153));
        NonJKNSelesai.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        NonJKNSelesai.setText("0");
        NonJKNSelesai.setName("NonJKNSelesai"); // NOI18N
        NonJKNSelesai.setPreferredSize(new java.awt.Dimension(35, 23));
        panelGlass8.add(NonJKNSelesai);

        jPanel2.add(panelGlass8, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel2, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        emptTeks();
        tampil();
}//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt, TCari, BtnPrint);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void BtnKeluar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluar1ActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluar1ActionPerformed

    private void BtnKeluar1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluar1KeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }
    }//GEN-LAST:event_BtnKeluar1KeyPressed

    private void MnCekKodeBookingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnCekKodeBookingActionPerformed
        if(tbJnsPerawatan.getSelectedRow()!= -1){
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            BPJSCekKodeBooking detail=new BPJSCekKodeBooking(null,false);
            detail.tampil(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),1).toString());
            detail.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            detail.setLocationRelativeTo(internalFrame1);
            detail.setVisible(true);
            this.setCursor(Cursor.getDefaultCursor());
        }else{
            JOptionPane.showMessageDialog(null,"Maaf, silahkan pilih data yang mau dicek...!!!!");
            tbJnsPerawatan.requestFocus();
        }
    }//GEN-LAST:event_MnCekKodeBookingActionPerformed

    private void MnPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {
        for (int row = 0; row < tbJnsPerawatan.getRowCount(); row++) {
            tbJnsPerawatan.setValueAt(true, row, 0);
        }
    }

    private void MnHapusPilihanActionPerformed(java.awt.event.ActionEvent evt) {
        for (int row = 0; row < tbJnsPerawatan.getRowCount(); row++) {
            tbJnsPerawatan.setValueAt(false, row, 0);
        }
    }

    private void MnExportExcelActionPerformed(java.awt.event.ActionEvent evt) {
        exportExcel();
    }

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar1.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            tbJnsPerawatan.requestFocus();
        }
    }

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {
        TCari.setText("");
        emptTeks();
        tampil();
    }

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnAllActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnCari, BtnPrint);
        }
    }

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {
        exportExcel();
    }

    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnPrintActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnAll, BtnKeluar1);
        }
    }

    private void MnKirimOtomatisAntrolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnKirimOtomatisAntrolActionPerformed
        int checkedCount = 0;
        for (int row = 0; row < tbJnsPerawatan.getRowCount(); row++) {
            if (tbJnsPerawatan.getValueAt(row, 0) != null && tbJnsPerawatan.getValueAt(row, 0).toString().equalsIgnoreCase("true")) {
                checkedCount++;
            }
        }

        if (checkedCount > 0) {
            if (JOptionPane.showConfirmDialog(null, "Yakin akan mengirim otomatis antrol untuk " + checkedCount + " data yang dicentang?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                int diproses = 0;
                for (int row = 0; row < tbJnsPerawatan.getRowCount(); row++) {
                    if (tbJnsPerawatan.getValueAt(row, 0) != null && tbJnsPerawatan.getValueAt(row, 0).toString().equalsIgnoreCase("true")) {
                        String kdBooking = tbJnsPerawatan.getValueAt(row, 1).toString();
                        kirimOtomatis(kdBooking);
                        diproses++;
                    }
                }
                emptTeks();
                tampil();
                this.setCursor(Cursor.getDefaultCursor());
                JOptionPane.showMessageDialog(null, "Proses kirim otomatis antrol selesai. Total: " + diproses + " data.");
            }
        } else if (tbJnsPerawatan.getSelectedRow() != -1) {
            String kdBooking = tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString();
            if (JOptionPane.showConfirmDialog(null, "Yakin akan mengirim otomatis antrol untuk kode booking " + kdBooking + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                kirimOtomatis(kdBooking);
                emptTeks();
                tampil();
                this.setCursor(Cursor.getDefaultCursor());
                JOptionPane.showMessageDialog(null, "Proses kirim otomatis antrol untuk kode booking " + kdBooking + " selesai.");
            }
        } else {
            JOptionPane.showMessageDialog(null, "Silahkan centang pasien atau pilih salah satu baris data!");
            tbJnsPerawatan.requestFocus();
        }
    }//GEN-LAST:event_MnKirimOtomatisAntrolActionPerformed

    private long parseTimestamp(String dateTimeStr) {
        try {
            if (dateTimeStr.contains(".")) {
                return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S")).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            } else {
                return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            }
        } catch (Exception e) {
            try {
                return dateFormat.parse(dateTimeStr).getTime();
            } catch (Exception ex) {
                return System.currentTimeMillis();
            }
        }
    }

    private boolean kirimOtomatis(String kodebooking) {
        boolean statusSukses = false;
        String datacari = "", datacaritask = "", datajam = "", noresep = "";
        // helper lambda null-safe
        // datajam selalu dinormalisasi ke "" jika null setelah tiap cariIsi

        
        // TASK ID 3 (Mulai tunggu poli)
        if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
            datacari = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
            datajam = Sequel.cariIsi("select str_to_date(date_add(concat(pemeriksaan_ralan.tgl_perawatan,' ',pemeriksaan_ralan.jam_rawat), interval (cast(rand()*(50-46+1)-46 as int)) minute), '%Y-%m-%d %H:%i:%s') as task3 from pemeriksaan_ralan where pemeriksaan_ralan.no_rawat='" + datacari + "' ORDER BY pemeriksaan_ralan.jam_rawat LIMIT 1"); 
        } else {
            datajam = Sequel.cariIsi("select str_to_date(date_add(concat(pemeriksaan_ralan.tgl_perawatan,' ',pemeriksaan_ralan.jam_rawat), interval (cast(rand()*(50-46+1)-46 as int)) minute), '%Y-%m-%d %H:%i:%s') as task3 from pemeriksaan_ralan where pemeriksaan_ralan.no_rawat='" + kodebooking + "' ORDER BY pemeriksaan_ralan.jam_rawat LIMIT 1");
        }
        if (datajam == null) datajam = "";
        if (!datajam.equals("")) {
            if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
                datacaritask = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
            } else {
                datacaritask = kodebooking;
            }
            
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "3", datajam}) == true) {
                long timestamp3 = parseTimestamp(datajam);
                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                            + "\"kodebooking\": \"" + kodebooking + "\","
                            + "\"taskid\": \"3\","
                            + "\"waktu\": \"" + timestamp3 + "\""
                            + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 3 : " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='3' and no_rawat='" + datacaritask + "'");
                    } else {
                        statusSukses = true;
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging Task 3 : " + ex);
                }
            }
        }

        // TASK ID 4 (Mulai pelayanan poli)
        if (Sequel.cariInteger("select count(a.no_rawat) from referensi_mobilejkn_bpjs a where a.nobooking=?", kodebooking) > 0) {
            datacari = Sequel.cariIsi("select a.no_rawat from referensi_mobilejkn_bpjs a where a.nobooking='" + kodebooking + "'");
            datajam = Sequel.cariIsi("select str_to_date(date_add(concat(pemeriksaan_ralan.tgl_perawatan,' ',pemeriksaan_ralan.jam_rawat), interval (cast(rand()*(16-12+1)-12 as int)) minute), '%Y-%m-%d %H:%i:%s') as task4 from pemeriksaan_ralan where pemeriksaan_ralan.no_rawat='" + datacari + "' ORDER BY pemeriksaan_ralan.jam_rawat LIMIT 1"); 
        } else {
            datajam = Sequel.cariIsi("select str_to_date(date_add(concat(pemeriksaan_ralan.tgl_perawatan,' ',pemeriksaan_ralan.jam_rawat), interval (cast(rand()*(16-12+1)-12 as int)) minute), '%Y-%m-%d %H:%i:%s') as task4 from pemeriksaan_ralan where pemeriksaan_ralan.no_rawat='" + kodebooking + "' ORDER BY pemeriksaan_ralan.jam_rawat LIMIT 1");
        }
        if (datajam == null) datajam = "";
        if (!datajam.equals("")) {
            if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
                datacaritask = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
            } else {
                datacaritask = kodebooking;
            }
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "4", datajam}) == true) {
                long timestamp4 = parseTimestamp(datajam);
                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                            + "\"kodebooking\": \"" + kodebooking + "\","
                            + "\"taskid\": \"4\","
                            + "\"waktu\": \"" + timestamp4 + "\""
                            + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 4: " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='4' and no_rawat='" + datacaritask + "'");
                    } else {
                        statusSukses = true;
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging Task 4 : " + ex);
                }
            }
        }

        // TASK ID 5 (Selesai pelayanan poli)
        if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
            datacari = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
            datajam = Sequel.cariIsi("select concat(pemeriksaan_ralan.tgl_perawatan,' ',pemeriksaan_ralan.jam_rawat) from pemeriksaan_ralan where pemeriksaan_ralan.no_rawat='" + datacari + "' ORDER BY pemeriksaan_ralan.jam_rawat LIMIT 1"); 
        } else {
            datajam = Sequel.cariIsi("select concat(pemeriksaan_ralan.tgl_perawatan,' ',pemeriksaan_ralan.jam_rawat) from pemeriksaan_ralan where pemeriksaan_ralan.no_rawat='" + kodebooking + "' ORDER BY pemeriksaan_ralan.jam_rawat LIMIT 1");
        }
        if (datajam == null) datajam = "";
        if (!datajam.equals("")) {
            if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
                datacaritask = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
            } else {
                datacaritask = kodebooking;
            }
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "5", datajam}) == true) {
                long timestamp5 = parseTimestamp(datajam);
                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                            + "\"kodebooking\": \"" + kodebooking + "\","
                            + "\"taskid\": \"5\","
                            + "\"waktu\": \"" + timestamp5 + "\""
                            + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 5: " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='5' and no_rawat='" + datacaritask + "'");
                    } else {
                        statusSukses = true;
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging Task 5 : " + ex);
                }
            }
        }

        // KIRIM JENIS RESEP
        if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
            datacaritask = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
        } else {
            datacaritask = kodebooking;
        }
        noresep = Sequel.cariIsi("select resep_obat.no_resep from resep_obat where resep_obat.no_rawat=?", datacaritask);
        if (noresep == null) noresep = "";
        if (!noresep.equals("")) {
            try {
                headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                utc = String.valueOf(api.GetUTCdatetimeAsString());
                headers.add("x-timestamp", utc);
                headers.add("x-signature", api.getHmac(utc));
                headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                requestJson = "{"
                        + "\"kodebooking\": \"" + kodebooking + "\","
                        + "\"jenisresep\": \"" + (Sequel.cariInteger("select count(resep_dokter_racikan.no_resep) from resep_dokter_racikan where resep_dokter_racikan.no_resep=?", noresep) > 0 ? "Racikan" : "Non Racikan") + "\","
                        + "\"nomorantrean\": " + Integer.parseInt(StringUtils.right(noresep, 4)) + ","
                        + "\"keterangan\": \"Resep dibuat secara elektronik di poli\""
                        + "}";
                requestEntity = new HttpEntity(requestJson, headers);
                URL = link + "/antrean/farmasi/add";
                System.out.println("Jenis Resep: " + URL);
                System.out.println(" JSON : " + requestJson);
                root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                nameNode = root.path("metadata");
                System.out.println(" code : " + nameNode.path("code").asText());
                System.out.println(" pesan : " + nameNode.path("message").asText());
            } catch (Exception ex) {
                System.out.println("Notifikasi Bridging Farmasi Add : " + ex);
            }
        }

        // TASK ID 6 (Permintaan resep obat)
        if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
            datacari = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
            datajam = Sequel.cariIsi("select concat(tgl_perawatan,' ',jam) from resep_obat where resep_obat.status='ralan' and resep_obat.no_rawat='" + datacari + "' ORDER BY resep_obat.tgl_perawatan AND resep_obat.jam LIMIT 1");
        } else {
            datajam = Sequel.cariIsi("select concat(tgl_perawatan,' ',jam) as task6 from resep_obat where resep_obat.status='ralan' and resep_obat.no_rawat='" + kodebooking + "' ORDER BY resep_obat.tgl_perawatan AND resep_obat.jam LIMIT 1");
        }
        if (datajam == null) datajam = "";
        if (!datajam.equals("")) {
            if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
                datacaritask = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
            } else {
                datacaritask = kodebooking;
            }
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "6", datajam}) == true) {
                long timestamp6 = parseTimestamp(datajam);
                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                            + "\"kodebooking\": \"" + kodebooking + "\","
                            + "\"taskid\": \"6\","
                            + "\"waktu\": \"" + timestamp6 + "\""
                            + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 6: " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='6' and no_rawat='" + datacaritask + "'");
                    } else {
                        statusSukses = true;
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging Task 6 : " + ex);
                }
            }
        }

        // TASK ID 7 (Selesai peresepan farmasi)
        if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
            datacari = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
            datajam = Sequel.cariIsi("select str_to_date(date_add(concat(resep_obat.tgl_perawatan,' ',resep_obat.jam), interval (cast(rand()*(15-8+1)+8 as int)) minute), '%Y-%m-%d %H:%i:%s') as task7 from resep_obat where resep_obat.no_rawat=?", datacari);
        } else {
            datajam = Sequel.cariIsi("select str_to_date(date_add(concat(resep_obat.tgl_perawatan,' ',resep_obat.jam), interval (cast(rand()*(15-8+1)+8 as int)) minute), '%Y-%m-%d %H:%i:%s') as task7 from resep_obat where resep_obat.no_rawat=?", kodebooking);
        }
        if (datajam == null) datajam = "";
        if (!datajam.equals("")) {
            if (Sequel.cariInteger("select count(referensi_mobilejkn_bpjs.no_rawat) from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking=?", kodebooking) > 0) {
                datacaritask = Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.nobooking='" + kodebooking + "'");
            } else {
                datacaritask = kodebooking;
            }
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "7", datajam}) == true) {
                long timestamp7 = parseTimestamp(datajam);
                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                            + "\"kodebooking\": \"" + kodebooking + "\","
                            + "\"taskid\": \"7\","
                            + "\"waktu\": \"" + timestamp7 + "\""
                            + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 7: " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='7' and no_rawat='" + datacaritask + "'");
                    } else {
                        statusSukses = true;
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging Task 7 : " + ex);
                }
            }
        }

        return statusSukses;
    }

    private void exportExcel() {
        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, data sudah habis. Tidak ada data yang bisa anda ekspor...!!!!");
            TCari.requestFocus();
        } else {
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            try {
                File f = new File("AntreanMobileJKNPerTanggal.xls");
                BufferedWriter bw = new BufferedWriter(new FileWriter(f));
                StringBuilder sb = new StringBuilder();
                sb.append("<html><head><meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\"/><title>Antrean Per Tanggal Mobile JKN</title></head><body>");
                sb.append("<table border='0' align='center' cellpadding='3px' cellspacing='0'>");
                sb.append("<tr><td colspan='17' align='center'><b><font size='4'>").append(akses.getnamars()).append("</font></b></td></tr>");
                sb.append("<tr><td colspan='17' align='center'>").append(akses.getalamatrs()).append(", ").append(akses.getkabupatenrs()).append(", ").append(akses.getpropinsirs()).append("</td></tr>");
                sb.append("<tr><td colspan='17' align='center'>").append(akses.getkontakrs()).append(", E-mail : ").append(akses.getemailrs()).append("</td></tr>");
                sb.append("<tr><td colspan='17' align='center'><b><font size='3'>ANTREAN PER TANGGAL MOBILE JKN</font></b></td></tr>");
                sb.append("<tr><td colspan='17' align='center'>Periode : ").append(DTPCari1.getSelectedItem()).append(" s.d. ").append(DTPCari2.getSelectedItem()).append("<br><br></td></tr>");
                sb.append("</table>");
                
                sb.append("<table border='1' cellpadding='3px' cellspacing='0'>");
                sb.append("<tr bgcolor='#f0f5eb'>");
                for (int col = 1; col < tabMode.getColumnCount(); col++) {
                    sb.append("<th><b>").append(tabMode.getColumnName(col)).append("</b></th>");
                }
                sb.append("</tr>");
                
                for (int r = 0; r < tabMode.getRowCount(); r++) {
                    sb.append("<tr>");
                    for (int c = 1; c < tabMode.getColumnCount(); c++) {
                        Object val = tabMode.getValueAt(r, c);
                        String strVal = (val == null ? "" : val.toString());
                        if (c == 1 || c == 6 || c == 7 || c == 8 || c == 9 || c == 11) {
                            sb.append("<td style=\"mso-number-format:'\\@';\">").append(strVal).append("</td>");
                        } else {
                            sb.append("<td>").append(strVal).append("</td>");
                        }
                    }
                    sb.append("</tr>");
                }
                sb.append("</table></body></html>");
                
                bw.write(sb.toString());
                bw.close();
                Desktop.getDesktop().browse(f.toURI());
            } catch (Exception e) {
                System.out.println("Notifikasi Ekspor Excel : " + e);
                JOptionPane.showMessageDialog(null, "Gagal mengekspor data: " + e.getMessage());
            }
            this.setCursor(Cursor.getDefaultCursor());
        }
    }

    private void MnKirimManualActionPerformed(java.awt.event.ActionEvent evt) {
        if (tbJnsPerawatan.getSelectedRow() != -1) {
            NoRawatKirim.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString());
            Norawat.setText(Sequel.cariIsi("select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where nobooking = '" + tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString() + "'"));
            if (Norawat.getText() != null && !Norawat.getText().equals("")) {
                Status.setText("Ada");
            } else {
                Status.setText("Tidak Ada");
            }
            if (Norawat.getText().equals("")) {
                cariNoRawat = NoRawatKirim.getText();
            } else {
                cariNoRawat = Norawat.getText();
            }

            JamSoapie.setText(Sequel.cariIsi("SELECT  pemeriksaan_ralan.jam_rawat FROM pemeriksaan_ralan WHERE pemeriksaan_ralan.no_rawat = '" + cariNoRawat + "' ORDER BY pemeriksaan_ralan.jam_rawat ASC LIMIT 1"));
            JamResep.setText(Sequel.cariIsi("SELECT resep_obat.jam_peresepan FROM resep_obat WHERE resep_obat.no_rawat = '" + cariNoRawat + "' ORDER BY resep_obat.jam_peresepan ASC LIMIT 1"));
            StatusReg.setText(Sequel.cariIsi("SELECT reg_periksa.stts FROM reg_periksa WHERE reg_periksa.no_rawat = '" + cariNoRawat + "'"));

            checkbox1.setState(false);
            checkbox2.setState(false);
            checkbox3.setState(false);
            checkbox4.setState(false);
            checkbox5.setState(false);
            checkbox6.setState(false);

            loadStatusTaskKirimManual(cariNoRawat, NoRawatKirim.getText());

            WindowGantiDokterParamedis.setSize(760, 340);
            WindowGantiDokterParamedis.setLocationRelativeTo(internalFrame1);
            WindowGantiDokterParamedis.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(null, "Maaf, silahkan pilih data terlebih dahulu..!!");
            tbJnsPerawatan.requestFocus();
        }
    }

    private void BtnSimpan4ActionPerformed(java.awt.event.ActionEvent evt) {
        datacaritask = Norawat.getText();
        if (datacaritask.equals("")) {
            datacaritask = NoRawatKirim.getText();
        }

        // Validasi urutan jam antar task yang akan dikirim maupun yang sudah terkirim
        boolean bentrok = false;
        String pesanBentrok = "";
        try {
            String nrCheck = datacaritask;
            String kbCheck = NoRawatKirim.getText().trim();
            String s3 = ambilWaktuTaskTerkirim(nrCheck, kbCheck, "3");
            String s4 = ambilWaktuTaskTerkirim(nrCheck, kbCheck, "4");
            String s5 = ambilWaktuTaskTerkirim(nrCheck, kbCheck, "5");
            String s6 = ambilWaktuTaskTerkirim(nrCheck, kbCheck, "6");
            String s7 = ambilWaktuTaskTerkirim(nrCheck, kbCheck, "7");

            long t3 = parseEpochMillisOrNeg(Taskid3.getSelectedItem() != null ? Taskid3.getSelectedItem().toString() : "");
            long t4 = parseEpochMillisOrNeg(Taskid4.getSelectedItem() != null ? Taskid4.getSelectedItem().toString() : "");
            long t5 = parseEpochMillisOrNeg(Taskid5.getSelectedItem() != null ? Taskid5.getSelectedItem().toString() : "");
            long t6 = parseEpochMillisOrNeg(Taskid6.getSelectedItem() != null ? Taskid6.getSelectedItem().toString() : "");
            long t7 = parseEpochMillisOrNeg(Taskid7.getSelectedItem() != null ? Taskid7.getSelectedItem().toString() : "");

            boolean adaT3 = checkbox2.getState() || !s3.isEmpty();
            boolean adaT4 = checkbox3.getState() || !s4.isEmpty();
            boolean adaT5 = checkbox4.getState() || !s5.isEmpty();
            boolean adaT6 = checkbox5.getState() || !s6.isEmpty();
            boolean adaT7 = checkbox6.getState() || !s7.isEmpty();

            if ((checkbox3.getState() || checkbox2.getState()) && adaT3 && adaT4 && t3 > 0 && t4 > 0 && t4 <= t3) {
                bentrok = true;
                pesanBentrok = "Task ID 4 (" + Taskid4.getSelectedItem() + ") <= Task ID 3 (" + Taskid3.getSelectedItem() + ")";
            } else if ((checkbox4.getState() || checkbox3.getState()) && adaT4 && adaT5 && t4 > 0 && t5 > 0 && t5 <= t4) {
                bentrok = true;
                pesanBentrok = "Task ID 5 (" + Taskid5.getSelectedItem() + ") <= Task ID 4 (" + Taskid4.getSelectedItem() + ")";
            } else if ((checkbox5.getState() || checkbox4.getState()) && adaT5 && adaT6 && t5 > 0 && t6 > 0 && t6 <= t5) {
                bentrok = true;
                pesanBentrok = "Task ID 6 (" + Taskid6.getSelectedItem() + ") <= Task ID 5 (" + Taskid5.getSelectedItem() + ")";
            } else if ((checkbox6.getState() || checkbox5.getState()) && adaT6 && adaT7 && t6 > 0 && t7 > 0 && t7 <= t6) {
                bentrok = true;
                pesanBentrok = "Task ID 7 (" + Taskid7.getSelectedItem() + ") <= Task ID 6 (" + Taskid6.getSelectedItem() + ")";
            }
        } catch (Exception e) {}

        if (bentrok) {
            int konfirmasi = JOptionPane.showConfirmDialog(WindowGantiDokterParamedis,
                "Peringatan: Ditemukan urutan jam yang mundur / sama!\n" + pesanBentrok + "\n\n" +
                "Server BPJS Kesehatan akan MENOLAK antrean jika urutan jam tidak kronologis.\n" +
                "Apakah Anda ingin membuka pengaturan penyesuaian waktu (berbasis ERM / rata-rata harian / pilihan user) sebelum dikirim?",
                "Peringatan Urutan Waktu BPJS", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
            if (konfirmasi == JOptionPane.YES_OPTION) {
                if (!autoSetWaktuBerjenjang()) {
                    return;
                }
            } else if (konfirmasi == JOptionPane.CANCEL_OPTION || konfirmasi == JOptionPane.CLOSED_OPTION) {
                return;
            }
        }

        if (checkbox2.getState() == true) {
            datajam = Taskid3.getSelectedItem().toString();
            datacaritask = Norawat.getText();
            if (datacaritask.equals("")) {
                datacaritask = NoRawatKirim.getText();
            }
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "3", datajam}) == true) {
                String dateTimeString = datajam;
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString, formatter);
                Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
                long timestamp3 = instant.toEpochMilli();

                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                    + "\"kodebooking\": \"" + tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString() + "\","
                    + "\"taskid\": \"3\","
                    + "\"waktu\": \"" + timestamp3 + "\""
                    + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 3 : " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    JOptionPane.showMessageDialog(null, "Task ID 3: " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='3' and no_rawat='" + datacaritask + "'");
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging : " + ex);
                }
            }
        }
        if (checkbox3.getState() == true) {
            datajam = Taskid4.getSelectedItem().toString();
            datacaritask = Norawat.getText();
            if (datacaritask.equals("")) {
                datacaritask = NoRawatKirim.getText();
            }
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "4", datajam}) == true) {
                String dateTimeString = datajam;
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString, formatter);
                Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
                long timestamp4 = instant.toEpochMilli();
                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                    + "\"kodebooking\": \"" + tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString() + "\","
                    + "\"taskid\": \"4\","
                    + "\"waktu\": \"" + timestamp4 + "\""
                    + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 4: " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    JOptionPane.showMessageDialog(null, "Task ID 4: " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='4' and no_rawat='" + datacaritask + "'");
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging : " + ex);
                }
            }
        }
        if (checkbox4.getState() == true) {
            datajam = Taskid5.getSelectedItem().toString();
            datacaritask = Norawat.getText();
            if (datacaritask.equals("")) {
                datacaritask = NoRawatKirim.getText();
            }
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "5", datajam}) == true) {
                String dateTimeString = datajam;
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString, formatter);
                Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
                long timestamp5 = instant.toEpochMilli();
                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                    + "\"kodebooking\": \"" + tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString() + "\","
                    + "\"taskid\": \"5\","
                    + "\"waktu\": \"" + timestamp5 + "\""
                    + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 5: " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    JOptionPane.showMessageDialog(null, "Task ID 5: " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='5' and no_rawat='" + datacaritask + "'");
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging : " + ex);
                }
            }
        }
        if (checkbox5.getState() == true) {
            datacaritask = Norawat.getText();
            if (datacaritask.equals("")) {
                datacaritask = NoRawatKirim.getText();
            }
            noresep = Sequel.cariIsi("select resep_obat.no_resep from resep_obat where resep_obat.no_rawat=?", datacaritask);
            if (!noresep.equals("")) {
                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                    + "\"kodebooking\": \"" + tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString() + "\","
                    + "\"jenisresep\": \"" + (Sequel.cariInteger("select count(resep_dokter_racikan.no_resep) from resep_dokter_racikan where resep_dokter_racikan.no_resep=?", noresep) > 0 ? "Racikan" : "Non Racikan") + "\","
                    + "\"nomorantrean\": " + Integer.parseInt(StringUtils.right(noresep, 4)) + ","
                    + "\"keterangan\": \"Resep dibuat secara elektronik di poli\""
                    + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/farmasi/add";
                    System.out.println("Jenis Resep: " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging : " + ex);
                }
            }
            datajam = Taskid6.getSelectedItem().toString();
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "6", datajam}) == true) {
                try {
                    String dateTimeString = datajam;
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString, formatter);
                    Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
                    long timestamp6 = instant.toEpochMilli();
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                    + "\"kodebooking\": \"" + tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString() + "\","
                    + "\"taskid\": \"6\","
                    + "\"waktu\": \"" + timestamp6 + "\""
                    + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 6: " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    JOptionPane.showMessageDialog(null, "Task ID 6: " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='6' and no_rawat='" + datacaritask + "'");
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging : " + ex);
                }
            }
        }
        if (checkbox6.getState() == true) {
            datajam = Taskid7.getSelectedItem().toString();
            datacaritask = Norawat.getText();
            if (datacaritask.equals("")) {
                datacaritask = NoRawatKirim.getText();
            }
            if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{datacaritask, "7", datajam}) == true) {
                String dateTimeString = datajam;
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString, formatter);
                Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
                long timestamp7 = instant.toEpochMilli();
                try {
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                    utc = String.valueOf(api.GetUTCdatetimeAsString());
                    headers.add("x-timestamp", utc);
                    headers.add("x-signature", api.getHmac(utc));
                    headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                    requestJson = "{"
                    + "\"kodebooking\": \"" + tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString() + "\","
                    + "\"taskid\": \"7\","
                    + "\"waktu\": \"" + timestamp7 + "\""
                    + "}";
                    requestEntity = new HttpEntity(requestJson, headers);
                    URL = link + "/antrean/updatewaktu";
                    System.out.println("Task Id 7: " + URL);
                    System.out.println(" JSON : " + requestJson);
                    root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                    nameNode = root.path("metadata");
                    System.out.println(" code : " + nameNode.path("code").asText());
                    System.out.println(" pesan : " + nameNode.path("message").asText());
                    JOptionPane.showMessageDialog(null, "Task ID 7: " + nameNode.path("message").asText());
                    if (!nameNode.path("code").asText().equals("200")) {
                        Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='7' and no_rawat='" + datacaritask + "'");
                    }
                } catch (Exception ex) {
                    System.out.println("Notifikasi Bridging : " + ex);
                }
            }
        }
        if (checkbox1.getState() == true) {
            try {
                headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                utc = String.valueOf(api.GetUTCdatetimeAsString());
                headers.add("x-timestamp", utc);
                headers.add("x-signature", api.getHmac(utc));
                headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                requestJson = "{"
                + "\"kodebooking\": \"" + NoRawatKirim.getText() + "\","
                + "\"keterangan\": \"Batal\""
                + "}";
                requestEntity = new HttpEntity(requestJson, headers);
                URL = link + "/antrean/batal";
                System.out.println("URL : " + URL);
                root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                nameNode = root.path("metadata");
                System.out.println(" code : " + nameNode.path("code").asText());
                System.out.println(" pesan : " + nameNode.path("message").asText());
                JOptionPane.showMessageDialog(null, nameNode.path("message").asText());
                if (nameNode.path("code").asText().equals("200")) {
                    Sequel.queryu2("update referensi_mobilejkn_bpjs_batal set statuskirim='Sudah' where nomorreferensi='" + tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 11).toString() + "'");
                    datajam = Taskid99.getSelectedItem().toString();
                    if (!datajam.equals("")) {
                        datacaritask = Norawat.getText();
                        if (datacaritask.equals("")) {
                            datacaritask = NoRawatKirim.getText();
                        }
                        if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{ datacaritask, "99", datajam}) == true) {
                            String dateTimeString = datajam;
                            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                            LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString, formatter);
                            Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
                            long timestamp99 = instant.toEpochMilli();
                            try {
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                                utc = String.valueOf(api.GetUTCdatetimeAsString());
                                headers.add("x-timestamp", utc);
                                headers.add("x-signature", api.getHmac(utc));
                                headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                                requestJson = "{"
                                + "\"kodebooking\": \"" + NoRawatKirim.getText() + "\","
                                + "\"taskid\": \"99\","
                                + "\"waktu\": \"" + timestamp99 + "\""
                                + "}";
                                requestEntity = new HttpEntity(requestJson, headers);
                                URL = link + "/antrean/updatewaktu";
                                System.out.println("URL : " + URL);
                                System.out.println("JSON : " + requestJson);
                                requestEntity = new HttpEntity(requestJson, headers);
                                root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                                nameNode = root.path("metaData");
                                if (nameNode.isMissingNode() || nameNode.isNull()) {
                                    nameNode = root.path("metadata");
                                }
                                System.out.println(" code : " + nameNode.path("code").asText());
                                System.out.println(" pesan : " + nameNode.path("message").asText());
                                JOptionPane.showMessageDialog(null, "Task ID 99: " + nameNode.path("message").asText());
                                if (!nameNode.path("code").asText().equals("200")) {
                                    Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='99' and no_rawat='" + tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 1).toString() + "'");
                                } else {
                                    JOptionPane.showMessageDialog(null, "Berhasil dibatalkan...!!");
                                }
                            } catch (Exception ex) {
                                System.out.println("Notifikasi Bridging : " + ex);
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notifikasi Bridging : " + ex);
            }
        }

        loadStatusTaskKirimManual(datacaritask, NoRawatKirim.getText());
    }

    private void BtnCloseIn4ActionPerformed(java.awt.event.ActionEvent evt) {
        WindowGantiDokterParamedis.dispose();
    }

    private void NoRawatKirimActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void NoRawatKirimKeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void Taskid3ActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void Taskid3KeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void Taskid4ActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void Taskid4KeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void Taskid5ActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void Taskid5KeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void Taskid6ActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void Taskid6KeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void Taskid7ActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void Taskid7KeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void NorawatActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void NorawatKeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void StatusActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void StatusKeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void checkbox2PropertyChange(java.beans.PropertyChangeEvent evt) {
    }

    private void Taskid99ActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void Taskid99KeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void JamSoapieActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void JamSoapieKeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void JamResepActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void JamResepKeyPressed(java.awt.event.KeyEvent evt) {
    }

    private void StatusRegActionPerformed(java.awt.event.ActionEvent evt) {
    }

    private void StatusRegKeyPressed(java.awt.event.KeyEvent evt) {
    }

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            BPJSAntreanPerTanggal dialog = new BPJSAntreanPerTanggal(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }
    
    
    private void initCustomKirimManual() {
        StatusTask3 = new widget.Label();
        StatusTask3.setName("StatusTask3");
        StatusTask3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        StatusTask3.setText("Status Task 3");
        FormInput.add(StatusTask3);
        StatusTask3.setBounds(265, 100, 280, 23);

        StatusTask4 = new widget.Label();
        StatusTask4.setName("StatusTask4");
        StatusTask4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        StatusTask4.setText("Status Task 4");
        FormInput.add(StatusTask4);
        StatusTask4.setBounds(265, 130, 280, 23);

        StatusTask5 = new widget.Label();
        StatusTask5.setName("StatusTask5");
        StatusTask5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        StatusTask5.setText("Status Task 5");
        FormInput.add(StatusTask5);
        StatusTask5.setBounds(265, 160, 280, 23);

        StatusTask6 = new widget.Label();
        StatusTask6.setName("StatusTask6");
        StatusTask6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        StatusTask6.setText("Status Task 6");
        FormInput.add(StatusTask6);
        StatusTask6.setBounds(265, 190, 280, 23);

        StatusTask7 = new widget.Label();
        StatusTask7.setName("StatusTask7");
        StatusTask7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        StatusTask7.setText("Status Task 7");
        FormInput.add(StatusTask7);
        StatusTask7.setBounds(265, 220, 280, 23);

        StatusTask99 = new widget.Label();
        StatusTask99.setName("StatusTask99");
        StatusTask99.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        StatusTask99.setText("Status Task 99");
        FormInput.add(StatusTask99);
        StatusTask99.setBounds(265, 250, 280, 23);

        LblStatusAntrol = new widget.Label();
        LblStatusAntrol.setName("LblStatusAntrol");
        LblStatusAntrol.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LblStatusAntrol.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        LblStatusAntrol.setBorder(javax.swing.BorderFactory.createTitledBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(230, 235, 225)), 
            "::[ Ringkasan Status Antrol ]::", 
            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, 
            javax.swing.border.TitledBorder.DEFAULT_POSITION, 
            new java.awt.Font("Tahoma", 0, 10), 
            new java.awt.Color(70, 70, 70)));
        FormInput.add(LblStatusAntrol);
        LblStatusAntrol.setBounds(475, 5, 260, 88);

        BtnAutoSet = new widget.Button();
        BtnAutoSet.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/refresh.png")));
        BtnAutoSet.setMnemonic('A');
        BtnAutoSet.setText("Sesuaikan Jam");
        BtnAutoSet.setToolTipText("Sesuaikan waktu task kosong/bentrok berbasis jam ERM, rata-rata harian/poli, atau jeda pilihan user");
        BtnAutoSet.setName("BtnAutoSet");
        BtnAutoSet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                autoSetWaktuBerjenjang();
            }
        });
        FormInput.add(BtnAutoSet);
        BtnAutoSet.setBounds(550, 100, 175, 30);

        BtnCekBPJS = new widget.Button();
        BtnCekBPJS.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/101.png")));
        BtnCekBPJS.setMnemonic('C');
        BtnCekBPJS.setText("Cek Live BPJS");
        BtnCekBPJS.setToolTipText("Sinkronkan langsung daftar task yang tercatat di server BPJS Kesehatan");
        BtnCekBPJS.setName("BtnCekBPJS");
        BtnCekBPJS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cekLiveBPJS();
            }
        });
        FormInput.add(BtnCekBPJS);
        BtnCekBPJS.setBounds(550, 140, 175, 30);

        BtnSimpan4.setText("Kirim ke BPJS");
        BtnSimpan4.setBounds(550, 180, 175, 30);
        BtnCloseIn4.setBounds(550, 220, 175, 30);
    }

    private static final String PREF_ERM_FIRST = "antrol_erm_first";
    private static final String PREF_GAP_34_SEC = "antrol_gap_t34_sec";
    private static final String PREF_GAP_45_SEC = "antrol_gap_t45_sec";
    private static final String PREF_GAP_56_SEC = "antrol_gap_t56_sec";
    private static final String PREF_GAP_67_SEC = "antrol_gap_t67_sec";
    private static final int DEFAULT_GAP_34_SEC = 12 * 60 + 25;
    private static final int DEFAULT_GAP_45_SEC = 8 * 60 + 15;
    private static final int DEFAULT_GAP_56_SEC = 4 * 60 + 10;
    private static final int DEFAULT_GAP_67_SEC = 11 * 60 + 35;
    private static final DateTimeFormatter DTF_FULL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static class ErmTaskData {
        String tglReg = "";
        String kdPoli = "";
        String nmPoli = "";
        String t3 = "", t3Source = "";
        String t4 = "", t4Source = "";
        String t5 = "", t5Source = "";
        String t6 = "", t6Source = "";
        String t7 = "", t7Source = "";
        boolean hasResep = false;
    }

    private static class DurasiRekomendasi {
        int sec34 = DEFAULT_GAP_34_SEC;
        int sec45 = DEFAULT_GAP_45_SEC;
        int sec56 = DEFAULT_GAP_56_SEC;
        int sec67 = DEFAULT_GAP_67_SEC;
        String info34 = "Default User";
        String info45 = "Default User";
        String info56 = "Default User";
        String info67 = "Default User";
        String ringkasanSumber = "Pengaturan Default User";
    }

    private Preferences getAntrolPrefs() {
        try {
            return Preferences.userNodeForPackage(BPJSAntreanPerTanggal.class);
        } catch (Exception e) {
            return null;
        }
    }

    private int getPrefInt(String key, int defaultVal) {
        try {
            Preferences p = getAntrolPrefs();
            if (p != null) {
                return Math.max(10, p.getInt(key, defaultVal));
            }
        } catch (Exception e) {}
        return defaultVal;
    }

    private boolean getPrefBool(String key, boolean defaultVal) {
        try {
            Preferences p = getAntrolPrefs();
            if (p != null) {
                return p.getBoolean(key, defaultVal);
            }
        } catch (Exception e) {}
        return defaultVal;
    }

    private String normalizeDateTime(String tgl, String jam) {
        if (tgl == null || jam == null) return "";
        String t = tgl.trim();
        String j = jam.trim();
        if (t.isEmpty() || j.isEmpty() || t.startsWith("0000-00-00") || j.equals("00:00:00")) {
            return "";
        }
        if (j.length() == 5) {
            j += ":00";
        } else if (j.contains(".")) {
            j = j.substring(0, j.indexOf('.'));
        }
        String combined = t + " " + j;
        return parseEpochMillisOrNeg(combined) > 0 ? combined : "";
    }

    private String normalizeFullDateTime(String dt) {
        if (dt == null) return "";
        String s = dt.trim();
        if (s.isEmpty() || s.startsWith("0000-00-00")) return "";
        if (s.contains(".")) {
            s = s.substring(0, s.indexOf('.'));
        }
        if (s.length() == 16) {
            s += ":00";
        }
        return parseEpochMillisOrNeg(s) > 0 ? s : "";
    }

    private String extractTimePart(String dt) {
        if (dt == null || dt.trim().isEmpty()) return "";
        String s = dt.trim();
        int idx = s.indexOf(' ');
        return (idx >= 0 && idx + 1 < s.length()) ? s.substring(idx + 1) : s;
    }

    private long parseEpochMillisOrNeg(String dateTimeStr) {
        if (dateTimeStr == null) return -1L;
        String s = dateTimeStr.trim();
        if (s.isEmpty() || s.startsWith("0000-00-00")) return -1L;
        if (s.contains(".")) {
            s = s.substring(0, s.indexOf('.'));
        }
        if (s.length() == 16) {
            s += ":00";
        }
        try {
            return LocalDateTime.parse(s, DTF_FULL).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        } catch (Exception e) {
            return -1L;
        }
    }

    private String formatEpochMillis(long epochMs) {
        return Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(DTF_FULL);
    }

    private String formatDurasiSingkat(int totalSec) {
        int m = totalSec / 60;
        int d = totalSec % 60;
        return m + "m " + String.format("%02d", d) + "d";
    }

    private String ambilWaktuTaskTerkirim(String noRawat, String noBooking, String taskId) {
        String nr = (noRawat == null ? "" : noRawat.trim());
        String kb = (noBooking == null ? "" : noBooking.trim());
        String sql = "select waktu from referensi_mobilejkn_bpjs_taskid where (no_rawat=? or no_rawat=?) and taskid=? order by waktu desc limit 1";
        try (PreparedStatement psTask = koneksi.prepareStatement(sql)) {
            psTask.setString(1, nr);
            psTask.setString(2, kb);
            psTask.setString(3, taskId);
            try (ResultSet rsTask = psTask.executeQuery()) {
                if (rsTask.next()) {
                    return normalizeFullDateTime(rsTask.getString("waktu"));
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi ambilWaktuTaskTerkirim: " + e);
        }
        return "";
    }

    private ErmTaskData ambilDataErmTask(String nr) {
        ErmTaskData data = new ErmTaskData();
        if (nr == null || nr.trim().isEmpty()) return data;
        String noRawat = nr.trim();

        // 1. Registrasi & Poliklinik (Task 3)
        try (PreparedStatement psReg = koneksi.prepareStatement(
                "select cast(r.tgl_registrasi as char) as tgl_reg, cast(r.jam_reg as char) as jam_reg, "
                + "r.kd_poli, ifnull(p.nm_poli, r.kd_poli) as nm_poli "
                + "from reg_periksa r left join poliklinik p on r.kd_poli=p.kd_poli "
                + "where r.no_rawat=? limit 1")) {
            psReg.setString(1, noRawat);
            try (ResultSet rsReg = psReg.executeQuery()) {
                if (rsReg.next()) {
                    String tglReg = rsReg.getString("tgl_reg");
                    data.tglReg = (tglReg == null || tglReg.startsWith("0000-00-00")) ? "" : tglReg.trim();
                    data.kdPoli = rsReg.getString("kd_poli") == null ? "" : rsReg.getString("kd_poli").trim();
                    data.nmPoli = rsReg.getString("nm_poli") == null ? "" : rsReg.getString("nm_poli").trim();
                    data.t3 = normalizeDateTime(tglReg, rsReg.getString("jam_reg"));
                    if (!data.t3.isEmpty()) data.t3Source = "Reg";
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi ambilDataErmTask (reg): " + e);
        }

        // 2. Mutasi Berkas Diterima di Poli (kandidat Task 4)
        String mutasiDiterima = "";
        try (PreparedStatement psMut = koneksi.prepareStatement(
                "select cast(diterima as char) as diterima_str from mutasi_berkas where no_rawat=? limit 1")) {
            psMut.setString(1, noRawat);
            try (ResultSet rsMut = psMut.executeQuery()) {
                if (rsMut.next()) {
                    mutasiDiterima = normalizeFullDateTime(rsMut.getString("diterima_str"));
                }
            }
        } catch (Exception e) {
            // Tabel/kolom mutasi_berkas bersifat opsional
        }

        // 3. Pemeriksaan Ralan / SOAPIE (awal & akhir untuk membedakan Task 4 & Task 5)
        String soapAwal = "";
        String soapAkhir = "";
        try (PreparedStatement psSoap = koneksi.prepareStatement(
                "select cast(tgl_perawatan as char) as tgl, cast(jam_rawat as char) as jam "
                + "from pemeriksaan_ralan where no_rawat=? order by tgl_perawatan asc, jam_rawat asc")) {
            psSoap.setString(1, noRawat);
            try (ResultSet rsSoap = psSoap.executeQuery()) {
                while (rsSoap.next()) {
                    String dt = normalizeDateTime(rsSoap.getString("tgl"), rsSoap.getString("jam"));
                    if (!dt.isEmpty()) {
                        if (soapAwal.isEmpty()) soapAwal = dt;
                        soapAkhir = dt;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi ambilDataErmTask (soap): " + e);
        }

        // 4. Resep Obat Ralan (tulis resep, validasi farmasi, penyerahan obat)
        String resepTulis = "";
        String resepValidasi = "";
        String resepSerah = "";
        try (PreparedStatement psResep = koneksi.prepareStatement(
                "select cast(tgl_peresepan as char) as tgl_rsp, cast(jam_peresepan as char) as jam_rsp, "
                + "cast(tgl_perawatan as char) as tgl_val, cast(jam as char) as jam_val, "
                + "cast(tgl_penyerahan as char) as tgl_srh, cast(jam_penyerahan as char) as jam_srh "
                + "from resep_obat where no_rawat=? and status='ralan' "
                + "order by tgl_perawatan asc, jam asc")) {
            psResep.setString(1, noRawat);
            try (ResultSet rsResep = psResep.executeQuery()) {
                while (rsResep.next()) {
                    data.hasResep = true;
                    String rTulis = normalizeDateTime(rsResep.getString("tgl_rsp"), rsResep.getString("jam_rsp"));
                    String rVal = normalizeDateTime(rsResep.getString("tgl_val"), rsResep.getString("jam_val"));
                    String rSerah = normalizeDateTime(rsResep.getString("tgl_srh"), rsResep.getString("jam_srh"));
                    if (resepTulis.isEmpty() && !rTulis.isEmpty()) resepTulis = rTulis;
                    if (resepValidasi.isEmpty() && !rVal.isEmpty()) resepValidasi = rVal;
                    if (resepSerah.isEmpty() && !rSerah.isEmpty()) resepSerah = rSerah;
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi ambilDataErmTask (resep): " + e);
        }

        long t3Ms = parseEpochMillisOrNeg(data.t3);
        long mutasiMs = parseEpochMillisOrNeg(mutasiDiterima);
        long soapAwalMs = parseEpochMillisOrNeg(soapAwal);
        long soapAkhirMs = parseEpochMillisOrNeg(soapAkhir);
        long resepTulisMs = parseEpochMillisOrNeg(resepTulis);

        // Pemetaan Task 4 (Mulai pelayanan poli)
        if (mutasiMs > 0 && (t3Ms <= 0 || mutasiMs > t3Ms) && (soapAwalMs <= 0 || mutasiMs <= soapAwalMs)) {
            data.t4 = mutasiDiterima;
            data.t4Source = "Mutasi";
        } else if (soapAwalMs > 0) {
            data.t4 = soapAwal;
            data.t4Source = "SOAP Awal";
        } else if (mutasiMs > 0) {
            data.t4 = mutasiDiterima;
            data.t4Source = "Mutasi";
        }

        long t4Ms = parseEpochMillisOrNeg(data.t4);

        // Pemetaan Task 5 (Selesai pelayanan poli)
        if (soapAkhirMs > 0 && (t4Ms <= 0 || soapAkhirMs > t4Ms)) {
            data.t5 = soapAkhir;
            data.t5Source = "SOAP Akhir";
        } else if (resepTulisMs > 0 && (t4Ms <= 0 || resepTulisMs > t4Ms)) {
            data.t5 = resepTulis;
            data.t5Source = "Resep Poli";
        } else if (soapAkhirMs > 0) {
            data.t5 = soapAkhir;
            data.t5Source = "SOAP";
        } else if (resepTulisMs > 0) {
            data.t5 = resepTulis;
            data.t5Source = "Resep Poli";
        }

        // Pemetaan Task 6 (Validasi / tunggu farmasi)
        if (data.hasResep) {
            if (!resepValidasi.isEmpty()) {
                data.t6 = resepValidasi;
                data.t6Source = "Validasi";
            } else if (!resepTulis.isEmpty()) {
                data.t6 = resepTulis;
                data.t6Source = "Resep";
            }
            if (!resepSerah.isEmpty()) {
                data.t7 = resepSerah;
                data.t7Source = "Serah";
            }
        }

        return data;
    }

    private void isiRataRataDariLevel(DurasiRekomendasi rec, boolean[] found, String whereClause,
            String[] params, String labelLevel) {
        if (found[0] && found[1] && found[2] && found[3]) return;
        String sql = "select "
                + "round(avg(case when timestampdiff(second, t3.waktu, t4.waktu) between 60 and 7200 then timestampdiff(second, t3.waktu, t4.waktu) end)) as avg34, "
                + "count(case when timestampdiff(second, t3.waktu, t4.waktu) between 60 and 7200 then 1 end) as cnt34, "
                + "round(avg(case when timestampdiff(second, t4.waktu, t5.waktu) between 60 and 3600 then timestampdiff(second, t4.waktu, t5.waktu) end)) as avg45, "
                + "count(case when timestampdiff(second, t4.waktu, t5.waktu) between 60 and 3600 then 1 end) as cnt45, "
                + "round(avg(case when timestampdiff(second, t5.waktu, t6.waktu) between 30 and 3600 then timestampdiff(second, t5.waktu, t6.waktu) end)) as avg56, "
                + "count(case when timestampdiff(second, t5.waktu, t6.waktu) between 30 and 3600 then 1 end) as cnt56, "
                + "round(avg(case when timestampdiff(second, t6.waktu, t7.waktu) between 60 and 7200 then timestampdiff(second, t6.waktu, t7.waktu) end)) as avg67, "
                + "count(case when timestampdiff(second, t6.waktu, t7.waktu) between 60 and 7200 then 1 end) as cnt67 "
                + "from reg_periksa r "
                + "left join referensi_mobilejkn_bpjs_taskid t3 on t3.no_rawat=r.no_rawat and t3.taskid='3' "
                + "left join referensi_mobilejkn_bpjs_taskid t4 on t4.no_rawat=r.no_rawat and t4.taskid='4' "
                + "left join referensi_mobilejkn_bpjs_taskid t5 on t5.no_rawat=r.no_rawat and t5.taskid='5' "
                + "left join referensi_mobilejkn_bpjs_taskid t6 on t6.no_rawat=r.no_rawat and t6.taskid='6' "
                + "left join referensi_mobilejkn_bpjs_taskid t7 on t7.no_rawat=r.no_rawat and t7.taskid='7' "
                + "where " + whereClause;
        try (PreparedStatement psAvg = koneksi.prepareStatement(sql)) {
            for (int idx = 0; idx < params.length; idx++) {
                psAvg.setString(idx + 1, params[idx]);
            }
            try (ResultSet rsAvg = psAvg.executeQuery()) {
                if (rsAvg.next()) {
                    int cnt34 = rsAvg.getInt("cnt34");
                    int avg34 = rsAvg.getInt("avg34");
                    if (!found[0] && cnt34 >= 2 && avg34 >= 30) {
                        rec.sec34 = avg34;
                        rec.info34 = labelLevel + " (" + cnt34 + " data)";
                        found[0] = true;
                    }
                    int cnt45 = rsAvg.getInt("cnt45");
                    int avg45 = rsAvg.getInt("avg45");
                    if (!found[1] && cnt45 >= 2 && avg45 >= 30) {
                        rec.sec45 = avg45;
                        rec.info45 = labelLevel + " (" + cnt45 + " data)";
                        found[1] = true;
                    }
                    int cnt56 = rsAvg.getInt("cnt56");
                    int avg56 = rsAvg.getInt("avg56");
                    if (!found[2] && cnt56 >= 2 && avg56 >= 30) {
                        rec.sec56 = avg56;
                        rec.info56 = labelLevel + " (" + cnt56 + " data)";
                        found[2] = true;
                    }
                    int cnt67 = rsAvg.getInt("cnt67");
                    int avg67 = rsAvg.getInt("avg67");
                    if (!found[3] && cnt67 >= 2 && avg67 >= 30) {
                        rec.sec67 = avg67;
                        rec.info67 = labelLevel + " (" + cnt67 + " data)";
                        found[3] = true;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi hitungRataRata (" + labelLevel + "): " + e);
        }
    }

    private DurasiRekomendasi hitungRataRataDurasiHarian(String tglReg, String kdPoli, String nmPoli) {
        DurasiRekomendasi rec = new DurasiRekomendasi();
        // Mulai dari preferensi user sebagai fallback terakhir
        rec.sec34 = getPrefInt(PREF_GAP_34_SEC, DEFAULT_GAP_34_SEC);
        rec.sec45 = getPrefInt(PREF_GAP_45_SEC, DEFAULT_GAP_45_SEC);
        rec.sec56 = getPrefInt(PREF_GAP_56_SEC, DEFAULT_GAP_56_SEC);
        rec.sec67 = getPrefInt(PREF_GAP_67_SEC, DEFAULT_GAP_67_SEC);

        if (tglReg == null || tglReg.trim().isEmpty()) {
            rec.ringkasanSumber = "Default User (tanggal layanan tidak ditemukan)";
            return rec;
        }
        String tgl = tglReg.trim();
        String poli = (kdPoli == null ? "" : kdPoli.trim());
        String namaPoli = (nmPoli == null || nmPoli.trim().isEmpty()) ? poli : nmPoli.trim();
        boolean[] found = new boolean[]{false, false, false, false};

        // Level 1: Poli yang sama pada tanggal yang sama
        if (!poli.isEmpty()) {
            isiRataRataDariLevel(rec, found,
                    "r.tgl_registrasi=? and r.kd_poli=?",
                    new String[]{tgl, poli}, "Poli tgl ini");
        }
        // Level 2: Semua poli pada tanggal yang sama
        isiRataRataDariLevel(rec, found,
                "r.tgl_registrasi=?",
                new String[]{tgl}, "RS tgl ini");
        // Level 3: Poli yang sama 7 hari terakhir
        if (!poli.isEmpty()) {
            isiRataRataDariLevel(rec, found,
                    "r.tgl_registrasi between date_sub(?, interval 7 day) and ? and r.kd_poli=?",
                    new String[]{tgl, tgl, poli}, "Poli 7 hr");
        }
        // Level 4: Semua poli 7 hari terakhir
        isiRataRataDariLevel(rec, found,
                "r.tgl_registrasi between date_sub(?, interval 7 day) and ?",
                new String[]{tgl, tgl}, "RS 7 hr");

        int jmlDariDb = (found[0] ? 1 : 0) + (found[1] ? 1 : 0) + (found[2] ? 1 : 0) + (found[3] ? 1 : 0);
        if (jmlDariDb == 0) {
            rec.ringkasanSumber = "Default User (belum ada sampel historis 7 hari terakhir)";
        } else if (rec.info34.startsWith("Poli tgl ini") && rec.info45.startsWith("Poli tgl ini")) {
            rec.ringkasanSumber = "Rata-rata Poli " + namaPoli + " tgl " + tgl;
        } else if (rec.info34.startsWith("RS tgl ini") || rec.info45.startsWith("RS tgl ini")) {
            rec.ringkasanSumber = "Rata-rata Layanan RS tgl " + tgl;
        } else {
            rec.ringkasanSumber = "Rata-rata Historis 7 Hari Terakhir (s.d. " + tgl + ")";
        }
        return rec;
    }

    private void setTaskDate(widget.Tanggal dtp, String dateStr) {
        if (dateStr != null && !dateStr.trim().isEmpty()) {
            try {
                Date d = dateFormat.parse(dateStr.trim());
                dtp.setDate(d);
            } catch (Exception e) {}
            dtp.setSelectedItem(dateStr.trim());
        }
    }

    private void loadStatusTaskKirimManual(String noRawat, String noBooking) {
        String nr = (noRawat != null && !noRawat.trim().isEmpty() ? noRawat.trim() : noBooking.trim());
        if (nr.isEmpty()) return;

        // Ambil data task yang sudah tersimpan di database lokal
        String t3Sent = ambilWaktuTaskTerkirim(nr, noBooking, "3");
        String t4Sent = ambilWaktuTaskTerkirim(nr, noBooking, "4");
        String t5Sent = ambilWaktuTaskTerkirim(nr, noBooking, "5");
        String t6Sent = ambilWaktuTaskTerkirim(nr, noBooking, "6");
        String t7Sent = ambilWaktuTaskTerkirim(nr, noBooking, "7");
        String t99Sent = ambilWaktuTaskTerkirim(nr, noBooking, "99");

        // Ambil data jam riil SIMRS (ERM) yang sudah dibedakan per tahapan
        ErmTaskData erm = ambilDataErmTask(nr);
        boolean hasResep = erm.hasResep;

        String effT3 = !t3Sent.isEmpty() ? t3Sent : erm.t3;
        String effT4 = !t4Sent.isEmpty() ? t4Sent : erm.t4;
        String effT5 = !t5Sent.isEmpty() ? t5Sent : erm.t5;
        String effT6 = !t6Sent.isEmpty() ? t6Sent : erm.t6;
        String effT7 = !t7Sent.isEmpty() ? t7Sent : erm.t7;

        long ms3 = parseEpochMillisOrNeg(effT3);
        long ms4 = parseEpochMillisOrNeg(effT4);
        long ms5 = parseEpochMillisOrNeg(effT5);
        long ms6 = parseEpochMillisOrNeg(effT6);
        long ms7 = parseEpochMillisOrNeg(effT7);

        boolean bentrok4 = (ms3 > 0 && ms4 > 0 && ms4 <= ms3);
        boolean bentrok5 = (ms4 > 0 && ms5 > 0 && ms5 <= ms4);
        boolean bentrok6 = (hasResep && ms5 > 0 && ms6 > 0 && ms6 <= ms5);
        boolean bentrok7 = (hasResep && ms6 > 0 && ms7 > 0 && ms7 <= ms6);

        // TASK 3
        if (!t3Sent.isEmpty()) {
            StatusTask3.setText("<html><span style='background:#d4edda;color:#155724;padding:1px 4px;border:1px solid #c3e6cb;'><b>✔ SUKSES</b></span> Terkirim: <b>" + t3Sent + "</b></html>");
            setTaskDate(Taskid3, t3Sent);
            checkbox2.setState(false);
        } else {
            StatusTask3.setText("<html><span style='background:#f8d7da;color:#721c24;padding:1px 4px;border:1px solid #f5c6cb;'><b>✖ GAGAL</b></span> "
                    + (!erm.t3.isEmpty() ? erm.t3Source + ": <b>" + extractTimePart(erm.t3) + "</b>" : "Belum Kirim") + "</html>");
            if (!erm.t3.isEmpty()) setTaskDate(Taskid3, erm.t3);
            checkbox2.setState(true);
        }

        // TASK 4
        if (!t4Sent.isEmpty()) {
            StatusTask4.setText("<html><span style='background:#d4edda;color:#155724;padding:1px 4px;border:1px solid #c3e6cb;'><b>✔ SUKSES</b></span> Terkirim: <b>" + t4Sent + "</b></html>");
            setTaskDate(Taskid4, t4Sent);
            checkbox3.setState(false);
        } else {
            StatusTask4.setText("<html><span style='background:#f8d7da;color:#721c24;padding:1px 4px;border:1px solid #f5c6cb;'><b>✖ GAGAL</b></span> "
                    + (!erm.t4.isEmpty() ? erm.t4Source + ": <b>" + extractTimePart(erm.t4) + "</b>" + (bentrok4 ? " <font color='red'><b>(⚠ &le; T3)</b></font>" : "") : "Belum SOAP") + "</html>");
            if (!erm.t4.isEmpty()) setTaskDate(Taskid4, erm.t4);
            checkbox3.setState(true);
        }

        // TASK 5
        if (!t5Sent.isEmpty()) {
            StatusTask5.setText("<html><span style='background:#d4edda;color:#155724;padding:1px 4px;border:1px solid #c3e6cb;'><b>✔ SUKSES</b></span> Terkirim: <b>" + t5Sent + "</b></html>");
            setTaskDate(Taskid5, t5Sent);
            checkbox4.setState(false);
        } else {
            StatusTask5.setText("<html><span style='background:#f8d7da;color:#721c24;padding:1px 4px;border:1px solid #f5c6cb;'><b>✖ GAGAL</b></span> "
                    + (!erm.t5.isEmpty() ? erm.t5Source + ": <b>" + extractTimePart(erm.t5) + "</b>" + (bentrok5 ? " <font color='red'><b>(⚠ &le; T4)</b></font>" : "") : "Belum SOAP") + "</html>");
            if (!erm.t5.isEmpty()) setTaskDate(Taskid5, erm.t5);
            checkbox4.setState(true);
        }

        // TASK 6
        if (!t6Sent.isEmpty()) {
            StatusTask6.setText("<html><span style='background:#d4edda;color:#155724;padding:1px 4px;border:1px solid #c3e6cb;'><b>✔ SUKSES</b></span> Terkirim: <b>" + t6Sent + "</b></html>");
            setTaskDate(Taskid6, t6Sent);
            checkbox5.setState(false);
        } else {
            StatusTask6.setText("<html><span style='background:#f8d7da;color:#721c24;padding:1px 4px;border:1px solid #f5c6cb;'><b>✖ GAGAL</b></span> "
                    + (hasResep ? (!erm.t6.isEmpty() ? erm.t6Source + ": <b>" + extractTimePart(erm.t6) + "</b>" + (bentrok6 ? " <font color='red'><b>(⚠ &le; T5)</b></font>" : "") : "Belum Validasi") : "Tanpa Resep") + "</html>");
            if (!erm.t6.isEmpty()) setTaskDate(Taskid6, erm.t6);
            checkbox5.setState(hasResep);
        }

        // TASK 7
        if (!t7Sent.isEmpty()) {
            StatusTask7.setText("<html><span style='background:#d4edda;color:#155724;padding:1px 4px;border:1px solid #c3e6cb;'><b>✔ SUKSES</b></span> Terkirim: <b>" + t7Sent + "</b></html>");
            setTaskDate(Taskid7, t7Sent);
            checkbox6.setState(false);
        } else {
            StatusTask7.setText("<html><span style='background:#f8d7da;color:#721c24;padding:1px 4px;border:1px solid #f5c6cb;'><b>✖ GAGAL</b></span> "
                    + (!erm.t7.isEmpty() ? erm.t7Source + ": <b>" + extractTimePart(erm.t7) + "</b>" + (bentrok7 ? " <font color='red'><b>(⚠ &le; T6)</b></font>" : "") : (hasResep ? "Belum Diserahkan" : "-")) + "</html>");
            if (!erm.t7.isEmpty()) setTaskDate(Taskid7, erm.t7);
            checkbox6.setState(hasResep);
        }

        // TASK 99
        if (!t99Sent.isEmpty()) {
            StatusTask99.setText("<html><span style='background:#fff3cd;color:#856404;padding:1px 4px;border:1px solid #ffeeba;'><b>BATAL</b></span> Terkirim: <b>" + t99Sent + "</b></html>");
            setTaskDate(Taskid99, t99Sent);
        } else {
            StatusTask99.setText("<html><span style='color:#666666;'>Tidak Dibatalkan</span></html>");
        }

        // Ringkasan Status Antrol
        int jmlSent = (t3Sent.isEmpty() ? 0 : 1) + (t4Sent.isEmpty() ? 0 : 1) + (t5Sent.isEmpty() ? 0 : 1) + (t6Sent.isEmpty() ? 0 : 1) + (t7Sent.isEmpty() ? 0 : 1);
        int targetTask = hasResep ? 5 : 3;
        String gagal = "";
        if (t3Sent.isEmpty()) gagal += "T3, ";
        if (t4Sent.isEmpty()) gagal += "T4, ";
        if (t5Sent.isEmpty()) gagal += "T5, ";
        if (t6Sent.isEmpty() && hasResep) gagal += "T6, ";
        if (t7Sent.isEmpty() && hasResep) gagal += "T7, ";
        if (gagal.endsWith(", ")) gagal = gagal.substring(0, gagal.length() - 2);

        String detailBentrok = "";
        if (bentrok4) detailBentrok += "T4&le;T3 ";
        if (bentrok5) detailBentrok += "T5&le;T4 ";
        if (bentrok6) detailBentrok += "T6&le;T5 ";
        if (bentrok7) detailBentrok += "T7&le;T6 ";
        detailBentrok = detailBentrok.trim();

        if (jmlSent >= targetTask) {
            LblStatusAntrol.setText("<html><b>Status:</b> <font color='green'><b>LENGKAP (" + jmlSent + " Task)</b></font><br><font color='#333333'>Semua task valid & terkirim ke BPJS.</font></html>");
        } else if (!detailBentrok.isEmpty()) {
            LblStatusAntrol.setText("<html><b>Status:</b> <span style='background:#f8d7da;color:#721c24;padding:1px 4px;'><b>BOCOR (BENTROK JAM)</b></span><br><font color='red'><b>Bentrok: " + detailBentrok + "</b></font><br><font color='#0056b3'>Klik <b>Sesuaikan Jam</b> untuk perbaiki.</font></html>");
        } else {
            LblStatusAntrol.setText("<html><b>Status:</b> <span style='background:#fff3cd;color:#856404;padding:1px 4px;'><b>BOCOR (" + jmlSent + "/" + targetTask + " Task)</b></span><br><font color='red'>Gagal: " + (gagal.isEmpty() ? "-" : gagal) + "</font><br><font color='#555555'>Cek jam ERM atau klik <b>Sesuaikan Jam</b>.</font></html>");
        }
    }

    private boolean autoSetWaktuBerjenjang() {
        try {
            String nr = (cariNoRawat == null ? "" : cariNoRawat.trim());
            String kb = NoRawatKirim.getText().trim();

            // Ambil task yang sudah sukses terkirim ke BPJS (tidak boleh diubah)
            String t3Sent = ambilWaktuTaskTerkirim(nr, kb, "3");
            String t4Sent = ambilWaktuTaskTerkirim(nr, kb, "4");
            String t5Sent = ambilWaktuTaskTerkirim(nr, kb, "5");
            String t6Sent = ambilWaktuTaskTerkirim(nr, kb, "6");
            String t7Sent = ambilWaktuTaskTerkirim(nr, kb, "7");

            ErmTaskData erm = ambilDataErmTask(nr);
            boolean adaResep = erm.hasResep;

            // Tentukan tanggal referensi untuk hitung rata-rata harian/poli
            String tglRef = erm.tglReg;
            if (tglRef.isEmpty() && Taskid3.getSelectedItem() != null) {
                String s = Taskid3.getSelectedItem().toString().trim();
                if (s.length() >= 10) tglRef = s.substring(0, 10);
            }
            if (tglRef.isEmpty() && tbJnsPerawatan.getSelectedRow() != -1 && tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 2) != null) {
                tglRef = tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(), 2).toString().trim();
            }

            DurasiRekomendasi rec = hitungRataRataDurasiHarian(tglRef, erm.kdPoli, erm.nmPoli);

            // Siapkan dialog pengaturan yang bisa diubah langsung oleh user
            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gc = new GridBagConstraints();
            gc.insets = new Insets(4, 5, 4, 5);
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.anchor = GridBagConstraints.WEST;

            String infoPoli = erm.nmPoli.isEmpty() ? "-" : erm.nmPoli;
            JLabel lblHeader = new JLabel("<html><div style='background:#eef6ff;border:1px solid #b8daff;padding:6px 8px;'>"
                    + "<b>Pasien:</b> " + (nr.isEmpty() ? kb : nr) + " &nbsp;|&nbsp; <b>Poli:</b> " + infoPoli + " &nbsp;|&nbsp; <b>Tgl:</b> " + (tglRef.isEmpty() ? "-" : tglRef) + "<br>"
                    + "<b>Rekomendasi otomatis:</b> <font color='#004085'>" + rec.ringkasanSumber + "</font>"
                    + "</div></html>");
            gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 6;
            panel.add(lblHeader, gc);

            JCheckBox chkErmFirst = new JCheckBox("Prioritaskan jam riil ERM yang valid (hanya geser task kosong / bentrok)",
                    getPrefBool(PREF_ERM_FIRST, true));
            chkErmFirst.setFont(new Font("Tahoma", Font.BOLD, 11));
            gc.gridy = 1;
            panel.add(chkErmFirst, gc);

            JSpinner spMin34 = new JSpinner(new SpinnerNumberModel(Math.min(180, Math.max(0, rec.sec34 / 60)), 0, 180, 1));
            JSpinner spSec34 = new JSpinner(new SpinnerNumberModel(Math.min(59, Math.max(0, rec.sec34 % 60)), 0, 59, 1));
            JSpinner spMin45 = new JSpinner(new SpinnerNumberModel(Math.min(120, Math.max(0, rec.sec45 / 60)), 0, 120, 1));
            JSpinner spSec45 = new JSpinner(new SpinnerNumberModel(Math.min(59, Math.max(0, rec.sec45 % 60)), 0, 59, 1));
            JSpinner spMin56 = new JSpinner(new SpinnerNumberModel(Math.min(60, Math.max(0, rec.sec56 / 60)), 0, 60, 1));
            JSpinner spSec56 = new JSpinner(new SpinnerNumberModel(Math.min(59, Math.max(0, rec.sec56 % 60)), 0, 59, 1));
            JSpinner spMin67 = new JSpinner(new SpinnerNumberModel(Math.min(180, Math.max(0, rec.sec67 / 60)), 0, 180, 1));
            JSpinner spSec67 = new JSpinner(new SpinnerNumberModel(Math.min(59, Math.max(0, rec.sec67 % 60)), 0, 59, 1));

            Dimension spSize = new Dimension(55, 24);
            JSpinner[] allSpinners = {spMin34, spSec34, spMin45, spSec45, spMin56, spSec56, spMin67, spSec67};
            for (JSpinner sp : allSpinners) {
                sp.setPreferredSize(spSize);
            }

            JLabel lblInfo34 = new JLabel(rec.info34);
            JLabel lblInfo45 = new JLabel(rec.info45);
            JLabel lblInfo56 = new JLabel(adaResep ? rec.info56 : "Tanpa Resep");
            JLabel lblInfo67 = new JLabel(adaResep ? rec.info67 : "Tanpa Resep");
            Font infoFont = new Font("Tahoma", Font.ITALIC, 11);
            Color infoColor = new Color(90, 90, 90);
            for (JLabel l : new JLabel[]{lblInfo34, lblInfo45, lblInfo56, lblInfo67}) {
                l.setFont(infoFont);
                l.setForeground(infoColor);
            }

            if (!adaResep) {
                spMin56.setEnabled(false); spSec56.setEnabled(false);
                spMin67.setEnabled(false); spSec67.setEnabled(false);
            }

            String[] rowLabels = {
                "Task 3 → Task 4 (Tunggu Poli) :",
                "Task 4 → Task 5 (Layanan Poli) :",
                "Task 5 → Task 6 (Ke Farmasi) :",
                "Task 6 → Task 7 (Layanan Farmasi) :"
            };
            JSpinner[] minSpinners = {spMin34, spMin45, spMin56, spMin67};
            JSpinner[] secSpinners = {spSec34, spSec45, spSec56, spSec67};
            JLabel[] infoLabels = {lblInfo34, lblInfo45, lblInfo56, lblInfo67};

            gc.gridwidth = 1;
            for (int r = 0; r < 4; r++) {
                gc.gridy = r + 2;
                gc.gridx = 0; panel.add(new JLabel(rowLabels[r]), gc);
                gc.gridx = 1; panel.add(minSpinners[r], gc);
                gc.gridx = 2; panel.add(new JLabel("mnt"), gc);
                gc.gridx = 3; panel.add(secSpinners[r], gc);
                gc.gridx = 4; panel.add(new JLabel("dtk"), gc);
                gc.gridx = 5; panel.add(infoLabels[r], gc);
            }

            JPanel quickBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            JButton btnMuatRataRata = new JButton("Muat Rata-rata Hari/Poli");
            btnMuatRataRata.addActionListener(e -> {
                spMin34.setValue(Math.min(180, Math.max(0, rec.sec34 / 60))); spSec34.setValue(Math.min(59, Math.max(0, rec.sec34 % 60)));
                spMin45.setValue(Math.min(120, Math.max(0, rec.sec45 / 60))); spSec45.setValue(Math.min(59, Math.max(0, rec.sec45 % 60)));
                spMin56.setValue(Math.min(60, Math.max(0, rec.sec56 / 60))); spSec56.setValue(Math.min(59, Math.max(0, rec.sec56 % 60)));
                spMin67.setValue(Math.min(180, Math.max(0, rec.sec67 / 60))); spSec67.setValue(Math.min(59, Math.max(0, rec.sec67 % 60)));
            });
            JButton btnMuatDefaultUser = new JButton("Muat Default User");
            btnMuatDefaultUser.addActionListener(e -> {
                int u34 = getPrefInt(PREF_GAP_34_SEC, DEFAULT_GAP_34_SEC);
                int u45 = getPrefInt(PREF_GAP_45_SEC, DEFAULT_GAP_45_SEC);
                int u56 = getPrefInt(PREF_GAP_56_SEC, DEFAULT_GAP_56_SEC);
                int u67 = getPrefInt(PREF_GAP_67_SEC, DEFAULT_GAP_67_SEC);
                spMin34.setValue(Math.min(180, Math.max(0, u34 / 60))); spSec34.setValue(Math.min(59, Math.max(0, u34 % 60)));
                spMin45.setValue(Math.min(120, Math.max(0, u45 / 60))); spSec45.setValue(Math.min(59, Math.max(0, u45 % 60)));
                spMin56.setValue(Math.min(60, Math.max(0, u56 / 60))); spSec56.setValue(Math.min(59, Math.max(0, u56 % 60)));
                spMin67.setValue(Math.min(180, Math.max(0, u67 / 60))); spSec67.setValue(Math.min(59, Math.max(0, u67 % 60)));
            });
            quickBtnPanel.add(btnMuatRataRata);
            quickBtnPanel.add(btnMuatDefaultUser);
            gc.gridx = 0; gc.gridy = 6; gc.gridwidth = 6;
            panel.add(quickBtnPanel, gc);

            JCheckBox chkSimpanDefault = new JCheckBox("Simpan jeda di atas sebagai default user", false);
            gc.gridy = 7;
            panel.add(chkSimpanDefault, gc);

            panel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            Object[] opsiTombol = {"Terapkan", "Batal"};
            int pilih = JOptionPane.showOptionDialog(
                    WindowGantiDokterParamedis,
                    panel,
                    "Pengaturan Penyesuaian Waktu Task Antrol",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opsiTombol,
                    opsiTombol[0]);

            if (pilih != 0) {
                return false;
            }

            // Pastikan input ketikan manual di spinner ikut tersimpan
            for (JSpinner sp : allSpinners) {
                try { sp.commitEdit(); } catch (Exception ignored) {}
            }

            boolean ermFirst = chkErmFirst.isSelected();
            int gap34Sec = Math.max(10, ((Number) spMin34.getValue()).intValue() * 60 + ((Number) spSec34.getValue()).intValue());
            int gap45Sec = Math.max(10, ((Number) spMin45.getValue()).intValue() * 60 + ((Number) spSec45.getValue()).intValue());
            int gap56Sec = Math.max(10, ((Number) spMin56.getValue()).intValue() * 60 + ((Number) spSec56.getValue()).intValue());
            int gap67Sec = Math.max(10, ((Number) spMin67.getValue()).intValue() * 60 + ((Number) spSec67.getValue()).intValue());

            try {
                Preferences prefs = getAntrolPrefs();
                if (prefs != null) {
                    prefs.putBoolean(PREF_ERM_FIRST, ermFirst);
                    if (chkSimpanDefault.isSelected()) {
                        prefs.putInt(PREF_GAP_34_SEC, gap34Sec);
                        prefs.putInt(PREF_GAP_45_SEC, gap45Sec);
                        prefs.putInt(PREF_GAP_56_SEC, gap56Sec);
                        prefs.putInt(PREF_GAP_67_SEC, gap67Sec);
                    }
                }
            } catch (Exception ignored) {}

            // Siapkan array indeks 0..4 untuk Task 3..7
            long[] fixedMs = new long[]{
                parseEpochMillisOrNeg(t3Sent),
                parseEpochMillisOrNeg(t4Sent),
                parseEpochMillisOrNeg(t5Sent),
                adaResep ? parseEpochMillisOrNeg(t6Sent) : -1L,
                adaResep ? parseEpochMillisOrNeg(t7Sent) : -1L
            };
            long[] ermMs = new long[]{
                parseEpochMillisOrNeg(erm.t3),
                parseEpochMillisOrNeg(erm.t4),
                parseEpochMillisOrNeg(erm.t5),
                adaResep ? parseEpochMillisOrNeg(erm.t6) : -1L,
                adaResep ? parseEpochMillisOrNeg(erm.t7) : -1L
            };
            long[] gapsMs = new long[]{
                gap34Sec * 1000L,
                gap45Sec * 1000L,
                gap56Sec * 1000L,
                gap67Sec * 1000L
            };
            widget.Tanggal[] fields = new widget.Tanggal[]{Taskid3, Taskid4, Taskid5, Taskid6, Taskid7};
            java.awt.Checkbox[] checks = new java.awt.Checkbox[]{checkbox2, checkbox3, checkbox4, checkbox5, checkbox6};

            int maxIdx = adaResep ? 4 : 2;
            long[] resultMs = new long[5];
            int jmlErmDipertahankan = 0;
            int jmlDisesuaikan = 0;
            int jmlSiapKirim = 0;

            // Task 3 (indeks 0)
            if (fixedMs[0] > 0) {
                resultMs[0] = fixedMs[0];
                checks[0].setState(false);
            } else {
                long candT3 = (Taskid3.getSelectedItem() != null) ? parseEpochMillisOrNeg(Taskid3.getSelectedItem().toString()) : -1L;
                if (candT3 <= 0) candT3 = ermMs[0];
                if (candT3 <= 0) candT3 = System.currentTimeMillis();

                // Pastikan T3 tidak lebih besar/sama dari task setelahnya yang sudah terlanjur sukses di BPJS
                int firstFixedAfter = -1;
                for (int k = 1; k <= maxIdx; k++) {
                    if (fixedMs[k] > 0) {
                        firstFixedAfter = k;
                        break;
                    }
                }
                boolean ditarikMundur = false;
                if (firstFixedAfter > 0 && candT3 >= fixedMs[firstFixedAfter] - firstFixedAfter * 1000L) {
                    long totalBack = 0L;
                    for (int k = 0; k < firstFixedAfter; k++) totalBack += gapsMs[k];
                    candT3 = fixedMs[firstFixedAfter] - totalBack;
                    ditarikMundur = true;
                }

                resultMs[0] = candT3;
                setTaskDate(fields[0], formatEpochMillis(candT3));
                checks[0].setState(true);
                jmlSiapKirim++;
                if (!ditarikMundur && ermMs[0] > 0 && candT3 == ermMs[0]) {
                    jmlErmDipertahankan++;
                } else {
                    jmlDisesuaikan++;
                }
            }

            // Task 4 s.d. Task 7 (indeks 1..maxIdx)
            for (int idx = 1; idx <= maxIdx; idx++) {
                if (fixedMs[idx] > 0) {
                    resultMs[idx] = fixedMs[idx];
                    checks[idx].setState(false);
                    continue;
                }

                long prevMs = resultMs[idx - 1];
                int nextFixedIdx = -1;
                long nextFixedMs = -1L;
                for (int k = idx + 1; k <= maxIdx; k++) {
                    if (fixedMs[k] > 0) {
                        nextFixedIdx = k;
                        nextFixedMs = fixedMs[k];
                        break;
                    }
                }
                long upperLimit = (nextFixedMs > 0) ? (nextFixedMs - (nextFixedIdx - idx) * 1000L) : Long.MAX_VALUE;

                long chosenMs;
                if (ermFirst && ermMs[idx] > prevMs && ermMs[idx] <= upperLimit) {
                    chosenMs = ermMs[idx];
                    jmlErmDipertahankan++;
                } else {
                    long desired = prevMs + gapsMs[idx - 1];
                    if (nextFixedMs > 0 && desired > upperLimit) {
                        long available = nextFixedMs - prevMs;
                        int intervals = nextFixedIdx - idx + 1;
                        long step = Math.max(1000L, available / intervals);
                        desired = prevMs + step;
                    }
                    chosenMs = desired;
                    jmlDisesuaikan++;
                }

                resultMs[idx] = chosenMs;
                setTaskDate(fields[idx], formatEpochMillis(chosenMs));
                checks[idx].setState(true);
                jmlSiapKirim++;
            }

            if (!adaResep) {
                checkbox5.setState(false);
                checkbox6.setState(false);
            }

            String modeTxt = ermFirst ? "ERM-First" : "Berjenjang";
            LblStatusAntrol.setText("<html><b>Status:</b> <font color='green'><b>JAM DISESUAIKAN (" + modeTxt + ")</b></font><br>"
                    + "<font color='#28a745'>ERM Valid: " + jmlErmDipertahankan + " | Disesuaikan: " + jmlDisesuaikan + " | Kirim: " + jmlSiapKirim + "</font><br>"
                    + "<font color='#0056b3'>Silakan cek jam lalu klik <b>Kirim ke BPJS</b>.</font></html>");

            StringBuilder ringkasan = new StringBuilder();
            ringkasan.append("Penyesuaian waktu selesai (Mode: ").append(modeTxt).append(").\n");
            ringkasan.append("- Task dipertahankan dari jam ERM riil: ").append(jmlErmDipertahankan).append("\n");
            ringkasan.append("- Task disesuaikan jedanya: ").append(jmlDisesuaikan).append("\n");
            ringkasan.append("- Total task gagal siap dikirim: ").append(jmlSiapKirim).append("\n\n");
            ringkasan.append("Jeda yang dipakai:\n");
            ringkasan.append("• T3 → T4 : ").append(formatDurasiSingkat(gap34Sec)).append("\n");
            ringkasan.append("• T4 → T5 : ").append(formatDurasiSingkat(gap45Sec)).append("\n");
            if (adaResep) {
                ringkasan.append("• T5 → T6 : ").append(formatDurasiSingkat(gap56Sec)).append("\n");
                ringkasan.append("• T6 → T7 : ").append(formatDurasiSingkat(gap67Sec)).append("\n");
            }
            ringkasan.append("\nTask yang sudah sukses di BPJS tidak diubah.\nSilakan periksa centang lalu klik Kirim ke BPJS.");

            JOptionPane.showMessageDialog(WindowGantiDokterParamedis, ringkasan.toString(),
                    "Penyesuaian Waktu Selesai", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (Exception e) {
            System.out.println("Error Auto Set Waktu: " + e);
            JOptionPane.showMessageDialog(WindowGantiDokterParamedis, "Gagal menyesuaikan waktu: " + e.getMessage());
            return false;
        }
    }

    private void cekLiveBPJS() {
        if (NoRawatKirim.getText().trim().equals("")) {
            JOptionPane.showMessageDialog(null, "No. Booking kosong!");
            return;
        }
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
            utc = String.valueOf(api.GetUTCdatetimeAsString());
            headers.add("x-timestamp", utc);
            headers.add("x-signature", api.getHmac(utc));
            headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
            requestJson = "{\"kodebooking\": \"" + NoRawatKirim.getText().trim() + "\"}";
            requestEntity = new HttpEntity(requestJson, headers);
            URL = link + "/antrean/getlisttask";
            root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
            nameNode = root.path("metadata");
            if (nameNode.path("code").asText().equals("200")) {
                JsonNode responseNode = mapper.readTree(api.Decrypt(root.path("response").asText(), utc));
                int syncCount = 0;
                if (responseNode.isArray()) {
                    for (JsonNode item : responseNode) {
                        String tid = item.path("taskid").asText();
                        String twakturs = item.path("wakturs").asText();
                        if (Sequel.cariInteger("select count(*) from referensi_mobilejkn_bpjs_taskid where no_rawat=? and taskid=?", cariNoRawat, tid) == 0) {
                            Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{cariNoRawat, tid, twakturs});
                            syncCount++;
                        }
                    }
                }
                loadStatusTaskKirimManual(cariNoRawat, NoRawatKirim.getText().trim());
                JOptionPane.showMessageDialog(null, "Berhasil terhubung ke server BPJS!\nData task live telah disinkronkan (" + syncCount + " task baru tercatat).");
            } else {
                JOptionPane.showMessageDialog(null, "Respon BPJS (" + nameNode.path("code").asText() + "): " + nameNode.path("message").asText());
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi Cek Live BPJS: " + ex);
            JOptionPane.showMessageDialog(null, "Gagal menghubungi BPJS: " + ex.getMessage());
        }
        this.setCursor(Cursor.getDefaultCursor());
    }
    
    private void emptTeks(){
        SEPTerbit.setText("");
        TotBelum.setText("");
        TotSelesai.setText("");
        JknBelum.setText("");
        JknSelesai.setText("");
        MJknBelum.setText("");
        MJknSelesai.setText("");
        NonJKNBelum.setText("");
        NonJKNSelesai.setText("");
        JknCapaian.setText("");
        MJknCapaian.setText("");
        sep = 0;
        tot_belum = 0;
        tot_selesai = 0;
        jkn_belum = 0;
        jkn_selesai = 0;
        mjkn_belum = 0;
        mjkn_selesai = 0;
        umum_belum = 0;
        umum_selesai = 0;
        jkn_capaian = 0;
        mjkn_capaian = 0;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private widget.Button BtnAll;
    private widget.Button BtnCari;
    private widget.Button BtnCloseIn4;
    private widget.Button BtnKeluar1;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan4;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.PanelBiasa FormInput;
    private widget.TextBox JamResep;
    private widget.TextBox JamSoapie;
    private widget.Label JknBelum;
    private widget.Label JknCapaian;
    private widget.Label JknSelesai;
    private widget.Label LCount;
    private widget.Label MJknBelum;
    private widget.Label MJknCapaian;
    private widget.Label MJknSelesai;
    private javax.swing.JMenuItem MnCekKodeBooking;
    private javax.swing.JMenuItem MnExportExcel;
    private javax.swing.JMenuItem MnHapusPilihan;
    private javax.swing.JMenuItem MnKirimManual;
    private javax.swing.JMenuItem MnKirimOtomatisAntrol;
    private javax.swing.JMenuItem MnPilihSemua;
    private widget.TextBox NoRawatKirim;
    private widget.Label NonJKNBelum;
    private widget.Label NonJKNSelesai;
    private widget.TextBox Norawat;
    private widget.Label SEPTerbit;
    private widget.ScrollPane Scroll;
    private widget.TextBox Status;
    private widget.TextBox StatusReg;
    private widget.TextBox TCari;
    private widget.Tanggal Taskid3;
    private widget.Tanggal Taskid4;
    private widget.Tanggal Taskid5;
    private widget.Tanggal Taskid6;
    private widget.Tanggal Taskid7;
    private widget.Tanggal Taskid99;
    private widget.Label TotBelum;
    private widget.Label TotSelesai;
    private javax.swing.JDialog WindowGantiDokterParamedis;
    private java.awt.Checkbox checkbox1;
    private java.awt.Checkbox checkbox2;
    private java.awt.Checkbox checkbox3;
    private java.awt.Checkbox checkbox4;
    private java.awt.Checkbox checkbox5;
    private java.awt.Checkbox checkbox6;
    private widget.InternalFrame internalFrame1;
    private widget.InternalFrame internalFrame5;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel13;
    private widget.Label jLabel14;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel19;
    private widget.Label jLabel20;
    private widget.Label jLabel21;
    private widget.Label jLabel22;
    private widget.Label jLabel23;
    private widget.Label jLabel24;
    private widget.Label jLabel25;
    private widget.Label jLabel26;
    private widget.Label jLabel27;
    private widget.Label jLabel28;
    private widget.Label jLabel29;
    private widget.Label jLabel30;
    private widget.Label jLabel31;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbJnsPerawatan;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        String cari = TCari.getText().trim().toLowerCase();

        // ── PRELOAD BATCH: ambil semua data task & no_rawat sekaligus ──────────
        // 1 query: mapping nobooking -> no_rawat lokal
        HashMap<String,String> mapNoRawat = new HashMap<>();
        // 1 query: set no_rawat yang punya SOAP
        HashSet<String> setSOAP = new HashSet<>();
        // 1 query: set no_rawat yang punya resep ralan
        HashSet<String> setResep = new HashSet<>();
        // 1 query: set key "no_rawat|taskid" yang sudah terkirim
        HashSet<String> setTaskOk = new HashSet<>();
        try {
            String tgl1 = Valid.SetTgl(DTPCari1.getSelectedItem()+"");
            String tgl2 = Valid.SetTgl(DTPCari2.getSelectedItem()+"");

            // mapping nobooking -> no_rawat
            ResultSet rsBatch = koneksi.prepareStatement(
                "select nobooking, no_rawat from referensi_mobilejkn_bpjs").executeQuery();
            while (rsBatch.next()) {
                mapNoRawat.put(rsBatch.getString("nobooking"), rsBatch.getString("no_rawat"));
            }
            rsBatch.close();

            // no_rawat yang punya SOAP dalam rentang tanggal
            rsBatch = koneksi.prepareStatement(
                "select distinct no_rawat from pemeriksaan_ralan "
                + "where tgl_perawatan between '" + tgl1 + "' and '" + tgl2 + "'").executeQuery();
            while (rsBatch.next()) {
                setSOAP.add(rsBatch.getString("no_rawat"));
            }
            rsBatch.close();

            // no_rawat yang punya resep ralan dalam rentang tanggal
            rsBatch = koneksi.prepareStatement(
                "select distinct no_rawat from resep_obat "
                + "where status='ralan' and tgl_perawatan between '" + tgl1 + "' and '" + tgl2 + "'").executeQuery();
            while (rsBatch.next()) {
                setResep.add(rsBatch.getString("no_rawat"));
            }
            rsBatch.close();

            // semua task yang sudah terkirim: key = no_rawat + "|" + taskid
            rsBatch = koneksi.prepareStatement(
                "select no_rawat, taskid from referensi_mobilejkn_bpjs_taskid").executeQuery();
            while (rsBatch.next()) {
                setTaskOk.add(rsBatch.getString("no_rawat") + "|" + rsBatch.getString("taskid"));
            }
            rsBatch.close();
        } catch (Exception eBatch) {
            System.out.println("Preload batch status task: " + eBatch);
        }
        // ──────────────────────────────────────────────────────────────────────

        try{
            ps=koneksi.prepareStatement(
                   "SELECT reg_periksa.tgl_registrasi FROM reg_periksa WHERE reg_periksa.tgl_registrasi BETWEEN ? AND ? group by reg_periksa.tgl_registrasi");
            try {
                ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                rs=ps.executeQuery();
                while(rs.next()){
                    try {
                        headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.add("x-cons-id",koneksiDB.CONSIDAPIMOBILEJKN());
                        utc=String.valueOf(api.GetUTCdatetimeAsString());
                        headers.add("x-timestamp",utc);
                        headers.add("x-signature",api.getHmac(utc));
                        headers.add("user_key",koneksiDB.USERKEYAPIMOBILEJKN());
                        requestEntity = new HttpEntity(headers);
                        URL = link+"/antrean/pendaftaran/tanggal/"+rs.getString("tgl_registrasi");	
                        System.out.println("URL : "+URL);
                        root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.GET, requestEntity, String.class).getBody());
                        nameNode = root.path("metadata");
                        if(nameNode.path("code").asText().equals("200")){
                            response = mapper.readTree(api.Decrypt(root.path("response").asText(),utc));
                            if(response.isArray()){
                                for(JsonNode list:response){
                                    String kodebooking = list.path("kodebooking").asText();
                                    String tanggal = list.path("tanggal").asText();
                                    String kodepoli = list.path("kodepoli").asText();
                                    String kodedokter = list.path("kodedokter").asText();
                                    String jampraktek = list.path("jampraktek").asText();
                                    String nik = list.path("nik").asText();
                                    String nokapst = list.path("nokapst").asText();
                                    String nohp = list.path("nohp").asText();
                                    String norekammedis = list.path("norekammedis").asText();
                                    String jeniskunjungan = list.path("jeniskunjungan").asText();
                                    String nomorreferensi = list.path("nomorreferensi").asText();
                                    String sumberdata = list.path("sumberdata").asText();
                                    String ispeserta = list.path("ispeserta").asText().equals("true") ? "Ya" : "Tidak";
                                    String noantrean = list.path("noantrean").asText();
                                    String estimasidilayani = list.path("estimasidilayani").asText();
                                    String createdtime = list.path("createdtime").asText();
                                    String status = list.path("status").asText();

                                     // Hitung status task antrol per pasien dari Map (tanpa query DB)
                                        String noRawatLokal = mapNoRawat.get(kodebooking);
                                        if (noRawatLokal == null) noRawatLokal = "";
                                        String nrCari = noRawatLokal.isEmpty() ? kodebooking : noRawatLokal;

                                        boolean adaSOAP = setSOAP.contains(nrCari);
                                        boolean adaResepRow = setResep.contains(nrCari);

                                        boolean t3ok = setTaskOk.contains(nrCari + "|3") || setTaskOk.contains(kodebooking + "|3");
                                        boolean t4ok = setTaskOk.contains(nrCari + "|4") || setTaskOk.contains(kodebooking + "|4");
                                        boolean t5ok = setTaskOk.contains(nrCari + "|5") || setTaskOk.contains(kodebooking + "|5");
                                        boolean t6ok = setTaskOk.contains(nrCari + "|6") || setTaskOk.contains(kodebooking + "|6");
                                        boolean t7ok = setTaskOk.contains(nrCari + "|7") || setTaskOk.contains(kodebooking + "|7");

                                        String statusTaskAntrol;
                                        if (!adaSOAP) {
                                            statusTaskAntrol = "TANPA SOAP - Belum Periksa";
                                        } else {
                                            String gagalTask = "";
                                            if (!t3ok) gagalTask += "T3 ";
                                            if (!t4ok) gagalTask += "T4 ";
                                            if (!t5ok) gagalTask += "T5 ";
                                            if (adaResepRow && !t6ok) gagalTask += "T6 ";
                                            if (adaResepRow && !t7ok) gagalTask += "T7 ";
                                            gagalTask = gagalTask.trim();
                                            if (gagalTask.isEmpty()) {
                                                int jmlTask = 3 + (adaResepRow ? 2 : 0);
                                                statusTaskAntrol = "LENGKAP (" + jmlTask + " Task OK)";
                                            } else {
                                                statusTaskAntrol = "BOCOR - Gagal: " + gagalTask.replace(" ", ", ");
                                            }
                                        }

                                         if (cari.isEmpty() ||
                                            kodebooking.toLowerCase().contains(cari) ||
                                            tanggal.toLowerCase().contains(cari) ||
                                            kodepoli.toLowerCase().contains(cari) ||
                                            kodedokter.toLowerCase().contains(cari) ||
                                            jampraktek.toLowerCase().contains(cari) ||
                                            nik.toLowerCase().contains(cari) ||
                                            nokapst.toLowerCase().contains(cari) ||
                                            nohp.toLowerCase().contains(cari) ||
                                            norekammedis.toLowerCase().contains(cari) ||
                                            jeniskunjungan.toLowerCase().contains(cari) ||
                                            nomorreferensi.toLowerCase().contains(cari) ||
                                            sumberdata.toLowerCase().contains(cari) ||
                                            ispeserta.toLowerCase().contains(cari) ||
                                            noantrean.toLowerCase().contains(cari) ||
                                            estimasidilayani.toLowerCase().contains(cari) ||
                                            createdtime.toLowerCase().contains(cari) ||
                                            status.toLowerCase().contains(cari) ||
                                            statusTaskAntrol.toLowerCase().contains(cari)) {

                                            tabMode.addRow(new Object[]{
                                                Boolean.FALSE,
                                                kodebooking, tanggal, kodepoli, kodedokter, jampraktek,
                                                nik, nokapst, nohp, norekammedis, jeniskunjungan,
                                                nomorreferensi, sumberdata, ispeserta, noantrean,
                                                estimasidilayani, createdtime, status, statusTaskAntrol
                                            });
                                         }

                                    if (status.equals("Belum dilayani")) {
                                        tot_belum += 1;
                                    }
                                    if (status.equals("Selesai dilayani")) {
                                        tot_selesai += 1;
                                    }
                                    if (status.equals("Belum dilayani") && sumberdata.equals("Bridging Antrean") && ispeserta.equals("Ya")) {
                                        jkn_belum += 1;
                                    }
                                    if (status.equals("Selesai dilayani") && sumberdata.equals("Bridging Antrean") && ispeserta.equals("Ya")) {
                                        jkn_selesai += 1;
                                    }
                                    if (status.equals("Belum dilayani") && sumberdata.equals("Mobile JKN")) {
                                        mjkn_belum += 1;
                                    }
                                    if (status.equals("Selesai dilayani") && sumberdata.equals("Mobile JKN")) {
                                        mjkn_selesai += 1;
                                    }
                                    if (status.equals("Belum dilayani") && ispeserta.equals("Tidak")) {
                                        umum_belum += 1;
                                    }
                                    if (status.equals("Selesai dilayani") && ispeserta.equals("Tidak")) {
                                        umum_selesai += 1;
                                    }
                                }
                            }
                        }else {
                            System.out.println("Notif : "+nameNode.path("message").asText());               
                        }   
                    } catch (Exception ex) {
                        System.out.println("Notifikasi : "+ex);
                        if(ex.toString().contains("UnknownHostException")){
                            JOptionPane.showMessageDialog(rootPane,"Koneksi ke server BPJS terputus...!");
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        

        sep = Sequel.cariInteger("select count(bridging_sep.no_rawat) from bridging_sep where bridging_sep.tglsep between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and bridging_sep.jnspelayanan = '2' and bridging_sep.kdpolitujuan <> 'IGD'")+
                Sequel.cariInteger("select count(bridging_sep_internal.no_rawat) from bridging_sep_internal where bridging_sep_internal.tglsep between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and bridging_sep_internal.jnspelayanan = '2' and bridging_sep_internal.kdpolitujuan <> 'IGD'");
        jkn_capaian = (jkn_selesai/sep)*100;
        mjkn_capaian = (mjkn_selesai/sep)*100;
        jkn_capaian_angka = (int)jkn_capaian;
        mjkn_capaian_angka = (int)mjkn_capaian;
        LCount.setText(""+tabMode.getRowCount());
        SEPTerbit.setText(""+sep);
        TotBelum.setText(""+tot_belum);
        TotSelesai.setText(""+tot_selesai);
        JknBelum.setText(""+jkn_belum);
        JknSelesai.setText(""+jkn_selesai);
        JknCapaian.setText("("+jkn_capaian_angka+"%)");
        MJknBelum.setText(""+mjkn_belum);
        MJknSelesai.setText(""+mjkn_selesai);
        MJknCapaian.setText("("+mjkn_capaian_angka+"%)");
        NonJKNBelum.setText(""+umum_belum);
        NonJKNSelesai.setText(""+umum_selesai);
    }
}
