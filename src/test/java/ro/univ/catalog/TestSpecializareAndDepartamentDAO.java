package ro.univ.catalog;

import org.junit.Before;
import org.junit.Test;
import ro.univ.catalog.config.DatabaseConfig;
import ro.univ.catalog.dao.DepartamentDAO;
import ro.univ.catalog.dao.SpecializareDAO;
import ro.univ.catalog.model.Departament;
import ro.univ.catalog.model.Specializare;

import java.util.List;

import static org.junit.Assert.*;

public class TestSpecializareAndDepartamentDAO {
    
    private SpecializareDAO specDAO;
    private DepartamentDAO deptDAO;
    private Specializare informatica;
    private Departament depInf;
    
    @Before
    public void setUp() {
        DatabaseConfig.getInstance().resetDatabase();
        specDAO = SpecializareDAO.getInstance();
        deptDAO = DepartamentDAO.getInstance();
        
        informatica = new Specializare("INF", "Informatica", 
            "Facultatea de Matematica si Informatica", 3, 120);
        specDAO.create(informatica);
        specDAO.create(new Specializare("MAT", "Matematica", 
            "Facultatea de Matematica si Informatica", 3, 80));
        specDAO.create(new Specializare("FIZ", "Fizica", "Facultatea de Fizica", 3, 60));
        
        depInf = new Departament("DINF", "Departamentul de Informatica", "FMI", "Prof. Dr. Ion Popescu");
        deptDAO.create(depInf);
        deptDAO.create(new Departament("DMAT", "Departamentul de Matematica", "FMI", "Prof. Dr. Maria Ionescu"));
        deptDAO.create(new Departament("DFIZ", "Departamentul de Fizica", 
            "Facultatea de Fizica", "Prof. Dr. Andrei Georgescu"));
    }
    
    @Test
    public void getInstanceReturneazaSingleton() {
        // When
        SpecializareDAO altSpecDAO = SpecializareDAO.getInstance();
        DepartamentDAO altDeptDAO = DepartamentDAO.getInstance();
        
        // Then
        assertSame(specDAO, altSpecDAO);
        assertSame(deptDAO, altDeptDAO);
    }
    
    @Test
    public void createSeteazaIdSiSalveazaSpecializarea() {
        // When
        Specializare gasita = specDAO.findById(informatica.getId());
        
        // Then
        assertNotNull(informatica.getId());
        assertNotNull(gasita);
        assertEquals("Informatica", gasita.getNume());
        assertEquals(3, specDAO.count());
        assertEquals(3, specDAO.findAll().size());
    }
    
    @Test
    public void findByCodSiFindByFacultateGasescSpecializarile() {
        // When
        Specializare dupaCod = specDAO.findByCod("INF");
        List<Specializare> fmi = specDAO.findByFacultate("Matematica");
        
        // Then
        assertNotNull(dupaCod);
        assertEquals("Informatica", dupaCod.getNume());
        assertEquals(2, fmi.size());
        assertEquals(3, specDAO.findByDurata(3).size());
    }
    
    @Test
    public void findTopByLocuriOrdoneazaDescrescator() {
        // When
        List<Specializare> top = specDAO.findTopByLocuri(2);
        
        // Then
        assertEquals(2, top.size());
        assertEquals("INF", top.get(0).getCod());
        assertEquals("MAT", top.get(1).getCod());
    }
    
    @Test
    public void updateModificaLocurileSpecializarii() {
        // Given
        informatica.setLocuri(150);
        
        // When
        boolean actualizat = specDAO.update(informatica);
        
        // Then
        assertTrue(actualizat);
        assertEquals(150, specDAO.findById(informatica.getId()).getLocuri());
    }
    
    @Test
    public void deleteStergeSpecializareaFaraStudenti() {
        // Given
        Long id = specDAO.findByCod("FIZ").getId();
        
        // When
        boolean sters = specDAO.delete(id);
        
        // Then
        assertTrue(sters);
        assertEquals(2, specDAO.count());
        assertNull(specDAO.findById(id));
    }
    
    @Test
    public void findByCodSiFacultateSiSefGasescDepartamentele() {
        // When
        Departament dupaCod = deptDAO.findByCod("DINF");
        List<Departament> fmi = deptDAO.findByFacultate("FMI");
        List<Departament> cuPopescu = deptDAO.findBySef("Popescu");
        
        // Then
        assertNotNull(dupaCod);
        assertEquals("Departamentul de Informatica", dupaCod.getNume());
        assertEquals(2, fmi.size());
        assertEquals(1, cuPopescu.size());
        assertEquals(3, deptDAO.count());
    }
    
    @Test
    public void updateModificaSefulDepartamentului() {
        // Given
        depInf.setSef("Prof. Dr. Noul Sef");
        
        // When
        boolean actualizat = deptDAO.update(depInf);
        
        // Then
        assertTrue(actualizat);
        assertEquals("Prof. Dr. Noul Sef", deptDAO.findById(depInf.getId()).getSef());
    }
    
    @Test
    public void deleteStergeDepartamentulFaraProfesori() {
        // Given
        Long id = deptDAO.findByCod("DFIZ").getId();
        
        // When
        boolean sters = deptDAO.delete(id);
        
        // Then
        assertTrue(sters);
        assertEquals(2, deptDAO.count());
    }
}
