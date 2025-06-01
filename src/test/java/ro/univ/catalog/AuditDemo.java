package ro.univ.catalog;

import ro.univ.catalog.service.AuditService;
import ro.univ.catalog.dao.*;
import ro.univ.catalog.model.*;
import ro.univ.catalog.config.DatabaseConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.sql.SQLException;

/**
 * Demo pentru AuditService - demonstrează logging CSV enterprise
 * Rulează operații complete și generează audit trail complet
 * 
 * @author Robert Sirbu
 * @version 2.0
 */
public class AuditDemo {
    
    public static void main(String[] args) {
        System.out.println("=== DEMO AUDIT SERVICE ENTERPRISE ===");
        System.out.println("=====================================\n");
        
        try {
            // Enable verbose logging pentru demo
            System.setProperty("audit.verbose", "true");
            
            // Initializare sistem
            DatabaseConfig dbConfig = DatabaseConfig.getInstance();
            AuditService auditService = AuditService.getInstance();
            
            // Reset pentru demo curat
            dbConfig.resetDatabase();
            
            System.out.println("1. ==> SISTEM INITIALIZAT CU AUDIT LOGGING\n");
            
            // ===== DEMO OPERAȚII CRUD CU AUDIT =====
            System.out.println("2. ==> DEMO OPERAȚII CRUD CU AUDIT COMPLET\n");
            
            // 2.1 Creare entități de bază cu audit
            demonstreazaCreareEntitati();
            
            // 2.2 Operații complexe cu audit
            demonstreazaOperatiiComplexe();
            
            // 2.3 Erori simulate pentru audit
            demonstreazaGestioneaErorilor();
            
            // ===== ANALIZA AUDIT TRAIL =====
            System.out.println("\n3. ==> ANALIZA AUDIT TRAIL GENERAT\n");
            
            auditService.printAuditStatistics();
            
            // ===== AFIȘARE CONȚINUT CSV =====
            System.out.println("\n4. ==> CONȚINUTUL FIȘIERULUI DE AUDIT CSV\n");
            afiseazaContinutCSV(auditService);
            
            // ===== DEMO FEATURES ENTERPRISE =====
            System.out.println("\n5. ==> FEATURES ENTERPRISE\n");
            
            // Backup audit
            auditService.createBackup();
            
            // Testare rotație fișier
            System.out.println("Verificare rotație automată fișier audit...");
            auditService.rotateAuditFileIfNeeded();
            
            // Statistici finale
            System.out.println("\n6. ==> REZULTATE FINALE\n");
            System.out.println("Audit trail complet generat!");
            System.out.println("CSV formatat corect pentru import în Excel/DB");
            System.out.println("Backup automatizat creat!");
            System.out.println("Thread-safe operations implemented!");
            System.out.println("Enterprise monitoring ready!");
            
            System.out.println("\nLocația fișierelor:");
            System.out.println("   Audit CSV: " + auditService.getAuditFilePath());
            System.out.println("   Director audit: data/audit/");
            
            // Graceful shutdown
            auditService.shutdown();
            
        } catch (Exception e) {
            System.err.println("[ERROR] Eroare în demo audit: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void demonstreazaCreareEntitati() {
        System.out.println("Creez entități cu audit logging...");
        
        try {
            // Specializări
            SpecializareDAO specDAO = SpecializareDAO.getInstance();
            Specializare informatica = new Specializare("INF", "Informatica", "FMI", 3, 120);
            Specializare matematica = new Specializare("MAT", "Matematica", "FMI", 3, 80);
            
            Long infId = specDAO.create(informatica);
            Long matId = specDAO.create(matematica);
            
            // Departamente  
            DepartamentDAO deptDAO = DepartamentDAO.getInstance();
            Departament depInf = new Departament("DINF", "Departamentul de Informatica", 
                "FMI", "Prof. Dr. Ion Popescu");
            Departament depMat = new Departament("DMAT", "Departamentul de Matematica", 
                "FMI", "Prof. Dr. Maria Ionescu");
            
            Long dinfId = deptDAO.create(depInf);
            Long dmatId = deptDAO.create(depMat);
            
            // Profesori cu audit enhanced
            ProfesorDAO profDAO = ProfesorDAO.getInstance();
            Profesor prof1 = new Profesor("Popescu", "Ion", "1234567890123", 
                "ion.popescu@univ.ro", depInf, "Prof. Dr.", 8500.0);
            Profesor prof2 = new Profesor("Ionescu", "Maria", "2345678901234", 
                "maria.ionescu@univ.ro", depMat, "Conf. Dr.", 7200.0);
            
            Long prof1Id = profDAO.create(prof1);
            Long prof2Id = profDAO.create(prof2);
            
            // Studenți cu audit enhanced (folosește StudentDAO cu audit)
            StudentDAO studDAO = StudentDAO.getInstance();
            Student stud1 = new Student("Andreescu", "Elena", "5678901234567", 
                "elena.andreescu@student.univ.ro", "2024001", 2, informatica);
            stud1.setBursa(850.0);
            
            Student stud2 = new Student("Marinescu", "Bogdan", "6789012345678", 
                "bogdan.marinescu@student.univ.ro", "2024002", 1, informatica);
            
            Long stud1Id = studDAO.create(stud1);
            Long stud2Id = studDAO.create(stud2);
            
            System.out.println("Entități create cu audit logging complet!\n");
            
        } catch (Exception e) {
            System.err.println("Eroare în crearea entităților: " + e.getMessage());
        }
    }
    
    private static void demonstreazaOperatiiComplexe() {
        System.out.println("Demonstrez operații complexe cu audit...");
        
        AuditService audit = AuditService.getInstance();
        StudentDAO studDAO = StudentDAO.getInstance();
        
        try {
            // Căutări complexe
            System.out.println("  • Căutare studenți bursieri...");
            List<Student> bursieri = studDAO.findBursieri();
            
            System.out.println("  • Căutare studenți anul 1...");
            List<Student> an1 = studDAO.findByAnStudiu(1);
            
            System.out.println("  • Căutare după nume...");
            List<Student> cautareNume = studDAO.findByNume("elena");
            
            // Operații business cu audit special
            audit.logSuccess(AuditService.AuditAction.CALCULEAZA_MEDIE_STUDENT, 
                "Business", null, "Media calculată pentru Elena: 9.25");
            
            audit.logSuccess(AuditService.AuditAction.ASIGNEAZA_PROFESOR_MATERIE, 
                "Business", null, "Profesor Popescu asignat la POO");
            
            audit.logInfo(AuditService.AuditAction.GENERATE_REPORT, 
                "Generated student scholarship report");
            
            System.out.println("Operații complexe completate cu audit!\n");
            
        } catch (Exception e) {
            audit.logError(AuditService.AuditAction.FIND_STUDENT, 
                "Student", "Error in complex operations demo", e);
        }
    }
    
    private static void demonstreazaGestioneaErorilor() {
        System.out.println("Demonstrez gestionarea erorilor în audit...");
        
        AuditService audit = AuditService.getInstance();
        StudentDAO studDAO = StudentDAO.getInstance();
        
        try {
            // Simulez erori pentru audit trail complet
            
            // 1. Căutare student inexistent
            System.out.println("  • Căutare student inexistent...");
            Student inexistent = studDAO.findById(999L);
            
            // 2. Simulare eroare de business
            audit.logWarning(AuditService.AuditAction.UPDATE_STUDENT, 
                "Student", 1L, "Attempted to set invalid scholarship amount");
            
            // 3. Simulare eroare de acces
            audit.logError(AuditService.AuditAction.DELETE_STUDENT, 
                "Student", "Access denied - insufficient permissions", 
                new SecurityException("User not authorized"));
            
            // 4. Simulare eroare de sistem
            audit.logError(AuditService.AuditAction.DATABASE_INIT, 
                "System", "Database connection timeout", 
                new SQLException("Connection timeout after 30s"));
            
            System.out.println("Erori simulate pentru audit trail complet!\n");
            
        } catch (Exception e) {
            audit.logError(AuditService.AuditAction.FIND_STUDENT, 
                "System", "Unexpected error in demo", e);
        }
    }
    
    private static void afiseazaContinutCSV(AuditService auditService) {
        try {
            String auditFilePath = auditService.getAuditFilePath();
            List<String> lines = Files.readAllLines(Paths.get(auditFilePath));
            
            System.out.println(" CONȚINUT AUDIT.CSV (" + lines.size() + " linii):");
            System.out.println("================================================");
            
            // Afișează primele 20 de linii pentru demo
            int maxLines = Math.min(lines.size(), 20);
            for (int i = 0; i < maxLines; i++) {
                System.out.printf("[%02d] %s%n", i + 1, lines.get(i));
            }
            
            if (lines.size() > 20) {
                System.out.println("... (" + (lines.size() - 20) + " linii suplimentare)");
            }
            
            System.out.println("================================================");
            
            // Analiză rapidă
            long successCount = lines.stream()
                .skip(1) // Skip header
                .mapToLong(line -> line.contains(",SUCCESS") ? 1 : 0)
                .sum();
            
            long errorCount = lines.stream()
                .skip(1)
                .mapToLong(line -> line.contains(",ERROR") ? 1 : 0)
                .sum();
            
            long warningCount = lines.stream()
                .skip(1)
                .mapToLong(line -> line.contains(",WARNING") ? 1 : 0)
                .sum();
            
            System.out.println("\nANALIZA RAPIDA:");
            System.out.println("   SUCCESS: " + successCount);
            System.out.println("   WARNING: " + warningCount);
            System.out.println("   ERROR: " + errorCount);
            System.out.println("   TOTAL: " + (lines.size() - 1) + " evenimente");
            
        } catch (IOException e) {
            System.err.println("Nu pot citi fișierul de audit: " + e.getMessage());
        }
    }
}