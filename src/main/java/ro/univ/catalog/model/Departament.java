package ro.univ.catalog.model;

/**
 * Clasa care reprezinta un departament dintr-o facultate
 * Versiunea 2.0 - cu suport pentru persistenta in DB
 */
public class Departament {
    private Long id;                    // ID pentru baza de date
    private String cod;
    private String nume;
    private String facultate;
    private String sef;
    
    /**
     * Constructor pentru creare departament nou (fara ID)
     */
    public Departament(String cod, String nume, String facultate) {
        this.cod = cod;
        this.nume = nume;
        this.facultate = facultate;
        this.sef = "";
    }
    
    /**
     * Constructor complet pentru creare departament nou
     */
    public Departament(String cod, String nume, String facultate, String sef) {
        this(cod, nume, facultate);
        this.sef = sef;
    }
    
    /**
     * Constructor pentru recreare din DB (cu ID)
     */
    public Departament(Long id, String cod, String nume, String facultate, String sef) {
        this.id = id;
        this.cod = cod;
        this.nume = nume;
        this.facultate = facultate;
        this.sef = sef;
    }
    
    // ===== GETTERS SI SETTERS =====
    
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public String getCod() { 
        return cod; 
    }
    
    public void setCod(String cod) { 
        this.cod = cod; 
    }
    
    public String getNume() { 
        return nume; 
    }
    
    public void setNume(String nume) { 
        this.nume = nume; 
    }
    
    public String getFacultate() { 
        return facultate; 
    }
    
    public void setFacultate(String facultate) { 
        this.facultate = facultate; 
    }
    
    public String getSef() { 
        return sef; 
    }
    
    public void setSef(String sef) { 
        this.sef = sef; 
    }
    
    @Override
    public String toString() {
        return nume + " (" + cod + ") - " + facultate +
               (sef != null && !sef.isEmpty() ? ", Sef: " + sef : "") +
               (id != null ? " [ID: " + id + "]" : "");
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Departament that = (Departament) obj;
        
        // Daca ambele au ID, compara dupa ID
        if (this.id != null && that.id != null) {
            return this.id.equals(that.id);
        }
        
        // Altfel compara dupa cod
        return cod.equals(that.cod);
    }
    
    @Override
    public int hashCode() {
        if (id != null) {
            return id.hashCode();
        }
        return cod.hashCode();
    }
}