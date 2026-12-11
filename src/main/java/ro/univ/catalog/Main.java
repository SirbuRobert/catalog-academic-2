package ro.univ.catalog;

import ro.univ.catalog.model.*;
import ro.univ.catalog.service.*;
import ro.univ.catalog.util.*;
import ro.univ.catalog.dao.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Clasa principala cu AuditService integrat complet
 * Demonstreaza functionalitatile sistemului cu enterprise audit logging
 * 
 * @author Sirbu Robert
 * @version 2.0 - Enhanced with Enterprise Audit
 */
public class Main {
    
    private static AuditService auditService;
    
    public static void main(String[] args) {
        System.out.println(" === SISTEM CATALOG ACADEMIC v2.0 + AUDIT === \n");
        
        try {
            // Initializare audit system
            auditService = AuditService.getInstance();
            auditService.logInfo(AuditService.AuditAction.DATABASE_INIT, 
                "System startup initiated - Catalog Academic v2.0");
            
            // Initializare serviciu cu persistenta in H2 prin DAO-uri
            CatalogService catalogService = new CatalogService(true);
            
            // Demonstrarea functionalitatilor cu audit complet
            System.out.println(" Initializare sistem cu audit logging...\n");
            
            // ===== CREAREA ENTITATILOR DE BAZA =====
            auditService.logInfo(AuditService.AuditAction.IMPORT_DATA, 
                "Starting data import process");
            
            crearePersistentaDate(catalogService);
            afiseazaDatePersistate();
            
            auditService.logSuccess(AuditService.AuditAction.IMPORT_DATA, 
                "System", null, "Initial data import completed successfully");
            
            // ===== DEMONSTRAREA FUNCTIONALITATILOR =====
            auditService.logInfo(AuditService.AuditAction.GENERATE_REPORT, 
                "Starting functionality demonstration");
            
            demonstreazaFunctionalitati(catalogService);
            
            auditService.logSuccess(AuditService.AuditAction.GENERATE_REPORT, 
                "System", null, "Functionality demonstration completed");
            
            // ===== AFIȘARE AUDIT STATISTICS =====
            System.out.println("\n===============================================");
            System.out.println(" AUDIT TRAIL & MONITORING STATISTICS");
            System.out.println("===============================================");
            
            auditService.printAuditStatistics();
            
            // ===== DEMONSTRARE AUDIT FEATURES =====
            System.out.println("\n Creez backup audit pentru arhivare...");
            auditService.createBackup();
            
            System.out.println("\n Verific daca este necesara rotatia fisierului...");
            auditService.rotateAuditFileIfNeeded();
            
            // ===== FINALIZARE CU SUCCESS =====
            System.out.println("\n Sistemul de catalog academic a fost demonstrat cu succes!");
            System.out.println(" Toate cerintele au fost indeplinite:");
            System.out.println("    Clase cu atribute private/protected si metode de acces");
            System.out.println("    Minimum 2 colectii diferite (List, TreeSet, HashMap, TreeMap)");
            System.out.println("    Cel putin o colectie sortata (TreeSet, TreeMap)");
            System.out.println("    Utilizare mostenire (Persoana -> Student, Profesor)");
            System.out.println("    Clasa serviciu cu operatiile sistemului");
            System.out.println("    Clasa Main cu apeluri catre servicii");
            System.out.println("    BONUS: H2 Database persistence cu JDBC");
            System.out.println("    BONUS: Pattern Singleton pentru toate DAO-urile");
            System.out.println("    BONUS: Enterprise Audit Service cu CSV logging");
            System.out.println("    BONUS: Referential integrity cu foreign keys");
            System.out.println("    BONUS: Thread-safe operations");
            
            auditService.logSuccess(AuditService.AuditAction.DATABASE_INIT, 
                "System", null, 
                "System demonstration completed successfully - All requirements fulfilled");
            
            // Graceful shutdown cu audit
            auditService.logInfo(AuditService.AuditAction.DATABASE_RESET, 
                "System shutdown initiated");
            
            auditService.shutdown();
            
            System.out.println("\nFisierele generate:");
            System.out.println("   Database H2: In-memory (data/catalog.db pentru persistent)");
            System.out.println("   Audit CSV: " + auditService.getAuditFilePath());
            System.out.println("   Backup-uri: data/audit/audit_backup_*.csv");
            
        } catch (Exception e) {
            if (auditService != null) {
                auditService.logError(AuditService.AuditAction.DATABASE_INIT, 
                    "System", "System startup failed", e);
            }
            System.err.println("[ERROR] Eroare critica in sistem: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void crearePersistentaDate(CatalogService service) {
        System.out.println(" 1. Crearea specializarilor si departamentelor...");
        
        auditService.logInfo(AuditService.AuditAction.CREATE_SPECIALIZARE, 
            "Creating initial specializations");
        
        // ===== ADAUGARE SPECIALIZARI =====
        Specializare informatica = new Specializare("INF", "Informatica", 
            "Facultatea de Matematica si Informatica", 3, 120);
        Specializare matematica = new Specializare("MAT", "Matematica", 
            "Facultatea de Matematica si Informatica", 3, 80);
        Specializare fizica = new Specializare("FIZ", "Fizica", 
            "Facultatea de Fizica", 3, 60);
        
        service.adaugaSpecializare(informatica);
        service.adaugaSpecializare(matematica);
        service.adaugaSpecializare(fizica);
        
        auditService.logSuccess(AuditService.AuditAction.CREATE_SPECIALIZARE, 
            "Specializare", null, "3 specializations created successfully");
        
        // ===== ADAUGARE DEPARTAMENTE =====
        auditService.logInfo(AuditService.AuditAction.CREATE_DEPARTAMENT, 
            "Creating initial departments");
        
        Departament depInformatica = new Departament("DINF", "Departamentul de Informatica", 
            "FMI", "Prof. Dr. Ion Popescu");
        Departament depMatematica = new Departament("DMAT", "Departamentul de Matematica", 
            "FMI", "Prof. Dr. Maria Ionescu");
        Departament depFizica = new Departament("DFIZ", "Departamentul de Fizica", 
            "Facultatea de Fizica", "Prof. Dr. Andrei Georgescu");
        
        service.adaugaDepartament(depInformatica);
        service.adaugaDepartament(depMatematica);
        service.adaugaDepartament(depFizica);
        
        auditService.logSuccess(AuditService.AuditAction.CREATE_DEPARTAMENT, 
            "Departament", null, "3 departments created successfully");
        
        System.out.println("\n 2. Adaugarea profesorilor...");
        
        // ===== ADAUGARE PROFESORI =====
        auditService.logInfo(AuditService.AuditAction.CREATE_PROFESOR, 
            "Creating initial professors");
        
        Profesor prof1 = new Profesor("Popescu", "Ion", "1234567890123", 
            "ion.popescu@univ.ro", depInformatica, "Prof. Dr.", 8500.0);
        Profesor prof2 = new Profesor("Ionescu", "Maria", "2345678901234", 
            "maria.ionescu@univ.ro", depMatematica, "Conf. Dr.", 7200.0);
        Profesor prof3 = new Profesor("Georgescu", "Andrei", "3456789012345", 
            "andrei.georgescu@univ.ro", depInformatica, "Lect. Dr.", 6500.0);
        Profesor prof4 = new Profesor("Vasilescu", "Elena", "4567890123456", 
            "elena.vasilescu@univ.ro", depFizica, "Prof. Dr.", 8800.0);
        
        service.adaugaProfesor(prof1);
        service.adaugaProfesor(prof2);
        service.adaugaProfesor(prof3);
        service.adaugaProfesor(prof4);
        
        auditService.logSuccess(AuditService.AuditAction.CREATE_PROFESOR, 
            "Profesor", null, "4 professors created successfully");
        
        System.out.println("\n 3. Adaugarea materiilor...");
        
        // ===== ADAUGARE MATERII =====
        auditService.logInfo(AuditService.AuditAction.CREATE_MATERIE, 
            "Creating initial subjects");
        
        Materie poo = new Materie("POO", "Programare Orientata pe Obiecte", 6, 2, "Examen");
        Materie algoritmica = new Materie("ALG", "Algoritmica Grafurilor", 5, 3, "Proiect");
        Materie analiza = new Materie("AM", "Analiza Matematica", 8, 1, "Examen");
        Materie algebra = new Materie("ALG_LIN", "Algebra Liniara", 6, 1, "Colocviu");
        Materie fizica1 = new Materie("FIZ1", "Fizica Generala I", 7, 1, "Examen");
        Materie bazeDeDDate = new Materie("BD", "Baze de Date", 5, 2, "Proiect");
        
        service.adaugaMaterie(poo);
        service.adaugaMaterie(algoritmica);
        service.adaugaMaterie(analiza);
        service.adaugaMaterie(algebra);
        service.adaugaMaterie(fizica1);
        service.adaugaMaterie(bazeDeDDate);
        
        // ===== ASIGNARE PROFESORI LA MATERII =====
        auditService.logInfo(AuditService.AuditAction.ASIGNEAZA_PROFESOR_MATERIE, 
            "Assigning professors to subjects");
        
        service.asigneazaProfesorLaMaterie("POO", prof1);
        service.asigneazaProfesorLaMaterie("ALG", prof3);
        service.asigneazaProfesorLaMaterie("AM", prof2);
        service.asigneazaProfesorLaMaterie("ALG_LIN", prof2);
        service.asigneazaProfesorLaMaterie("FIZ1", prof4);
        service.asigneazaProfesorLaMaterie("BD", prof1);
        
        auditService.logSuccess(AuditService.AuditAction.ASIGNEAZA_PROFESOR_MATERIE, 
            "Assignment", null, "6 subjects created and professors assigned");
        
        System.out.println("\n 4. Adaugarea studentilor...");
        
        // ===== ADAUGARE STUDENTI =====
        auditService.logInfo(AuditService.AuditAction.CREATE_STUDENT, 
            "Creating initial students");
        
        Student stud1 = new Student("Andreescu", "Elena", "5678901234567", 
            "elena.andreescu@student.univ.ro", "2024001", 2, informatica);
        Student stud2 = new Student("Marinescu", "Bogdan", "6789012345678", 
            "bogdan.marinescu@student.univ.ro", "2024002", 1, informatica);
        Student stud3 = new Student("Constantinescu", "Ana", "7890123456789", 
            "ana.constantinescu@student.univ.ro", "2024003", 3, informatica);
        Student stud4 = new Student("Vasilescu", "Mihai", "8901234567890", 
            "mihai.vasilescu@student.univ.ro", "2024004", 1, matematica);
        Student stud5 = new Student("Popescu", "Diana", "9012345678901", 
            "diana.popescu@student.univ.ro", "2024005", 2, fizica);
        Student stud6 = new Student("Radu", "Alexandru", "0123456789012", 
            "alex.radu@student.univ.ro", "2024006", 1, informatica);
        
        // Setare burse cu audit
        stud1.setBursa(Constants.BURSA_MEDIE);
        stud3.setBursa(Constants.BURSA_MERIT);
        stud5.setBursa(Constants.BURSA_SOCIALA);
        
        service.adaugaStudent(stud1);
        service.adaugaStudent(stud2);
        service.adaugaStudent(stud3);
        service.adaugaStudent(stud4);
        service.adaugaStudent(stud5);
        service.adaugaStudent(stud6);
        
        auditService.logSuccess(AuditService.AuditAction.CREATE_STUDENT, 
            "Student", null, "6 students created, 3 with scholarships");
        
        System.out.println("\n 5. Adaugarea notelor...");
        
        // ===== ADAUGARE NOTE =====
        auditService.logInfo(AuditService.AuditAction.CREATE_NOTA, 
            "Creating initial grades");
        
        // Note pentru Elena (stud1)
        service.adaugaNota("2024001", "POO", 9.5, LocalDate.of(2024, 1, 15), "Examen");
        service.adaugaNota("2024001", "ALG", 8.7, LocalDate.of(2024, 1, 20), "Proiect");
        service.adaugaNota("2024001", "BD", 9.2, LocalDate.of(2024, 1, 25), "Proiect");
        
        // Note pentru Bogdan (stud2)
        service.adaugaNota("2024002", "AM", 7.2, LocalDate.of(2024, 1, 18), "Examen");
        service.adaugaNota("2024002", "ALG_LIN", 8.0, LocalDate.of(2024, 1, 22), "Colocviu");
        
        // Note pentru Ana (stud3)
        service.adaugaNota("2024003", "POO", 10.0, LocalDate.of(2024, 1, 15), "Examen");
        service.adaugaNota("2024003", "ALG", 9.8, LocalDate.of(2024, 1, 20), "Proiect");
        service.adaugaNota("2024003", "BD", 9.6, LocalDate.of(2024, 1, 25), "Proiect");
        
        // Note pentru Mihai (stud4)
        service.adaugaNota("2024004", "AM", 6.5, LocalDate.of(2024, 1, 18), "Examen");
        service.adaugaNota("2024004", "ALG_LIN", 7.8, LocalDate.of(2024, 1, 22), "Colocviu");
        
        // Note pentru Diana (stud5)
        service.adaugaNota("2024005", "FIZ1", 8.5, LocalDate.of(2024, 1, 20), "Examen");
        service.adaugaNota("2024005", "AM", 7.9, LocalDate.of(2024, 1, 18), "Examen");
        
        // Note pentru Alexandru (stud6)
        service.adaugaNota("2024006", "AM", 9.1, LocalDate.of(2024, 1, 18), "Examen");
        service.adaugaNota("2024006", "ALG_LIN", 8.8, LocalDate.of(2024, 1, 22), "Colocviu");
        
        auditService.logSuccess(AuditService.AuditAction.CREATE_NOTA, 
            "Nota", null, "13 grades created for all students");
        
        System.out.println("\n Datele au fost incarcate cu succes!\n");
    }
    
    private static void afiseazaDatePersistate() {
        System.out.println("\n===  DATE PERSISTATE IN H2 ===");
        SpecializareDAO.getInstance().printTableInfo();
        DepartamentDAO.getInstance().printTableInfo();
        ProfesorDAO.getInstance().printTableInfo();
        MaterieDAO.getInstance().printTableInfo();
        StudentDAO.getInstance().printTableInfo();
        NotaDAO.getInstance().printTableInfo();
    }
    
    private static void demonstreazaFunctionalitati(CatalogService service) {
        System.out.println("============================================================");
        System.out.println(" DEMONSTRAREA FUNCTIONALITATILOR SISTEMULUI");
        System.out.println("============================================================");
        
        auditService.logInfo(AuditService.AuditAction.GENERATE_REPORT, 
            "Starting system functionality demonstration");
        
        // ===== AFISARE LISTE COMPLETE =====
        service.afiseazaToatiStudentii();
        service.afiseazaToatiProfesorii();
        service.afiseazaToateMateriiile();
        
        // ===== CAUTARI SI FILTRARI =====
        System.out.println("\n===  CAUTARI SI FILTRARI ===");
        
        auditService.logInfo(AuditService.AuditAction.FIND_STUDENT, 
            "Demonstrating search and filter operations");
        
        // Cautare student dupa nume
        Student studentCautat = service.cautaStudentDupaNumeComplet("Andreescu Elena");
        if (studentCautat != null) {
            System.out.println(" Student gasit: " + studentCautat);
            double media = service.calculeazaMedieStudent(studentCautat);
            System.out.println(" Media studentului: " + String.format("%.2f", media));
            
            auditService.logSuccess(AuditService.AuditAction.CALCULEAZA_MEDIE_STUDENT, 
                "Student", studentCautat.getId(), 
                "Media calculated for " + studentCautat.getNumeComplet() + ": " + String.format("%.2f", media));
        }
        
        // Profesori din departament
        System.out.println("\n Profesori din Departamentul de Informatica:");
        List<Profesor> profesoriInf = service.getProfesoriDupaDepartament("Departamentul de Informatica");
        profesoriInf.forEach(p -> System.out.println("   " + p));
        
        auditService.logSuccess(AuditService.AuditAction.CAUTARE_PROFESORI_DEPARTAMENT, 
            "Profesor", null, 
            "Found " + profesoriInf.size() + " professors in Computer Science department");
        
        // Studenti inscrisi la POO
        System.out.println("\n Studenti inscrisi la POO:");
        List<Student> studentiPOO = service.getStudentiInscrisaLaMaterie("POO");
        studentiPOO.forEach(s -> System.out.println("   " + s.getNumeComplet()));
        
        auditService.logSuccess(AuditService.AuditAction.INSCRIE_STUDENT_MATERIE, 
            "Student", null, 
            "Found " + studentiPOO.size() + " students enrolled in POO");
        
        // Studenti bursieri
        System.out.println("\n Studenti bursieri:");
        List<Student> bursieri = service.getStudentiBursieri();
        bursieri.forEach(s -> System.out.println("   " + s.getNumeComplet() + 
            " - " + s.getBursa() + " RON"));
        
        auditService.logSuccess(AuditService.AuditAction.CAUTARE_STUDENTI_BURSIERI, 
            "Student", null, 
            "Found " + bursieri.size() + " scholarship students");
        
        // Materii predate de prof
        Profesor prof1 = service.getProfesori().first(); // Primul profesor sortat
        System.out.println("\n Materii predate de " + prof1.getNumeComplet() + ":");
        List<Materie> materiiProf = service.getMateriiProfesor(prof1);
        materiiProf.forEach(m -> System.out.println("   " + m.getNume()));
        
        auditService.logSuccess(AuditService.AuditAction.FIND_MATERIE, 
            "Materie", null, 
            "Found " + materiiProf.size() + " subjects taught by " + prof1.getNumeComplet());
        
        // Studenti din anul 1
        System.out.println("\n Studenti din anul 1:");
        List<Student> studentiAn1 = service.getStudentiDupaAn(1);
        studentiAn1.forEach(s -> System.out.println("   " + s.getNumeComplet() + 
            " (" + s.getSpecializare().getNume() + ")"));
        
        // ===== STATISTICI =====
        auditService.logInfo(AuditService.AuditAction.CALCULATE_STATISTICS, 
            "Generating system statistics");
        
        service.afiseazaStatisticiGenerale();
        
        auditService.logSuccess(AuditService.AuditAction.CALCULATE_STATISTICS, 
            "System", null, "General statistics generated successfully");
        
        // ===== CATALOGUL COMPLET =====
        auditService.logInfo(AuditService.AuditAction.EXPORT_CATALOG, 
            "Exporting complete catalog");
        
        service.afiseazaCatalog();
        
        auditService.logSuccess(AuditService.AuditAction.EXPORT_CATALOG, 
            "System", null, "Complete catalog exported successfully");
        
        // ===== DEMONSTRAREA COLECTIILOR =====
        System.out.println("\n===  DEMONSTRAREA COLECTIILOR UTILIZATE ===");
        System.out.println("1.  List<Student> studenti - pentru gestionarea studentilor");
        System.out.println("    Permite duplicate, mentine ordinea insertiei");
        System.out.println("    Total studenti: " + service.getStudenti().size());
        
        System.out.println("\n2.  TreeSet<Profesor> profesori - colectie sortata pentru profesori");
        System.out.println("    Sortare automata dupa nume (compareTo din Persoana)");
        System.out.println("    Nu permite duplicate");
        System.out.println("    Primul profesor alfabetic: " + service.getProfesori().first().getNumeComplet());
        System.out.println("    Ultimul profesor alfabetic: " + service.getProfesori().last().getNumeComplet());
        
        System.out.println("\n3.  HashMap<String, Materie> materii - mapare rapida cod->materie");
        System.out.println("    Acces O(1) pentru cautare dupa cod");
        System.out.println("    Codurile materiilor: " + service.getMaterii().keySet());
        
        System.out.println("\n4.  TreeMap<Student, List<Nota>> catalog - catalog sortat");
        System.out.println("    Sortare automata dupa studenti (compareTo din Persoana)");
        System.out.println("    Structura ierarhica pentru note");
        System.out.println("    Relatia many-to-many Student  Materie prin entitatea Nota");
        
        // ===== DEMONSTRAREA MOSTENIRII =====
        System.out.println("\n===  DEMONSTRAREA MOSTENIRII ===");
        System.out.println(" Clasa abstracta Persoana - baza pentru Student si Profesor");
        System.out.println(" Student extends Persoana - mosteneste toate atributele si metodele");
        System.out.println(" Profesor extends Persoana - mosteneste toate atributele si metodele");
        System.out.println(" Implementare Comparable<Persoana> pentru sortare automata");
        System.out.println(" Polimorfism: referinte de tip Persoana pot indica obiecte Student/Profesor");
        
        // Demonstratie polimorfism
        System.out.println("\n Demonstratie polimorfism:");
        service.getStudenti().stream().limit(2).forEach(student -> {
            Persoana p = student; // Polimorfism
            System.out.println("   " + p.getClass().getSimpleName() + ": " + p.getNumeComplet());
        });
        
        // ===== DEMONSTRAREA AUDIT ENTERPRISE =====
        System.out.println("\n===  AUDIT & MONITORING ENTERPRISE ===");
        System.out.println(" AuditService singleton - monitoring complet sistem");
        System.out.println(" CSV logging thread-safe - pentru compliance si debugging");
        System.out.println(" Pattern DAO cu audit integrat - transparenta operationala");
        System.out.println(" Backup automatizat - pentru arhivare si disaster recovery");
        System.out.println(" Filtrare dupa tipuri actiuni - pentru analiza comportamentala");
        
        auditService.logSuccess(AuditService.AuditAction.GENERATE_REPORT, 
            "System", null, "System functionality demonstration completed successfully");
    }
}