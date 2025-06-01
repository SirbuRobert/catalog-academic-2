package ro.univ.catalog.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Clasa care reprezinta o nota obtinuta de un student la o materie
 * Implementeaza relatia many-to-many dintre Student si Materie
 * Versiunea 2.0 - cu suport pentru persistenta in DB
 */
public class Nota {
    private Long id;                    // ID pentru baza de date
    private Student student;
    private Materie materie;
    private double valoare;
    private LocalDate dataExamen;
    private String tipEvaluare;
    private String observatii;
    
    /**
     * Constructor pentru creare nota noua (fara ID) - complet
     */
    public Nota(Student student, Materie materie, double valoare, LocalDate dataExamen, String tipEvaluare) {
        this.student = student;
        this.materie = materie;
        setValoare(valoare);
        this.dataExamen = dataExamen;
        this.tipEvaluare = tipEvaluare;
        this.observatii = "";
    }
    
    /**
     * Constructor pentru creare nota noua (fara ID) - cu data curenta
     */
    public Nota(Student student, Materie materie, double valoare, String tipEvaluare) {
        this(student, materie, valoare, LocalDate.now(), tipEvaluare);
    }
    
    /**
     * Constructor pentru recreare din DB (cu ID)
     */
    public Nota(Long id, Student student, Materie materie, double valoare, 
                LocalDate dataExamen, String tipEvaluare, String observatii) {
        this.id = id;
        this.student = student;
        this.materie = materie;
        this.valoare = valoare; // Nu validam aici, presupunem ca datele din DB sunt corecte
        this.dataExamen = dataExamen;
        this.tipEvaluare = tipEvaluare;
        this.observatii = observatii != null ? observatii : "";
    }
    
    // ===== GETTERS SI SETTERS =====
    
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public Student getStudent() { 
        return student; 
    }
    
    public void setStudent(Student student) { 
        this.student = student; 
    }
    
    public Materie getMaterie() { 
        return materie; 
    }
    
    public void setMaterie(Materie materie) { 
        this.materie = materie; 
    }
    
    public double getValoare() { 
        return valoare; 
    }
    
    public void setValoare(double valoare) {
        if (valoare >= 1.0 && valoare <= 10.0) {
            this.valoare = valoare;
        } else {
            throw new IllegalArgumentException("Nota trebuie sa fie intre 1 si 10!");
        }
    }
    
    public LocalDate getDataExamen() { 
        return dataExamen; 
    }
    
    public void setDataExamen(LocalDate dataExamen) { 
        this.dataExamen = dataExamen; 
    }
    
    public String getTipEvaluare() { 
        return tipEvaluare; 
    }
    
    public void setTipEvaluare(String tipEvaluare) { 
        this.tipEvaluare = tipEvaluare; 
    }
    
    public String getObservatii() { 
        return observatii; 
    }
    
    public void setObservatii(String observatii) { 
        this.observatii = observatii != null ? observatii : ""; 
    }
    
    public boolean estePromovata() {
        return valoare >= 5.0;
    }
    
    public String getDataFormatata() {
        return dataExamen.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }
    
    @Override
    public String toString() {
        return student.getNumeComplet() + " - " + materie.getNume() + 
               ": " + valoare + " (" + tipEvaluare + ", " + getDataFormatata() + ")" +
               (estePromovata() ? " [PROMOVAT]" : " [NEPROMOVAT]") +
               (id != null ? " [ID: " + id + "]" : "");
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Nota nota = (Nota) obj;
        
        // Daca ambele au ID, compara dupa ID
        if (this.id != null && nota.id != null) {
            return this.id.equals(nota.id);
        }
        
        // Altfel compara dupa combinatia student-materie-tip-data
        return student.equals(nota.student) && 
               materie.equals(nota.materie) && 
               tipEvaluare.equals(nota.tipEvaluare) &&
               dataExamen.equals(nota.dataExamen);
    }
    
    @Override
    public int hashCode() {
        if (id != null) {
            return id.hashCode();
        }
        return student.hashCode() + materie.hashCode() + tipEvaluare.hashCode() + dataExamen.hashCode();
    }
}