package ro.univ.catalog.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Configurare singleton pentru conexiunea la baza de date H2
 * Gestioneaza conexiunile JDBC si initializarea schemei
 * 
 * @author Robert Sirbu
 * @version 2.0
 */
public class DatabaseConfig {
    
    // Singleton instance
    private static DatabaseConfig instance;
    
    // Configurare H2 Database
    private static final String DB_URL = "jdbc:h2:mem:catalog;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";
    private static final String DB_DRIVER = "org.h2.Driver";
    
    // Connection pool simple
    private Connection connection;
    private boolean isInitialized = false;
    
    /**
     * Constructor privat pentru pattern Singleton
     */
    private DatabaseConfig() {
        try {
            // Incarca driver-ul H2
            Class.forName(DB_DRIVER);
            System.out.println("[OK] H2 Driver incarcat cu succes");
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] Eroare la incarcarea driver-ului H2: " + e.getMessage());
            throw new RuntimeException("Nu pot incarca driver-ul H2", e);
        }
    }
    
    /**
     * Returneaza instanta singleton
     */
    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }
    
    /**
     * Obtine conexiunea la baza de date
     * Creeaza conexiune noua daca nu exista sau e inchisa
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("[INFO] Conexiune noua la H2 Database");
            
            // Initializeaza schema daca e prima conexiune
            if (!isInitialized) {
                initializeDatabase();
                isInitialized = true;
            }
        }
        return connection;
    }
    
    /**
     * Initializeaza schema bazei de date
     */
    private void initializeDatabase() {
        System.out.println("[INFO] Initializare schema bazei de date...");
        
        try (Statement stmt = connection.createStatement()) {
            
            // ===== DEPARTAMENTE =====
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS departamente (" +
                "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                "cod VARCHAR(10) UNIQUE NOT NULL," +
                "nume VARCHAR(100) NOT NULL," +
                "facultate VARCHAR(100) NOT NULL," +
                "sef VARCHAR(100)," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            
            // ===== SPECIALIZARI =====
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS specializari (" +
                "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                "cod VARCHAR(10) UNIQUE NOT NULL," +
                "nume VARCHAR(100) NOT NULL," +
                "facultate VARCHAR(100) NOT NULL," +
                "durata INT NOT NULL," +
                "locuri INT DEFAULT 100," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            
            // ===== PROFESORI =====
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS profesori (" +
                "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                "nume VARCHAR(50) NOT NULL," +
                "prenume VARCHAR(50) NOT NULL," +
                "cnp VARCHAR(13) UNIQUE NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "departament_id BIGINT NOT NULL," +
                "grad VARCHAR(20) NOT NULL," +
                "salariu DECIMAL(10,2) NOT NULL," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (departament_id) REFERENCES departamente(id)" +
                ")"
            );
            
            // ===== STUDENTI =====
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS studenti (" +
                "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                "nume VARCHAR(50) NOT NULL," +
                "prenume VARCHAR(50) NOT NULL," +
                "cnp VARCHAR(13) UNIQUE NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "nr_matricol VARCHAR(20) UNIQUE NOT NULL," +
                "an_studiu INT NOT NULL CHECK (an_studiu >= 1 AND an_studiu <= 6)," +
                "specializare_id BIGINT NOT NULL," +
                "bursa DECIMAL(10,2) DEFAULT 0.0," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (specializare_id) REFERENCES specializari(id)" +
                ")"
            );
            
            // ===== MATERII =====
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS materii (" +
                "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                "cod VARCHAR(10) UNIQUE NOT NULL," +
                "nume VARCHAR(100) NOT NULL," +
                "credite INT NOT NULL CHECK (credite > 0)," +
                "an_studiu INT NOT NULL CHECK (an_studiu >= 1 AND an_studiu <= 6)," +
                "profesor_id BIGINT," +
                "tip_evaluare VARCHAR(50) DEFAULT 'Examen'," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (profesor_id) REFERENCES profesori(id)" +
                ")"
            );
            
            // ===== NOTE =====
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS note (" +
                "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                "student_id BIGINT NOT NULL," +
                "materie_id BIGINT NOT NULL," +
                "valoare DECIMAL(4,2) NOT NULL CHECK (valoare >= 1.0 AND valoare <= 10.0)," +
                "data_examen DATE NOT NULL," +
                "tip_evaluare VARCHAR(50) NOT NULL," +
                "observatii TEXT," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (student_id) REFERENCES studenti(id)," +
                "FOREIGN KEY (materie_id) REFERENCES materii(id)," +
                "UNIQUE(student_id, materie_id, tip_evaluare, data_examen)" +
                ")"
            );
            
            // ===== INDEXI PENTRU PERFORMANTA =====
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_studenti_nume ON studenti(nume, prenume)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_studenti_an ON studenti(an_studiu)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_note_student ON note(student_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_note_materie ON note(materie_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_profesori_departament ON profesori(departament_id)");
            
            System.out.println("[OK] Schema bazei de date creata cu succes!");
            System.out.println("[INFO] Tabele create: departamente, specializari, profesori, studenti, materii, note");
            System.out.println("[INFO] Indexi de performanta adaugati");
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la initializarea bazei de date: " + e.getMessage());
            throw new RuntimeException("Nu pot initializa schema", e);
        }
    }
    
    /**
     * Inchide conexiunea la baza de date
     */
    public synchronized void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[INFO] Conexiune H2 inchisa");
            }
        } catch (SQLException e) {
            System.err.println("[WARNING] Eroare la inchiderea conexiunii: " + e.getMessage());
        }
    }
    
    /**
     * Reseteaza baza de date (sterge toate datele)
     * Util pentru testing
     */
    public synchronized void resetDatabase() {
        System.out.println("[INFO] Resetare baza de date...");
        
        try (Statement stmt = connection.createStatement()) {
            // Dezactiveaza foreign key checks temporar
            stmt.executeUpdate("SET REFERENTIAL_INTEGRITY FALSE");
            
            // Sterge toate datele
            stmt.executeUpdate("DELETE FROM note");
            stmt.executeUpdate("DELETE FROM materii");
            stmt.executeUpdate("DELETE FROM studenti");
            stmt.executeUpdate("DELETE FROM profesori");
            stmt.executeUpdate("DELETE FROM specializari");
            stmt.executeUpdate("DELETE FROM departamente");
            
            // Reseteaza auto-increment counters
            stmt.executeUpdate("ALTER TABLE note ALTER COLUMN id RESTART WITH 1");
            stmt.executeUpdate("ALTER TABLE materii ALTER COLUMN id RESTART WITH 1");
            stmt.executeUpdate("ALTER TABLE studenti ALTER COLUMN id RESTART WITH 1");
            stmt.executeUpdate("ALTER TABLE profesori ALTER COLUMN id RESTART WITH 1");
            stmt.executeUpdate("ALTER TABLE specializari ALTER COLUMN id RESTART WITH 1");
            stmt.executeUpdate("ALTER TABLE departamente ALTER COLUMN id RESTART WITH 1");
            
            // Reactiveaza foreign key checks
            stmt.executeUpdate("SET REFERENTIAL_INTEGRITY TRUE");
            
            System.out.println("[OK] Baza de date resetata cu succes!");
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la resetarea bazei de date: " + e.getMessage());
            throw new RuntimeException("Nu pot reseta baza de date", e);
        }
    }
    
    /**
     * Afiseaza informatii despre baza de date
     */
    public void printDatabaseInfo() {
        try (Statement stmt = connection.createStatement()) {
            System.out.println("\n=== INFORMATII BAZA DE DATE H2 ===");
            System.out.println("URL: " + DB_URL);
            System.out.println("User: " + DB_USER);
            System.out.println("Status conexiune: " + (connection.isClosed() ? "Inchisa" : "Activa"));
            
            // Numarare inregistrari pe tabele
            String[] tables = {"departamente", "specializari", "profesori", "studenti", "materii", "note"};
            for (String table : tables) {
                java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table);
                if (rs.next()) {
                    System.out.println("Tabela " + table + ": " + rs.getInt(1) + " inregistrari");
                }
                rs.close();
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la afisarea info DB: " + e.getMessage());
        }
    }
}