# CareDesk — Hospital Management System
A Java Object-Oriented Programming (OOP) academic project featuring a desktop GUI built with **Java Swing**.

## 1. Quick start

Requires Java 11 or newer and a computer with a graphical desktop. No internet connection, database installation, Maven, or external libraries are required.

1. Extract the whole ZIP into one folder.
2. Open the `HospitalManagementSystem` folder.
3. **Windows:** double-click `run.bat`. **Linux/macOS:** open a terminal in this folder and run `bash run.sh`.
4. Alternatively, open a terminal in the folder and run:

   ```sh
   java -jar CareDesk.jar
   ```

The first launch creates a local data file and populates it with fictional sample patients, doctors, appointments and bills so the interface can be explored. To start with an empty system, run `java -jar CareDesk.jar --empty` on the very first launch.

The bundled JAR is compiled from the included source. If you make source changes, rebuild it.

## 2. Compile and run from source

Install a full JDK (version 11+), ensure `java`, `javac` and `jar` are on PATH, and open a terminal inside this project folder.

**Windows (Command Prompt)**
```bat
mkdir out
javac --release 11 -encoding UTF-8 -d out src\*.java
java -cp out Main
```

**Linux/macOS**
```sh
mkdir -p out
javac --release 11 -encoding UTF-8 -d out src/*.java
java -cp out Main
```

To rebuild the executable JAR, use `build.bat` on Windows or `bash build.sh` on Linux/macOS.

### Run in an IDE

- **IntelliJ IDEA:** Open this project folder, select an installed JDK 11 or newer, mark `src` as Sources Root if required, and run the `Main` class. Set the run configuration working directory to this project folder.
- **VS Code:** Install the Extension Pack for Java, open the project folder, open `src/Main.java`, and select Run. Ensure the terminal working directory is the project root.
- **Eclipse:** Create a Java project with a JDK 11+ and use the `src` folder as its source folder; run Main.java as a Java application.

## 3. Features

| Module | Features |
|---|---|
| Dashboard | Patient and doctor counts, today's appointments, upcoming schedule, paid and outstanding amounts |
| Patients | Register, search, edit and delete patient records; age, gender, blood group, phone and visit reason |
| Doctors | Add, search, edit and delete doctors; specialty, phone and consultation fee |
| Appointments | Book a visit using existing patient and doctor records; date/time, reason and status; detect same-time scheduling conflicts |
| Billing | Create, edit, search and delete bills; itemized charges, calculated INR total, payment status and printable invoice |
| File storage | Successful changes are automatically saved to the local data file; reload on next launch |

Click a module in the left navigation. Use **Add** to open a form, select an existing row to **Edit** or **Delete**, and type in the search box to filter all visible fields. Select a bill and use **View invoice** to inspect or print it.

## 4. Folder structure

```text
HospitalManagementSystem/
├── CareDesk.jar                Runnable app
├── README.md                   Project guide
├── run.bat / run.sh            Launch bundled executable
├── build.bat / build.sh        Compile sources and rebuild executable
├── run-tests.bat / run-tests.sh  Compile and run automated checks
├── src/
│   ├── Main.java               Entry point
│   ├── MainFrame.java          Navigation and main window
│   ├── Person.java             Abstract superclass
│   ├── Patient.java            Patient model
│   ├── Doctor.java             Doctor model
│   ├── Appointment.java        Appointment model and status
│   ├── Payable.java            Billing interface
│   ├── Bill.java               Invoice model
│   ├── HospitalData.java       Record collections and ID counters
│   ├── DataStore.java          File storage and retrieval
│   ├── HospitalService.java    Business logic and CRUD
│   ├── Validators.java         Input validation
│   ├── Ui.java                 Shared styling and widgets
│   ├── FormDialog.java         Reusable data-entry dialog
│   ├── RecordPanel.java        Abstract base of CRUD screens
│   ├── DashboardPanel.java     Overview screen
│   ├── PatientsPanel.java      Patients UI
│   ├── DoctorsPanel.java       Doctors UI
│   ├── AppointmentsPanel.java  Appointments UI
│   └── BillingPanel.java       Billing UI
└── tests/
    └── HospitalServiceTest.java
```

The `data/` folder is created automatically when the application first starts. The `out/` folder is created when compilation is performed.

## 5. Object-Oriented Programming concepts

| Concept | Where it is implemented |
|---|---|
| Class and object | Patient, Doctor, Appointment and Bill objects represent individual hospital records. |
| Encapsulation | Person, Patient, Doctor, Appointment and Bill have private fields and public getters; models are immutable. HospitalService controls mutations. |
| Inheritance | Patient and Doctor extend the abstract Person class. Each CRUD screen extends RecordPanel, which itself extends JPanel. |
| Abstraction | Person defines an abstract getRole() method; RecordPanel specifies abstract CRUD screen methods; Payable specifies a billing contract. |
| Polymorphism | A Person reference can refer to either a Patient or Doctor and invoke the overridden getRole(). Bill implements Payable; screen operations dispatch to their respective subclass implementations. |
| Association | Appointment associates a patient and a doctor by their unique IDs; Bill associates a patient with charges. |
| Aggregation | HospitalData groups patient, doctor, appointment and bill collections. |
| Exception handling | Validators and HospitalService reject invalid operations; the interface displays helpful error messages. |
| Collections and file handling | ArrayList stores records; streams compute summaries; serializable objects are saved and loaded using DataStore. |
| Event-driven programming | Swing ActionListeners and DocumentListeners respond to buttons and searches. |

### Class relationships

```text
Person (abstract)
   ├── Patient
   └── Doctor

Payable (interface) <── implements ── Bill
JPanel <── RecordPanel (abstract)
              ├── PatientsPanel
              ├── DoctorsPanel
              ├── AppointmentsPanel
              └── BillingPanel

Appointment ── relates to ── Patient + Doctor
Bill        ── relates to ── Patient
Main ── MainFrame ── screens ── HospitalService
HospitalService ── DataStore ── HospitalData
```

## 6. Validation and persistence

- IDs are generated automatically and remain unique even after deleting a record.
- Invalid ages, dates, times, phone numbers and monetary amounts are rejected.
- A doctor or patient cannot have two non-cancelled appointments at exactly the same date and time.
- Patients and doctors linked to existing appointments or bills cannot be deleted until those dependent records are removed.
- Money is calculated using BigDecimal to avoid floating-point rounding errors.
- DataStore writes a temporary file before replacing `data/hospital.dat` to reduce data-loss risk. Changes become visible only after saving succeeds.
- If you need to reset the application, first close it and make a backup of `data/hospital.dat`, then remove the original file. The next launch will create a fresh data file.

## 7. Automated tests

Windows: `run-tests.bat`

Linux/macOS: `bash run-tests.sh`

The tests check model validation, polymorphism, CRUD, appointment conflicts, referential integrity, billing, persistence, unique IDs and loading Swing panels. They use temporary files and do not modify your application records.

## 8. Academic-use limitation

This is a single-user desktop demonstration, not production hospital software. The demo has no login, access control, encryption, database server, medical record compliance, multi-user locking or appointment-duration scheduling. The local serialized file is intended only for app-generated data; do not load untrusted serialized files or store real patient information. Billing records contain academic sample amounts and do not process actual payments.
