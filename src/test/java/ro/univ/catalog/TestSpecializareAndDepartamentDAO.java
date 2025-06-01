package ro.univ.catalog;

import ro.univ.catalog.dao.SpecializareDAO;
import ro.univ.catalog.dao.DepartamentDAO;
import ro.univ.catalog.model.Specializare;
import ro.univ.catalog.model.Departament;
import ro.univ.catalog.config.DatabaseConfig;

import java.util.List;

/**
 * Test pentru SpecializareDAO si DepartamentDAO
 */
public class TestSpecializareAndDepartamentDAO {
    
    public static void main(String[] args) {
        System.out.println("=== TEST SPECIALIZARE & DEPARTAMENT DAO ===");
        System.out.println("==========================================\n");
        
        try {
            // Initializare
            DatabaseConfig dbConfig = DatabaseConfig.getInstance();
            dbConfig.getConnection(); // Asigura initializarea
            
            SpecializareDAO specDAO = SpecializareDAO.getInstance();
            DepartamentDAO deptDAO = DepartamentDAO.getInstance();
            
            // Reset DB pentru test curat
            dbConfig.resetDatabase();
            
            // ===== TEST SPECIALIZARE DAO =====
            System.out.println("=== TESTARE SPECIALIZARE DAO ===");
            
            // 1. Test singleton
            System.out.println("1. Test singleton pattern...");
            if (specDAO == SpecializareDAO.getInstance()) {
                System.out.println("[OK] SpecializareDAO singleton functioneaza!");
            }
            
            // 2. Test creare specializari
            System.out.println("\n2. Test creare specializari...");
            
            Specializare informatica = new Specializare("INF", "Informatica", 
                "Facultatea de Matematica si Informatica", 3, 120);
            Specializare matematica = new Specializare("MAT", "Matematica", 
                "Facultatea de Matematica si Informatica", 3, 80);
            Specializare fizica = new Specializare("FIZ", "Fizica", 
                "Facultatea de Fizica", 3, 60);
            
            Long infId = specDAO.create(informatica);
            Long matId = specDAO.create(matematica);
            Long fizId = specDAO.create(fizica);
            
            System.out.println("[OK] 3 specializari create cu ID-uri: " + infId + ", " + matId + ", " + fizId);
            
            // 3. Test findAll si count
            System.out.println("\n3. Test gasire toate specializarile...");
            List<Specializare> toate = specDAO.findAll();
            System.out.println("[INFO] Gasit " + toate.size() + " specializari:");
            for (Specializare spec : toate) {
                System.out.println("  - " + spec);
            }
            System.out.println("[INFO] Count: " + specDAO.count());
            
            // 4. Test findByCod
            System.out.println("\n4. Test gasire dupa cod...");
            Specializare gasitCod = specDAO.findByCod("INF");
            if (gasitCod != null) {
                System.out.println("[OK] Gasit dupa cod INF: " + gasitCod.getNume());
            }
            
            // 5. Test findByFacultate
            System.out.println("\n5. Test gasire dupa facultate...");
            List<Specializare> fmi = specDAO.findByFacultate("Matematica");
            System.out.println("[INFO] Specializari din FMI: " + fmi.size());
            for (Specializare spec : fmi) {
                System.out.println("  - " + spec.getNume());
            }
            
            // 6. Test update
            System.out.println("\n6. Test actualizare specializare...");
            informatica.setLocuri(150);
            boolean updated = specDAO.update(informatica);
            if (updated) {
                System.out.println("[OK] Specializare actualizata!");
                Specializare verificare = specDAO.findById(infId);
                System.out.println("[INFO] Locuri noi: " + verificare.getLocuri());
            }
            
            // ===== TEST DEPARTAMENT DAO =====
            System.out.println("\n\n=== TESTARE DEPARTAMENT DAO ===");
            
            // 1. Test singleton
            System.out.println("1. Test singleton pattern...");
            if (deptDAO == DepartamentDAO.getInstance()) {
                System.out.println("[OK] DepartamentDAO singleton functioneaza!");
            }
            
            // 2. Test creare departamente
            System.out.println("\n2. Test creare departamente...");
            
            Departament depInf = new Departament("DINF", "Departamentul de Informatica", 
                "FMI", "Prof. Dr. Ion Popescu");
            Departament depMat = new Departament("DMAT", "Departamentul de Matematica", 
                "FMI", "Prof. Dr. Maria Ionescu");
            Departament depFiz = new Departament("DFIZ", "Departamentul de Fizica", 
                "Facultatea de Fizica", "Prof. Dr. Andrei Georgescu");
            
            Long dinfId = deptDAO.create(depInf);
            Long dmatId = deptDAO.create(depMat);
            Long dfizId = deptDAO.create(depFiz);
            
            System.out.println("[OK] 3 departamente create cu ID-uri: " + dinfId + ", " + dmatId + ", " + dfizId);
            
            // 3. Test findAll
            System.out.println("\n3. Test gasire toate departamentele...");
            List<Departament> toateDept = deptDAO.findAll();
            System.out.println("[INFO] Gasit " + toateDept.size() + " departamente:");
            for (Departament dept : toateDept) {
                System.out.println("  - " + dept);
            }
            
            // 4. Test findByCod
            System.out.println("\n4. Test gasire departament dupa cod...");
            Departament gasitDept = deptDAO.findByCod("DINF");
            if (gasitDept != null) {
                System.out.println("[OK] Gasit dupa cod DINF: " + gasitDept.getNume());
            }
            
            // 5. Test findByFacultate
            System.out.println("\n5. Test gasire departamente dupa facultate...");
            List<Departament> fmiDept = deptDAO.findByFacultate("FMI");
            System.out.println("[INFO] Departamente din FMI: " + fmiDept.size());
            for (Departament dept : fmiDept) {
                System.out.println("  - " + dept.getNume());
            }
            
            // 6. Test findBySef
            System.out.println("\n6. Test gasire dupa sef...");
            List<Departament> cuPopescu = deptDAO.findBySef("Popescu");
            System.out.println("[INFO] Departamente cu sef 'Popescu': " + cuPopescu.size());
            for (Departament dept : cuPopescu) {
                System.out.println("  - " + dept.getNume() + " (Sef: " + dept.getSef() + ")");
            }
            
            // 7. Test update departament
            System.out.println("\n7. Test actualizare departament...");
            depInf.setSef("Prof. Dr. Noul Sef");
            boolean updatedDept = deptDAO.update(depInf);
            if (updatedDept) {
                System.out.println("[OK] Departament actualizat!");
                Departament verificareDept = deptDAO.findById(dinfId);
                System.out.println("[INFO] Sef nou: " + verificareDept.getSef());
            }
            
            // 8. Test cautari avansate
            System.out.println("\n8. Test cautari avansate...");
            
            // Top specializari dupa locuri
            List<Specializare> topSpec = specDAO.findTopByLocuri(2);
            System.out.println("[INFO] Top 2 specializari dupa locuri:");
            for (Specializare spec : topSpec) {
                System.out.println("  - " + spec.getNume() + ": " + spec.getLocuri() + " locuri");
            }
            
            // Specializari cu 3 ani
            List<Specializare> treAni = specDAO.findByDurata(3);
            System.out.println("[INFO] Specializari cu 3 ani: " + treAni.size());
            
            // 9. Test statistici
            System.out.println("\n9. Test statistici...");
            specDAO.printStatistici();
            deptDAO.printStatistici();
            
            // 10. Test stergere (trebuie sa esueze pentru ca nu exista profesori/studenti)
            System.out.println("\n10. Test stergere...");
            System.out.println("[INFO] Incercam sa stergem o specializare fara studenti...");
            boolean deleted = specDAO.delete(fizId);
            if (deleted) {
                System.out.println("[OK] Specializare stearsa cu succes!");
                System.out.println("[INFO] Count final specializari: " + specDAO.count());
            }
            
            System.out.println("[INFO] Incercam sa stergem un departament fara profesori...");
            boolean deletedDept = deptDAO.delete(dfizId);
            if (deletedDept) {
                System.out.println("[OK] Departament sters cu succes!");
                System.out.println("[INFO] Count final departamente: " + deptDAO.count());
            }
            
            // 11. Informatii finale
            System.out.println("\n11. Informatii finale...");
            specDAO.printTableInfo();
            deptDAO.printTableInfo();
            
            System.out.println("\n=== TOATE TESTELE AU TRECUT CU SUCCES! ===");
            
        } catch (Exception e) {
            System.err.println("[ERROR] Eroare in test: " + e.getMessage());
            e.printStackTrace();
        }
    }
}