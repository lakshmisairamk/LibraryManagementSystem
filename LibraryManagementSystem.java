import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.Properties;
import java.util.Scanner;


public class LibraryManagementSystem {

    
    static class Book {
        private String isbnCode, bookName, bookDesc, authorName, subjectName;
        private int unitsAvailable;

        public String getIsbnCode()          { return isbnCode; }
        public void   setIsbnCode(String v)  { this.isbnCode = v; }
        public String getBookName()          { return bookName; }
        public void   setBookName(String v)  { this.bookName = v; }
        public String getBookDesc()          { return bookDesc; }
        public void   setBookDesc(String v)  { this.bookDesc = v; }
        public String getAuthorName()        { return authorName; }
        public void   setAuthorName(String v){ this.authorName = v; }
        public String getSubjectName()       { return subjectName; }
        public void   setSubjectName(String v){ this.subjectName = v; }
        public int    getUnitsAvailable()    { return unitsAvailable; }
        public void   setUnitsAvailable(int v){ this.unitsAvailable = v; }
    }

    
    static class Member {
        private int memberId;
        private String memberName;

        public int    getMemberId()           { return memberId; }
        public void   setMemberId(int v)      { this.memberId = v; }
        public String getMemberName()         { return memberName; }
        public void   setMemberName(String v) { this.memberName = v; }
    }

    
    static Connection getConnection() {
        try {
            Properties prop = new Properties();
            FileInputStream in = new FileInputStream("db.properties");
            prop.load(in);
            in.close();

            Class.forName(prop.getProperty("DBDriver"));
            Connection conn = DriverManager.getConnection(
                prop.getProperty("DBName"),
                prop.getProperty("User"),
                prop.getProperty("Password")
            );
            conn.setAutoCommit(false);
            return conn;

        } catch (ClassNotFoundException e) {
            System.out.println("[ERROR] JDBC Driver not found: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[ERROR] Cannot read db.properties: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[ERROR] Cannot connect to database: " + e.getMessage());
        }
        return null;
    }

    
    static void addBookMenu(Scanner sc) {
        Book b = new Book();
        try {
            System.out.print("Enter ISBN code       : ");
            b.setIsbnCode(sc.nextLine().trim());
            System.out.print("Enter book name       : ");
            b.setBookName(sc.nextLine().trim());
            System.out.print("Enter description     : ");
            b.setBookDesc(sc.nextLine().trim());
            System.out.print("Enter author name     : ");
            b.setAuthorName(sc.nextLine().trim());
            System.out.print("Enter subject         : ");
            b.setSubjectName(sc.nextLine().trim());
            System.out.print("Enter units available : ");
            b.setUnitsAvailable(Integer.parseInt(sc.nextLine().trim()));
            addBook(b);
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Units available must be a number.");
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    static void addBook(Book b) {
        Connection conn = getConnection();
        if (conn == null) return;
        try {
            PreparedStatement chk = conn.prepareStatement(
                "SELECT isbn_code FROM books WHERE isbn_code = ?");
            chk.setString(1, b.getIsbnCode());
            ResultSet rs = chk.executeQuery();
            if (rs.next()) {
                System.out.println("[INFO] Book with ISBN '" + b.getIsbnCode() + "' already exists.");
                rs.close(); chk.close(); conn.close(); return;
            }
            rs.close(); chk.close();

            PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO books (isbn_code, book_name, book_desc, author_name, subject_name, units_available) "
              + "VALUES (?, ?, ?, ?, ?, ?)");
            ins.setString(1, b.getIsbnCode());
            ins.setString(2, b.getBookName());
            ins.setString(3, b.getBookDesc());
            ins.setString(4, b.getAuthorName());
            ins.setString(5, b.getSubjectName());
            ins.setInt   (6, b.getUnitsAvailable());

            if (ins.executeUpdate() > 0) {
                conn.commit();
                System.out.println("[SUCCESS] Book '" + b.getBookName() + "' added successfully.");
            } else {
                conn.rollback();
                System.out.println("[ERROR] Failed to add book.");
            }
            ins.close(); conn.close();
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
            try { conn.rollback(); conn.close(); } catch (Exception ignored) {}
        }
    }

    static void addMemberMenu(Scanner sc) {
        Member m = new Member();
        try {
            System.out.print("Enter member ID   : ");
            m.setMemberId(Integer.parseInt(sc.nextLine().trim()));
            System.out.print("Enter member name : ");
            m.setMemberName(sc.nextLine().trim());
            addMember(m);
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Member ID must be a number.");
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    static void addMember(Member m) {
        Connection conn = getConnection();
        if (conn == null) return;
        try {
            PreparedStatement chk = conn.prepareStatement(
                "SELECT member_id FROM members WHERE member_id = ?");
            chk.setInt(1, m.getMemberId());
            ResultSet rs = chk.executeQuery();
            if (rs.next()) {
                System.out.println("[INFO] Member with ID " + m.getMemberId() + " already exists.");
                rs.close(); chk.close(); conn.close(); return;
            }
            rs.close(); chk.close();

            PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO members (member_id, member_name, doj) VALUES (?, ?, CURDATE())");
            ins.setInt   (1, m.getMemberId());
            ins.setString(2, m.getMemberName());

            if (ins.executeUpdate() > 0) {
                conn.commit();
                System.out.println("[SUCCESS] Member '" + m.getMemberName() + "' added successfully.");
            } else {
                conn.rollback();
                System.out.println("[ERROR] Failed to add member.");
            }
            ins.close(); conn.close();
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
            try { conn.rollback(); conn.close(); } catch (Exception ignored) {}
        }
    }

    
    static void issueBookMenu(Scanner sc) {
        try {
            Member m = new Member();
            Book   b = new Book();
            System.out.print("Enter member ID : ");
            m.setMemberId(Integer.parseInt(sc.nextLine().trim()));
            System.out.print("Enter ISBN code : ");
            b.setIsbnCode(sc.nextLine().trim());
            issueBook(m, b);
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Member ID must be a number.");
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    static void issueBook(Member m, Book b) {
        Connection conn = getConnection();
        if (conn == null) return;
        try {
            // Check member
            PreparedStatement chkM = conn.prepareStatement(
                "SELECT member_id FROM members WHERE member_id = ?");
            chkM.setInt(1, m.getMemberId());
            ResultSet rsM = chkM.executeQuery();
            if (!rsM.next()) {
                System.out.println("[ERROR] Member ID " + m.getMemberId() + " not found.");
                rsM.close(); chkM.close(); conn.close(); return;
            }
            rsM.close(); chkM.close();

            // Check book stock
            PreparedStatement chkB = conn.prepareStatement(
                "SELECT units_available FROM books WHERE isbn_code = ?");
            chkB.setString(1, b.getIsbnCode());
            ResultSet rsB = chkB.executeQuery();
            if (!rsB.next()) {
                System.out.println("[ERROR] Book with ISBN '" + b.getIsbnCode() + "' not found.");
                rsB.close(); chkB.close(); conn.close(); return;
            }
            int units = rsB.getInt(1);
            rsB.close(); chkB.close();
            if (units <= 0) {
                System.out.println("[INFO] No copies available for this book.");
                conn.close(); return;
            }

            // Already issued check
            PreparedStatement chkI = conn.prepareStatement(
                "SELECT rec_id FROM member_book_record "
              + "WHERE member_id = ? AND isbn_code = ? AND dor IS NULL");
            chkI.setInt   (1, m.getMemberId());
            chkI.setString(2, b.getIsbnCode());
            ResultSet rsI = chkI.executeQuery();
            if (rsI.next()) {
                System.out.println("[INFO] Book already issued to this member and not yet returned.");
                rsI.close(); chkI.close(); conn.close(); return;
            }
            rsI.close(); chkI.close();

            // Insert record
            PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO member_book_record (member_id, isbn_code, doi, dor) VALUES (?, ?, CURDATE(), NULL)");
            ins.setInt   (1, m.getMemberId());
            ins.setString(2, b.getIsbnCode());
            int k = ins.executeUpdate();
            ins.close();

            if (k > 0) {
                PreparedStatement upd = conn.prepareStatement(
                    "UPDATE books SET units_available = units_available - 1 WHERE isbn_code = ?");
                upd.setString(1, b.getIsbnCode());
                upd.executeUpdate(); upd.close();
                conn.commit();
                System.out.println("[SUCCESS] Book issued to member " + m.getMemberId() + ".");
            } else {
                conn.rollback();
                System.out.println("[ERROR] Could not issue book.");
            }
            conn.close();
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
            try { conn.rollback(); conn.close(); } catch (Exception ignored) {}
        }
    }

    
    static void returnBookMenu(Scanner sc) {
        try {
            Member m = new Member();
            Book   b = new Book();
            System.out.print("Enter member ID : ");
            m.setMemberId(Integer.parseInt(sc.nextLine().trim()));
            System.out.print("Enter ISBN code : ");
            b.setIsbnCode(sc.nextLine().trim());
            returnBook(m, b);
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Member ID must be a number.");
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    static void returnBook(Member m, Book b) {
        Connection conn = getConnection();
        if (conn == null) return;
        try {
            PreparedStatement find = conn.prepareStatement(
                "SELECT rec_id FROM member_book_record "
              + "WHERE member_id = ? AND isbn_code = ? AND dor IS NULL");
            find.setInt   (1, m.getMemberId());
            find.setString(2, b.getIsbnCode());
            ResultSet rs = find.executeQuery();
            if (!rs.next()) {
                System.out.println("[INFO] No active issue record found for this member and book.");
                rs.close(); find.close(); conn.close(); return;
            }
            int recId = rs.getInt(1);
            rs.close(); find.close();

            PreparedStatement ret = conn.prepareStatement(
                "UPDATE member_book_record SET dor = CURDATE() WHERE rec_id = ?");
            ret.setInt(1, recId);
            int k = ret.executeUpdate();
            ret.close();

            if (k > 0) {
                PreparedStatement upd = conn.prepareStatement(
                    "UPDATE books SET units_available = units_available + 1 WHERE isbn_code = ?");
                upd.setString(1, b.getIsbnCode());
                upd.executeUpdate(); upd.close();
                conn.commit();
                System.out.println("[SUCCESS] Book returned by member " + m.getMemberId() + ".");
            } else {
                conn.rollback();
                System.out.println("[ERROR] Could not process return.");
            }
            conn.close();
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
            try { conn.rollback(); conn.close(); } catch (Exception ignored) {}
        }
    }

    
    static void viewAllBooks() {
        Connection conn = getConnection();
        if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM books ORDER BY book_name");
            ResultSet rs = ps.executeQuery();
            System.out.println("\n" + String.format("%-15s %-30s %-20s %-20s %s",
                "ISBN", "Book Name", "Author", "Subject", "Units"));
            System.out.println("-".repeat(95));
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(String.format("%-15s %-30s %-20s %-20s %d",
                    rs.getString("isbn_code"),
                    rs.getString("book_name"),
                    rs.getString("author_name"),
                    rs.getString("subject_name"),
                    rs.getInt("units_available")));
            }
            if (!found) System.out.println("No books found.");
            rs.close(); ps.close(); conn.close();
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
            try { conn.close(); } catch (Exception ignored) {}
        }
    }

    
    static void viewAllMembers() {
        Connection conn = getConnection();
        if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM members ORDER BY member_name");
            ResultSet rs = ps.executeQuery();
            System.out.println("\n" + String.format("%-12s %-30s %-15s",
                "Member ID", "Name", "Date of Joining"));
            System.out.println("-".repeat(60));
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(String.format("%-12d %-30s %-15s",
                    rs.getInt("member_id"),
                    rs.getString("member_name"),
                    rs.getDate("doj")));
            }
            if (!found) System.out.println("No members found.");
            rs.close(); ps.close(); conn.close();
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
            try { conn.close(); } catch (Exception ignored) {}
        }
    }

    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String input = "";

        System.out.println("=========================================================");
        System.out.println("         WELCOME TO THE LIBRARY MANAGEMENT SYSTEM        ");
        System.out.println("=========================================================");

        while (!input.equals("7")) {
            System.out.println("\n---------------------------------------------------------");
            System.out.println("  Select an option:");
            System.out.println("    1. Add a Book");
            System.out.println("    2. Add a Member");
            System.out.println("    3. Issue a Book");
            System.out.println("    4. Return a Book");
            System.out.println("    5. View All Books");
            System.out.println("    6. View All Members");
            System.out.println("    7. Exit");
            System.out.print("  Enter choice: ");
            input = sc.nextLine().trim();
            System.out.println("---------------------------------------------------------");

            switch (input) {
                case "1": System.out.println(">> Add a Book");      addBookMenu(sc);    break;
                case "2": System.out.println(">> Add a Member");    addMemberMenu(sc);  break;
                case "3": System.out.println(">> Issue a Book");    issueBookMenu(sc);  break;
                case "4": System.out.println(">> Return a Book");   returnBookMenu(sc); break;
                case "5": System.out.println(">> All Books");       viewAllBooks();     break;
                case "6": System.out.println(">> All Members");     viewAllMembers();   break;
                case "7": System.out.println("Exiting... Thank you!"); break;
                default:  System.out.println("[INFO] Invalid option. Please enter 1-7.");
            }
        }
        sc.close();
        System.out.println("Goodbye!");
    }
}