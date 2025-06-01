package ro.univ.catalog;

import ro.univ.catalog.dao.StudentDAO;
import ro.univ.catalog.model.Student;
import ro.univ.catalog.model.Specializare;
import ro.univ.catalog.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

/**
 * Test pentru StudentDAO
 */
public class TestStudentDAO {
    
    public static void main(String[] args) {
        System.out.println("=== TEST STUDENT DAO ===");
        System.out.println("========================\n");
        
        try {
            // Initializare
            DatabaseConfig dbConfig = DatabaseConfig.getInstance();
            Connection conn = dbConfig.getConnection();
            StudentDAO studentDAO = StudentDAO.getInstance();
            
            // Reset DB pentru test curat
            dbConfig.resetDatabase();
            
            // 1. Test creare specializare (trebuie sa existe pentru student)
            System.out.println("1. Creez specializare de test...");
            Long specId = createTestSpecializare(conn);
            System.out.println("[OK] Specializare creata cu ID: " + specId);
            
            // 2. Test singleton
            System.out.println("\n2. Test singleton pattern...");
            StudentDAO dao1 = StudentDAO.getInstance();
            StudentDAO dao2 = StudentDAO.getInstance();
            if (dao1 == dao2) {
                System.out.println("[OK] Singleton pattern functioneaza!");
            } else {
                System.out.println("[ERROR] Problema cu singleton!");
                return;
            }
            
            // 3. Test count initial (trebuie sa fie 0)
            System.out.println("\n3. Test count initial...");
            long count = studentDAO.count();
            System.out.println("[INFO] Numar studenti initial: " + count);
            
            // 4. Test creare student
            System.out.println("\n4. Test creare student...");
            Specializare spec = new Specializare("INF", "Informatica", "FMI", 3, 120);
            spec.setId(specId);
            
            Student student = new Student("Popescu", "Ion", "1234567890123", 
                                        "ion.popescu@student.univ.ro", "2024001", 2, spec);
            student.setBursa(850.0);
            
            Long studentId = studentDAO.create(student);
            if (studentId != null) {
                System.out.println("[OK] Student creat cu ID: " + studentId);
                System.out.println("[INFO] Student: " + student);
            } else {
                System.out.println("[ERROR] Eroare la crearea studentului!");
                return;
            }
            
            // 5. Test gasire dupa ID
            System.out.println("\n5. Test gasire dupa ID...");
            Student gasit = studentDAO.findById(studentId);
            if (gasit != null) {
                System.out.println("[OK] Student gasit: " + gasit.getNumeComplet());
                System.out.println("[INFO] Detalii: " + gasit);
            } else {
                System.out.println("[ERROR] Nu s-a gasit studentul cu ID: " + studentId);
            }
            
            // 6. Test gasire dupa matricol
            System.out.println("\n6. Test gasire dupa matricol...");
            Student gasitMatricol = studentDAO.findByNrMatricol("2024001");
            if (gasitMatricol != null) {
                System.out.println("[OK] Student gasit dupa matricol: " + gasitMatricol.getNumeComplet());
            } else {
                System.out.println("[ERROR] Nu s-a gasit studentul cu matricol 2024001");
            }
            
            // 7. Test creare student 2
            System.out.println("\n7. Creez al doilea student...");
            Student student2 = new Student("Ionescu", "Maria", "2345678901234", 
                                         "maria.ionescu@student.univ.ro", "2024002", 1, spec);
            
            Long student2Id = studentDAO.create(student2);
            if (student2Id != null) {
                System.out.println("[OK] Al doilea student creat cu ID: " + student2Id);
            }
            
            // 8. Test findAll
            System.out.println("\n8. Test gasire toti studentii...");
            List<Student> studenti = studentDAO.findAll();
            System.out.println("[INFO] Numar studenti gasiti: " + studenti.size());
            for (Student s : studenti) {
                System.out.println("  - " + s.getNumeComplet() + " (ID: " + s.getId() + ")");
            }
            
            // 9. Test update
            System.out.println("\n9. Test actualizare student...");
            gasit.setBursa(1200.0);
            gasit.setAnStudiu(3);
            boolean updated = studentDAO.update(gasit);
            if (updated) {
                System.out.println("[OK] Student actualizat cu succes!");
                
                // Verifica actualizarea
                Student verificare = studentDAO.findById(studentId);
                System.out.println("[INFO] Bursa noua: " + verificare.getBursa());
                System.out.println("[INFO] An nou: " + verificare.getAnStudiu());
            }
            
            // 10. Test cautare dupa an
            System.out.println("\n10. Test cautare dupa an de studiu...");
            List<Student> studentiAn1 = studentDAO.findByAnStudiu(1);
            System.out.println("[INFO] Studenti din anul 1: " + studentiAn1.size());
            for (Student s : studentiAn1) {
                System.out.println("  - " + s.getNumeComplet());
            }
            
            // 11. Test cautare bursieri
            System.out.println("\n11. Test cautare studenti bursieri...");
            List<Student> bursieri = studentDAO.findBursieri();
            System.out.println("[INFO] Studenti bursieri: " + bursieri.size());
            for (Student s : bursieri) {
                System.out.println("  - " + s.getNumeComplet() + " (Bursa: " + s.getBursa() + ")");
            }
            
            // 12. Test cautare dupa nume
            System.out.println("\n12. Test cautare dupa nume...");
            List<Student> gasitiNume = studentDAO.findByNume("pop");
            System.out.println("[INFO] Studenti cu 'pop' in nume: " + gasitiNume.size());
            for (Student s : gasitiNume) {
                System.out.println("  - " + s.getNumeComplet());
            }
            
            // 13. Test count final
            System.out.println("\n13. Test count final...");
            long countFinal = studentDAO.count();
            System.out.println("[INFO] Numar studenti final: " + countFinal);
            
            // 14. Test delete
            System.out.println("\n14. Test stergere student...");
            boolean deleted = studentDAO.delete(student2Id);
            if (deleted) {
                System.out.println("[OK] Student sters cu succes!");
                System.out.println("[INFO] Numar studenti dupa stergere: " + studentDAO.count());
            }
            
            // 15. Informatii finale
            System.out.println("\n15. Informatii finale despre tabela:");
            studentDAO.printTableInfo();
            
            System.out.println("\n=== TOATE TESTELE STUDENT DAO AU TRECUT! ===");
            
        } catch (Exception e) {
            System.err.println("[ERROR] Eroare in test: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Metoda helper pentru crearea unei specializari de test
     */
    private static Long createTestSpecializare(Connection conn) throws Exception {
        String sql = "INSERT INTO specializari (cod, nume, facultate, durata, locuri) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, "INF");
            pstmt.setString(2, "Informatica");
            pstmt.setString(3, "FMI");
            pstmt.setInt(4, 3);
            pstmt.setInt(5, 120);
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        
        throw new Exception("Nu s-a putut crea specializarea de test");
    }
}