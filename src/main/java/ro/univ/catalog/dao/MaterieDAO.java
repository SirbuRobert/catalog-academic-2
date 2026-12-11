package ro.univ.catalog.dao;

import ro.univ.catalog.model.Materie;
import ro.univ.catalog.model.Profesor;
import ro.univ.catalog.model.Departament;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pentru entitatea Materie
 * Implementeaza operatiile CRUD si cautari specifice pentru materii
 * Pattern Singleton pentru instanta unica
 * 
 * @author Robert Sirbu
 * @version 2.0
 */
public class MaterieDAO extends GenericDAO<Materie> {
    
    private static MaterieDAO instance;
    
    /**
     * Constructor privat pentru pattern Singleton
     */
    private MaterieDAO() {
        super();
    }
    
    /**
     * Returneaza instanta singleton
     */
    public static synchronized MaterieDAO getInstance() {
        if (instance == null) {
            instance = new MaterieDAO();
        }
        return instance;
    }
    
    @Override
    protected String getTableName() {
        return "materii";
    }
    
    // ===== IMPLEMENTARE OPERATII CRUD =====
    
    @Override
    public Long create(Materie materie) {
        String sql = "INSERT INTO materii (cod, nume, credite, an_studiu, profesor_id, tip_evaluare) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, materie.getCod());
            pstmt.setString(2, materie.getNume());
            pstmt.setInt(3, materie.getCredite());
            pstmt.setInt(4, materie.getAnStudiu());
            
            // Profesor poate fi null
            if (materie.getProfesor() != null) {
                pstmt.setObject(5, materie.getProfesor().getId(), Types.BIGINT);
            } else {
                pstmt.setNull(5, Types.BIGINT);
            }
            
            pstmt.setString(6, materie.getTipEvaluare());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Crearea materiei a esuat, nicio linie afectata.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    materie.setId(id); // Setam ID-ul in obiect
                    System.out.println("[DAO] Materie creata cu ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Crearea materiei a esuat, nu s-a generat ID.");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la crearea materiei: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Materie findById(Long id) {
        String sql = "SELECT m.*, " +
                    "p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM materii m " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE m.id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMaterie(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea materiei cu ID " + id + ": " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public List<Materie> findAll() {
        List<Materie> materii = new ArrayList<>();
        String sql = "SELECT m.*, " +
                    "p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM materii m " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "ORDER BY m.an_studiu, m.nume";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                materii.add(mapResultSetToMaterie(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea tuturor materiilor: " + e.getMessage());
        }
        
        return materii;
    }
    
    @Override
    public boolean update(Materie materie) {
        String sql = "UPDATE materii SET cod = ?, nume = ?, credite = ?, an_studiu = ?, " +
                    "profesor_id = ?, tip_evaluare = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, materie.getCod());
            pstmt.setString(2, materie.getNume());
            pstmt.setInt(3, materie.getCredite());
            pstmt.setInt(4, materie.getAnStudiu());
            
            // Profesor poate fi null
            if (materie.getProfesor() != null) {
                pstmt.setObject(5, materie.getProfesor().getId(), Types.BIGINT);
            } else {
                pstmt.setNull(5, Types.BIGINT);
            }
            
            pstmt.setString(6, materie.getTipEvaluare());
            pstmt.setObject(7, materie.getId(), Types.BIGINT);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Materie actualizata: " + materie.getNume());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la actualizarea materiei: " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        // Verificam mai intai daca exista note pentru materie
        if (hasNote(id)) {
            System.err.println("[WARNING] Nu pot sterge materia cu ID " + id + 
                             " - exista note asociate!");
            return false;
        }
        
        String sql = "DELETE FROM materii WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("[DAO] Materie stearsa cu ID: " + id);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la stergerea materiei cu ID " + id + ": " + e.getMessage());
        }
        
        return false;
    }
    
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM materii";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la numararea materiilor: " + e.getMessage());
        }
        
        return 0;
    }
    
    // ===== METODE DE CAUTARE SPECIFICE =====
    
    /**
     * Cauta materie dupa cod
     */
    public Materie findByCod(String cod) {
        String sql = "SELECT m.*, " +
                    "p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM materii m " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE m.cod = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cod);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMaterie(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea materiei cu cod " + cod + ": " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Cauta materii dupa anul de studiu
     */
    public List<Materie> findByAnStudiu(int an) {
        List<Materie> materii = new ArrayList<>();
        String sql = "SELECT m.*, " +
                    "p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM materii m " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE m.an_studiu = ? " +
                    "ORDER BY m.nume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, an);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    materii.add(mapResultSetToMaterie(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea materiilor din anul " + an + ": " + e.getMessage());
        }
        
        return materii;
    }
    
    /**
     * Cauta materii predate de un profesor
     */
    public List<Materie> findByProfesor(Long profesorId) {
        List<Materie> materii = new ArrayList<>();
        String sql = "SELECT m.*, " +
                    "p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM materii m " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE m.profesor_id = ? " +
                    "ORDER BY m.an_studiu, m.nume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, profesorId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    materii.add(mapResultSetToMaterie(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea materiilor pentru profesorul " + 
                             profesorId + ": " + e.getMessage());
        }
        
        return materii;
    }
    
    /**
     * Cauta materii fara profesor asignat
     */
    public List<Materie> findFaraProfesor() {
        List<Materie> materii = new ArrayList<>();
        String sql = "SELECT * FROM materii WHERE profesor_id IS NULL ORDER BY an_studiu, nume";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Materie materie = new Materie(
                    rs.getLong("id"),
                    rs.getString("cod"),
                    rs.getString("nume"),
                    rs.getInt("credite"),
                    rs.getInt("an_studiu"),
                    null, // fara profesor
                    rs.getString("tip_evaluare")
                );
                materii.add(materie);
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la gasirea materiilor fara profesor: " + e.getMessage());
        }
        
        return materii;
    }
    
    /**
     * Cauta materii dupa tipul de evaluare
     */
    public List<Materie> findByTipEvaluare(String tipEvaluare) {
        List<Materie> materii = new ArrayList<>();
        String sql = "SELECT m.*, " +
                    "p.nume as prof_nume, p.prenume as prof_prenume, p.cnp as prof_cnp, " +
                    "p.email as prof_email, p.grad, p.salariu, " +
                    "d.cod as dept_cod, d.nume as dept_nume, d.facultate, d.sef " +
                    "FROM materii m " +
                    "LEFT JOIN profesori p ON m.profesor_id = p.id " +
                    "LEFT JOIN departamente d ON p.departament_id = d.id " +
                    "WHERE m.tip_evaluare = ? " +
                    "ORDER BY m.an_studiu, m.nume";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, tipEvaluare);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    materii.add(mapResultSetToMaterie(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la cautarea materiilor cu tip evaluare " + 
                             tipEvaluare + ": " + e.getMessage());
        }
        
        return materii;
    }
    
    // ===== METODE UTILITARE =====
    
    /**
     * Verifica daca materia are note asociate
     */
    private boolean hasNote(Long materieId) {
        String sql = "SELECT COUNT(*) FROM note WHERE materie_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, materieId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("[ERROR] Eroare la verificarea notelor pentru materia " + 
                             materieId + ": " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Mapare ResultSet la obiect Materie
     */
    private Materie mapResultSetToMaterie(ResultSet rs) throws SQLException {
        Profesor profesor = null;
        
        // Construim profesorul doar daca exista
        if (rs.getLong("profesor_id") != 0) {
            Departament dept = new Departament(
                rs.getString("dept_cod"),
                rs.getString("dept_nume"),
                rs.getString("facultate"),
                rs.getString("sef")
            );
            dept.setId(rs.getLong("profesor_id")); // Folosim profesor_id ca referinta
            
            profesor = new Profesor(
                rs.getLong("profesor_id"),
                rs.getString("prof_nume"),
                rs.getString("prof_prenume"),
                rs.getString("prof_cnp"),
                rs.getString("prof_email"),
                dept,
                rs.getString("grad"),
                rs.getDouble("salariu")
            );
        }
        
        Materie materie = new Materie(
            rs.getLong("id"),
            rs.getString("cod"),
            rs.getString("nume"),
            rs.getInt("credite"),
            rs.getInt("an_studiu"),
            profesor,
            rs.getString("tip_evaluare")
        );
        
        return materie;
    }
}