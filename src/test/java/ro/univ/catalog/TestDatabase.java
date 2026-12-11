package ro.univ.catalog;

import org.junit.Before;
import org.junit.Test;
import ro.univ.catalog.config.DatabaseConfig;
import ro.univ.catalog.dao.StudentDAO;

import java.sql.Connection;

import static org.junit.Assert.*;

public class TestDatabase {
    
    private DatabaseConfig dbConfig;
    
    @Before
    public void setUp() {
        dbConfig = DatabaseConfig.getInstance();
        dbConfig.resetDatabase();
    }
    
    @Test
    public void getInstanceReturneazaAceeasiInstanta() {
        // Given
        DatabaseConfig config1 = DatabaseConfig.getInstance();
        
        // When
        DatabaseConfig config2 = DatabaseConfig.getInstance();
        
        // Then
        assertSame(config1, config2);
    }
    
    @Test
    public void getConnectionReturneazaConexiuneDeschisa() throws Exception {
        // When
        try (Connection conn = dbConfig.getConnection()) {
            // Then
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }
    
    @Test
    public void inchidereaUneiConexiuniNuLeAfecteazaPeCelelalte() throws Exception {
        // Given
        try (Connection conn1 = dbConfig.getConnection()) {
            Connection conn2 = dbConfig.getConnection();
            
            // When
            conn2.close();
            
            // Then
            assertNotSame(conn1, conn2);
            assertFalse(conn1.isClosed());
        }
    }
    
    @Test
    public void resetDatabaseGolesteTabelele() {
        // Given
        StudentDAO studentDAO = StudentDAO.getInstance();
        
        // When
        dbConfig.resetDatabase();
        
        // Then
        assertEquals(0, studentDAO.count());
    }
}
