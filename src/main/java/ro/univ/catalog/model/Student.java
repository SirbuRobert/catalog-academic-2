package ro.univ.catalog.model;

/**
 * Clasa care reprezinta un student din sistem
 * Mosteneste din Persoana si adauga atribute specifice studentului
 * Versiunea 2.0 - cu suport pentru persistenta in DB
 */
public class Student extends Persoana {
    private Long id;                    // ID pentru baza de date
    private String nrMatricol;
    private int anStudiu;
    private Specializare specializare;
    private double bursa;
    
    /**
     * Constructor pentru creare student nou (fara ID)
     */
    public Student(String nume, String prenume, String CNP, String email, 
                   String nrMatricol, int anStudiu, Specializare specializare) {
        super(nume, prenume, CNP, email);
        this.nrMatricol = nrMatricol;
        this.anStudiu = anStudiu;
        this.specializare = specializare;
        this.bursa = 0.0;
    }
    
    /**
     * Constructor pentru recreare din DB (cu ID)
     */
    public Student(Long id, String nume, String prenume, String CNP, String email, 
                   String nrMatricol, int anStudiu, Specializare specializare, double bursa) {
        super(nume, prenume, CNP, email);
        this.id = id;
        this.nrMatricol = nrMatricol;
        this.anStudiu = anStudiu;
        this.specializare = specializare;
        this.bursa = bursa;
    }
    
    // ===== GETTERS SI SETTERS =====
    
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public String getNrMatricol() { 
        return nrMatricol; 
    }
    
    public void setNrMatricol(String nrMatricol) { 
        this.nrMatricol = nrMatricol; 
    }
    
    public int getAnStudiu() { 
        return anStudiu; 
    }
    
    public void setAnStudiu(int anStudiu) { 
        if (anStudiu >= 1 && anStudiu <= 6) {
            this.anStudiu = anStudiu; 
        }
    }
    
    public Specializare getSpecializare() { 
        return specializare; 
    }
    
    public void setSpecializare(Specializare specializare) { 
        this.specializare = specializare; 
    }
    
    public double getBursa() { 
        return bursa; 
    }
    
    public void setBursa(double bursa) { 
        if (bursa >= 0) {
            this.bursa = bursa; 
        }
    }
    
    public boolean areBursa() {
        return bursa > 0;
    }
    
    @Override
    public String toString() {
        return super.toString() + " - Student " + specializare.getNume() + 
               ", Anul " + anStudiu + " (Nr. " + nrMatricol + 
               (areBursa() ? ", Bursa: " + bursa + " RON" : "") + 
               (id != null ? ", ID: " + id : "") + ")";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Student student = (Student) obj;
        
        // Daca ambele au ID, compara dupa ID
        if (this.id != null && student.id != null) {
            return this.id.equals(student.id);
        }
        
        // Altfel compara dupa CNP (din clasa parinte)
        return super.equals(obj);
    }
    
    @Override
    public int hashCode() {
        if (id != null) {
            return id.hashCode();
        }
        return super.hashCode();
    }
}