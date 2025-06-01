package ro.univ.catalog.dao;

import ro.univ.catalog.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO abstract cu operatiile CRUD comune pentru toate entitatile
 * Implementeaza pattern-ul singleton pentru fiecare tip de DAO
 * 
 * @param <T> Tipul entitatii
 * @author Robert Sirbu
 * @version 2.0
 */
public abstract class GenericDAO<T> {
    
    protected DatabaseConfig dbConfig;
    
    /**
     * Constructor care initializeaza conexiunea la DB
     */
    protected GenericDAO() {
        this.dbConfig = DatabaseConfig.getInstance();
    }
    
    /**
     * Obtine conexiunea la baza de date
     */
    protected Connection getConnection() throws SQLException {
        return dbConfig.getConnection();
    }
    
    // ===== OPERATII CRUD ABSTRACTE =====
    
    /**
     * Creeaza o noua entitate in baza de date
     * @param entity Entitatea de creat
     * @return ID-ul entitatii create
     */
    public abstract Long create(T entity);
    
    /**
     * Gaseste o entitate dupa ID
     * @param id ID-ul entitatii
     * @return Entitatea gasita sau null
     */
    public abstract T findById(Long id);
    
    /**
     * Gaseste toate entitatile
     * @return Lista cu toate entitatile
     */
    public abstract List<T> findAll();
    
    /**
     * Actualizeaza o entitate existenta
     * @param entity Entitatea de actualizat
     * @return true daca actualizarea a reusit
     */
    public abstract boolean update(T entity);
    
    /**
     * Sterge o entitate dupa ID
     * @param id ID-ul entitatii de sters
     * @return true daca stergerea a reusit
     */
    public abstract boolean delete(Long id);
    
    /**
     * Numara toate entitatile din tabela
     * @return Numarul de entitati
     */
    public abstract long count();
    
    // ===== METODE UTILITARE =====
    
    /**
     * Verifica daca o entitate exista dupa ID
     * @param id ID-ul de verificat
     * @return true daca entitatea exista
     */
    public boolean exists(Long id) {
        return findById(id) != null;
    }
    
    /**
     * Afiseaza informatii despre tabela
     */
    public void printTableInfo() {
        System.out.println("[INFO] Tabela " + getTableName() + ": " + count() + " inregistrari");
    }
    
    /**
     * Returneaza numele tabelei pentru entitatea curenta
     * Trebuie implementat de fiecare DAO concret
     */
    protected abstract String getTableName();
}