package backend;

import java.sql.*;

/**
 * Seeds the database with 50 sample crime records and a default admin user.
 * Only seeds if the database is empty.
 */
public class DataSeeder {

    public static void seedData() {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Check if data already exists
            Statement checkStmt = conn.createStatement();
            ResultSet rs = checkStmt.executeQuery("SELECT COUNT(*) FROM crime_records");
            rs.next();
            int existingCount = rs.getInt(1);
            rs.close();
            checkStmt.close();

            if (existingCount > 0) {
                System.out.println("[SEEDER] Database already has " + existingCount + " records. Skipping seed.");
                return;
            }

            // Seed default admin user (password: admin123)
            ResultSet userRs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM users");
            userRs.next();
            if (userRs.getInt(1) == 0) {
                UserDAO.signup("admin", "admin123", "System Administrator", "admin@crms.gov.in", "ADMIN");
                System.out.println("[SEEDER] Default admin user created (username: admin, password: admin123)");
            }
            userRs.close();

            // Seed 50 crime records
            String sql = "INSERT INTO crime_records (fir_number, crime_type, description, victim_name, " +
                         "victim_contact, suspect_name, suspect_description, location, crime_date, " +
                         "status, severity, officer_name, reported_by) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            Object[][] data = {
                {"FIR-2026-001", "Theft", "Gold chain snatched from pedestrian while walking near market area", "Rajesh Kumar", "9876543210", "Unknown Male", "Tall, dark complexion, wearing black hoodie", "MG Road, Bangalore", "2026-01-05", "UNDER_INVESTIGATION", "HIGH", "Inspector Sharma", "Rajesh Kumar"},
                {"FIR-2026-002", "Burglary", "House broken into during night, cash and jewelry stolen", "Priya Patel", "9876543211", "Ramesh Yadav", "Medium height, scar on left cheek", "Koramangala, Bangalore", "2026-01-08", "ARRESTED", "HIGH", "SI Reddy", "Priya Patel"},
                {"FIR-2026-003", "Assault", "Physical assault during argument at a local bar", "Amit Singh", "9876543212", "Vikram Malhotra", "Muscular build, tattoo on right arm", "Indiranagar, Bangalore", "2026-01-10", "CHARGESHEETED", "MEDIUM", "Inspector Verma", "Bar Owner"},
                {"FIR-2026-004", "Fraud", "Online banking fraud, Rs 5 lakhs transferred illegally", "Sunita Devi", "9876543213", "Cyber Criminal", "Operated through VPN, IP traced to Mumbai", "Electronic City, Bangalore", "2026-01-12", "UNDER_INVESTIGATION", "CRITICAL", "Cyber Cell Officer", "Sunita Devi"},
                {"FIR-2026-005", "Murder", "Body found near railway tracks with stab wounds", "Ravi Shankar (Deceased)", "9876543214", "Unknown", "Forensic evidence being analyzed", "Whitefield, Bangalore", "2026-01-15", "UNDER_INVESTIGATION", "CRITICAL", "ACP Kulkarni", "Railway Security"},
                {"FIR-2026-006", "Robbery", "Armed robbery at a jewelry store, 2 suspects fled on motorcycle", "Jewels Paradise Store", "9876543215", "Two masked men", "Both wearing helmets and gloves", "Jayanagar, Bangalore", "2026-01-18", "REGISTERED", "CRITICAL", "Inspector Naik", "Store Manager"},
                {"FIR-2026-007", "Kidnapping", "Minor child kidnapped from school premises", "Meera Krishnan (Child)", "9876543216", "Auto driver", "Auto number KA-01-AB-1234, middle aged", "HSR Layout, Bangalore", "2026-01-20", "CLOSED", "CRITICAL", "DCP Patil", "School Principal"},
                {"FIR-2026-008", "Drug Trafficking", "Seized 5kg marijuana during routine vehicle check", "State of Karnataka", "9876543217", "Suresh Gowda", "Age 28, known drug peddler in area", "Marathahalli, Bangalore", "2026-01-22", "ARRESTED", "HIGH", "Narcotics Inspector", "Traffic Police"},
                {"FIR-2026-009", "Domestic Violence", "Wife beaten by husband, admitted to hospital", "Lakshmi Bai", "9876543218", "Mohan Rao", "Husband of victim, alcoholic", "BTM Layout, Bangalore", "2026-01-25", "CHARGESHEETED", "MEDIUM", "WPC Jyothi", "Lakshmi Bai"},
                {"FIR-2026-010", "Cybercrime", "Social media account hacked, defamatory posts made", "Dr. Anil Kapoor", "9876543219", "Unknown Hacker", "IP address traced to Hyderabad", "JP Nagar, Bangalore", "2026-01-28", "UNDER_INVESTIGATION", "MEDIUM", "Cyber Cell", "Dr. Anil Kapoor"},
                {"FIR-2026-011", "Vehicle Theft", "Parked car stolen from apartment basement", "Kiran Mehta", "9876543220", "Unknown", "CCTV shows two men breaking car lock at 2 AM", "Hebbal, Bangalore", "2026-02-01", "UNDER_INVESTIGATION", "MEDIUM", "Inspector Gowda", "Kiran Mehta"},
                {"FIR-2026-012", "Chain Snatching", "Gold chain snatched by bike-borne criminals", "Savitri Nair", "9876543221", "Two bike riders", "Red Pulsar bike, no plate visible", "Malleshwaram, Bangalore", "2026-02-03", "REGISTERED", "HIGH", "SI Prasad", "Savitri Nair"},
                {"FIR-2026-013", "Cheating", "Real estate fraud, fake property documents used", "Venkatesh Iyer", "9876543222", "Rajan Properties", "Fake company operating from rented office", "Yelahanka, Bangalore", "2026-02-05", "UNDER_INVESTIGATION", "HIGH", "Inspector Das", "Venkatesh Iyer"},
                {"FIR-2026-014", "Eve Teasing", "College student harassed near bus stop", "Divya Sharma", "9876543223", "Group of 3 men", "Age 20-25, riding without helmets", "Rajajinagar, Bangalore", "2026-02-07", "ARRESTED", "MEDIUM", "WPC Meena", "Divya Sharma"},
                {"FIR-2026-015", "Extortion", "Businessman receiving threatening calls demanding money", "Prakash Jain", "9876543224", "Unknown Caller", "Using multiple SIM cards, threatening voice", "Basavanagudi, Bangalore", "2026-02-10", "UNDER_INVESTIGATION", "HIGH", "Inspector Khan", "Prakash Jain"},
                {"FIR-2026-016", "Forgery", "Forged educational certificates submitted for government job", "State Government", "9876543225", "Mahesh Kumar", "Age 32, forged B.Tech degree", "Vidhana Soudha, Bangalore", "2026-02-12", "CHARGESHEETED", "MEDIUM", "ACB Officer", "HR Department"},
                {"FIR-2026-017", "Hit and Run", "Pedestrian hit by speeding car, driver fled the scene", "Ramanna (Injured)", "9876543226", "White Sedan Driver", "Partial plate: KA-05-M", "Silk Board Junction, Bangalore", "2026-02-14", "UNDER_INVESTIGATION", "HIGH", "Traffic Inspector", "Eyewitness"},
                {"FIR-2026-018", "Arson", "Deliberate fire set at warehouse, goods worth 50 lakhs destroyed", "ABC Traders", "9876543227", "Business Rival", "Suspected rivalry with XYZ Traders", "Peenya Industrial Area, Bangalore", "2026-02-16", "UNDER_INVESTIGATION", "CRITICAL", "Fire Station Officer", "Security Guard"},
                {"FIR-2026-019", "Pickpocketing", "Wallet stolen in crowded bus during rush hour", "Sunil Gupta", "9876543228", "Unknown", "Happened in BMTC bus route 500", "Majestic Bus Stand, Bangalore", "2026-02-18", "CLOSED", "LOW", "Beat Constable", "Sunil Gupta"},
                {"FIR-2026-020", "Attempt to Murder", "Stabbed with knife during road rage incident", "Naveen Raj", "9876543229", "Truck Driver", "Driving truck KA-19-C-5678", "Outer Ring Road, Bangalore", "2026-02-20", "ARRESTED", "CRITICAL", "ACP Srinivas", "Ambulance Driver"},
                {"FIR-2026-021", "Dowry Harassment", "Continuous harassment for dowry by in-laws", "Anitha Kumari", "9876543230", "Husband and in-laws", "Demanding 10 lakhs additional dowry", "Banashankari, Bangalore", "2026-02-22", "UNDER_INVESTIGATION", "HIGH", "WPC Sunitha", "Anitha Kumari"},
                {"FIR-2026-022", "Gambling", "Illegal gambling den raided, 15 people arrested", "State of Karnataka", "9876543231", "Multiple accused", "15 people found gambling with cards", "KR Market, Bangalore", "2026-02-24", "CHARGESHEETED", "MEDIUM", "Inspector Lokesh", "Anonymous Tip"},
                {"FIR-2026-023", "Impersonation", "Man impersonating police officer to extort money", "Multiple Victims", "9876543232", "Fake Inspector", "Age 35, wearing fake uniform and badge", "Shivajinagar, Bangalore", "2026-02-26", "ARRESTED", "MEDIUM", "Inspector Thomas", "Public Complaint"},
                {"FIR-2026-024", "Land Grabbing", "Government land encroached for commercial building", "Revenue Department", "9876543233", "Builder Syndicate", "Group of builders with forged documents", "Devanahalli, Bangalore", "2026-02-28", "UNDER_INVESTIGATION", "HIGH", "Revenue Inspector", "Government Survey"},
                {"FIR-2026-025", "Counterfeiting", "Fake currency notes of Rs 500 found in circulation", "Reserve Bank", "9876543234", "Printing Gang", "Using high-quality printers for fake notes", "Chickpet, Bangalore", "2026-03-01", "UNDER_INVESTIGATION", "CRITICAL", "Economic Offences", "Bank Manager"},
                {"FIR-2026-026", "Stalking", "Woman stalked for 3 months by ex-colleague", "Neha Saxena", "9876543235", "Rahul Verma", "Ex-colleague, age 30, known to victim", "Sarjapur Road, Bangalore", "2026-03-02", "ARRESTED", "MEDIUM", "WPC Kavitha", "Neha Saxena"},
                {"FIR-2026-027", "Arms Act Violation", "Unlicensed country-made pistol recovered", "State of Karnataka", "9876543236", "Raju Bhai", "Age 40, history of arms dealing", "Bommanahalli, Bangalore", "2026-03-03", "CHARGESHEETED", "HIGH", "Arms Inspector", "Informer"},
                {"FIR-2026-028", "Missing Person", "Elderly man missing from home for 48 hours", "Shantamma (Wife)", "9876543237", "N/A", "Possible Alzheimers patient, age 72", "Vijayanagar, Bangalore", "2026-03-04", "CLOSED", "HIGH", "Missing Persons Cell", "Shantamma"},
                {"FIR-2026-029", "Trespassing", "Unauthorized entry into restricted military area", "Defense Ministry", "9876543238", "Foreign Nationals", "Two tourists entered restricted zone", "HAL Area, Bangalore", "2026-03-05", "UNDER_INVESTIGATION", "HIGH", "Military Police", "Security Personnel"},
                {"FIR-2026-030", "Money Laundering", "Suspicious transactions worth 2 crores through shell companies", "ED Department", "9876543239", "CA Firm Partners", "Chartered accountants running shell operations", "UB City, Bangalore", "2026-03-06", "UNDER_INVESTIGATION", "CRITICAL", "ED Officer", "Bank STR Report"},
                {"FIR-2026-031", "Public Nuisance", "Loud music and disturbance at late night party", "Apartment Residents", "9876543240", "Party Organizer", "Farmhouse party exceeding noise limits", "Sarjapur, Bangalore", "2026-03-07", "CLOSED", "LOW", "Beat Officer", "Residents Association"},
                {"FIR-2026-032", "Identity Theft", "PAN card and Aadhaar misused for loan applications", "Mohan Lal", "9876543241", "Unknown Agent", "Loans taken from 3 banks using stolen identity", "Koramangala, Bangalore", "2026-03-08", "UNDER_INVESTIGATION", "HIGH", "Cyber Cell", "Mohan Lal"},
                {"FIR-2026-033", "Riot", "Communal tension led to stone pelting and property damage", "Multiple Shops", "9876543242", "Mob of 50 people", "Instigated by social media posts", "DJ Halli, Bangalore", "2026-03-09", "UNDER_INVESTIGATION", "CRITICAL", "DCP Riot Control", "PCR Van"},
                {"FIR-2026-034", "Bribery", "Government official caught accepting bribe of Rs 1 lakh", "Anti Corruption Bureau", "9876543243", "Revenue Officer Patil", "Caught in ACB trap operation", "Taluk Office, Bangalore", "2026-03-10", "ARRESTED", "HIGH", "ACB Inspector", "Complainant Farmer"},
                {"FIR-2026-035", "Smuggling", "Gold biscuits worth 80 lakhs seized at airport", "Customs Department", "9876543244", "Passenger Abdul", "Carrying gold in specially designed vest", "Kempegowda Airport, Bangalore", "2026-03-10", "ARRESTED", "CRITICAL", "Customs Officer", "Scanner Detection"},
                {"FIR-2026-036", "Vandalism", "Public bus windows smashed during protest", "BMTC", "9876543245", "Protest group", "Student union members during bandh", "Majestic, Bangalore", "2026-03-11", "UNDER_INVESTIGATION", "MEDIUM", "Inspector Suresh", "BMTC Depot Manager"},
                {"FIR-2026-037", "Child Abuse", "Orphanage caretaker found abusing children", "Child Welfare Committee", "9876543246", "Caretaker Maria", "Age 45, working at orphanage for 5 years", "RT Nagar, Bangalore", "2026-03-11", "CHARGESHEETED", "CRITICAL", "CWC Officer", "Social Worker"},
                {"FIR-2026-038", "Defamation", "False allegations published in local newspaper", "Dr. Hegde", "9876543247", "Editor Ravi", "Published unverified claims against doctor", "Sadashivanagar, Bangalore", "2026-03-12", "REGISTERED", "LOW", "Inspector Murthy", "Dr. Hegde"},
                {"FIR-2026-039", "Drunk Driving", "Car driven under influence crashed into divider, 2 injured", "Passengers", "9876543248", "Driver Vishal", "BAC 0.15%, age 24, IT professional", "ORR Marathahalli, Bangalore", "2026-03-12", "CHARGESHEETED", "MEDIUM", "Traffic Police", "Highway Patrol"},
                {"FIR-2026-040", "Cyber Bullying", "Morphed photos circulated on social media platforms", "College Student Preethi", "9876543249", "Ex-boyfriend", "Creating fake accounts for harassment", "Online - Bangalore", "2026-03-13", "UNDER_INVESTIGATION", "MEDIUM", "Cyber Cell", "Preethi Parents"},
                {"FIR-2026-041", "Illegal Mining", "Unauthorized sand mining from river bed", "Mining Department", "9876543250", "Mining Mafia", "Operating with heavy machinery at night", "Ramanagara, Karnataka", "2026-03-13", "UNDER_INVESTIGATION", "HIGH", "Mining Inspector", "Environmental Group"},
                {"FIR-2026-042", "Food Adulteration", "Contaminated milk supply to schools detected", "Food Safety Dept", "9876543251", "Dairy Supplier", "Mixing water and chemicals in milk", "Yelahanka, Bangalore", "2026-03-14", "ARRESTED", "HIGH", "Food Inspector", "School Committee"},
                {"FIR-2026-043", "Road Rage", "Driver assaulted cyclist with iron rod after minor collision", "Cyclist Ramesh", "9876543252", "SUV Driver", "Driving black Fortuner KA-01-MX-9999", "Hosur Road, Bangalore", "2026-03-14", "REGISTERED", "HIGH", "Traffic Inspector", "Eyewitness"},
                {"FIR-2026-044", "Prostitution Racket", "Spa used as cover for prostitution ring busted", "Rescued Women", "9876543253", "Spa Owner Sheetal", "Operating from 3 branches across city", "MG Road, Bangalore", "2026-03-15", "ARRESTED", "HIGH", "Morals Police", "NGO Report"},
                {"FIR-2026-045", "Cheque Bounce", "Business cheque of Rs 15 lakhs dishonored", "Textile Trader Salim", "9876543254", "Garment Factory Owner", "Issued cheque knowing insufficient funds", "Commercial Street, Bangalore", "2026-03-15", "REGISTERED", "MEDIUM", "Economic Cell", "Trader Salim"},
                {"FIR-2026-046", "Wildlife Crime", "Leopard skin and ivory seized from smuggler", "Forest Department", "9876543255", "Wildlife Smuggler", "Part of interstate wildlife trafficking ring", "Bannerghatta Road, Bangalore", "2026-03-16", "UNDER_INVESTIGATION", "CRITICAL", "Wildlife Warden", "Forest Ranger"},
                {"FIR-2026-047", "Attempt to Suicide", "Young woman attempted suicide due to harassment", "Deepika (Survivor)", "9876543256", "Employer", "Mental harassment and unpaid wages for 6 months", "Wilson Garden, Bangalore", "2026-03-16", "UNDER_INVESTIGATION", "HIGH", "WPC Bhavani", "Hospital Staff"},
                {"FIR-2026-048", "Electricity Theft", "Illegal power connection bypassing meter at factory", "BESCOM", "9876543257", "Factory Owner", "Stealing electricity worth Rs 10 lakhs", "Peenya, Bangalore", "2026-03-17", "CHARGESHEETED", "MEDIUM", "Vigilance Officer", "BESCOM Inspection"},
                {"FIR-2026-049", "Ragging", "Senior students brutally ragged freshers in hostel", "First Year Students", "9876543258", "Group of Seniors", "5 senior students identified from CCTV", "Engineering College, Bangalore", "2026-03-18", "ARRESTED", "HIGH", "Inspector Raju", "College Dean"},
                {"FIR-2026-050", "Fake Medicine", "Counterfeit medicines sold through online pharmacy", "Drug Controller", "9876543259", "Online Pharmacy Owner", "Selling expired and fake medicines online", "Online - Bangalore", "2026-03-19", "UNDER_INVESTIGATION", "CRITICAL", "Drug Inspector", "Customer Complaint"}
            };

            for (Object[] row : data) {
                for (int i = 0; i < 13; i++) {
                    ps.setString(i + 1, (String) row[i]);
                }
                ps.addBatch();
            }

            int[] results = ps.executeBatch();
            ps.close();

            System.out.println("[SEEDER] Successfully inserted " + results.length + " crime records.");
            System.out.println("[SEEDER] Database seeding completed!");

        } catch (SQLException e) {
            System.err.println("[SEEDER] Error seeding data: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
