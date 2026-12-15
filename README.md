## Spustenie projektu TechFix

Požiadavky

Pred spustením aplikácie je potrebné mať nainštalované:

- JDK 21 alebo novšie kompatibilné JDK
- Apache Maven
- Docker Desktop (Windows) alebo Docker Engine (Linux)
- Docker Compose

1. Stiahnutie projektu

Naklonujte repozitár alebo rozbaľte projekt do zvoleného priečinka.

Otvorte terminál v koreňovom priečinku projektu, v ktorom sa nachádzajú súbory `pom.xml` a `docker-compose.yaml`.

2. Spustenie databázy

Spustite databázu MySQL pomocou Docker Compose:

`docker compose up -d`

Tým sa spustí databázový server potrebný na fungovanie aplikácie.

3. Spustenie aplikácie

V koreňovom priečinku projektu vykonajte príkaz:

`mvn clean javafx:run`

Maven automaticky stiahne potrebné závislosti, skompiluje zdrojový kód a spustí JavaFX aplikáciu.

4. Prvé spustenie a prihlásenie

Pri prvom spustení aplikácie je potrebné vytvoriť heslo pre administrátorský účet prostredníctvom okna Initial Administrator Setup.

Po vytvorení hesla sa používateľ môže prihlásiť prostredníctvom prihlasovacieho okna:

- Email: `admin@techfix.sk`
- Heslo: heslo nastavené počas prvotnej konfigurácie.

Po úspešnom prihlásení sa zobrazí hlavné okno aplikácie TechFix.

5. Zastavenie databázy

Ak chcete zastaviť databázový server, vykonajte:

`docker compose down`

Tento príkaz zastaví a odstráni kontajnery vytvorené pomocou Docker Compose. Dáta databázy sa zachovajú, ak sú uložené v nakonfigurovanom Docker volume.

Poznámky

- Databáza MySQL musí byť spustená pred spustením aplikácie.
- Aplikácia používa JavaFX na vytvorenie grafického používateľského rozhrania.
- Závislosti Java projektu sa spravujú pomocou Maven.
- Pri problémoch so spustením skontrolujte, či Docker Desktop alebo Docker Engine správne funguje a či je databáza dostupná.


<img width="1171" height="674" alt="image" src="https://github.com/user-attachments/assets/a67cdca3-2c1e-4d84-a8e8-65b230e51f07" /># pazc
### Diagram:
<img width="1171" height="674" alt="image" src="https://github.com/user-attachments/assets/cf06a6eb-db07-4144-bc41-1e78f2895038" />


===============================================

### Prepojenie databázových tabuliek s GUI okna

1. **`MainDashboard.fxml` (Hlavné okno)**
   * **Záložka „Servisné požiadavky“:**

     `ServiceRequest` — načítanie zoznamu požiadaviek a ich stavov.

     `User` — zobrazenie mena zákazníka (`customerId`) a priradeného zamestnanca (`employeeId`).

     `Device` — zobrazenie informácií o opravovanom zariadení (`deviceId`).
   * **Záložka „Sklad náhradných dielov“:**

     `SparePart` — načítanie zoznamu dielov, ich množstva (`quantity`) a cien.
   * **Záložka „Zákazníci a zariadenia“:**

     `User` — zobrazenie zoznamu používateľov s rolou `CUSTOMER`.

     `Device` — zobrazenie zariadení priradených k jednotlivým zákazníkom (`userId`).

2. **`RequestEdit.fxml` (Modálne okno detailu požiadavky)**

   `ServiceRequest` — úprava stavu (`status`), diagnostiky (`diagnosis`), priradenia zamestnanca (`employeeId`) a finálnej ceny (`finalPrice`).

   `RequestPart` — pridávanie a odoberanie použitých dielov pre danú požiadavku (`requestId`).

   `SparePart` — načítanie dostupných dielov zo skladu a aktualizácia ich množstva pri použití.

3. **`NewRequest.fxml` (Modálne okno novej požiadavky)**

   `ServiceRequest` — vytvorenie nového záznamu v databáze.

   `User` — výber existujúceho zákazníka (`customerId`) alebo vytvorenie nového.

4. **`PaymentDialog.fxml` (Modálne okno platby)**
   
   `Payment` — vytvorenie nového záznamu o platbe (`amount`, `paymentMethod`, `paymentDate`).




```mermaid
erDiagram
    USER ||--o{ DEVICE : "owns (1:N)"
    USER ||--o{ SERVICE_REQUEST : "creates/handles (1:N)"
    DEVICE ||--o{ SERVICE_REQUEST : "repaired in (1:N)"
    SERVICE_REQUEST ||--o{ REQUEST_PART : "uses (1:N)"
    SPARE_PART ||--o{ REQUEST_PART : "used in (1:N)"
    SERVICE_REQUEST ||--o{ PAYMENT : "paid by (1:N)"

    USER {
        int id PK
        string firstName
        string lastName
        string phone
        string role
    }
    DEVICE {
        int id PK
        int userId FK
        string manufacturer
        string model
    }
    SERVICE_REQUEST {
        int id PK
        int customerId FK
        int employeeId FK
        int deviceId FK
        string status
        decimal finalPrice
    }
    SPARE_PART {
        int id PK
        string name
        int quantity
        decimal sellingPrice
    }
    REQUEST_PART {
        int id PK
        int requestId FK
        int sparePartId FK
        int quantity
    }
    PAYMENT {
        int id PK
        int requestId FK
        decimal amount
        string paymentMethod
    }
```


## Authentication and roles

The application starts with the TechFix sign-in window. Only `EMPLOYEE` and `ADMIN` accounts can sign in; `CUSTOMER` rows remain customer records and do not have application access.

### Fresh database
Run `SQL/TechFix_DDL.sql` to create the database and sample data. On the first application launch, select **Initial administrator setup** and configure a password for the seeded administrator (`admin@techfix.sk`). Passwords are stored as BCrypt hashes, never as plain text.

An administrator can create employee accounts from **+ Add employee**. New accounts are assigned the `EMPLOYEE` role automatically. Passwords must contain at least 8 characters. Customers created from the customer form do not receive login credentials.
