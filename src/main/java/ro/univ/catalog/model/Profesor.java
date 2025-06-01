package ro.univ.catalog.model;

/**
 * Clasa care reprezinta un profesor din sistem
 * Mosteneste din Persoana si adauga atribute specifice profesorului
 * Versiunea 2.0 - cu suport pentru persistenta in DB
 */
public class Profesor extends Persoana {
    private Long id;                    // ID pentru baza de date
    private Departament departament;
    private String grad;
    private double salariu;
    
    /**
     * Constructor pentru creare profesor nou (fara ID)
     */
    public Profesor(String nume, String prenume, String CNP, String email, 
                    Departament departament, String grad, double salariu) {
        super(nume, prenume, CNP, email);
        this.departament = departament;
        this.grad = grad;
        this.salariu = salariu;
    }
    
    /**
     * Constructor pentru recreare din DB (cu ID)
     */
    public Profesor(Long id, String nume, String prenume, String CNP, String email, 
                    Departament departament, String grad, double salariu) {
        super(nume, prenume, CNP, email);
        this.id = id;
        this.departament = departament;
        this.grad = grad;
        this.salariu = salariu;
    }
    
    // ===== GETTERS SI SETTERS =====
    
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public Departament getDepartament() { 
        return departament; 
    }
    
    public void setDepartament(Departament departament) { 
        this.departament = departament; 
    }
    
    public String getGrad() { 
        return grad; 
    }
    
    public void setGrad(String grad) { 
        this.grad = grad; 
    }
    
    public double getSalariu() { 
        return salariu; 
    }
    
    public void setSalariu(double salariu) { 
        if (salariu > 0) {
            this.salariu = salariu; 
        }
    }
    
    @Override
    public String toString() {
        return grad + " " + super.toString() + " - " + departament.getNume() +
               (id != null ? " [ID: " + id + "]" : "");
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Profesor profesor = (Profesor) obj;
        
        // Daca ambele au ID, compara dupa ID
        if (this.id != null && profesor.id != null) {
            return this.id.equals(profesor.id);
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