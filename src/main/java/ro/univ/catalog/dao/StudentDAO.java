package ro.univ.catalog.dao;

import ro.univ.catalog.model.Student;
import ro.univ.catalog.model.Specializare;
import ro.univ.catalog.service.AuditService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pentru entitatea Student cu audit logging integrat
 * Implementeaza operatiile CRUD si cautari specifice pentru studenti
 * Pattern Singleton pentru instanta unica + Enterprise Audit
 * 
 * @author Robert Sirbu
 * @version 2.0 - Enhanced with Audit
 */
public class StudentDAO extends GenericDAO<Student> {
    
    private static StudentDAO instance;
    private final AuditService auditService;
    
    /**
     * Constructor privat pentru pattern Singleton
     */
    private StudentDAO() {
        super();
        this.auditService = AuditService.getInstance();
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
    
    // ===== IMPLEMENTARE OPERATII CRUD CU AUDIT =====
    
    @Override
    public Long create(Student student) {
        auditService.logInfo(AuditService.AuditAction.CREATE_STUDENT, 
            "Attempting to create student: " + student.getNumeComplet());
        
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
            pstmt.setObject(7, student.getSpecializare().getId(), Types.BIGINT);
            pstmt.setDouble(8, student.getBursa());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Crearea studentului a esuat, nicio linie afectata.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    student.setId(id);
                    
                    // AUDIT SUCCESS
                    auditService.logSuccess(AuditService.AuditAction.CREATE_STUDENT, 
                        "Student", id, 
                        "Student created: " + student.getNumeComplet() + 
                        " | Matricol: " + student.getNrMatricol() + 
                        " | Specializare: " + student.getSpecializare().getNume());
                    
                    System.out.println("[DAO] Student creat cu ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Crearea studentului a esuat, nu s-a generat ID.");
                }
            }
            
        } catch (SQLException e) {
            // AUDIT ERROR
            auditService.logError(AuditService.AuditAction.CREATE_STUDENT, 
                "Student", "Failed to create student: " + student.getNumeComplet(), e);
            
            System.err.println("[ERROR] Eroare la crearea studentului: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Student findById(Long id) {
        auditService.logInfo(AuditService.AuditAction.FIND_STUDENT, 
            "Searching student by ID: " + id);
        
        String sql = "SELECT s.*, sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate, sp.durata, sp.locuri " +
                    "FROM studenti s " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "WHERE s.id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Student student = mapResultSetToStudent(rs);
                    
                    // AUDIT SUCCESS
                    auditService.logSuccess(AuditService.AuditAction.FIND_STUDENT, 
                        "Student", id, "Student found: " + student.getNumeComplet());
                    
                    return student;
                } else {
                    // AUDIT WARNING
                    auditService.logWarning(AuditService.AuditAction.FIND_STUDENT, 
                        "Student", id, "Student not found with ID: " + id);
                }
            }
            
        } catch (SQLException e) {
            // AUDIT ERROR
            auditService.logError(AuditService.AuditAction.FIND_STUDENT, 
                "Student", "Database error while finding student ID: " + id, e);
            
            System.err.println("[ERROR] Eroare la gasirea studentului cu ID " + id + ": " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public List<Student> findAll() {
        auditService.logInfo(AuditService.AuditAction.FIND_STUDENT, 
            "Retrieving all students");
        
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
            
            // AUDIT SUCCESS
            auditService.logSuccess(AuditService.AuditAction.FIND_STUDENT, 
                "Student", null, "Retrieved " + studenti.size() + " students");
            
        } catch (SQLException e) {
            // AUDIT ERROR
            auditService.logError(AuditService.AuditAction.FIND_STUDENT, 
                "Student", "Database error while retrieving all students", e);
            
            System.err.println("[ERROR] Eroare la gasirea tuturor studentilor: " + e.getMessage());
        }
        
        return studenti;
    }
    
    @Override
    public boolean update(Student student) {
        auditService.logInfo(AuditService.AuditAction.UPDATE_STUDENT, 
            "Attempting to update student: " + student.getNumeComplet());
        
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
            pstmt.setObject(7, student.getSpecializare().getId(), Types.BIGINT);
            pstmt.setDouble(8, student.getBursa());
            pstmt.setObject(9, student.getId(), Types.BIGINT);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                // AUDIT SUCCESS
                auditService.logSuccess(AuditService.AuditAction.UPDATE_STUDENT, 
                    "Student", student.getId(), 
                    "Student updated: " + student.getNumeComplet() + 
                    " | Bursa: " + student.getBursa() + 
                    " | An: " + student.getAnStudiu());
                
                System.out.println("[DAO] Student actualizat: " + student.getNumeComplet());
                return true;
            } else {
                // AUDIT WARNING
                auditService.logWarning(AuditService.AuditAction.UPDATE_STUDENT, 
                    "Student", student.getId(), "No rows affected during update");
            }
            
        } catch (SQLException e) {
            // AUDIT ERROR
            auditService.logError(AuditService.AuditAction.UPDATE_STUDENT, 
                "Student", "Failed to update student: " + student.getNumeComplet(), e);
            
            System.err.println("[ERROR] Eroare la actualizarea studentului: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        auditService.logInfo(AuditService.AuditAction.DELETE_STUDENT, 
            "Attempting to delete student with ID: " + id);
        
        String sqlNote = "DELETE FROM note WHERE student_id = ?";
        String sql = "DELETE FROM studenti WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmtNote = conn.prepareStatement(sqlNote);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // notele se sterg inainte (FK note.student_id), in aceeasi tranzactie
            int affectedRows;
            conn.setAutoCommit(false);
            try {
                pstmtNote.setObject(1, id, Types.BIGINT);
                pstmtNote.executeUpdate();
                pstmt.setObject(1, id, Types.BIGINT);
                affectedRows = pstmt.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            
            if (affectedRows > 0) {
                // AUDIT SUCCESS
                auditService.logSuccess(AuditService.AuditAction.DELETE_STUDENT, 
                    "Student", id, "Student successfully deleted");
                
                System.out.println("[DAO] Student sters cu ID: " + id);
                return true;
            } else {
                // AUDIT WARNING
                auditService.logWarning(AuditService.AuditAction.DELETE_STUDENT, 
                    "Student", id, "No student found to delete with ID: " + id);
            }
            
        } catch (SQLException e) {
            // AUDIT ERROR
            auditService.logError(AuditService.AuditAction.DELETE_STUDENT, 
                "Student", "Failed to delete student with ID: " + id, e);
            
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
                long count = rs.getLong(1);
                auditService.logInfo(AuditService.AuditAction.FIND_STUDENT, 
                    "Student count: " + count);
                return count;
            }
            
        } catch (SQLException e) {
            auditService.logError(AuditService.AuditAction.FIND_STUDENT, 
                "Student", "Error counting students", e);
            System.err.println("[ERROR] Eroare la numararea studentilor: " + e.getMessage());
        }
        
        return 0;
    }
    
    // ===== METODE DE CAUTARE SPECIFICE CU AUDIT =====
    
    /**
     * Cauta student dupa numarul de matricol
     */
    public Student findByNrMatricol(String nrMatricol) {
        auditService.logInfo(AuditService.AuditAction.FIND_STUDENT, 
            "Searching student by matricol: " + nrMatricol);
        
        String sql = "SELECT s.*, sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate, sp.durata, sp.locuri " +
                    "FROM studenti s " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "WHERE s.nr_matricol = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, nrMatricol);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Student student = mapResultSetToStudent(rs);
                    auditService.logSuccess(AuditService.AuditAction.FIND_STUDENT, 
                        "Student", student.getId(), 
                        "Student found by matricol: " + nrMatricol + " -> " + student.getNumeComplet());
                    return student;
                }
            }
            
        } catch (SQLException e) {
            auditService.logError(AuditService.AuditAction.FIND_STUDENT, 
                "Student", "Error finding student by matricol: " + nrMatricol, e);
            System.err.println("[ERROR] Eroare la gasirea studentului cu matricol " + nrMatricol + ": " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Cauta studenti bursieri cu audit special
     */
    public List<Student> findBursieri() {
        auditService.logInfo(AuditService.AuditAction.CAUTARE_STUDENTI_BURSIERI, 
            "Searching for scholarship students");
        
        List<Student> studenti = new ArrayList<>();
        String sql = "SELECT s.*, sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate, sp.durata, sp.locuri " +
                    "FROM studenti s " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "WHERE s.bursa > 0 " +
                    "ORDER BY s.bursa DESC, s.nume, s.prenume";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            double totalBurse = 0;
            while (rs.next()) {
                Student student = mapResultSetToStudent(rs);
                studenti.add(student);
                totalBurse += student.getBursa();
            }
            
            auditService.logSuccess(AuditService.AuditAction.CAUTARE_STUDENTI_BURSIERI, 
                "Student", null, 
                "Found " + studenti.size() + " scholarship students | Total scholarships: " + totalBurse);
            
        } catch (SQLException e) {
            auditService.logError(AuditService.AuditAction.CAUTARE_STUDENTI_BURSIERI, 
                "Student", "Error finding scholarship students", e);
            System.err.println("[ERROR] Eroare la gasirea studentilor bursieri: " + e.getMessage());
        }
        
        return studenti;
    }
    
    /**
     * Cauta studenti dupa anul de studiu
     */
    public List<Student> findByAnStudiu(int an) {
        auditService.logInfo(AuditService.AuditAction.FIND_STUDENT, 
            "Searching students by year: " + an);
        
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
            
            auditService.logSuccess(AuditService.AuditAction.FIND_STUDENT, 
                "Student", null, 
                "Found " + studenti.size() + " students in year " + an);
            
        } catch (SQLException e) {
            auditService.logError(AuditService.AuditAction.FIND_STUDENT, 
                "Student", "Error finding students by year: " + an, e);
            System.err.println("[ERROR] Eroare la gasirea studentilor din anul " + an + ": " + e.getMessage());
        }
        
        return studenti;
    }
    
    /**
     * Cauta studenti dupa nume (partial match)
     */
    public List<Student> findByNume(String nume) {
        auditService.logInfo(AuditService.AuditAction.FIND_STUDENT, 
            "Searching students by name pattern: " + nume);
        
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
            
            auditService.logSuccess(AuditService.AuditAction.FIND_STUDENT, 
                "Student", null, 
                "Found " + studenti.size() + " students matching name: " + nume);
            
        } catch (SQLException e) {
            auditService.logError(AuditService.AuditAction.FIND_STUDENT, 
                "Student", "Error searching students by name: " + nume, e);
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