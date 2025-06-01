package ro.univ.catalog;

import ro.univ.catalog.config.DatabaseConfig;
import java.sql.Connection;

/**
 * Test pentru configuratia bazei de date H2
 * Ruleaza acest test pentru a verifica ca totul functioneaza
 */
public class TestDatabase {
    
    public static void main(String[] args) {
        System.out.println("=== TEST CONFIGURATIE H2 DATABASE ===");
        System.out.println("=====================================\n");
        
        try {
            // Test singleton
            System.out.println("1. Testez pattern Singleton...");
            DatabaseConfig config1 = DatabaseConfig.getInstance();
            DatabaseConfig config2 = DatabaseConfig.getInstance();
            
            if (config1 == config2) {
                System.out.println("[OK] Singleton pattern functioneaza corect!");
            } else {
                System.out.println("[ERROR] Problema cu Singleton pattern!");
                return;
            }
            
            // Test conexiune
            System.out.println("\n2. Testez conexiunea la H2...");
            Connection conn = config1.getConnection();
            
            if (conn != null && !conn.isClosed()) {
                System.out.println("[OK] Conexiune H2 stabilita cu succes!");
            } else {
                System.out.println("[ERROR] Problema cu conexiunea H2!");
                return;
            }
            
            // Afiseaza info despre DB
            System.out.println("\n3. Informatii baza de date:");
            config1.printDatabaseInfo();
            
            // Test reset (optional)
            System.out.println("\n4. Testez functia de reset...");
            config1.resetDatabase();
            System.out.println("[OK] Reset functioneaza!");
            
            // Info finala
            System.out.println("\n5. Status final:");
            config1.printDatabaseInfo();
            
            System.out.println("\n=== TOATE TESTELE AU TRECUT CU SUCCES! ===");
            System.out.println("Configuratia H2 este pregatita pentru utilizare.\n");
            
        } catch (Exception e) {
            System.err.println("[ERROR] EROARE IN TEST: " + e.getMessage());
            e.printStackTrace();
        }
    }
}