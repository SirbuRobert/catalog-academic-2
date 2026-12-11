package ro.univ.catalog.dao;

import ro.univ.catalog.model.Profesor;
import ro.univ.catalog.model.Departament;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pentru entitatea Profesor
 * Implementeaza operatiile CRUD si cautari specifice pentru profesori
 * Pattern Singleton pentru instanta unica
 * 
 * @author Robert Sirbu
 * @version 2.0
 */
public class ProfesorDAO extends GenericDAO<Profesor> {
    
    private static ProfesorDAO instance;
    
    /**
     * Constructor privat pentru pattern Singleton
     */
    private ProfesorDAO() {
        super();
    }
    
    /**
     * Returneaza instanta singleton
     */
    public static synchronized ProfesorDAO getInstance() {
        if (instance == null) {
            instance = new ProfesorDAO();
        }
        return instance;
    }
    
    @Override
    protected String getTableName() {
        return "profesori";
    }
    
    // ===== IMPLEMENTARE OPERATII CRUD =====
    
    @Override
    public Long create(Profesor profesor) {
        String sql = "INSERT INTO profesori (nume, prenume, cnp, email, departament_id, grad, salariu) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, profesor.getNume());
            pstmt.setString(2, profesor.getPrenume());
            pstmt.setString(3, profesor.getCNP());
            pstmt.setString(4, profesor.getEmail());
            pstmt.setObject(5, profesor.getDepartament().getId(), Types.BIGINT);
            pstmt.setString(6, profesor.getGrad());
            pstmt.setDouble(7, profesor.getSalariu());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Crearea profesorului a esuat, nicio linie afectata.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    profesor.setId(id); // Setam ID-ul in obiect
                    System.out.println("[DAO] Profesor creat cu ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Crearea profesorului a esuat, nu s-a generat ID.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la crearea profesorului: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Profesor findById(Long id) {
        String sql = "SELECT p.*, d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM profesori p " +
                    "JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE p.id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProfesor(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea profesorului cu ID " + id + ": " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public List<Profesor> findAll() {
        List<Profesor> profesori = new ArrayList<>();
        String sql = "SELECT p.*, d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM profesori p " +
                    "JOIN departamente d ON p.departament_id = d.id " +
                    "ORDER BY p.nume, p.prenume";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                profesori.add(mapResultSetToProfesor(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea tuturor profesorilor: " + e.getMessage());
        }
        
        return profesori;
    }
    
    @Override
    public boolean update(Profesor profesor) {
        String sql = "UPDATE profesori SET nume = ?, prenume = ?, cnp = ?, email = ?, " +
                    "departament_id = ?, grad = ?, salariu = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, profesor.getNume());
            pstmt.setString(2, profesor.getPrenume());
            pstmt.setString(3, profesor.getCNP());
            pstmt.setString(4, profesor.getEmail());
            pstmt.setObject(5, profesor.getDepartament().getId(), Types.BIGINT);
            pstmt.setString(6, profesor.getGrad());
            pstmt.setDouble(7, profesor.getSalariu());
            pstmt.setObject(8, profesor.getId(), Types.BIGINT);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Profesor actualizat: " + profesor.getNumeComplet());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la actualizarea profesorului: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        // Verificam mai intai daca profesorul preda materii
        if (hasMaterii(id)) {
            System.err.println("[WARNING] Nu pot sterge profesorul cu ID " + id + 
                             " - preda materii!");
            return false;
        }
        
        String sql = "DELETE FROM profesori WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Profesor sters cu ID: " + id);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la stergerea profesorului cu ID " + id + ": " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM profesori";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la numararea profesorilor: " + e.getMessage());
        }
        
        return 0;
    }
    
    // ===== METODE DE CAUTARE SPECIFICE =====
    
    /**
     * Cauta profesori dupa departament
     */
    public List<Profesor> findByDepartament(Long departamentId) {
        List<Profesor> profesori = new ArrayList<>();
        String sql = "SELECT p.*, d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM profesori p " +
                    "JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE p.departament_id = ? " +
                    "ORDER BY p.nume, p.prenume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, departamentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    profesori.add(mapResultSetToProfesor(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea profesorilor din departamentul " + 
                             departamentId + ": " + e.getMessage());
        }
        
        return profesori;
    }
    
    /**
     * Cauta profesori dupa grad didactic
     */
    public List<Profesor> findByGrad(String grad) {
        List<Profesor> profesori = new ArrayList<>();
        String sql = "SELECT p.*, d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM profesori p " +
                    "JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE p.grad = ? " +
                    "ORDER BY p.nume, p.prenume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, grad);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    profesori.add(mapResultSetToProfesor(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la cautarea profesorilor cu grad " + grad + ": " + e.getMessage());
        }
        
        return profesori;
    }
    
    /**
     * Cauta profesori dupa nume (partial match)
     */
    public List<Profesor> findByNume(String nume) {
        List<Profesor> profesori = new ArrayList<>();
        String sql = "SELECT p.*, d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM profesori p " +
                    "JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE LOWER(p.nume) LIKE ? OR LOWER(p.prenume) LIKE ? " +
                    "ORDER BY p.nume, p.prenume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + nume.toLowerCase() + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    profesori.add(mapResultSetToProfesor(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la cautarea profesorilor dupa nume " + nume + ": " + e.getMessage());
        }
        
        return profesori;
    }
    
    /**
     * Gaseste profesorii cu cele mai mari salarii
     */
    public List<Profesor> findTopBySalariu(int limit) {
        List<Profesor> profesori = new ArrayList<>();
        String sql = "SELECT p.*, d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM profesori p " +
                    "JOIN departamente d ON p.departament_id = d.id " +
                    "ORDER BY p.salariu DESC LIMIT ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, limit);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    profesori.add(mapResultSetToProfesor(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea top profesori dupa salariu: " + e.getMessage());
        }
        
        return profesori;
    }
    
    /**
     * Calculeaza salariul mediu pe departament
     */
    public double calculeazaSalariuMediu(Long departamentId) {
        String sql = "SELECT AVG(salariu) FROM profesori WHERE departament_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, departamentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la calcularea salariului mediu pentru departamentul " + 
                             departamentId + ": " + e.getMessage());
        }
        
        return 0.0;
    }
    
    // ===== METODE UTILITARE =====
    
    /**
     * Verifica daca profesorul preda materii
     */
    private boolean hasMaterii(Long profesorId) {
        String sql = "SELECT COUNT(*) FROM materii WHERE profesor_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, profesorId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la verificarea materiilor pentru profesorul " + 
                             profesorId + ": " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Mapare ResultSet la obiect Profesor
     */
    private Profesor mapResultSetToProfesor(ResultSet rs) throws SQLException {
        // Creare departament
        Departament dept = new Departament(
            rs.getString("dept_cod"),
            rs.getString("dept_nume"),
            rs.getString("facultate"),
            rs.getString("sef")
        );
        dept.setId(rs.getLong("departament_id"));
        
        // Creare profesor
        Profesor profesor = new Profesor(
            rs.getLong("id"),
            rs.getString("nume"),
            rs.getString("prenume"),
            rs.getString("cnp"),
            rs.getString("email"),
            dept,
            rs.getString("grad"),
            rs.getDouble("salariu")
        );
        
        return profesor;
    }
    
    /**
     * Afiseaza statistici despre profesori
     */
    public void printStatistici() {
        System.out.println("\n=== STATISTICI PROFESORI ===");
        
        try {
            System.out.println("Total profesori: " + count());
            
            // Distributie pe grade
            List<Profesor> toti = findAll();
            java.util.Map<String, Long> perGrad = new java.util.HashMap<>();
            double sumaSalarii = 0;
            
            for (Profesor prof : toti) {
                perGrad.merge(prof.getGrad(), 1L, Long::sum);
                sumaSalarii += prof.getSalariu();
            }
            
            System.out.println("Distributie pe grade:");
            for (java.util.Map.Entry<String, Long> entry : perGrad.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " profesori");
            }
            
            if (toti.size() > 0) {
                System.out.println("Salariu mediu general: " + String.format("%.2f", sumaSalarii / toti.size()));
            }
            
            // Top 3 salarii
            List<Profesor> topSalarii = findTopBySalariu(3);
            System.out.println("Top 3 salarii:");
            for (Profesor prof : topSalarii) {
                System.out.println("  " + prof.getNumeComplet() + " (" + prof.getGrad() + "): " + 
                                 prof.getSalariu());
            }
            
        } catch (Exception e) {
            System.err.println("[ERROR] Eroare la afisarea statisticilor: " + e.getMessage());
        }
    }
}