package ro.univ.catalog.dao;

import ro.univ.catalog.model.Departament;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pentru entitatea Departament
 * Implementeaza operatiile CRUD si cautari specifice pentru departamente
 * Pattern Singleton pentru instanta unica
 * 
 * @author Robert Sirbu
 * @version 2.0
 */
public class DepartamentDAO extends GenericDAO<Departament> {
    
    private static DepartamentDAO instance;
    
    /**
     * Constructor privat pentru pattern Singleton
     */
    private DepartamentDAO() {
        super();
    }
    
    /**
     * Returneaza instanta singleton
     */
    public static synchronized DepartamentDAO getInstance() {
        if (instance == null) {
            instance = new DepartamentDAO();
        }
        return instance;
    }
    
    @Override
    protected String getTableName() {
        return "departamente";
    }
    
    // ===== IMPLEMENTARE OPERATII CRUD =====
    
    @Override
    public Long create(Departament departament) {
        String sql = "INSERT INTO departamente (cod, nume, facultate, sef) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, departament.getCod());
            pstmt.setString(2, departament.getNume());
            pstmt.setString(3, departament.getFacultate());
            pstmt.setString(4, departament.getSef());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Crearea departamentului a esuat, nicio linie afectata.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    departament.setId(id); // Setam ID-ul in obiect
                    System.out.println("[DAO] Departament creat cu ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Crearea departamentului a esuat, nu s-a generat ID.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la crearea departamentului: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Departament findById(Long id) {
        String sql = "SELECT * FROM departamente WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDepartament(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea departamentului cu ID " + id + ": " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public List<Departament> findAll() {
        List<Departament> departamente = new ArrayList<>();
        String sql = "SELECT * FROM departamente ORDER BY nume";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                departamente.add(mapResultSetToDepartament(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea tuturor departamentelor: " + e.getMessage());
        }
        
        return departamente;
    }
    
    @Override
    public boolean update(Departament departament) {
        String sql = "UPDATE departamente SET cod = ?, nume = ?, facultate = ?, sef = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, departament.getCod());
            pstmt.setString(2, departament.getNume());
            pstmt.setString(3, departament.getFacultate());
            pstmt.setString(4, departament.getSef());
            pstmt.setObject(5, departament.getId(), Types.BIGINT);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Departament actualizat: " + departament.getNume());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la actualizarea departamentului: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        // Verificam mai intai daca sunt profesori in departament
        if (hasProfesori(id)) {
            System.err.println("[WARNING] Nu pot sterge departamentul cu ID " + id + 
                             " - exista profesori assignati!");
            return false;
        }
        
        String sql = "DELETE FROM departamente WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Departament sters cu ID: " + id);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la stergerea departamentului cu ID " + id + ": " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM departamente";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la numararea departamentelor: " + e.getMessage());
        }
        
        return 0;
    }
    
    // ===== METODE DE CAUTARE SPECIFICE =====
    
    /**
     * Cauta departament dupa cod
     */
    public Departament findByCod(String cod) {
        String sql = "SELECT * FROM departamente WHERE cod = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cod);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDepartament(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea departamentului cu cod " + cod + ": " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Cauta departamente dupa facultate
     */
    public List<Departament> findByFacultate(String facultate) {
        List<Departament> departamente = new ArrayList<>();
        String sql = "SELECT * FROM departamente WHERE LOWER(facultate) LIKE ? ORDER BY nume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + facultate.toLowerCase() + "%";
            pstmt.setString(1, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    departamente.add(mapResultSetToDepartament(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la cautarea departamentelor din facultatea " + facultate + 
                             ": " + e.getMessage());
        }
        
        return departamente;
    }
    
    /**
     * Cauta departament dupa numele sefului
     */
    public List<Departament> findBySef(String numeSef) {
        List<Departament> departamente = new ArrayList<>();
        String sql = "SELECT * FROM departamente WHERE LOWER(sef) LIKE ? ORDER BY nume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + numeSef.toLowerCase() + "%";
            pstmt.setString(1, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    departamente.add(mapResultSetToDepartament(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la cautarea departamentelor dupa sef " + numeSef + 
                             ": " + e.getMessage());
        }
        
        return departamente;
    }
    
    /**
     * Numara cati profesori sunt in departament
     */
    public long countProfesoriByDepartament(Long departamentId) {
        String sql = "SELECT COUNT(*) FROM profesori WHERE departament_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, departamentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la numararea profesorilor pentru departamentul " + 
                             departamentId + ": " + e.getMessage());
        }
        
        return 0;
    }
    
    // ===== METODE UTILITARE =====
    
    /**
     * Verifica daca departamentul are profesori assignati
     */
    private boolean hasProfesori(Long departamentId) {
        return countProfesoriByDepartament(departamentId) > 0;
    }
    
    /**
     * Mapare ResultSet la obiect Departament
     */
    private Departament mapResultSetToDepartament(ResultSet rs) throws SQLException {
        Departament departament = new Departament(
            rs.getString("cod"),
            rs.getString("nume"),
            rs.getString("facultate"),
            rs.getString("sef")
        );
        
        departament.setId(rs.getLong("id"));
        
        return departament;
    }
    
    /**
     * Afiseaza statistici despre departamente
     */
    public void printStatistici() {
        System.out.println("\n=== STATISTICI DEPARTAMENTE ===");
        
        try {
            System.out.println("Total departamente: " + count());
            
            // Departamente dupa facultate
            List<Departament> toate = findAll();
            java.util.Map<String, Long> perFacultate = new java.util.HashMap<>();
            
            for (Departament dept : toate) {
                perFacultate.merge(dept.getFacultate(), 1L, Long::sum);
            }
            
            System.out.println("Distributie pe facultati:");
            for (java.util.Map.Entry<String, Long> entry : perFacultate.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " departamente");
            }
            
            // Departamente cu cei mai multi profesori
            System.out.println("Profesori pe departamente:");
            for (Departament dept : toate) {
                long profesori = countProfesoriByDepartament(dept.getId());
                System.out.println("  " + dept.getNume() + ": " + profesori + " profesori");
            }
            
        } catch (Exception e) {
            System.err.println("[ERROR] Eroare la afisarea statisticilor: " + e.getMessage());
        }
    }
}