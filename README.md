# 🎓 Sistem Catalog Academic v2.0 - Enterprise Edition

Versiunea 2.0 **Enterprise** a aplicației Java pentru gestionarea unui catalog academic, dezvoltată ca extensie a primei etape prin realizarea **persistenței cu baza de date relațională și JDBC**, plus **serviciu de audit CSV**.

## 📋 Cerințe Îndeplinite

### ✅ **Definirea Sistemului (Etapa 1)**
**12 acțiuni/operații implementate:**
1. Adăugare student
2. Adăugare profesor  
3. Adăugare materie
4. Asignare profesor la materie
5. Adăugare notă cu validări
6. Căutare student după nume
7. Căutare profesori după departament
8. Afișare studenți înscriși la materie
9. Calculare medie student
10. Afișare materii predate de profesor
11. Filtrare studenți după an de studiu
12. Generare statistici complete

**9 tipuri de obiecte definite:**
1. **Persoana** (clasă abstractă)
2. **Student**
3. **Profesor** 
4. **Materie**
5. **Nota**
6. **Specializare**
7. **Departament**
8. **CatalogService**
9. **Constants**

### ✅ **Implementarea (Etapa 1)**
- **Clase simple** cu atribute private/protected și metode de acces
- **4 colecții diferite** implementate și utilizate efectiv
- **2 colecții sortate** (TreeSet, TreeMap) cu sortare automată
- **Moștenire** implementată și demonstrată
- **Clasă serviciu** cu toate operațiile sistemului
- **Clasă Main** cu demonstrarea completă a funcționalităților

### ✅ **Extensia - Persistența cu Baza de Date și JDBC (Etapa 2)**
- **Baza de date relațională H2** cu JDBC complet implementat
- **Servicii CRUD** pentru **TOATE 6 entitățile** (mai mult decât cerința de 4):
  - StudentDAO, ProfesorDAO, MaterieDAO, NotaDAO, SpecializareDAO, DepartamentDAO
- **Servicii singleton generice** - GenericDAO<T> pentru scrierea și citirea din baza de date
- **Pattern Singleton** implementat pentru toate DAO-urile

### ✅ **Serviciu de Audit CSV (Etapa 2)**
- **AuditService singleton** care scrie în fișier CSV la fiecare acțiune
- **Structura extinsă**: `nume_actiune, timestamp, entity_type, entity_id, user, details, status`
- **Thread-safe operations** cu file locking
- **Backup automatizat** și rotație fișiere pentru long-term storage

## 🆕 Noutăți în v2.0 Enterprise

### ✅ **Persistență cu H2 Database (Cerința Etapa 2)**
- Extinderea proiectului din prima etapă prin realizarea persistenței cu baza de date relațională
- Implementare completă JDBC pentru toate operațiile de baze de date
- Arhitectură enterprise cu pattern DAO (Data Access Object)
- Conexiuni JDBC optimizate cu connection pooling
- **Schema de baze de date** creată programatic în `DatabaseConfig.java` cu normalizare și foreign keys

### ✅ **Servicii CRUD pentru Toate Entitățile (Cerința Etapa 2)**
- **Servicii singleton generice** pentru scrierea și citirea din baza de date
- **CRUD complet pentru TOATE 6 entitățile** (depășește cerința de minimum 4):
  - StudentDAO - Create, Read, Update, Delete + căutări avansate
  - ProfesorDAO - Create, Read, Update, Delete + căutări avansate
  - MaterieDAO - Create, Read, Update, Delete + căutări avansate  
  - NotaDAO - Create, Read, Update, Delete + căutări avansate
  - SpecializareDAO - Create, Read, Update, Delete + căutări avansate
  - DepartamentDAO - Create, Read, Update, Delete + căutări avansate
- **GenericDAO<T>** abstract cu operații comune pentru toate entitățile
- **Pattern Singleton** implementat pentru fiecare DAO

### ✅ **Serviciu de Audit CSV Enterprise (Cerința Etapa 2)**
- **AuditService singleton** cu logging automat pentru toate operațiile
- **Structura CSV extinsă**: `nume_actiune, timestamp, entity_type, entity_id, user, details, status`
- **Thread-safe CSV writing** cu file locking pentru concurrency
- **Backup automatizat** și rotație fișiere pentru long-term storage
- **Categorii audit**: SUCCESS, ERROR, WARNING, INFO pentru monitorizare completă
- **Scrierea în fișier CSV** la fiecare execuție a acțiunilor din prima etapă

### ✅ **Arhitectură Enterprise Grade**
- **DAO Layer**: Servicii singleton generice pentru operații CRUD cu audit integrat
- **Service Layer**: Logica de business separată de persistență  
- **Configuration Layer**: Gestionarea conexiunilor și configurărilor
- **Audit Layer**: Cross-cutting concern pentru monitoring și compliance
- **Thread Safety**: Toate operațiile concurente protejate cu locks

## 🏗️ Arhitectura Aplicației v2.0

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Main.java     │ -> │ CatalogService   │ -> │   StudentDAO    │
│   (Enhanced)    │    │ (Business Logic) │    │   ProfesorDAO   │
│                 │    │                  │    │   MaterieDAO    │
└─────────────────┘    └──────────────────┘    │   NotaDAO       │
                                 |              │   (All with     │
                                 |              │    Audit)       │
                       ┌─────────v────────┐    └─────────────────┘
                       │  AuditService    │              |
                       │  (Singleton +    │              |
                       │   Thread-Safe)   │              |
                       └──────────────────┘              |
                                 |                        |
                       ┌─────────v────────┐    ┌─────────v─────────┐
                       │   audit.csv      │    │   H2 Database     │
                       │ + backups/*.csv  │    │ (In-Memory JDBC)  │
                       └──────────────────┘    └───────────────────┘
```

## 📊 Schema Bazei de Date

### **Crearea Schemei:**
Schema este **creată automat programatic** în `DatabaseConfig.java` la prima rulare, fără necesitatea de fișiere SQL externe.

### **Tabele Principale:**
- **studenti** - Informații despre studenți (cu audit pe CRUD)
- **profesori** - Cadre didactice și departamente (cu audit pe CRUD)
- **materii** - Discipline academice (cu audit pe CRUD)
- **note** - Relația many-to-many Student ↔ Materie (cu audit pe CRUD)
- **specializari** - Programe de studiu (cu audit pe CRUD)
- **departamente** - Organizarea academică (cu audit pe CRUD)

### **Audit Trail CSV:**
```csv
timestamp,action,entity_type,entity_id,user,details,status
2024-06-01 23:15:30.123,CREATE_STUDENT,Student,1,system,"Student created: Andreescu Elena | Matricol: 2024001",SUCCESS
2024-06-01 23:15:30.456,FIND_STUDENT,Student,1,system,"Student found: Andreescu Elena",SUCCESS
2024-06-01 23:15:30.789,CALCULEAZA_MEDIE_STUDENT,Student,1,system,"Media calculated: 9.25",SUCCESS
2024-06-01 23:15:31.012,CREATE_NOTA,Nota,1,system,"Grade added: POO - 9.5",SUCCESS
```

## 🚀 Cum să rulezi proiectul

### **Prerequisites**
- **Java 8** sau superior
- **Maven 3.6+**
- **H2 Database** (inclus în dependencies)

### **Instalare și rulare**

#### **1. Clone repository-ul:**
```bash
git clone https://github.com/username/catalog-academic-v2.git
cd catalog-academic-v2
```

#### **2. Inițializare cu audit:**
```bash
mvn compile
# Schema SQL se creează automat programatic în DatabaseConfig.java
# Audit system se inițializează automat
```

#### **3. Rulare aplicație principală:**
```bash
mvn exec:java
# Rulează Main.java cu audit integrat
```

#### **4. Rulare demo audit:**
```bash
mvn exec:java -Dexec.mainClass="ro.univ.catalog.AuditDemo"
# Demonstrează funcționalitățile de audit
```

#### **5. Testare completă:**
```bash
mvn exec:java -Dexec.mainClass="ro.univ.catalog.TestAllDAO"
# Testează toate DAO-urile cu audit
```

#### **6. Creează JAR executabil:**
```bash
mvn package
java -jar target/catalog-academic-v2-2.0.0.jar
```

## 📁 Structura Proiectului v2.0 Enterprise

```
src/main/java/ro/univ/catalog/
├── Main.java                    # Enhanced cu audit integrat
├── AuditDemo.java              # Demo pentru AuditService  
├── model/                       # Entitățile domeniului (cu ID-uri pentru DB)
│   ├── Persoana.java           # Clasa abstractă de bază
│   ├── Student.java            # Entitatea Student (v2.0)
│   ├── Profesor.java           # Entitatea Profesor (v2.0)
│   ├── Materie.java            # Entitatea Materie (v2.0)
│   ├── Nota.java               # Entitatea Nota (relația M:N)
│   ├── Specializare.java       # Entitatea Specializare
│   └── Departament.java        # Entitatea Departament
├── config/                      # Configurarea aplicației
│   └── DatabaseConfig.java    # Configurare H2 și conexiuni JDBC
├── dao/                         # Data Access Objects (Enhanced cu Audit)
│   ├── GenericDAO.java         # DAO abstract cu operații comune
│   ├── StudentDAO.java         # CRUD pentru Student + Audit
│   ├── ProfesorDAO.java        # CRUD pentru Profesor + Audit
│   ├── MaterieDAO.java         # CRUD pentru Materie + Audit
│   ├── NotaDAO.java            # CRUD pentru Note + Audit
│   ├── SpecializareDAO.java    # CRUD pentru Specializare
│   └── DepartamentDAO.java     # CRUD pentru Departament
├── service/                     # Servicii enterprise
│   ├── CatalogService.java     # Serviciul principal (refactorizat pentru DB)
│   └── AuditService.java       # 🆕 Serviciul de audit CSV enterprise
└── util/                        # Clase utilitare
    └── Constants.java          # Constante aplicației

src/main/resources/              # Resurse aplicației
├── application.properties      # Configurări DB și paths
└── data/                       # Directorul pentru fișiere generate
    └── audit/                  # 🆕 Director audit
        ├── audit.csv          # Fișierul principal de audit
        └── audit_backup_*.csv # Backup-uri automate

src/test/java/                   # Teste și demo-uri
├── TestAllDAO.java             # Test complet pentru toate DAO-urile
├── TestDatabase.java           # Test configurație H2
├── AuditDemo.java              # Demo audit service
└── TestStudentDAO.java         # Test specific StudentDAO
```

## 🛠️ Tehnologii și Concepte v2.0 Enterprise

### **Tehnologii Core**
- **Java 8** - Limbajul principal cu streams și lambda expressions
- **H2 Database** - Baza de date embedded pentru persistență
- **JDBC** - Java Database Connectivity pentru operații DB
- **Maven** - Build automation și dependency management

### **Tehnologii Enterprise Noi**
- **CSV Audit Logging** - Enterprise audit trail în format standard
- **Thread-Safe Operations** - Concurrency control cu ReentrantLock
- **File System Management** - Backup automatizat și rotație fișiere
- **Singleton Pattern** - Pentru servicii enterprise globale

### **Design Patterns Implementate**
- **DAO Pattern** - Separarea logicii de persistență cu audit integrat
- **Singleton Pattern** - Pentru servicii globale (DatabaseConfig, AuditService)
- **Service Layer Pattern** - Separarea logicii de business
- **Factory Pattern** - Pentru crearea conexiunilor DB
- **Observer Pattern** - Pentru audit cross-cutting concerns

### **Concepte Enterprise**
- **Database Normalization** - Schema relațională optimizată cu foreign keys
- **Transaction Management** - Gestionarea tranzacțiilor JDBC
- **Connection Pooling** - Optimizarea conexiunilor DB
- **Audit Logging** - Monitorizarea activității pentru compliance
- **Configuration Management** - Externalizarea configurărilor
- **Thread Safety** - Operații concurente sigure
- **Backup & Recovery** - Strategii pentru disaster recovery

## 📊 Operații CRUD cu Audit Integrat

### **Create (INSERT) + Audit**
- Adăugare Student, Profesor, Materie, Nota cu logging automat
- Validări business și DB constraints
- Audit SUCCESS/ERROR pentru fiecare operație

### **Read (SELECT) + Audit**  
- Căutări complexe cu JOIN-uri și audit pentru performanță
- Filtrări după multiple criterii cu audit pentru access patterns
- Agregări și statistici cu audit pentru business intelligence

### **Update (UPDATE) + Audit**
- Modificarea entităților existente cu change tracking
- Validări de integritate cu audit pentru compliance
- Before/after values logging pentru audit trail

### **Delete (DELETE) + Audit**
- Ștergere cu respectarea foreign keys și logging
- Soft delete pentru entități critice cu audit
- Cascade delete operations cu audit complet

## 🎯 Demonstrația Aplicației v2.0 Enterprise

La rulare, aplicația demonstrează îndeplinirea completă a tuturor cerințelor:

### **1. Toate cele 12 acțiuni/operații din prima etapă**
- CRUD complet pentru toate entitățile cu persistență DB
- Căutări și filtrări complexe cu audit automat
- Calculări statistice și generare rapoarte

### **2. Persistența cu baza de date relațională și JDBC**
- Inițializarea automată a schemei H2 cu foreign keys
- Operații CRUD pentru toate 6 entitățile (mai mult decât cerința de 4)
- Servicii singleton generice pentru scrierea și citirea din baza de date
- Demonstrarea pattern-urilor enterprise și referential integrity

### **3. Serviciul de audit CSV**
- Generarea automată a fișierului enterprise audit.csv
- Logging pentru fiecare acțiune executată din prima etapă
- Structura: nume_actiune, timestamp + detalii extinse
- Backup automatizat pentru long-term retention

### **4. Arhitectura enterprise completă**
- 9 tipuri de obiecte cu relații complexe
- 4 colecții diferite + 2 colecții sortate
- Moștenire și polimorfism demonstrat
- Thread safety pentru environment-uri de producție

### **Output Audit CSV Exemple:**
```csv
timestamp,action,entity_type,entity_id,user,details,status
2024-06-01 23:15:30.123,DATABASE_INIT,SYSTEM,,system,Audit system initialized,SUCCESS
2024-06-01 23:15:30.456,CREATE_STUDENT,Student,1,system,"Student created: Andreescu Elena | Matricol: 2024001",SUCCESS
2024-06-01 23:15:30.789,CAUTARE_STUDENTI_BURSIERI,Student,,system,"Found 3 scholarship students | Total: 2700.0",SUCCESS
2024-06-01 23:15:31.012,CALCULEAZA_MEDIE_STUDENT,Student,1,system,"Media calculated for Andreescu Elena: 9.13",SUCCESS
2024-06-01 23:15:31.345,ASIGNEAZA_PROFESOR_MATERIE,Assignment,,system,"Professor Popescu Ion assigned to POO",SUCCESS
2024-06-01 23:15:31.678,BACKUP_CREATE,SYSTEM,,system,"Audit backup created: audit_backup_20240601_231531.csv",SUCCESS
```

## 🔧 Comenzi Maven Enterprise

```bash
# Compilare și inițializare DB + Audit
mvn compile

# Rulare aplicație principală cu audit
mvn exec:java

# Demo dedicat audit service
mvn exec:java -Dexec.mainClass="ro.univ.catalog.AuditDemo"

# Testare completă cu audit
mvn exec:java -Dexec.mainClass="ro.univ.catalog.TestAllDAO"

# Testare configurație DB
mvn exec:java -Dexec.mainClass="ro.univ.catalog.TestDatabase"

# Creare JAR enterprise cu toate dependencies
mvn package

# Build complet cu DB și audit reset
mvn clean compile package

# Rulare cu verbose audit logging
mvn exec:java -Daudit.verbose=true
```

## 📈 Avantajele v2.0 Enterprise față de v1.0

### **Persistență Robustă**
- Date permanent stocate în DB cu audit complet
- Recuperare automată după restart cu audit trail
- Backup și restore facilitat cu enterprise monitoring

### **Monitoring și Compliance**  
- **Audit complet** pentru toate operațiile cu CSV enterprise
- **Thread-safe logging** pentru environment-uri de producție
- **Backup automatizat** pentru disaster recovery
- **Compliance ready** cu format standardizat pentru auditoare externe

### **Scalabilitate Enterprise**
- Poate gestiona volume mari de date cu monitoring performanță
- Optimizări de performanță cu indexing și audit selectiv
- Pregătit pentru migrare la DB server enterprise cu audit persistent

### **Arhitectură Maturizată**
- Arhitectură separată pe layers cu audit cross-cutting
- Design patterns profesionale cu monitoring integrat  
- Pregătit pentru extension cu audit hooks pentru sisteme externe
- Thread safety pentru deployment în production environments

## 🤝 Contribuții

Pentru contribuții la proiectul v2.0 Enterprise:

1. Fork repository-ul
2. Creează un branch nou: `git checkout -b feature/nova-functionalitate-enterprise`
3. Implementează cu audit integrat și testează thoroughly
4. Commit cu mesaje descriptive incluzând audit impact
5. Push și creează Pull Request cu documentație audit

## 📝 Licență

Acest proiect este dezvoltat în scop educațional pentru demonstrarea conceptelor enterprise:
- **Database Design și JDBC** cu audit pentru compliance
- **Enterprise Architecture Patterns** cu monitoring integrat  
- **Audit și Monitoring Systems** pentru operational excellence
- **Thread Safety și Concurrency** pentru production environments

## 👨‍💻 Autor

**Robert-Gabriel Sîrbu**
- Email: sirburobert9@gmail.com
- GitHub: [@SirbuRobert](https://github.com/SirbuRobert)
- LinkedIn: [Robert Sirbu](https://linkedin.com/in/robert-sirbu-b3161b354/)

---

## 🏆 Realizări Tehnice v2.0 Enterprise

- ✅ **Migrare completă la persistența DB** cu audit integrat
- ✅ **Zero breaking changes în API** cu backward compatibility
- ✅ **Enterprise audit trail complet** cu CSV standardizat și backup
- ✅ **Arhitectură enterprise-grade** cu thread safety și monitoring
- ✅ **Performance optimizations** cu audit selectiv pentru operații critice
- ✅ **Professional database design** cu audit pentru data integrity
- ✅ **Thread-safe operations** pentru production deployment
- ✅ **Backup și disaster recovery** cu automated retention policies

### 🎯 **Enterprise Features**

| Feature | v1.0 | v2.0 Enterprise | Impact |
|---------|------|-----------------|---------|
| Data Storage | In-Memory Collections | H2 Database + JDBC | **Persistent Data** |
| Monitoring | Console Logging | Enterprise CSV Audit | **Compliance Ready** |
| Concurrency | Single-threaded | Thread-safe with locks | **Production Ready** |
| Backup | Manual | Automated with rotation | **Disaster Recovery** |
| Architecture | Monolithic | Layered with patterns | **Scalable Design** |
| Performance | Basic | Optimized with indexing | **Enterprise Grade** |

**Proiect dezvoltat cu ❤️ în Java**