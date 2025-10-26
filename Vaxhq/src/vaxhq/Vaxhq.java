package vaxhq;

import config.config;
import java.util.*;

public class Vaxhq {


    private static final Scanner sc = new Scanner(System.in);
    private static final config con = new config();

    public static void main(String[] args) {
        String reps = "y";
        do {
            System.out.println("\n----- VAXHQ: VACCINE MANAGEMENT SYSTEM -----");
            System.out.println("1. Register User");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter Choice: ");
            
            String mainChoiceInput = sc.nextLine();
            int mainChoice;

            try {
                mainChoice = Integer.parseInt(mainChoiceInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                mainChoice = 0; 
            }

            switch (mainChoice) {
               case 1:
                    // ========== REGISTER USER ==========
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    
                    String email;
                    while (true) {
                        System.out.print("Enter Email: ");
                        email = sc.nextLine().trim(); 
                        

                        String check = "SELECT * FROM tbl_user WHERE u_email = ?";
                        List<Map<String, Object>> res = con.fetchRecords(check, email);
                        if (res.isEmpty()) break; 

                        System.out.println("Email already exists. Enter another.");
                    }

                    System.out.print("Enter Password: ");
                    String pass = sc.nextLine();
                    
                    String hashedPass = config.hashPassword(pass);
                    if (hashedPass == null) {
                        System.out.println("Registration failed due to password hashing error.");
                        break;
                    }

                    System.out.print("Enter Date of Birth (YYYY-MM-DD): ");
                    String dob = sc.nextLine();

                    System.out.print("Enter User Type (Admin/User): ");
                    String uType = sc.nextLine();


                    String sqlInsert = "INSERT INTO tbl_user (u_name, u_email, u_pass, u_dob, u_type) VALUES (?, ?, ?, ?, ?)";
                    
                    con.addRecord(sqlInsert, name, email, hashedPass, dob, uType);
                    System.out.println("Registered successfully!");
                    break;
                case 2:
                    // ========== LOGIN USER - NOW USING HASHING ==========
                    System.out.print("Enter Email: ");
                    String logEmail = sc.nextLine().trim();
                    System.out.print("Enter Password: ");
                    String logPass = sc.nextLine();
                    
                    String hashedLogPass = config.hashPassword(logPass);
                    if (hashedLogPass == null) {
                        System.out.println("Login failed due to system error.");
                        break;
                    }

                    String sql = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> result = con.fetchRecords(sql, logEmail, hashedLogPass);

                    if (!result.isEmpty()) {
                        Map<String, Object> user = result.get(0);
                        System.out.println("Login successful! Welcome, " + user.get("u_name") + ".");
                        System.out.println("User Type: " + user.get("u_type"));

                        Object userIdObject = user.get("u_id");
                        int userId = 0;
                        if (userIdObject instanceof Long) {
                            userId = ((Long) userIdObject).intValue();
                        } else if (userIdObject instanceof Integer) {
                            userId = (Integer) userIdObject;
                        } else {
                            System.out.println("Error: Could not determine User ID type.");
                            break; 
                        }
                        
                        String userType = (String) user.get("u_type");

                        if (userType.equalsIgnoreCase("admin")) {
                            runAdminMenu(); 
                        } else {
                            runUserMenu(userId); 
                        }
                    } else {
                        System.out.println("Invalid email or password.");
                    }
                    break;

                case 3:
                    System.out.println("Thank you for using VaxHQ!");
                    return;

                default:
                    System.out.println("Invalid Option!");
            }

            System.out.print("Do you want to continue? (y/n): ");
            reps = sc.nextLine();
        } while (reps.equalsIgnoreCase("y"));
    }
    
    // --- ADMIN MENU ---
    public static void runAdminMenu() {
        int action;
        do {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.println("1. View All Patients (from tbl_patients)");
            System.out.println("2. Add New Patient (to tbl_patients)");
            System.out.println("3. View All Registered Users (from tbl_user)");
            System.out.println("4. View All Vaccines");
            System.out.println("5. Logout");
            System.out.print("Enter Action: ");
            
            String actionInput = sc.nextLine();
            try {
                action = Integer.parseInt(actionInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                action = 0;
            }

            switch (action) {
                case 1:
                    config.viewPatients();
                    break;
                case 2:
                    config.addPatient();
                    break;
                case 3:
                    // View all users
                    String userQry = "SELECT u_id, u_name, u_email, u_type, u_status FROM tbl_user";
                    String[] userH = {"ID", "Name", "Email", "Type", "Status"};
                    String[] userC = {"u_id", "u_name", "u_email", "u_type", "u_status"};
                    con.viewRecords(userQry, userH, userC);
                    break;
                case 4:
                    // View all vaccines
                    String vQry = "SELECT * FROM vaccine";
                    String[] hdrs = {"ID", "Name", "Manufacturer", "Stock", "Expiration"};
                    String[] clms = {"vaccine_id", "name", "manufacturer", "stock_quantity", "expiration_date"};
                    con.viewRecords(vQry, hdrs, clms);
                    break;
                case 5:
                    System.out.println("Logging out Admin...");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        } while (action != 5);
    }

    // --- USER MENU ---
    public static void runUserMenu(int userId) {
        int action;
        do {
            System.out.println("\n--- USER DASHBOARD ---");
            System.out.println("1. View Available Vaccines");
            System.out.println("2. Schedule Vaccination");
            System.out.println("3. View My Schedule");
            System.out.println("4. View My Vaccination Record");
            System.out.println("5. Logout");
            System.out.print("Enter Action: ");

            String actionInput = sc.nextLine();
            try {
                action = Integer.parseInt(actionInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                action = 0;
            }

            switch (action) {
                case 1:
                    // ========== VIEW VACCINE ==========
                    String vQry = "SELECT * FROM vaccine";
                    String[] hdrs = {"ID", "Name", "Manufacturer", "Stock", "Expiration"};
                    String[] clms = {"vaccine_id", "name", "manufacturer", "stock_quantity", "expiration_date"};
                    con.viewRecords(vQry, hdrs, clms);
                    break;

                case 2:
                    // ========== SCHEDULE VACCINATION ==========
                    String viewQ = "SELECT * FROM vaccine";
                    String[] vh = {"ID", "Name", "Manufacturer", "Stock", "Expiration"};
                    String[] vc = {"vaccine_id", "name", "manufacturer", "stock_quantity", "expiration_date"};
                    con.viewRecords(viewQ, vh, vc);

                    int vid = -1;
                    while (vid == -1) {
                        System.out.print("Enter Vaccine ID: ");
                        try {
                            vid = Integer.parseInt(sc.nextLine());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid Vaccine ID. Please enter a number.");
                        }
                    }

                    System.out.print("Enter Dose Number (1, 2, or Booster): ");
                    String dose = sc.nextLine();

                    System.out.print("Enter Scheduled Date (YYYY-MM-DD): ");
                    String schedDate = sc.nextLine();

                    String schedSQL = "INSERT INTO schedule (user_id, vaccine_id, scheduled_date, dose_number, status) VALUES (?, ?, ?, ?, 'Pending')";
                    con.addRecord(schedSQL, userId, vid, schedDate, dose);

                    System.out.println("Vaccination scheduled successfully!");
                    break;

                case 3:
                    // ========== VIEW SCHEDULE ==========
                    String schedQry = "SELECT s.schedule_id, v.name AS vaccine_name, s.scheduled_date, s.dose_number, s.status " +
                                      "FROM schedule s JOIN vaccine v ON s.vaccine_id = v.vaccine_id WHERE s.user_id = ?";
                    String[] sh = {"Schedule ID", "Vaccine Name", "Date", "Dose", "Status"};
                    String[] scs = {"schedule_id", "vaccine_name", "scheduled_date", "dose_number", "status"};
                    con.viewRecords(schedQry, sh, scs, userId); 
                    break;

                case 4:
                    // ========== VIEW VACCINATION RECORD ==========
                    String recQry = "SELECT v.name AS vaccine_name, v.manufacturer, r.date_administered, r.dose_number " +
                                    "FROM vaccination_record r JOIN vaccine v ON r.vaccine_id = v.vaccine_id WHERE r.user_id = ?";
                    String[] rh = {"Vaccine Name", "Manufacturer", "Date", "Dose"};
                    String[] rc = {"vaccine_name", "manufacturer", "date_administered", "dose_number"};
                    con.viewRecords(recQry, rh, rc, userId);
                    break;

                case 5:
                    System.out.println("Logging out...");
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        } while (action != 5);
    }
}