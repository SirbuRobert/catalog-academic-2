package ro.univ.catalog.dao;

import ro.univ.catalog.model.Nota;
import ro.univ.catalog.model.Student;
import ro.univ.catalog.model.Materie;
import ro.univ.catalog.model.Profesor;
import ro.univ.catalog.model.Specializare;
import ro.univ.catalog.model.Departament;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pentru entitatea Nota
 * Implementeaza operatiile CRUD si cautari specifice pentru note
 * Pattern Singleton pentru instanta unica
 * 
 * @author Robert Sirbu
 * @version 2.0 - FIXED
 */
public class NotaDAO extends GenericDAO<Nota> {
    
    private static NotaDAO instance;
    
    /**
     * Constructor privat pentru pattern Singleton
     */
    private NotaDAO() {
        super();
    }
    
    /**
     * Returneaza instanta singleton
     */
    public static synchronized NotaDAO getInstance() {
        if (instance == null) {
            instance = new NotaDAO();
        }
        return instance;
    }
    
    @Override
    protected String getTableName() {
        return "note";
    }
    
    // ===== IMPLEMENTARE OPERATII CRUD =====
    
    @Override
    public Long create(Nota nota) {
        String sql = "INSERT INTO note (student_id, materie_id, valoare, data_examen, tip_evaluare, observatii) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setObject(1, nota.getStudent().getId(), Types.BIGINT);
            pstmt.setObject(2, nota.getMaterie().getId(), Types.BIGINT);
            pstmt.setDouble(3, nota.getValoare());
            pstmt.setDate(4, Date.valueOf(nota.getDataExamen()));
            pstmt.setString(5, nota.getTipEvaluare());
            pstmt.setString(6, nota.getObservatii());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Crearea notei a esuat, nicio linie afectata.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    nota.setId(id); // Setam ID-ul in obiect
                    System.out.println("[DAO] Nota creata cu ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Crearea notei a esuat, nu s-a generat ID.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la crearea notei: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Nota findById(Long id) {
        String sql = "SELECT n.*, " +
                    "s.nume as stud_nume, s.prenume as stud_prenume, s.cnp as stud_cnp, " +
                    "s.email as stud_email, s.nr_matricol, s.an_studiu, s.bursa, " +
                    "s.specializare_id, " + // FIXED: Added alias
                    "sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate as spec_facultate, " +
                    "sp.durata, sp.locuri, " +
                    "m.cod as mat_cod, m.nume as mat_nume, m.credite, m.an_studiu as mat_an, " +
                    "m.tip_evaluare as mat_tip_eval, " +
                    "p.id as prof_id, p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, p.departament_id as prof_dept_id, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate as dept_facultate, d.sef " +
                    "FROM note n " +
                    "JOIN studenti s ON n.student_id = s.id " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "JOIN materii m ON n.materie_id = m.id " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE n.id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToNota(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea notei cu ID " + id + ": " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public List<Nota> findAll() {
        List<Nota> note = new ArrayList<>();
        String sql = "SELECT n.*, " +
                    "s.nume as stud_nume, s.prenume as stud_prenume, s.cnp as stud_cnp, " +
                    "s.email as stud_email, s.nr_matricol, s.an_studiu, s.bursa, " +
                    "s.specializare_id, " + // FIXED: Added alias
                    "sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate as spec_facultate, " +
                    "sp.durata, sp.locuri, " +
                    "m.cod as mat_cod, m.nume as mat_nume, m.credite, m.an_studiu as mat_an, " +
                    "m.tip_evaluare as mat_tip_eval, " +
                    "p.id as prof_id, p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, p.departament_id as prof_dept_id, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate as dept_facultate, d.sef " +
                    "FROM note n " +
                    "JOIN studenti s ON n.student_id = s.id " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "JOIN materii m ON n.materie_id = m.id " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "ORDER BY n.data_examen DESC, s.nume, s.prenume";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                note.add(mapResultSetToNota(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea tuturor notelor: " + e.getMessage());
        }
        
        return note;
    }
    
    @Override
    public boolean update(Nota nota) {
        String sql = "UPDATE note SET student_id = ?, materie_id = ?, valoare = ?, " +
                    "data_examen = ?, tip_evaluare = ?, observatii = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setObject(1, nota.getStudent().getId(), Types.BIGINT);
            pstmt.setObject(2, nota.getMaterie().getId(), Types.BIGINT);
            pstmt.setDouble(3, nota.getValoare());
            pstmt.setDate(4, Date.valueOf(nota.getDataExamen()));
            pstmt.setString(5, nota.getTipEvaluare());
            pstmt.setString(6, nota.getObservatii());
            pstmt.setObject(7, nota.getId(), Types.BIGINT);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Nota actualizata: " + nota.getValoare());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la actualizarea notei: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM note WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Nota stearsa cu ID: " + id);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la stergerea notei cu ID " + id + ": " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM note";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la numararea notelor: " + e.getMessage());
        }
        
        return 0;
    }
    
    // ===== METODE DE CAUTARE SPECIFICE =====
    
    /**
     * Cauta notele unui student
     */
    public List<Nota> findByStudent(Long studentId) {
        List<Nota> note = new ArrayList<>();
        String sql = "SELECT n.*, " +
                    "s.nume as stud_nume, s.prenume as stud_prenume, s.cnp as stud_cnp, " +
                    "s.email as stud_email, s.nr_matricol, s.an_studiu, s.bursa, " +
                    "s.specializare_id, " + // FIXED: Added alias
                    "sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate as spec_facultate, " +
                    "sp.durata, sp.locuri, " +
                    "m.cod as mat_cod, m.nume as mat_nume, m.credite, m.an_studiu as mat_an, " +
                    "m.tip_evaluare as mat_tip_eval, " +
                    "p.id as prof_id, p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, p.departament_id as prof_dept_id, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate as dept_facultate, d.sef " +
                    "FROM note n " +
                    "JOIN studenti s ON n.student_id = s.id " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "JOIN materii m ON n.materie_id = m.id " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE n.student_id = ? " +
                    "ORDER BY n.data_examen DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, studentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    note.add(mapResultSetToNota(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea notelor pentru studentul " + 
                             studentId + ": " + e.getMessage());
        }
        
        return note;
    }
    
    /**
     * Cauta notele de la o materie
     */
    public List<Nota> findByMaterie(Long materieId) {
        List<Nota> note = new ArrayList<>();
        String sql = "SELECT n.*, " +
                    "s.nume as stud_nume, s.prenume as stud_prenume, s.cnp as stud_cnp, " +
                    "s.email as stud_email, s.nr_matricol, s.an_studiu, s.bursa, " +
                    "s.specializare_id, " + // FIXED: Added alias
                    "sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate as spec_facultate, " +
                    "sp.durata, sp.locuri, " +
                    "m.cod as mat_cod, m.nume as mat_nume, m.credite, m.an_studiu as mat_an, " +
                    "m.tip_evaluare as mat_tip_eval, " +
                    "p.id as prof_id, p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, p.departament_id as prof_dept_id, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate as dept_facultate, d.sef " +
                    "FROM note n " +
                    "JOIN studenti s ON n.student_id = s.id " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "JOIN materii m ON n.materie_id = m.id " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE n.materie_id = ? " +
                    "ORDER BY n.valoare DESC, s.nume, s.prenume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, materieId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    note.add(mapResultSetToNota(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea notelor pentru materia " + 
                             materieId + ": " + e.getMessage());
        }
        
        return note;
    }
    
    /**
     * Cauta note promovate (>= 5.0)
     */
    public List<Nota> findPromovate() {
        List<Nota> note = new ArrayList<>();
        String sql = "SELECT n.*, " +
                    "s.nume as stud_nume, s.prenume as stud_prenume, s.cnp as stud_cnp, " +
                    "s.email as stud_email, s.nr_matricol, s.an_studiu, s.bursa, " +
                    "s.specializare_id, " + // FIXED: Added alias
                    "sp.cod as spec_cod, sp.nume as spec_nume, sp.facultate as spec_facultate, " +
                    "sp.durata, sp.locuri, " +
                    "m.cod as mat_cod, m.nume as mat_nume, m.credite, m.an_studiu as mat_an, " +
                    "m.tip_evaluare as mat_tip_eval, " +
                    "p.id as prof_id, p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, p.departament_id as prof_dept_id, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate as dept_facultate, d.sef " +
                    "FROM note n " +
                    "JOIN studenti s ON n.student_id = s.id " +
                    "JOIN specializari sp ON s.specializare_id = sp.id " +
                    "JOIN materii m ON n.materie_id = m.id " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE n.valoare >= 5.0 " +
                    "ORDER BY n.valoare DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                note.add(mapResultSetToNota(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea notelor promovate: " + e.getMessage());
        }
        
        return note;
    }
    
    /**
     * Calculeaza media unui student
     */
    public double calculeazaMedieStudent(Long studentId) {
        String sql = "SELECT AVG(valoare) FROM note WHERE student_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, studentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la calcularea mediei pentru studentul " + 
                             studentId + ": " + e.getMessage());
        }
        
        return 0.0;
    }
    
    /**
     * Calculeaza media generala la o materie
     */
    public double calculeazaMedieMaterie(Long materieId) {
        String sql = "SELECT AVG(valoare) FROM note WHERE materie_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, materieId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la calcularea mediei pentru materia " + 
                             materieId + ": " + e.getMessage());
        }
        
        return 0.0;
    }
    
    // ===== METODA UTILITARA PENTRU MAPPING =====
    
    /**
     * Mapare ResultSet la obiect Nota
     * FIXED: Corected specializare_id access
     */
    private Nota mapResultSetToNota(ResultSet rs) throws SQLException {
        // Creare specializare
        Specializare spec = new Specializare(
            rs.getString("spec_cod"),
            rs.getString("spec_nume"),
            rs.getString("spec_facultate"),
            rs.getInt("durata"),
            rs.getInt("locuri")
        );
        spec.setId(rs.getLong("specializare_id")); // FIXED: Now using correct alias
        
        // Creare student
        Student student = new Student(
            rs.getLong("student_id"),
            rs.getString("stud_nume"),
            rs.getString("stud_prenume"),
            rs.getString("stud_cnp"),
            rs.getString("stud_email"),
            rs.getString("nr_matricol"),
            rs.getInt("an_studiu"),
            spec,
            rs.getDouble("bursa")
        );
        
        // Creare profesor (poate fi null)
        Profesor profesor = null;
        if (rs.getObject("prof_id") != null) { // FIXED: Check for prof_id instead of profesor_id
            Departament dept = new Departament(
                rs.getString("dept_cod"),
                rs.getString("dept_nume"),
                rs.getString("dept_facultate"),
                rs.getString("sef")
            );
            dept.setId(rs.getLong("prof_dept_id")); // FIXED: Use prof_dept_id alias
            
            profesor = new Profesor(
                rs.getLong("prof_id"), // FIXED: Use prof_id alias
                rs.getString("prof_nume"),
                rs.getString("prof_prenume"),
                rs.getString("prof_cnp"),
                rs.getString("prof_email"),
                dept,
                rs.getString("grad"),
                rs.getDouble("salariu")
            );
        }
        
        // Creare materie
        Materie materie = new Materie(
            rs.getLong("materie_id"),
            rs.getString("mat_cod"),
            rs.getString("mat_nume"),
            rs.getInt("credite"),
            rs.getInt("mat_an"),
            profesor,
            rs.getString("mat_tip_eval")
        );
        
        // Creare nota
        Nota nota = new Nota(
            rs.getLong("id"),
            student,
            materie,
            rs.getDouble("valoare"),
            rs.getDate("data_examen").toLocalDate(),
            rs.getString("tip_evaluare"),
            rs.getString("observatii")
        );
        
        return nota;
    }
}