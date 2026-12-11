package ro.univ.catalog;

import org.junit.Before;
import org.junit.Test;
import ro.univ.catalog.config.DatabaseConfig;
import ro.univ.catalog.dao.*;
import ro.univ.catalog.model.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.*;

public class TestAllDAO {
    
    private SpecializareDAO specDAO;
    private DepartamentDAO deptDAO;
    private ProfesorDAO profDAO;
    private StudentDAO studDAO;
    private MaterieDAO matDAO;
    private NotaDAO notaDAO;
    
    private Specializare informatica;
    private Departament depInf;
    private Profesor prof1;
    private Student stud1;
    private Student stud2;
    private Student stud3;
    private Materie poo;
    private Materie analiza;
    private Materie algoritmica;
    private Nota nota1;
    private Nota nota4;
    
    @Before
    public void setUp() {
        DatabaseConfig.getInstance().resetDatabase();
        specDAO = SpecializareDAO.getInstance();
        deptDAO = DepartamentDAO.getInstance();
        profDAO = ProfesorDAO.getInstance();
        studDAO = StudentDAO.getInstance();
        matDAO = MaterieDAO.getInstance();
        notaDAO = NotaDAO.getInstance();
        
        informatica = new Specializare("INF", "Informatica", "FMI", 3, 120);
        Specializare matematica = new Specializare("MAT", "Matematica", "FMI", 3, 80);
        specDAO.create(informatica);
        specDAO.create(matematica);
        
        depInf = new Departament("DINF", "Departamentul de Informatica", "FMI", "Prof. Dr. Ion Popescu");
        Departament depMat = new Departament("DMAT", "Departamentul de Matematica", "FMI", "Prof. Dr. Maria Ionescu");
        deptDAO.create(depInf);
        deptDAO.create(depMat);
        
        prof1 = new Profesor("Popescu", "Ion", "1234567890123", 
            "ion.popescu@univ.ro", depInf, "Prof. Dr.", 8500.0);
        Profesor prof2 = new Profesor("Ionescu", "Maria", "2345678901234", 
            "maria.ionescu@univ.ro", depMat, "Conf. Dr.", 7200.0);
        profDAO.create(prof1);
        profDAO.create(prof2);
        
        stud1 = new Student("Andreescu", "Elena", "5678901234567", 
            "elena.andreescu@student.univ.ro", "2024001", 2, informatica);
        stud1.setBursa(850.0);
        stud2 = new Student("Marinescu", "Bogdan", "6789012345678", 
            "bogdan.marinescu@student.univ.ro", "2024002", 1, informatica);
        stud3 = new Student("Vasilescu", "Mihai", "8901234567890", 
            "mihai.vasilescu@student.univ.ro", "2024003", 1, matematica);
        studDAO.create(stud1);
        studDAO.create(stud2);
        studDAO.create(stud3);
        
        poo = new Materie("POO", "Programare Orientata pe Obiecte", 6, 2, "Examen");
        poo.setProfesor(prof1);
        analiza = new Materie("AM", "Analiza Matematica", 8, 1, "Examen");
        analiza.setProfesor(prof2);
        algoritmica = new Materie("ALG", "Algoritmica", 5, 3, "Proiect");
        matDAO.create(poo);
        matDAO.create(analiza);
        matDAO.create(algoritmica);
        
        nota1 = new Nota(stud1, poo, 9.5, LocalDate.of(2024, 1, 15), "Examen");
        Nota nota2 = new Nota(stud1, algoritmica, 8.7, LocalDate.of(2024, 1, 20), "Proiect");
        Nota nota3 = new Nota(stud2, analiza, 7.2, LocalDate.of(2024, 1, 18), "Examen");
        nota4 = new Nota(stud2, algoritmica, 6.5, LocalDate.of(2024, 1, 22), "Proiect");
        Nota nota5 = new Nota(stud3, analiza, 8.9, LocalDate.of(2024, 1, 18), "Examen");
        notaDAO.create(nota1);
        notaDAO.create(nota2);
        notaDAO.create(nota3);
        notaDAO.create(nota4);
        notaDAO.create(nota5);
    }
    
    @Test
    public void toateEntitatileSuntSalvate() {
        // Then
        assertEquals(2, specDAO.count());
        assertEquals(2, deptDAO.count());
        assertEquals(2, profDAO.count());
        assertEquals(3, studDAO.count());
        assertEquals(3, matDAO.count());
        assertEquals(5, notaDAO.count());
    }
    
    @Test
    public void updateuriPentruStudentProfesorSiMaterie() {
        // Given
        stud1.setBursa(1200.0);
        prof1.setSalariu(9000.0);
        algoritmica.setProfesor(prof1);
        
        // When
        boolean studentActualizat = studDAO.update(stud1);
        boolean profesorActualizat = profDAO.update(prof1);
        boolean materieActualizata = matDAO.update(algoritmica);
        
        // Then
        assertTrue(studentActualizat);
        assertTrue(profesorActualizat);
        assertTrue(materieActualizata);
        assertEquals(1200.0, studDAO.findById(stud1.getId()).getBursa(), 0.001);
        assertEquals(9000.0, profDAO.findById(prof1.getId()).getSalariu(), 0.001);
        assertTrue(matDAO.findFaraProfesor().isEmpty());
    }
    
    @Test
    public void cautarileDupaRelatii() {
        // When
        List<Profesor> profInf = profDAO.findByDepartament(depInf.getId());
        List<Materie> materiiAn1 = matDAO.findByAnStudiu(1);
        List<Nota> noteElena = notaDAO.findByStudent(stud1.getId());
        List<Nota> noteAnaliza = notaDAO.findByMaterie(analiza.getId());
        
        // Then
        assertEquals(1, profInf.size());
        assertEquals(1, materiiAn1.size());
        assertEquals(2, noteElena.size());
        assertEquals(2, noteAnaliza.size());
        assertEquals(1, studDAO.findBursieri().size());
        assertEquals(2, studDAO.findByAnStudiu(1).size());
        assertEquals(1, profDAO.findByGrad("Prof. Dr.").size());
    }
    
    @Test
    public void mediileSeCalculeazaDinNote() {
        // When
        double medieElena = notaDAO.calculeazaMedieStudent(stud1.getId());
        double medieAnaliza = notaDAO.calculeazaMedieMaterie(analiza.getId());
        
        // Then
        assertEquals(9.1, medieElena, 0.001);
        assertEquals(8.05, medieAnaliza, 0.001);
        assertEquals(5, notaDAO.findPromovate().size());
    }
    
    @Test
    public void stergereaEsteBlocataDeDependente() {
        // When
        boolean stergeSpec = specDAO.delete(informatica.getId());
        boolean stergeProf = profDAO.delete(prof1.getId());
        boolean stergeMat = matDAO.delete(poo.getId());
        
        // Then
        assertFalse(stergeSpec);
        assertFalse(stergeProf);
        assertFalse(stergeMat);
        assertEquals(2, specDAO.count());
    }
    
    @Test
    public void stergereaUneiNote() {
        // When
        boolean sters = notaDAO.delete(nota4.getId());
        
        // Then
        assertTrue(sters);
        assertEquals(4, notaDAO.count());
        assertNull(notaDAO.findById(nota4.getId()));
    }
    
    @Test
    public void updateNotaSalveazaValoareaSiObservatiile() {
        // Given
        nota1.setValoare(10.0);
        nota1.setObservatii("Excelent!");
        
        // When
        boolean actualizat = notaDAO.update(nota1);
        
        // Then
        assertTrue(actualizat);
        Nota verificare = notaDAO.findById(nota1.getId());
        assertEquals(10.0, verificare.getValoare(), 0.001);
        assertEquals("Excelent!", verificare.getObservatii());
    }
    
    @Test
    public void notaCuMaterieNesalvataNuAruncaExceptie() {
        // Given
        Materie nesalvata = new Materie("BD", "Baze de Date", 5, 2, "Proiect");
        Nota nota = new Nota(stud3, nesalvata, 7.0, LocalDate.of(2024, 2, 1), "Proiect");
        
        // When
        Long id = notaDAO.create(nota);
        
        // Then
        assertNull(id);
        assertEquals(5, notaDAO.count());
    }
}
