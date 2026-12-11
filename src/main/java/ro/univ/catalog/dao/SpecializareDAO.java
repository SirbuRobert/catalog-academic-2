package ro.univ.catalog.dao;

import ro.univ.catalog.model.Specializare;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pentru entitatea Specializare
 * Implementeaza operatiile CRUD si cautari specifice pentru specializari
 * Pattern Singleton pentru instanta unica
 * 
 * @author Robert Sirbu
 * @version 2.0
 */
public class SpecializareDAO extends GenericDAO<Specializare> {
    
    private static SpecializareDAO instance;
    
    /**
     * Constructor privat pentru pattern Singleton
     */
    private SpecializareDAO() {
        super();
    }
    
    /**
     * Returneaza instanta singleton
     */
    public static synchronized SpecializareDAO getInstance() {
        if (instance == null) {
            instance = new SpecializareDAO();
        }
        return instance;
    }
    
    @Override
    protected String getTableName() {
        return "specializari";
    }
    
    // ===== IMPLEMENTARE OPERATII CRUD =====
    
    @Override
    public Long create(Specializare specializare) {
        String sql = "INSERT INTO specializari (cod, nume, facultate, durata, locuri) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, specializare.getCod());
            pstmt.setString(2, specializare.getNume());
            pstmt.setString(3, specializare.getFacultate());
            pstmt.setInt(4, specializare.getDurata());
            pstmt.setInt(5, specializare.getLocuri());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Crearea specializarii a esuat, nicio linie afectata.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    specializare.setId(id); // Setam ID-ul in obiect
                    System.out.println("[DAO] Specializare creata cu ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Crearea specializarii a esuat, nu s-a generat ID.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la crearea specializarii: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Specializare findById(Long id) {
        String sql = "SELECT * FROM specializari WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSpecializare(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea specializarii cu ID " + id + ": " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public List<Specializare> findAll() {
        List<Specializare> specializari = new ArrayList<>();
        String sql = "SELECT * FROM specializari ORDER BY nume";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                specializari.add(mapResultSetToSpecializare(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea tuturor specializarilor: " + e.getMessage());
        }
        
        return specializari;
    }
    
    @Override
    public boolean update(Specializare specializare) {
        String sql = "UPDATE specializari SET cod = ?, nume = ?, facultate = ?, durata = ?, locuri = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, specializare.getCod());
            pstmt.setString(2, specializare.getNume());
            pstmt.setString(3, specializare.getFacultate());
            pstmt.setInt(4, specializare.getDurata());
            pstmt.setInt(5, specializare.getLocuri());
            pstmt.setObject(6, specializare.getId(), Types.BIGINT);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Specializare actualizata: " + specializare.getNume());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la actualizarea specializarii: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        // Verificam mai intai daca sunt studenti inscrisi la specializare
        if (hasStudents(id)) {
            System.err.println("[WARNING] Nu pot sterge specializarea cu ID " + id + 
                             " - exista studenti inscrisi!");
            return false;
        }
        
        String sql = "DELETE FROM specializari WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Specializare stearsa cu ID: " + id);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la stergerea specializarii cu ID " + id + ": " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM specializari";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la numararea specializarilor: " + e.getMessage());
        }
        
        return 0;
    }
    
    // ===== METODE DE CAUTARE SPECIFICE =====
    
    /**
     * Cauta specializare dupa cod
     */
    public Specializare findByCod(String cod) {
        String sql = "SELECT * FROM specializari WHERE cod = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cod);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSpecializare(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea specializarii cu cod " + cod + ": " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Cauta specializari dupa facultate
     */
    public List<Specializare> findByFacultate(String facultate) {
        List<Specializare> specializari = new ArrayList<>();
        String sql = "SELECT * FROM specializari WHERE LOWER(facultate) LIKE ? ORDER BY nume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + facultate.toLowerCase() + "%";
            pstmt.setString(1, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    specializari.add(mapResultSetToSpecializare(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la cautarea specializarilor din facultatea " + facultate + 
                             ": " + e.getMessage());
        }
        
        return specializari;
    }
    
    /**
     * Cauta specializari dupa durata studiilor
     */
    public List<Specializare> findByDurata(int durata) {
        List<Specializare> specializari = new ArrayList<>();
        String sql = "SELECT * FROM specializari WHERE durata = ? ORDER BY nume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, durata);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    specializari.add(mapResultSetToSpecializare(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la cautarea specializarilor cu durata " + durata + 
                             ": " + e.getMessage());
        }
        
        return specializari;
    }
    
    /**
     * Gaseste specializarile cu cele mai multe locuri disponibile
     */
    public List<Specializare> findTopByLocuri(int limit) {
        List<Specializare> specializari = new ArrayList<>();
        String sql = "SELECT * FROM specializari ORDER BY locuri DESC LIMIT ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, limit);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    specializari.add(mapResultSetToSpecializare(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea top specializari dupa locuri: " + e.getMessage());
        }
        
        return specializari;
    }
    
    /**
     * Numara cati studenti sunt inscrisi la o specializare
     */
    public long countStudentsBySpecializare(Long specializareId) {
        String sql = "SELECT COUNT(*) FROM studenti WHERE specializare_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, specializareId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la numararea studentilor pentru specializarea " + 
                             specializareId + ": " + e.getMessage());
        }
        
        return 0;
    }
    
    // ===== METODE UTILITARE =====
    
    /**
     * Verifica daca specializarea are studenti inscrisi
     */
    private boolean hasStudents(Long specializareId) {
        return countStudentsBySpecializare(specializareId) > 0;
    }
    
    /**
     * Mapare ResultSet la obiect Specializare
     */
    private Specializare mapResultSetToSpecializare(ResultSet rs) throws SQLException {
        Specializare specializare = new Specializare(
            rs.getLong("id"),
            rs.getString("cod"),
            rs.getString("nume"),
            rs.getString("facultate"),
            rs.getInt("durata"),
            rs.getInt("locuri")
        );
        
        return specializare;
    }
    
    /**
     * Afiseaza statistici despre specializari
     */
    public void printStatistici() {
        System.out.println("\n=== STATISTICI SPECIALIZARI ===");
        
        try {
            System.out.println("Total specializari: " + count());
            
            // Specializari dupa facultate
            List<Specializare> toate = findAll();
            java.util.Map<String, Long> perFacultate = new java.util.HashMap<>();
            
            for (Specializare spec : toate) {
                perFacultate.merge(spec.getFacultate(), 1L, Long::sum);
            }
            
            System.out.println("Distributie pe facultati:");
            for (java.util.Map.Entry<String, Long> entry : perFacultate.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " specializari");
            }
            
            // Top specializari dupa locuri
            List<Specializare> topLocuri = findTopByLocuri(3);
            System.out.println("Top 3 specializari dupa locuri:");
            for (Specializare spec : topLocuri) {
                long studenti = countStudentsBySpecializare(spec.getId());
                System.out.println("  " + spec.getNume() + ": " + spec.getLocuri() + 
                                 " locuri (" + studenti + " studenti inscrisi)");
            }
            
        } catch (Exception e) {
            System.err.println("[ERROR] Eroare la afisarea statisticilor: " + e.getMessage());
        }
    }
}