package ro.univ.catalog.model;

/**
 * Clasa care reprezinta o specializare din cadrul unei facultati
 * Versiunea 2.0 - cu suport pentru persistenta in DB
 */
public class Specializare {
    private Long id;                    // ID pentru baza de date
    private String cod;
    private String nume;
    private String facultate;
    private int durata;
    private int locuri;
    
    /**
     * Constructor pentru creare specializare noua (fara ID)
     */
    public Specializare(String cod, String nume, String facultate, int durata) {
        this.cod = cod;
        this.nume = nume;
        this.facultate = facultate;
        this.durata = durata;
        this.locuri = 100; // default
    }
    
    /**
     * Constructor complet pentru creare specializare noua
     */
    public Specializare(String cod, String nume, String facultate, int durata, int locuri) {
        this(cod, nume, facultate, durata);
        this.locuri = locuri;
    }
    
    /**
     * Constructor pentru recreare din DB (cu ID)
     */
    public Specializare(Long id, String cod, String nume, String facultate, int durata, int locuri) {
        this.id = id;
        this.cod = cod;
        this.nume = nume;
        this.facultate = facultate;
        this.durata = durata;
        this.locuri = locuri;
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
    
    public int getDurata() { 
        return durata; 
    }
    
    public void setDurata(int durata) { 
        if (durata > 0) {
            this.durata = durata; 
        }
    }
    
    public int getLocuri() { 
        return locuri; 
    }
    
    public void setLocuri(int locuri) { 
        if (locuri > 0) {
            this.locuri = locuri; 
        }
    }
    
    @Override
    public String toString() {
        return nume + " (" + cod + ") - " + facultate + ", " + durata + 
               (durata == 1 ? " an" : " ani") + ", " + locuri + " locuri" +
               (id != null ? " [ID: " + id + "]" : "");
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Specializare that = (Specializare) obj;
        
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