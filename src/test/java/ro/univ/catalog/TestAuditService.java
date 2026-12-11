package ro.univ.catalog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ro.univ.catalog.service.AuditService;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class TestAuditService {
    
    private AuditService auditService;
    private Path auditDir;
    private Set<Path> backupuriInitiale;
    
    @Before
    public void setUp() throws IOException {
        auditService = AuditService.getInstance();
        auditDir = Paths.get(auditService.getAuditFilePath()).getParent();
        backupuriInitiale = backupuri();
    }
    
    @After
    public void tearDown() throws IOException {
        for (Path backup : backupuri()) {
            if (!backupuriInitiale.contains(backup)) {
                Files.deleteIfExists(backup);
            }
        }
    }
    
    @Test
    public void getInstanceReturneazaSingleton() {
        // When
        AuditService alt = AuditService.getInstance();
        
        // Then
        assertSame(auditService, alt);
    }
    
    @Test
    public void logInfoAdaugaOIntrareInFisier() {
        // Given
        long inainte = auditService.getTotalAuditEntries();
        
        // When
        auditService.logInfo(AuditService.AuditAction.GENERATE_REPORT, "Test raport");
        
        // Then
        assertEquals(inainte + 1, auditService.getTotalAuditEntries());
    }
    
    @Test
    public void logErrorScrieStatusulSiExceptia() throws IOException {
        // When
        auditService.logError(AuditService.AuditAction.DELETE_STUDENT, "Student", 
            "Acces interzis", new SecurityException("User not authorized"));
        
        // Then
        String ultimaLinie = ultimaLinie();
        assertTrue(ultimaLinie.contains("DELETE_STUDENT"));
        assertTrue(ultimaLinie.contains("SecurityException"));
        assertTrue(ultimaLinie.endsWith(",ERROR"));
    }
    
    @Test
    public void doiBackupuriConsecutiveCreeazaFisiereDiferite() throws IOException {
        // When
        auditService.createBackup();
        auditService.createBackup();
        
        // Then
        Set<Path> noi = backupuri();
        noi.removeAll(backupuriInitiale);
        assertEquals(2, noi.size());
    }
    
    @Test
    public void rotatiaNuGolesteFisierulSubLimita() {
        // Given
        auditService.logInfo(AuditService.AuditAction.GENERATE_REPORT, "Inainte de rotatie");
        long inainte = auditService.getTotalAuditEntries();
        
        // When
        auditService.rotateAuditFileIfNeeded();
        
        // Then
        assertEquals(inainte, auditService.getTotalAuditEntries());
    }
    
    private Set<Path> backupuri() throws IOException {
        Set<Path> rezultat = new HashSet<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(auditDir, "audit_backup_*.csv")) {
            for (Path p : stream) {
                rezultat.add(p);
            }
        }
        return rezultat;
    }
    
    private String ultimaLinie() throws IOException {
        java.util.List<String> linii = Files.readAllLines(Paths.get(auditService.getAuditFilePath()));
        return linii.get(linii.size() - 1);
    }
}
