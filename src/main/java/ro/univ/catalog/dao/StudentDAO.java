package ro.univ.catalog.dao;

import ro.univ.catalog.model.Student;
import ro.univ.catalog.model.Specializare;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pentru entitatea Student
 * Implementeaza operatiile CRUD si cautari specifice pentru studenti
 * Pattern Singleton pentru instanta unica
 * 
 * @author Robert Sirbu
 * @version 2.0
 */
public class StudentDAO extends GenericDAO<Student> {
    
    private static StudentDAO instance;
    
    /**
     * Constructor privat pentru pattern Singleton
     */
    private StudentDAO() {
        super();
    }
    
    /**
     * Returneaza instanta singleton
     */
    public static synchronized StudentDAO getInstance() {
        if (instance == null) {
            instance = new StudentDAO();
        }
        return instance;
    }
    
    @Override
    protected String getTableName() {
        return "studenti";
    }
    
    // ===== IMPLEMENTARE OPERATII CRUD =====
    
    @Override
    public Long create(Student student) {
        String sql = "INSERT INTO studenti (nume, prenume, cnp, email, nr_matricol, an_studiu, specializare_id, bursa) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, student.getNume());
            pstmt.setString(2, student.getPrenume());
            pstmt.setString(3, student.getCNP());
            pstmt.setString(4, student.getEmail());
            pstmt.setString(5, student.getNrMatricol());
            pstmt.setInt(6, student.getAnStudiu());
            pstmt.setLong(7, student.getSpecializare().getId());
            pstmt.setDouble(8, student.getBursa());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Crearea studentului a esuat, nicio linie afectata.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    student.setId(id); // Setam ID-ul in obiect
                    System.out.println("[DAO] Student creat cu ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Crearea studentului a esuat, nu s-a generat ID.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la crearea studentului: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Student findById(Long id) {
        String sql = "SELECT s.*, sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate, sp.durata, sp.locuri " +
                    "FROM studenti s " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "WHERE s.id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea studentului cu ID " + id + ": " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public List<Student> findAll() {
        List<Student> studenti = new ArrayList<>();
        String sql = "SELECT s.*, sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate, sp.durata, sp.locuri " +
                    "FROM studenti s " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "ORDER BY s.nume, s.prenume";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                studenti.add(mapResultSetToStudent(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea tuturor studentilor: " + e.getMessage());
        }
        
        return studenti;
    }
    
    @Override
    public boolean update(Student student) {
        String sql = "UPDATE studenti SET nume = ?, prenume = ?, cnp = ?, email = ?, " +
                    "nr_matricol = ?, an_studiu = ?, specializare_id = ?, bursa = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, student.getNume());
            pstmt.setString(2, student.getPrenume());
            pstmt.setString(3, student.getCNP());
            pstmt.setString(4, student.getEmail());
            pstmt.setString(5, student.getNrMatricol());
            pstmt.setInt(6, student.getAnStudiu());
            pstmt.setLong(7, student.getSpecializare().getId());
            pstmt.setDouble(8, student.getBursa());
            pstmt.setLong(9, student.getId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Student actualizat: " + student.getNumeComplet());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la actualizarea studentului: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM studenti WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Student sters cu ID: " + id);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la stergerea studentului cu ID " + id + ": " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM studenti";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la numararea studentilor: " + e.getMessage());
        }
        
        return 0;
    }
    
    // ===== METODE DE CAUTARE SPECIFICE =====
    
    /**
     * Cauta student dupa numarul de matricol
     */
    public Student findByNrMatricol(String nrMatricol) {
        String sql = "SELECT s.*, sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate, sp.durata, sp.locuri " +
                    "FROM studenti s " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "WHERE s.nr_matricol = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, nrMatricol);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea studentului cu matricol " + nrMatricol + ": " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Cauta studenti dupa anul de studiu
     */
    public List<Student> findByAnStudiu(int an) {
        List<Student> studenti = new ArrayList<>();
        String sql = "SELECT s.*, sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate, sp.durata, sp.locuri " +
                    "FROM studenti s " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "WHERE s.an_studiu = ? " +
                    "ORDER BY s.nume, s.prenume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, an);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    studenti.add(mapResultSetToStudent(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea studentilor din anul " + an + ": " + e.getMessage());
        }
        
        return studenti;
    }
    
    /**
     * Cauta studenti bursieri
     */
    public List<Student> findBursieri() {
        List<Student> studenti = new ArrayList<>();
        String sql = "SELECT s.*, sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate, sp.durata, sp.locuri " +
                    "FROM studenti s " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "WHERE s.bursa > 0 " +
                    "ORDER BY s.bursa DESC, s.nume, s.prenume";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                studenti.add(mapResultSetToStudent(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea studentilor bursieri: " + e.getMessage());
        }
        
        return studenti;
    }
    
    /**
     * Cauta studenti dupa nume (partial match)
     */
    public List<Student> findByNume(String nume) {
        List<Student> studenti = new ArrayList<>();
        String sql = "SELECT s.*, sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate, sp.durata, sp.locuri " +
                    "FROM studenti s " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "WHERE LOWER(s.nume) LIKE ? OR LOWER(s.prenume) LIKE ? " +
                    "ORDER BY s.nume, s.prenume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + nume.toLowerCase() + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    studenti.add(mapResultSetToStudent(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la cautarea studentilor dupa nume " + nume + ": " + e.getMessage());
        }
        
        return studenti;
    }
    
    // ===== METODA UTILITARA PENTRU MAPPING =====
    
    /**
     * Mapare ResultSet la obiect Student
     */
    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        // Creare specializare
        Specializare spec = new Specializare(
            rs.getString("spec_cod"),
            rs.getString("spec_nume"),
            rs.getString("facultate"),
            rs.getInt("durata"),
            rs.getInt("locuri")
        );
        spec.setId(rs.getLong("specializare_id"));
        
        // Creare student
        Student student = new Student(
            rs.getString("nume"),
            rs.getString("prenume"),
            rs.getString("cnp"),
            rs.getString("email"),
            rs.getString("nr_matricol"),
            rs.getInt("an_studiu"),
            spec
        );
        
        student.setId(rs.getLong("id"));
        student.setBursa(rs.getDouble("bursa"));
        
        return student;
    }
}