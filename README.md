# 🎓 Sistem Catalog Academic v2.0

Versiunea 2.0 a aplicației Java pentru gestionarea unui catalog academic, cu **persistență în baza de date H2** și **serviciu de audit CSV**.

## 🆕 Noutăți în v2.0

### ✅ **Persistență cu H2 Database**
- Migrare completă de la colecții in-memory la baza de date relațională
- Arhitectură enterprise cu pattern DAO (Data Access Object)
- Conexiuni JDBC optimizate cu connection pooling
- Schema de baze de date normalizată cu foreign keys

### ✅ **Serviciu de Audit CSV**
- Logging automat pentru toate operațiile sistemului
- Format: `nume_actiune,timestamp,tip_entitate,id_entitate,utilizator,detalii`
- Monitorizare completă a activității utilizatorilor

### ✅ **Arhitectură Enterprise**
- **DAO Layer**: Servicii singleton generice pentru operații CRUD
- **Service Layer**: Logica de business separată de persistență  
- **Configuration Layer**: Gestionarea conexiunilor și configurărilor
- **Audit Layer**: Cross-cutting concern pentru monitoring

## 🏗️ Arhitectura Aplicației

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Main.java     │ -> │ CatalogService   │ -> │   StudentDAO    │
│                 │    │ (Business Logic) │    │   ProfesorDAO   │
│                 │    │                  │    │   MaterieDAO    │
└─────────────────┘    └──────────────────┘    │   NotaDAO       │
                                 |              └─────────────────┘
                                 |                        |
                       ┌─────────v────────┐              |
                       │  AuditService    │              |
                       │  (Singleton)     │              |
                       └──────────────────┘              |
                                 |                        |
                       ┌─────────v────────┐    ┌─────────v─────────┐
                       │   audit.csv      │    │   H2 Database     │
                       └──────────────────┘    └───────────────────┘
```

## 📊 Schema Bazei de Date

### **Tabele Principale:**
- **studenti** - Informații despre studenți
- **profesori** - Cadre didactice și departamente
- **materii** - Discipline academice  
- **note** - Relația many-to-many Student ↔ Materie
- **specializari** - Programe de studiu
- **departamente** - Organizarea academică

### **Relații:**
- Student **N:1** Specializare
- Profesor **N:1** Departament  
- Materie **N:1** Profesor (titular)
- Nota **N:1** Student, **N:1** Materie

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

#### **2. Inițializare baza de date:**
```bash
mvn compile
# Schema SQL se execută automat la prima rulare
```

#### **3. Rulare:**
```bash
mvn exec:java
```

#### **4. Creează JAR executabil:**
```bash
mvn package
java -jar target/catalog-academic-v2-2.0.0.jar
```

## 📁 Structura Proiectului v2.0

```
src/main/java/ro/univ/catalog/
├── Main.java                    # Clasa principală  
├── model/                       # Entitățile domeniului (cu ID-uri pentru DB)
│   ├── Persoana.java           # Clasa abstractă de bază
│   ├── Student.java            # Entitatea Student (cu DB mapping)
│   ├── Profesor.java           # Entitatea Profesor (cu DB mapping)
│   ├── Materie.java            # Entitatea Materie (cu DB mapping)
│   ├── Nota.java               # Entitatea Nota (relația M:N)
│   ├── Specializare.java       # Entitatea Specializare
│   └── Departament.java        # Entitatea Departament
├── config/                      # Configurarea aplicației
│   └── DatabaseConfig.java    # Configurare H2 și conexiuni JDBC
├── dao/                         # Data Access Objects (Persistență)
│   ├── GenericDAO.java         # DAO abstract cu operații comune
│   ├── StudentDAO.java         # CRUD pentru Student
│   ├── ProfesorDAO.java        # CRUD pentru Profesor  
│   ├── MaterieDAO.java         # CRUD pentru Materie
│   ├── NotaDAO.java            # CRUD pentru Note
│   ├── SpecializareDAO.java    # CRUD pentru Specializare
│   └── DepartamentDAO.java     # CRUD pentru Departament
├── service/                     # Logica de business
│   ├── CatalogService.java     # Serviciul principal (refactorizat pentru DB)
│   └── AuditService.java       # Serviciul de audit CSV
├── util/                        # Clase utilitare
│   └── Constants.java          # Constante aplicației
└── sql/                         # Scripts de bază de date
    └── schema.sql              # DDL pentru crearea tabelelor

src/main/resources/              # Resurse aplicației
├── application.properties      # Configurări DB și paths
└── data/                       # Directorul pentru fișiere generate
    └── audit.csv              # Fișierul de audit (generat automat)
```

## 🛠️ Tehnologii și Concepte v2.0

### **Tehnologii Noi**
- **H2 Database** - Baza de date embedded pentru persistență
- **JDBC** - Java Database Connectivity pentru operații DB
- **CSV Logging** - Audit trail în format CSV

### **Design Patterns Implementate**
- **DAO Pattern** - Separarea logicii de persistență
- **Singleton Pattern** - Pentru servicii globale (DatabaseConfig, AuditService)
- **Service Layer Pattern** - Separarea logicii de business
- **Factory Pattern** - Pentru crearea conexiunilor DB

### **Concepte Enterprise**
- **Database Normalization** - Schema relațională optimizată
- **Transaction Management** - Gestionarea tranzacțiilor JDBC
- **Connection Pooling** - Optimizarea conexiunilor DB
- **Audit Logging** - Monitorizarea activității sistemului
- **Configuration Management** - Externalizarea configurărilor

## 📊 Operații CRUD Implementate

### **Create (INSERT)**
- Adăugare Student, Profesor, Materie, Nota
- Validări business și DB constraints
- Audit logging automat

### **Read (SELECT)**  
- Căutări complexe cu JOIN-uri
- Filtrări după multiple criterii
- Agregări și statistici

### **Update (UPDATE)**
- Modificarea entităților existente
- Validări de integritate
- Audit trail pentru modificări

### **Delete (DELETE)**
- Ștergere cu respectarea foreign keys
- Soft delete pentru entități critice
- Logging pentru operații de ștergere

## 🎯 Demonstrația Aplicației v2.0

La rulare, aplicația demonstrează:

1. **Inițializarea DB** - Crearea automată a schemei
2. **Operații CRUD** - Pentru toate entitățile cu persistență DB
3. **Audit Logging** - Generarea automată a fișierului CSV
4. **Căutări complexe** - Query-uri cu JOIN-uri și agregări
5. **Statistici avansate** - Calculări bazate pe date persistente
6. **Integritate referențială** - Demonstrarea foreign keys

### **Output Audit CSV:**
```csv
nume_actiune,timestamp,tip_entitate,id_entitate,utilizator,detalii
ADAUGA_STUDENT,2024-06-01 10:30:15,Student,1,system,"Andreescu Elena"
CAUTA_STUDENT,2024-06-01 10:31:22,Student,1,system,"Cautare dupa nume: Elena"
CALCULEAZA_MEDIE,2024-06-01 10:32:10,Student,1,system,"Medie: 9.13"
ADAUGA_NOTA,2024-06-01 10:32:45,Nota,1,system,"Student: 1, Materie: 1, Nota: 9.5"
```

## 🔧 Comenzi Maven Utile

```bash
# Compilare și inițializare DB
mvn compile

# Rulare aplicație
mvn exec:java

# Testare (când vor fi implementate)
mvn test

# Creare JAR cu dependencies
mvn package

# Curățare build
mvn clean

# Build complet cu DB reset
mvn clean compile package
```

## 📈 Avantajele v2.0 față de v1.0

### **Persistență Robustă**
- Date permanent stocate în DB
- Recuperare automată după restart
- Backup și restore facilitat

### **Scalabilitate**  
- Poate gestiona volume mari de date
- Optimizări de performanță cu indexing
- Pregătit pentru migrare la DB server

### **Monitorizare**
- Audit complet pentru compliance
- Tracking pentru debugging
- Analiză comportament utilizatori

### **Maturitate Enterprise**
- Arhitectură separată pe layers
- Design patterns profesionale  
- Pregătit pentru extension

## 🤝 Contribuții

Pentru contribuții la proiectul v2.0:

1. Fork repository-ul
2. Creează un branch nou: `git checkout -b feature/nova-functionalitate-db`
3. Implementează și testează
4. Commit cu mesaje descriptive
5. Push și creează Pull Request

## 📝 Licență

Acest proiect este dezvoltat în scop educațional pentru demonstrarea conceptelor:
- Database Design și JDBC
- Enterprise Architecture Patterns  
- Audit și Monitoring Systems

## 👨‍💻 Autor

**Robert-Gabriel Sîrbu**
- Email: sirburobert9@gmail.com
- GitHub: [@SirbuRobert](https://github.com/SirbuRobert)
- LinkedIn: [Robert Sirbu](https://linkedin.com/in/robert-sirbu-b3161b354/)

---

## 🏆 Realizări Tehnice v2.0

- ✅ **Migrare completă la persistența DB**
- ✅ **Zero breaking changes în API**
- ✅ **Audit trail complet**  
- ✅ **Arhitectură enterprise-grade**
- ✅ **Performance optimizations**
- ✅ **Professional database design**

**Proiect evoluat de la POO la Enterprise Architecture cu ❤️ în Java**