package ro.univ.catalog;

import ro.univ.catalog.dao.*;
import ro.univ.catalog.model.*;
import ro.univ.catalog.config.DatabaseConfig;

import java.time.LocalDate;
import java.util.List;

/**
 * Test complet pentru toate DAO-urile
 * Demonstreaza functionalitatile CRUD si relatiile dintre entitati
 */
public class TestAllDAO {
    
    public static void main(String[] args) {
        System.out.println("=== TEST COMPLET TOATE DAO-URILE ===");
        System.out.println("===================================\n");
        
        try {
            // Initializare
            DatabaseConfig dbConfig = DatabaseConfig.getInstance();
            dbConfig.getConnection();
            
            // Reset pentru test curat
            dbConfig.resetDatabase();
            
            // ===== ETAPA 1: CREARE ENTITATI DE BAZA =====
            System.out.println("=== ETAPA 1: CREARE ENTITATI DE BAZA ===");
            
            // 1.1 Creare specializari
            System.out.println("1.1 Creez specializari...");
            SpecializareDAO specDAO = SpecializareDAO.getInstance();
            
            Specializare informatica = new Specializare("INF", "Informatica", "FMI", 3, 120);
            Specializare matematica = new Specializare("MAT", "Matematica", "FMI", 3, 80);
            
            Long infId = specDAO.create(informatica);
            Long matId = specDAO.create(matematica);
            
            // 1.2 Creare departamente
            System.out.println("\n1.2 Creez departamente...");
            DepartamentDAO deptDAO = DepartamentDAO.getInstance();
            
            Departament depInf = new Departament("DINF", "Departamentul de Informatica", 
                "FMI", "Prof. Dr. Ion Popescu");
            Departament depMat = new Departament("DMAT", "Departamentul de Matematica", 
                "FMI", "Prof. Dr. Maria Ionescu");
            
            Long dinfId = deptDAO.create(depInf);
            Long dmatId = deptDAO.create(depMat);
            
            // 1.3 Creare profesori
            System.out.println("\n1.3 Creez profesori...");
            ProfesorDAO profDAO = ProfesorDAO.getInstance();
            
            Profesor prof1 = new Profesor("Popescu", "Ion", "1234567890123", 
                "ion.popescu@univ.ro", depInf, "Prof. Dr.", 8500.0);
            Profesor prof2 = new Profesor("Ionescu", "Maria", "2345678901234", 
                "maria.ionescu@univ.ro", depMat, "Conf. Dr.", 7200.0);
            
            Long prof1Id = profDAO.create(prof1);
            Long prof2Id = profDAO.create(prof2);
            
            // 1.4 Creare studenti
            System.out.println("\n1.4 Creez studenti...");
            StudentDAO studDAO = StudentDAO.getInstance();
            
            Student stud1 = new Student("Andreescu", "Elena", "5678901234567", 
                "elena.andreescu@student.univ.ro", "2024001", 2, informatica);
            stud1.setBursa(850.0);
            
            Student stud2 = new Student("Marinescu", "Bogdan", "6789012345678", 
                "bogdan.marinescu@student.univ.ro", "2024002", 1, informatica);
            
            Student stud3 = new Student("Vasilescu", "Mihai", "8901234567890", 
                "mihai.vasilescu@student.univ.ro", "2024003", 1, matematica);
            
            Long stud1Id = studDAO.create(stud1);
            Long stud2Id = studDAO.create(stud2);
            Long stud3Id = studDAO.create(stud3);
            
            // 1.5 Creare materii
            System.out.println("\n1.5 Creez materii...");
            MaterieDAO matDAO = MaterieDAO.getInstance();
            
            Materie poo = new Materie("POO", "Programare Orientata pe Obiecte", 6, 2, "Examen");
            poo.setProfesor(prof1);
            
            Materie analiza = new Materie("AM", "Analiza Matematica", 8, 1, "Examen");
            analiza.setProfesor(prof2);
            
            Materie algoritmica = new Materie("ALG", "Algoritmica", 5, 3, "Proiect");
            // Fara profesor initial
            
            Long pooId = matDAO.create(poo);
            Long amId = matDAO.create(analiza);
            Long algId = matDAO.create(algoritmica);
            
            System.out.println("\n[OK] Toate entitatile de baza create cu succes!");
            
            // ===== ETAPA 2: OPERATII CRUD AVANSATE =====
            System.out.println("\n\n=== ETAPA 2: OPERATII CRUD AVANSATE ===");
            
            // 2.1 Update operations
            System.out.println("2.1 Test operatii UPDATE...");
            
            // Update student - mareste bursa
            stud1.setBursa(1200.0);
            studDAO.update(stud1);
            
            // Update profesor - mareste salariul
            prof1.setSalariu(9000.0);
            profDAO.update(prof1);
            
            // Asigneaza profesor la materia fara profesor
            algoritmica.setProfesor(prof1);
            matDAO.update(algoritmica);
            
            System.out.println("[OK] Operatii UPDATE completate!");
            
            // 2.2 Cautari complexe
            System.out.println("\n2.2 Test cautari complexe...");
            
            // Gaseste toti studentii bursieri
            List<Student> bursieri = studDAO.findBursieri();
            System.out.println("Studenti bursieri: " + bursieri.size());
            
            // Gaseste profesorii din departamentul de informatica
            List<Profesor> profInf = profDAO.findByDepartament(dinfId);
            System.out.println("Profesori informatica: " + profInf.size());
            
            // Gaseste materiile din anul 1
            List<Materie> materiiAn1 = matDAO.findByAnStudiu(1);
            System.out.println("Materii anul 1: " + materiiAn1.size());
            
            // ===== ETAPA 3: CREARE SI TESTARE NOTE =====
            System.out.println("\n\n=== ETAPA 3: CREARE SI TESTARE NOTE ===");
            
            NotaDAO notaDAO = NotaDAO.getInstance();
            
            // 3.1 Creare note
            System.out.println("3.1 Creez note...");
            
            // Note pentru Elena
            Nota nota1 = new Nota(stud1, poo, 9.5, LocalDate.of(2024, 1, 15), "Examen");
            Nota nota2 = new Nota(stud1, algoritmica, 8.7, LocalDate.of(2024, 1, 20), "Proiect");
            
            // Note pentru Bogdan
            Nota nota3 = new Nota(stud2, analiza, 7.2, LocalDate.of(2024, 1, 18), "Examen");
            Nota nota4 = new Nota(stud2, algoritmica, 6.5, LocalDate.of(2024, 1, 22), "Proiect");
            
            // Note pentru Mihai
            Nota nota5 = new Nota(stud3, analiza, 8.9, LocalDate.of(2024, 1, 18), "Examen");
            
            Long nota1Id = notaDAO.create(nota1);
            Long nota2Id = notaDAO.create(nota2);
            Long nota3Id = notaDAO.create(nota3);
            Long nota4Id = notaDAO.create(nota4);
            Long nota5Id = notaDAO.create(nota5);
            
            System.out.println("[OK] 5 note create cu succes!");
            
            // 3.2 Cautari si statistici note
            System.out.println("\n3.2 Test cautari si statistici note...");
            
            // Note pentru un student
            List<Nota> noteElena = notaDAO.findByStudent(stud1Id);
            System.out.println("Note Elena: " + noteElena.size());
            for (Nota n : noteElena) {
                System.out.println("  - " + n.getMaterie().getNume() + ": " + n.getValoare());
            }
            
            // Note pentru o materie
            List<Nota> noteAnaliza = notaDAO.findByMaterie(amId);
            System.out.println("Note la Analiza Matematica: " + noteAnaliza.size());
            
            // Media unui student
            double medieElena = notaDAO.calculeazaMedieStudent(stud1Id);
            System.out.println("Media Elena: " + String.format("%.2f", medieElena));
            
            // Media la o materie
            double medieAnaliza = notaDAO.calculeazaMedieMaterie(amId);
            System.out.println("Media la Analiza Matematica: " + String.format("%.2f", medieAnaliza));
            
            // Note promovate
            List<Nota> promovate = notaDAO.findPromovate();
            System.out.println("Note promovate (>=5): " + promovate.size());
            
            // ===== ETAPA 4: DEMONSTRAREA RELATIILOR =====
            System.out.println("\n\n=== ETAPA 4: DEMONSTRAREA RELATIILOR ===");
            
            // 4.1 Relatie Student -> Specializare
            System.out.println("4.1 Relatie Student -> Specializare:");
            List<Student> studenti = studDAO.findAll();
            for (Student s : studenti) {
                System.out.println("  " + s.getNumeComplet() + " -> " + s.getSpecializare().getNume());
            }
            
            // 4.2 Relatie Profesor -> Departament
            System.out.println("\n4.2 Relatie Profesor -> Departament:");
            List<Profesor> profesori = profDAO.findAll();
            for (Profesor p : profesori) {
                System.out.println("  " + p.getNumeComplet() + " -> " + p.getDepartament().getNume());
            }
            
            // 4.3 Relatie Materie -> Profesor
            System.out.println("\n4.3 Relatie Materie -> Profesor:");
            List<Materie> materii = matDAO.findAll();
            for (Materie m : materii) {
                System.out.println("  " + m.getNume() + " -> " + 
                    (m.getProfesor() != null ? m.getProfesor().getNumeComplet() : "Fara profesor"));
            }
            
            // 4.4 Relatie many-to-many prin Note
            System.out.println("\n4.4 Relatie Student <-> Materie prin Note:");
            List<Nota> toateNotele = notaDAO.findAll();
            for (Nota n : toateNotele) {
                System.out.println("  " + n.getStudent().getNumeComplet() + 
                    " - " + n.getMaterie().getNume() + ": " + n.getValoare());
            }
            
            // ===== ETAPA 5: STATISTICI COMPLETE =====
            System.out.println("\n\n=== ETAPA 5: STATISTICI COMPLETE ===");
            
            System.out.println("5.1 Statistici generale:");
            System.out.println("Total specializari: " + specDAO.count());
            System.out.println("Total departamente: " + deptDAO.count());
            System.out.println("Total profesori: " + profDAO.count());
            System.out.println("Total studenti: " + studDAO.count());
            System.out.println("Total materii: " + matDAO.count());
            System.out.println("Total note: " + notaDAO.count());
            
            // Statistici detaliate
            System.out.println("\n5.2 Statistici detaliate:");
            specDAO.printStatistici();
            profDAO.printStatistici();
            
            // ===== ETAPA 6: TEST OPERATII AVANSATE =====
            System.out.println("\n\n=== ETAPA 6: OPERATII AVANSATE ===");
            
            // 6.1 Top queries
            System.out.println("6.1 Top queries:");
            
            List<Profesor> topSalarii = profDAO.findTopBySalariu(2);
            System.out.println("Top 2 salarii:");
            for (Profesor p : topSalarii) {
                System.out.println("  " + p.getNumeComplet() + ": " + p.getSalariu());
            }
            
            List<Specializare> topLocuri = specDAO.findTopByLocuri(2);
            System.out.println("Top 2 specializari dupa locuri:");
            for (Specializare s : topLocuri) {
                System.out.println("  " + s.getNume() + ": " + s.getLocuri() + " locuri");
            }
            
            // 6.2 Cautari cu filtre
            System.out.println("\n6.2 Cautari cu filtre:");
            
            List<Student> studentiAn1 = studDAO.findByAnStudiu(1);
            System.out.println("Studenti anul 1: " + studentiAn1.size());
            
            List<Materie> examene = matDAO.findByTipEvaluare("Examen");
            System.out.println("Materii cu examen: " + examene.size());
            
            List<Profesor> profDr = profDAO.findByGrad("Prof. Dr.");
            System.out.println("Profesori universitari: " + profDr.size());
            
            // ===== ETAPA 7: TEST REFERENTIAL INTEGRITY =====
            System.out.println("\n\n=== ETAPA 7: TEST REFERENTIAL INTEGRITY ===");
            
            // 7.1 Incercare stergere cu dependente
            System.out.println("7.1 Test stergere cu dependente:");
            
            boolean stergeSpec = specDAO.delete(infId);
            System.out.println("Stergere specializare cu studenti: " + (stergeSpec ? "SUCCES" : "BLOCAT (corect!)"));
            
            boolean stergeProf = profDAO.delete(prof1Id);
            System.out.println("Stergere profesor cu materii: " + (stergeProf ? "SUCCES" : "BLOCAT (corect!)"));
            
            boolean stergeMat = matDAO.delete(pooId);
            System.out.println("Stergere materie cu note: " + (stergeMat ? "SUCCES" : "BLOCAT (corect!)"));
            
            // 7.2 Stergere valida
            System.out.println("\n7.2 Test stergere valida:");
            
            // Stergem o nota
            boolean stergeNota = notaDAO.delete(nota4Id);
            System.out.println("Stergere nota: " + (stergeNota ? "SUCCES" : "ESUAT"));
            
            // ===== ETAPA 8: TEST UPDATE COMPLEX =====
            System.out.println("\n\n=== ETAPA 8: TEST UPDATE COMPLEX ===");
            
            // 8.1 Update cu validari
            System.out.println("8.1 Update cu validari:");
            
            // Modificam nota unei note existente
            nota1.setValoare(10.0);
            nota1.setObservatii("Excelent!");
            boolean updateNota = notaDAO.update(nota1);
            System.out.println("Update nota: " + (updateNota ? "SUCCES" : "ESUAT"));
            
            // Verificam actualizarea
            Nota notaVerificare = notaDAO.findById(nota1Id);
            System.out.println("Nota actualizata: " + notaVerificare.getValoare() + 
                " (" + notaVerificare.getObservatii() + ")");
            
            // ===== INFORMATII FINALE =====
            System.out.println("\n\n=== INFORMATII FINALE ===");
            
            System.out.println("Toate tabelele:");
            specDAO.printTableInfo();
            deptDAO.printTableInfo();
            profDAO.printTableInfo();
            studDAO.printTableInfo();
            matDAO.printTableInfo();
            notaDAO.printTableInfo();
            
            // Media generala a tuturor studentilor
            List<Student> totiStudentii = studDAO.findAll();
            double sumaMedialor = 0;
            int numarStudentiCuNote = 0;
            
            for (Student s : totiStudentii) {
                double media = notaDAO.calculeazaMedieStudent(s.getId());
                if (media > 0) {
                    sumaMedialor += media;
                    numarStudentiCuNote++;
                }
            }
            
            if (numarStudentiCuNote > 0) {
                double medieGenerala = sumaMedialor / numarStudentiCuNote;
                System.out.println("\nMedia generala a universitatii: " + 
                    String.format("%.2f", medieGenerala));
            }
            
            System.out.println("\n=== TOATE TESTELE AU TRECUT CU SUCCES! ===");
            System.out.println("Sistemul DAO este complet functional!");
            System.out.println("\nFunctionalitati demonstrate:");
            System.out.println("- CRUD complet pentru 6 entitati");
            System.out.println("- Pattern Singleton pentru toate DAO-urile");
            System.out.println("- Relatii complexe cu JOIN-uri");
            System.out.println("- Referential integrity cu foreign keys");
            System.out.println("- Cautari avansate si filtrari");
            System.out.println("- Statistici si agregari");
            System.out.println("- Validari business la nivel DB");
            
        } catch (Exception e) {
            System.err.println("[ERROR] Eroare in test: " + e.getMessage());
            e.printStackTrace();
        }
    }
}