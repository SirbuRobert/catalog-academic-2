package ro.univ.catalog;

import org.junit.Before;
import org.junit.Test;
import ro.univ.catalog.config.DatabaseConfig;
import ro.univ.catalog.dao.MaterieDAO;
import ro.univ.catalog.dao.NotaDAO;
import ro.univ.catalog.dao.SpecializareDAO;
import ro.univ.catalog.dao.StudentDAO;
import ro.univ.catalog.model.Materie;
import ro.univ.catalog.model.Nota;
import ro.univ.catalog.model.Specializare;
import ro.univ.catalog.model.Student;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.*;

public class TestStudentDAO {
    
    private StudentDAO studentDAO;
    private Specializare informatica;
    private Student popescu;
    private Student ionescu;
    
    @Before
    public void setUp() {
        DatabaseConfig.getInstance().resetDatabase();
        studentDAO = StudentDAO.getInstance();
        
        informatica = new Specializare("INF", "Informatica", "FMI", 3, 120);
        SpecializareDAO.getInstance().create(informatica);
        
        popescu = new Student("Popescu", "Ion", "1234567890123", 
            "ion.popescu@student.univ.ro", "2024001", 2, informatica);
        popescu.setBursa(850.0);
        ionescu = new Student("Ionescu", "Maria", "2345678901234", 
            "maria.ionescu@student.univ.ro", "2024002", 1, informatica);
    }
    
    @Test
    public void getInstanceReturneazaSingleton() {
        // When
        StudentDAO alt = StudentDAO.getInstance();
        
        // Then
        assertSame(studentDAO, alt);
    }
    
    @Test
    public void createSalveazaStudentulSiIlGasesteDupaId() {
        // Given
        assertEquals(0, studentDAO.count());
        
        // When
        Long id = studentDAO.create(popescu);
        
        // Then
        assertNotNull(id);
        assertEquals(id, popescu.getId());
        Student gasit = studentDAO.findById(id);
        assertNotNull(gasit);
        assertEquals("Popescu Ion", gasit.getNumeComplet());
        assertEquals("2024001", gasit.getNrMatricol());
        assertEquals(850.0, gasit.getBursa(), 0.001);
        assertEquals("Informatica", gasit.getSpecializare().getNume());
        assertEquals(1, studentDAO.count());
    }
    
    @Test
    public void createCuSpecializareNesalvataNuAruncaExceptie() {
        // Given
        Specializare nesalvata = new Specializare("MAT", "Matematica", "FMI", 3, 80);
        Student student = new Student("Vasilescu", "Mihai", "8901234567890", 
            "mihai.vasilescu@student.univ.ro", "2024003", 1, nesalvata);
        
        // When
        Long id = studentDAO.create(student);
        
        // Then
        assertNull(id);
        assertEquals(0, studentDAO.count());
    }
    
    @Test
    public void findByNrMatricolGasesteStudentul() {
        // Given
        studentDAO.create(popescu);
        
        // When
        Student gasit = studentDAO.findByNrMatricol("2024001");
        
        // Then
        assertNotNull(gasit);
        assertEquals(popescu.getCNP(), gasit.getCNP());
    }
    
    @Test
    public void cautarileFiltreazaDupaAnBursaSiNume() {
        // Given
        studentDAO.create(popescu);
        studentDAO.create(ionescu);
        
        // When
        List<Student> an1 = studentDAO.findByAnStudiu(1);
        List<Student> bursieri = studentDAO.findBursieri();
        List<Student> pop = studentDAO.findByNume("pop");
        
        // Then
        assertEquals(1, an1.size());
        assertEquals("2024002", an1.get(0).getNrMatricol());
        assertEquals(1, bursieri.size());
        assertEquals("2024001", bursieri.get(0).getNrMatricol());
        assertEquals(1, pop.size());
        assertEquals(2, studentDAO.findAll().size());
    }
    
    @Test
    public void updateModificaBursaSiAnul() {
        // Given
        Long id = studentDAO.create(popescu);
        Student gasit = studentDAO.findById(id);
        gasit.setBursa(1200.0);
        gasit.setAnStudiu(3);
        
        // When
        boolean actualizat = studentDAO.update(gasit);
        
        // Then
        assertTrue(actualizat);
        Student verificare = studentDAO.findById(id);
        assertEquals(1200.0, verificare.getBursa(), 0.001);
        assertEquals(3, verificare.getAnStudiu());
    }
    
    @Test
    public void deleteStergeStudentul() {
        // Given
        studentDAO.create(popescu);
        Long id = studentDAO.create(ionescu);
        
        // When
        boolean sters = studentDAO.delete(id);
        
        // Then
        assertTrue(sters);
        assertEquals(1, studentDAO.count());
        assertNull(studentDAO.findById(id));
    }
    
    @Test
    public void deleteStergeSiNoteleStudentului() {
        // Given
        Long id = studentDAO.create(popescu);
        Materie poo = new Materie("POO", "Programare Orientata pe Obiecte", 6, 2, "Examen");
        MaterieDAO.getInstance().create(poo);
        NotaDAO notaDAO = NotaDAO.getInstance();
        notaDAO.create(new Nota(popescu, poo, 9.5, LocalDate.of(2024, 1, 15), "Examen"));
        
        // When
        boolean sters = studentDAO.delete(id);
        
        // Then
        assertTrue(sters);
        assertEquals(0, studentDAO.count());
        assertEquals(0, notaDAO.count());
    }
}
