/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package fungsi;

import AESsecurity.EnkripsiAES;
import com.mysql.jdbc.jdbc2.optional.MysqlDataSource;
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Koneksi kedua (database HastaApi), terpisah dari koneksi utama koneksiDB.
 *
 * @author khanzasoft
 */
public class koneksiDBHastaApi {
    private static String var="";
    private static volatile Connection connection;
    private static final MysqlDataSource dataSource=new MysqlDataSource();
    private static final Properties prop=new Properties();
    private static final AtomicBoolean initialized=new AtomicBoolean(false);
    private static final Object LOCK=new Object();
    private static volatile long lastCheck =0;
    private static final long CHECK_INTERVAL =40000;

    private koneksiDBHastaApi(){}

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(koneksiDBHastaApi::closeConnection));
    }

    public static Connection condb() {
        try {
            if (!initialized.get()) {
                synchronized (LOCK) {
                    if (!initialized.get()) {
                        initDataSource();
                        reconnect();
                        initialized.set(true);
                    }
                }
            }

            long now = System.currentTimeMillis();
            if (now - lastCheck > CHECK_INTERVAL) {
                lastCheck = now;
                if (!isConnectionAlive()) {
                    synchronized (LOCK) {
                        if (!isConnectionAlive()) {
                            reconnect();
                        }
                    }
                }
            }

            if (connection == null || connection.isClosed()) {
                synchronized (LOCK) {
                    if (connection == null || connection.isClosed()) {
                        reconnect();
                    }
                }
            }
        }
        catch (Exception e) {
            Logger.getLogger(koneksiDBHastaApi.class.getName()).log(Level.SEVERE, null, e);
        }
        return connection;
    }

    private static void initDataSource() throws Exception {
        try (FileInputStream fis =new FileInputStream("setting/database.xml")) {
            prop.loadFromXML(fis);
        }
        dataSource.setURL("jdbc:mysql://"+EnkripsiAES.decrypt(prop.getProperty("HOSTHASTAAPI"))+":"+EnkripsiAES.decrypt(prop.getProperty("PORTHASTAAPI"))+"/"+EnkripsiAES.decrypt(prop.getProperty("DATABASEHASTAAPI"))+"?zeroDateTimeBehavior=convertToNull&tcpKeepAlive=true&connectTimeout=100000&socketTimeout=600000&maintainTimeStats=false&autoReconnect=true");
        dataSource.setUser(EnkripsiAES.decrypt(prop.getProperty("USERHASTAAPI")));
        dataSource.setPassword(EnkripsiAES.decrypt(prop.getProperty("PASHASTAAPI")));
        dataSource.setCachePreparedStatements(true);
        dataSource.setUseCompression(true);
    }

    private static boolean isConnectionAlive() {
        try {
            if (connection == null) return false;
            if (connection.isClosed()) return false;
            if (!connection.isValid(3)) return false;
            try (Statement st=connection.createStatement()) {
                st.executeQuery("SELECT 1");
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void reconnect() throws SQLException {
        closeConnection();
        int retries = 5;
        while (retries > 0) {
            try {
                connection=dataSource.getConnection();
                connection.setAutoCommit(true);
                connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                System.out.println("  Koneksi Berhasil. Menyambungkan ke database HastaApi...!!!");
                return;
            } catch (SQLException e) {
                retries--;
                System.err.println("Gagal koneksi ke database HastaApi. Sisa percobaan : " + retries + " (" + e.getMessage() + ")");
                if (retries == 0) {
                    throw new SQLException("Gagal koneksi ke database HastaApi setelah beberapa percobaan.", e);
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new SQLException("Thread terinterupsi saat mencoba koneksi."+ie);
                }
            }
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null &&!connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            Logger.getLogger(koneksiDBHastaApi.class.getName()).log(Level.SEVERE, null, e);
        }
        connection = null;
    }

    public static String HOST(){
        try (FileInputStream fis = new FileInputStream("setting/database.xml")) {
            prop.loadFromXML(fis);
            var=EnkripsiAES.decrypt(prop.getProperty("HOSTHASTAAPI"));
        }catch(Exception e){
            var="";
        }
        return var;
    }

    public static String DATABASE(){
        try (FileInputStream fis = new FileInputStream("setting/database.xml")) {
            prop.loadFromXML(fis);
            var=EnkripsiAES.decrypt(prop.getProperty("DATABASEHASTAAPI"));
        }catch(Exception e){
            var="";
        }
        return var;
    }

    public static String PORT(){
        try (FileInputStream fis = new FileInputStream("setting/database.xml")) {
            prop.loadFromXML(fis);
            var=EnkripsiAES.decrypt(prop.getProperty("PORTHASTAAPI"));
        }catch(Exception e){
            var="";
        }
        return var;
    }

    public static String USER(){
        try (FileInputStream fis = new FileInputStream("setting/database.xml")) {
            prop.loadFromXML(fis);
            var=EnkripsiAES.decrypt(prop.getProperty("USERHASTAAPI"));
        }catch(Exception e){
            var="";
        }
        return var;
    }
}