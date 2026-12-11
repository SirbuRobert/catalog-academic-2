package ro.univ.catalog.service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Serviciu singleton pentru audit și logging CSV
 * Monitorizează toate operațiile sistemului pentru compliance și debugging
 * Thread-safe cu file locking pentru environment-uri concurente
 * 
 * @author Robert Sirbu
 * @version 2.0
 */
public class AuditService {
    
    private static volatile AuditService instance;
    private static final ReentrantLock lock = new ReentrantLock();
    
    // Configurare CSV
    private static final String AUDIT_DIR = "data/audit";
    private static final String AUDIT_FILE = "audit.csv";
    private static final String CSV_SEPARATOR = ",";
    private static final String CSV_HEADER = "timestamp,action,entity_type,entity_id,user,details,status";
    
    // Formatare timestamp
    private static final DateTimeFormatter TIMESTAMP_FORMAT = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    
    // File paths
    private final Path auditDirPath;
    private final Path auditFilePath;
    
    // Stati pentru acțiuni
    public enum ActionStatus {
        SUCCESS, ERROR, WARNING, INFO
    }
    
    // Tipuri de acțiuni pentru sistemul academic
    public enum AuditAction {
        // CRUD Operations
        CREATE_STUDENT, UPDATE_STUDENT, DELETE_STUDENT, FIND_STUDENT,
        CREATE_PROFESOR, UPDATE_PROFESOR, DELETE_PROFESOR, FIND_PROFESOR,
        CREATE_MATERIE, UPDATE_MATERIE, DELETE_MATERIE, FIND_MATERIE,
        CREATE_NOTA, UPDATE_NOTA, DELETE_NOTA, FIND_NOTA,
        CREATE_SPECIALIZARE, UPDATE_SPECIALIZARE, DELETE_SPECIALIZARE, FIND_SPECIALIZARE,
        CREATE_DEPARTAMENT, UPDATE_DEPARTAMENT, DELETE_DEPARTAMENT, FIND_DEPARTAMENT,
        
        // Business Operations
        CALCULEAZA_MEDIE_STUDENT, CALCULEAZA_MEDIE_MATERIE,
        CAUTARE_STUDENTI_BURSIERI, CAUTARE_PROFESORI_DEPARTAMENT,
        ASIGNEAZA_PROFESOR_MATERIE, INSCRIE_STUDENT_MATERIE,
        
        // System Operations
        DATABASE_INIT, DATABASE_RESET, CONNECTION_OPEN, CONNECTION_CLOSE,
        BACKUP_CREATE, IMPORT_DATA, EXPORT_DATA,
        
        // Security & Access
        LOGIN_ATTEMPT, LOGOUT, ACCESS_DENIED, PERMISSION_CHECK,
        
        // Reports & Statistics
        GENERATE_REPORT, CALCULATE_STATISTICS, EXPORT_CATALOG
    }
    
    /**
     * Constructor privat pentru Singleton
     */
    private AuditService() {
        this.auditDirPath = Paths.get(AUDIT_DIR);
        this.auditFilePath = auditDirPath.resolve(AUDIT_FILE);
        initializeAuditSystem();
    }
    
    /**
     * Returneaza instanta singleton (thread-safe)
     */
    public static AuditService getInstance() {
        if (instance == null) {
            lock.lock();
            try {
                if (instance == null) {
                    instance = new AuditService();
                }
            } finally {
                lock.unlock();
            }
        }
        return instance;
    }
    
    /**
     * Initializeaza sistemul de audit
     */
    private void initializeAuditSystem() {
        try {
            // Creare director audit daca nu exista
            if (!Files.exists(auditDirPath)) {
                Files.createDirectories(auditDirPath);
                System.out.println("[AUDIT] Director audit creat: " + auditDirPath);
            }
            
            // Creare fișier CSV cu header daca nu exista
            if (!Files.exists(auditFilePath)) {
                Files.write(auditFilePath, (CSV_HEADER + System.lineSeparator()).getBytes());
                System.out.println("[AUDIT] Fișier audit inițializat: " + auditFilePath);
            }
            
            // Log de inițializare
            logAction(AuditAction.DATABASE_INIT, "SYSTEM", null, "system", 
                     "Audit system initialized", ActionStatus.SUCCESS);
            
        } catch (IOException e) {
            System.err.println("[AUDIT ERROR] Nu pot inițializa sistemul de audit: " + e.getMessage());
            throw new RuntimeException("Audit system initialization failed", e);
        }
    }
    
    /**
     * Metodă principală pentru logging audit
     */
    public void logAction(AuditAction action, String entityType, Long entityId, 
                         String user, String details, ActionStatus status) {
        lock.lock();
        try {
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            String csvLine = buildCsvLine(timestamp, action.name(), entityType, 
                                        entityId, user, details, status.name());
            
            Files.write(auditFilePath, csvLine.getBytes(), 
                       StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            
            // Optional: log to console pentru development
            if (isVerboseLogging()) {
                System.out.println("[AUDIT] " + csvLine.replace(CSV_SEPARATOR, " | "));
            }
            
        } catch (IOException e) {
            System.err.println("[AUDIT ERROR] Nu pot scrie în fișierul de audit: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Overload pentru acțiuni de succes simple
     */
    public void logSuccess(AuditAction action, String entityType, Long entityId, String details) {
        logAction(action, entityType, entityId, getCurrentUser(), details, ActionStatus.SUCCESS);
    }
    
    /**
     * Overload pentru erori
     */
    public void logError(AuditAction action, String entityType, String details, Exception e) {
        String errorDetails = details + " | Error: " + e.getClass().getSimpleName() + 
                             " - " + e.getMessage();
        logAction(action, entityType, null, getCurrentUser(), errorDetails, ActionStatus.ERROR);
    }
    
    /**
     * Overload pentru warning-uri
     */
    public void logWarning(AuditAction action, String entityType, Long entityId, String details) {
        logAction(action, entityType, entityId, getCurrentUser(), details, ActionStatus.WARNING);
    }
    
    /**
     * Overload pentru informații generale
     */
    public void logInfo(AuditAction action, String details) {
        logAction(action, "SYSTEM", null, getCurrentUser(), details, ActionStatus.INFO);
    }
    
    /**
     * Construiește linia CSV escapând caracterele speciale
     */
    private String buildCsvLine(String timestamp, String action, String entityType, 
                               Long entityId, String user, String details, String status) {
        return String.join(CSV_SEPARATOR,
            escapeForCsv(timestamp),
            escapeForCsv(action),
            escapeForCsv(entityType),
            entityId != null ? entityId.toString() : "",
            escapeForCsv(user),
            escapeForCsv(details),
            escapeForCsv(status)
        ) + System.lineSeparator();
    }
    
    /**
     * Escape pentru valori CSV (quotes, commas, newlines)
     */
    private String escapeForCsv(String value) {
        if (value == null) return "";
        
        if (value.contains("\"") || value.contains(",") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
    
    /**
     * Returnează utilizatorul curent (pentru viitor - integration cu Spring Security)
     */
    private String getCurrentUser() {
        // TODO: Integrate cu Spring Security pentru user real
        return "system";
    }
    
    /**
     * Verifică dacă verbose logging este activat
     */
    private boolean isVerboseLogging() {
        return Boolean.parseBoolean(System.getProperty("audit.verbose", "false"));
    }
    
    // ===== METODE UTILITARE PENTRU ANALIZA AUDIT-ULUI =====
    
    /**
     * Returnează numărul total de intrări în audit
     */
    public long getTotalAuditEntries() {
        try (Stream<String> lines = Files.lines(auditFilePath)) {
            return lines.count() - 1; // -1 pentru header
        } catch (IOException e) {
            System.err.println("[AUDIT ERROR] Nu pot citi fișierul de audit: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Returnează calea către fișierul de audit
     */
    public String getAuditFilePath() {
        return auditFilePath.toAbsolutePath().toString();
    }
    
    /**
     * Returnează dimensiunea fișierului de audit în bytes
     */
    public long getAuditFileSize() {
        try {
            return Files.size(auditFilePath);
        } catch (IOException e) {
            return 0;
        }
    }
    
    /**
     * Creează un backup al fișierului de audit curent
     */
    public void createBackup() {
        lock.lock();
        try {
            String baseName = "audit_backup_" + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
            String backupName = baseName + ".csv";
            Path backupPath = auditDirPath.resolve(backupName);
            // sufix pentru backup-uri create in aceeasi milisecunda
            for (int i = 1; Files.exists(backupPath); i++) {
                backupName = baseName + "_" + i + ".csv";
                backupPath = auditDirPath.resolve(backupName);
            }
            
            Files.copy(auditFilePath, backupPath);
            
            logInfo(AuditAction.BACKUP_CREATE, "Audit backup created: " + backupName);
            System.out.println("[AUDIT] Backup creat: " + backupPath);
            
        } catch (IOException e) {
            logError(AuditAction.BACKUP_CREATE, "SYSTEM", "Backup creation failed", e);
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Rotație fișier audit când devine prea mare (>10MB)
     */
    public void rotateAuditFileIfNeeded() {
        long maxSize = 10 * 1024 * 1024; // 10MB
        
        // verificarea, backup-ul si golirea sub acelasi lock, ca sa nu se piarda intrari scrise intre ele
        lock.lock();
        try {
            if (getAuditFileSize() > maxSize) {
                createBackup();
                
                try {
                    // Resetează fișierul cu doar header-ul
                    Files.write(auditFilePath, (CSV_HEADER + System.lineSeparator()).getBytes());
                    logInfo(AuditAction.DATABASE_RESET, "Audit file rotated due to size limit");
                    
                } catch (IOException e) {
                    logError(AuditAction.DATABASE_RESET, "SYSTEM", "Audit rotation failed", e);
                }
            }
        } finally {
            lock.unlock();
        }
    }
    
    /**
     * Afișează statistici despre sistemul de audit
     */
    public void printAuditStatistics() {
        System.out.println("\n=== AUDIT SYSTEM STATISTICS ===");
        System.out.println("Audit file: " + getAuditFilePath());
        System.out.println("Total entries: " + getTotalAuditEntries());
        System.out.println("File size: " + getAuditFileSize() + " bytes");
        System.out.println("Directory: " + auditDirPath.toAbsolutePath());
        
        try {
            if (Files.exists(auditFilePath)) {
                System.out.println("Last modified: " + Files.getLastModifiedTime(auditFilePath));
            }
        } catch (IOException e) {
            System.err.println("Could not read file metadata: " + e.getMessage());
        }
    }
    
    /**
     * Force flush pentru testing
     */
    public void flush() {
        // Pentru CSV file-based logging, nu e nevoie de flush explicit
        // dar putem forța o verificare a integrității
        rotateAuditFileIfNeeded();
    }
    
    /**
     * Cleanup resources (opțional pentru graceful shutdown)
     */
    public void shutdown() {
        lock.lock();
        try {
            logInfo(AuditAction.DATABASE_RESET, "Audit system shutdown initiated");
            createBackup(); // Backup final
            System.out.println("[AUDIT] Sistem de audit închis cu succes");
        } finally {
            lock.unlock();
        }
    }
}