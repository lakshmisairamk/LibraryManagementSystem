# Library Management System — Run Guide

## Project Structure

```
LibraryManagementSystem/
├── src/
│   ├── Book.java
│   ├── Member.java
│   ├── LibUtil.java         ← DB connection helper
│   ├── LibFunctions.java    ← Issue / Return / View books & members
│   ├── AddBookMenu.java
│   ├── AddMemberMenu.java
│   └── UserMenu.java        ← MAIN entry point
├── db.properties            ← Your DB credentials (edit this)
├── setup.sql                ← Run once in MySQL to create tables
└── mysql-connector-j-x.x.x.jar   ← Download and place here
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java (JDK) | 8 or higher |
| MySQL      | 5.7 or 8.x  |

---

## Step 1 — Download MySQL JDBC Driver

Download the MySQL Connector/J JAR from:
https://dev.mysql.com/downloads/connector/j/

Choose "Platform Independent", download the ZIP/TAR, extract the `.jar` file,
and place it inside the `LibraryManagementSystem/` folder.

The JAR name looks like: `mysql-connector-j-8.x.x.jar`

---

## Step 2 — Set Up the Database

Open MySQL and run the setup script:

```
mysql -u root -p < setup.sql
```

Or paste the contents of `setup.sql` directly into MySQL Workbench / any client.

---

## Step 3 — Edit db.properties

Open `db.properties` and update your credentials:

```
DBDriver=com.mysql.cj.jdbc.Driver
DBName=jdbc:mysql://localhost:3306/librarydb?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
User=root
Password=yourpassword        ← change this
```

---

## Step 4 — Compile

Open a terminal in the `LibraryManagementSystem/` folder and run:

**Windows:**
```
javac -cp ".;mysql-connector-j-8.x.x.jar" src/*.java -d out
```

**Mac / Linux:**
```
mkdir -p out
javac -cp ".:mysql-connector-j-8.x.x.jar" src/*.java -d out
```

Replace `mysql-connector-j-8.x.x.jar` with the actual filename of your JAR.

---

## Step 5 — Run

**Windows:**
```
java -cp ".;out;mysql-connector-j-8.x.x.jar" UserMenu
```

**Mac / Linux:**
```
java -cp ".:out:mysql-connector-j-8.x.x.jar" UserMenu
```

---

## Menu Options

```
1. Add a Book       — Adds a new book to the library catalog
2. Add a Member     — Registers a new library member
3. Issue a Book     — Issues a book to a member
4. Return a Book    — Records the return of an issued book
5. View All Books   — Lists all books with availability count
6. View All Members — Lists all registered members
7. Exit
```

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | JAR not on classpath — double-check the `-cp` path and JAR name |
| `Cannot read db.properties` | Run java from the `LibraryManagementSystem/` folder, not from `src/` |
| `Access denied for user` | Wrong password in `db.properties` |
| `Unknown database librarydb` | Run `setup.sql` first |
