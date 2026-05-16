package com.parwana.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates all required tables on first run if they don't exist,
 * and seeds initial data (admin user, sample camps, fund sources).
 */
public class DatabaseInitializer {

    public static void initialize() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();

            // ── Users ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  user_id VARCHAR(50) PRIMARY KEY," +
                "  username VARCHAR(100) UNIQUE NOT NULL," +
                "  password VARCHAR(255) NOT NULL," +
                "  role VARCHAR(50) NOT NULL," +
                "  status VARCHAR(30) DEFAULT 'Active'" +
                ")"
            );

            // ── Camps ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS camps (" +
                "  camp_id VARCHAR(50) PRIMARY KEY," +
                "  camp_name VARCHAR(150) NOT NULL," +
                "  location VARCHAR(255)," +
                "  capacity INT NOT NULL," +
                "  occupancy INT DEFAULT 0" +
                ")"
            );

            // ── Refugees ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS refugees (" +
                "  refugee_id VARCHAR(50) PRIMARY KEY," +
                "  cnic VARCHAR(20) UNIQUE NOT NULL," +
                "  full_name VARCHAR(200) NOT NULL," +
                "  date_of_birth DATE," +
                "  gender VARCHAR(10)," +
                "  family_size INT DEFAULT 1," +
                "  status VARCHAR(50) DEFAULT 'Pending_Verification'," +
                "  registration_date DATE," +
                "  camp_id VARCHAR(50)," +
                "  FOREIGN KEY (camp_id) REFERENCES camps(camp_id) ON DELETE SET NULL" +
                ")"
            );

            // ── NGOs ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS ngos (" +
                "  ngo_id VARCHAR(50) PRIMARY KEY," +
                "  organization_name VARCHAR(200) NOT NULL," +
                "  license_number VARCHAR(100) UNIQUE NOT NULL," +
                "  contact_person VARCHAR(150)," +
                "  phone VARCHAR(20)," +
                "  email VARCHAR(150)," +
                "  status VARCHAR(30) DEFAULT 'Approved'," +
                "  capability VARCHAR(100)" +
                ")"
            );

            // ── Red Zone Areas ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS red_zone_areas (" +
                "  area_id VARCHAR(50) PRIMARY KEY," +
                "  area_name VARCHAR(200) NOT NULL," +
                "  severity_level VARCHAR(20) NOT NULL," +
                "  affected_population INT DEFAULT 0," +
                "  hazard_details TEXT," +
                "  timestamp DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );

            // ── Tasks ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS tasks (" +
                "  task_id VARCHAR(50) PRIMARY KEY," +
                "  task_type VARCHAR(100)," +
                "  description TEXT," +
                "  start_date DATE," +
                "  expected_completion DATE," +
                "  status VARCHAR(30) DEFAULT 'Assigned'," +
                "  ngo_id VARCHAR(50)," +
                "  area_id VARCHAR(50)," +
                "  FOREIGN KEY (ngo_id) REFERENCES ngos(ngo_id) ON DELETE SET NULL," +
                "  FOREIGN KEY (area_id) REFERENCES red_zone_areas(area_id) ON DELETE SET NULL" +
                ")"
            );

            // ── Resources ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS resources (" +
                "  resource_id VARCHAR(50) PRIMARY KEY," +
                "  resource_type VARCHAR(50)," +
                "  resource_name VARCHAR(200)," +
                "  quantity INT DEFAULT 0," +
                "  camp_id VARCHAR(50)," +
                "  expiry_date VARCHAR(20)," +
                "  status VARCHAR(30) DEFAULT 'Stable'," +
                "  FOREIGN KEY (camp_id) REFERENCES camps(camp_id) ON DELETE SET NULL" +
                ")"
            );

            // ── Delivery Transactions ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS delivery_transactions (" +
                "  delivery_id VARCHAR(50) PRIMARY KEY," +
                "  date DATE," +
                "  quantity INT," +
                "  resource_id VARCHAR(50)," +
                "  camp_id VARCHAR(50)," +
                "  user_id VARCHAR(50)," +
                "  FOREIGN KEY (resource_id) REFERENCES resources(resource_id)," +
                "  FOREIGN KEY (camp_id) REFERENCES camps(camp_id)," +
                "  FOREIGN KEY (user_id) REFERENCES users(user_id)" +
                ")"
            );

            // ── Distribution Transactions ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS distribution_transactions (" +
                "  distribution_id VARCHAR(50) PRIMARY KEY," +
                "  date DATE," +
                "  quantity INT," +
                "  resource_id VARCHAR(50)," +
                "  refugee_id VARCHAR(50)," +
                "  user_id VARCHAR(50)," +
                "  FOREIGN KEY (resource_id) REFERENCES resources(resource_id)," +
                "  FOREIGN KEY (refugee_id) REFERENCES refugees(refugee_id)," +
                "  FOREIGN KEY (user_id) REFERENCES users(user_id)" +
                ")"
            );

            // ── Fund Sources ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fund_sources (" +
                "  fund_id VARCHAR(50) PRIMARY KEY," +
                "  source_name VARCHAR(200) NOT NULL," +
                "  balance DOUBLE DEFAULT 0," +
                "  initial_amount DOUBLE DEFAULT 0" +
                ")"
            );

            // ── Fund Allocations ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fund_allocations (" +
                "  allocation_id VARCHAR(50) PRIMARY KEY," +
                "  amount DOUBLE," +
                "  allocation_date DATE," +
                "  fund_id VARCHAR(50)," +
                "  recipient_entity VARCHAR(200)," +
                "  user_id VARCHAR(50)," +
                "  FOREIGN KEY (fund_id) REFERENCES fund_sources(fund_id)," +
                "  FOREIGN KEY (user_id) REFERENCES users(user_id)" +
                ")"
            );

            // ── Reports ──
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS reports (" +
                "  report_id VARCHAR(50) PRIMARY KEY," +
                "  report_type VARCHAR(50)," +
                "  date_range_start DATE," +
                "  date_range_end DATE," +
                "  generated_date DATE" +
                ")"
            );

            // ══════════════════════════════════════════
            //  SEED DATA (only inserts if tables are empty)
            // ══════════════════════════════════════════

            // ── Users ──
            stmt.executeUpdate("INSERT IGNORE INTO users VALUES ('USR-001','admin','admin','Admin','Active')");
            stmt.executeUpdate("INSERT IGNORE INTO users VALUES ('USR-002','operator','operator','Data_Entry','Active')");
            stmt.executeUpdate("INSERT IGNORE INTO users VALUES ('USR-003','tariq.s','password123','Relief_Operator','Active')");
            stmt.executeUpdate("INSERT IGNORE INTO users VALUES ('USR-004','aisha.m','password123','Camp_Manager','Active')");
            stmt.executeUpdate("INSERT IGNORE INTO users VALUES ('USR-005','bilal.k','password123','Finance_Officer','Active')");
            stmt.executeUpdate("INSERT IGNORE INTO users VALUES ('USR-006','saima.r','password123','NGO_Coordinator','Active')");
            stmt.executeUpdate("INSERT IGNORE INTO users VALUES ('USR-007','auditor','audit2026','Auditor','Active')");

            // ── Camps (10) ──
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-001','Jalozai Camp','Nowshera, KPK',50000,42350)");
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-002','TDP Camp Bannu','Bannu, KPK',80000,65200)");
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-003','Afghan Refugee Village','Quetta, Balochistan',30000,18400)");
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-004','Kacha Garhi Camp','Peshawar, KPK',25000,24800)");
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-005','Sehwan Relief Camp','Sehwan, Sindh',35000,28900)");
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-006','Sukkur Flood Camp','Sukkur, Sindh',40000,31500)");
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-007','Dera Ismail Khan Camp','D.I. Khan, KPK',20000,17200)");
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-008','Chaman Border Camp','Chaman, Balochistan',15000,12800)");
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-009','Tharparkar Relief Site','Mithi, Sindh',18000,14100)");
            stmt.executeUpdate("INSERT IGNORE INTO camps VALUES ('CAMP-010','Muzaffarabad Camp','Muzaffarabad, AJK',22000,9500)");

            // ── Fund Sources (5) ──
            stmt.executeUpdate("INSERT IGNORE INTO fund_sources VALUES ('FUND-001','NDMA National Relief Fund',24500000,100000000)");
            stmt.executeUpdate("INSERT IGNORE INTO fund_sources VALUES ('FUND-002','Edhi Foundation Trust',4200000,5000000)");
            stmt.executeUpdate("INSERT IGNORE INTO fund_sources VALUES ('FUND-003','PM Flood Relief Fund 2026',180000000,250000000)");
            stmt.executeUpdate("INSERT IGNORE INTO fund_sources VALUES ('FUND-004','UNICEF Pakistan Grant',42000000,50000000)");
            stmt.executeUpdate("INSERT IGNORE INTO fund_sources VALUES ('FUND-005','World Bank Emergency Facility',95000000,120000000)");

            // ── Red Zone Areas (7) ──
            stmt.executeUpdate("INSERT IGNORE INTO red_zone_areas VALUES ('RZ-001','Swat Valley - Flash Floods','Critical',42000,'Monsoon flash floods devastating lower Swat, 14 villages submerged',NOW())");
            stmt.executeUpdate("INSERT IGNORE INTO red_zone_areas VALUES ('RZ-002','South Waziristan','Moderate',18000,'Security operations causing civilian displacement along Afghan border',NOW())");
            stmt.executeUpdate("INSERT IGNORE INTO red_zone_areas VALUES ('RZ-003','Khyber Pass Corridor','Critical',31000,'Border evacuation — mass influx of Afghan refugees via Torkham',NOW())");
            stmt.executeUpdate("INSERT IGNORE INTO red_zone_areas VALUES ('RZ-004','Dadu-Sehwan Corridor','Critical',65000,'Indus River breach — 200km flood corridor active',NOW())");
            stmt.executeUpdate("INSERT IGNORE INTO red_zone_areas VALUES ('RZ-005','Tharparkar Desert','High',28000,'Severe drought — water table collapsed, livestock mortality at 40%',NOW())");
            stmt.executeUpdate("INSERT IGNORE INTO red_zone_areas VALUES ('RZ-006','Neelum Valley AJK','Moderate',12000,'Landslide risk — seismic activity detected on Muzaffarabad fault line',NOW())");
            stmt.executeUpdate("INSERT IGNORE INTO red_zone_areas VALUES ('RZ-007','Lasbela Coast','High',22000,'Cyclone warning — Category 2 system approaching Makran coast',NOW())");

            // ── Resources (12) ──
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('MED-092-B','Medical','Panadol (Paracetamol) Packs',142000,'CAMP-001','2027-05-12','Stable')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('WAT-441-A','WASH','Nestle Pure Life Water (1.5L)',450000,'CAMP-002','2026-11-20','Stable')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('FOO-882-C','Food','Wheat Flour (Atta) 20kg',120500,'CAMP-002','2027-08-01','Stable')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('SHL-112-D','Shelter','Family Size Tents (UNHCR)',3100,'CAMP-003',NULL,'Low_Stock')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('MED-201-A','Medical','ORS Sachets (WHO Standard)',85000,'CAMP-005','2027-02-15','Stable')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('FOO-330-B','Food','Ready-to-Eat Meals (Halal MRE)',64000,'CAMP-006','2026-12-01','Stable')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('WAT-502-C','WASH','Aquatab Water Purification Tabs',220000,'CAMP-004','2028-01-01','Stable')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('SHL-220-A','Shelter','Emergency Tarpaulin Sheets',8500,'CAMP-007',NULL,'Urgent')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('MED-340-D','Medical','IV Drip Sets (Ringer Lactate)',12000,'CAMP-001','2026-09-30','Urgent')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('FOO-770-A','Food','Fortified Biscuits (BP-5)',95000,'CAMP-009','2027-06-15','Stable')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('WAT-610-B','WASH','Portable Water Filtration Units',450,'CAMP-008',NULL,'Low_Stock')");
            stmt.executeUpdate("INSERT IGNORE INTO resources VALUES ('MED-450-C','Medical','Cholera Vaccine Vials',35000,'CAMP-005','2026-08-20','Urgent')");

            // ── NGOs (8) ──
            stmt.executeUpdate("INSERT IGNORE INTO ngos VALUES ('NGO-001','Edhi Foundation','992-ARC-01','Faisal Edhi','+92-21-111-3344','info@edhi.org','Approved','Medical & Rescue')");
            stmt.executeUpdate("INSERT IGNORE INTO ngos VALUES ('NGO-002','Alkhidmat Foundation','104-LOG-X2','Daud Khan','+92-42-111-5566','contact@alkhidmat.org','Approved','Relief & Shelter')");
            stmt.executeUpdate("INSERT IGNORE INTO ngos VALUES ('NGO-003','Aman Foundation','455-MED-88','Dr. Tariq Masood','+92-21-987-6543','info@aman.org','Approved','Ambulance Services')");
            stmt.executeUpdate("INSERT IGNORE INTO ngos VALUES ('NGO-004','JDC Foundation','612-JDC-04','Zafar Abbas','+92-21-345-6789','ops@jdc.org.pk','Approved','Food & WASH')");
            stmt.executeUpdate("INSERT IGNORE INTO ngos VALUES ('NGO-005','Pakistan Red Crescent','801-PRC-11','Dr. Saeed Elahi','+92-51-925-0404','info@prcs.org.pk','Approved','Disaster Response')");
            stmt.executeUpdate("INSERT IGNORE INTO ngos VALUES ('NGO-006','Saylani Welfare Trust','330-SWT-77','Bashir Farooqi','+92-21-111-7295','help@saylani.org','Approved','Food Distribution')");
            stmt.executeUpdate("INSERT IGNORE INTO ngos VALUES ('NGO-007','Chhipa Foundation','445-CHH-22','Ramzan Chhipa','+92-21-111-2474','info@chhipa.org','Pending','Ambulance & Burial')");
            stmt.executeUpdate("INSERT IGNORE INTO ngos VALUES ('NGO-008','Islamic Relief Pakistan','550-IRP-90','Asif Sherazi','+92-51-265-0651','pakistan@islamic-relief.org.pk','Approved','Multi-Sector Relief')");

            // ── Tasks (10) ──
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-001','Floods','Ration distribution across 14 flood-hit villages in lower Swat','2026-04-15','2026-05-15','Assigned','NGO-002','RZ-001')");
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-002','Medical','Emergency medical camp setup in South Waziristan IDP zone','2026-04-10','2026-04-25','In_Progress','NGO-001','RZ-002')");
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-003','Evacuation','Ambulance fleet dispatch to Khyber Pass border crossing','2026-03-01','2026-03-15','Completed','NGO-003','RZ-003')");
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-004','Shelter','Deploy 2,000 UNHCR tents along Dadu-Sehwan flood corridor','2026-04-18','2026-05-18','Assigned','NGO-005','RZ-004')");
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-005','WASH','Install 50 water purification units in Tharparkar drought zone','2026-04-12','2026-05-12','In_Progress','NGO-004','RZ-005')");
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-006','Food','Mass feeding program — 10,000 meals/day at Sukkur Flood Camp','2026-04-14','2026-06-14','In_Progress','NGO-006','RZ-004')");
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-007','Medical','Cholera vaccination drive at Sehwan Relief Camp','2026-04-20','2026-05-05','Assigned','NGO-001','RZ-004')");
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-008','Logistics','Supply chain route clearance — Neelum Valley access roads','2026-04-08','2026-04-22','In_Progress','NGO-008','RZ-006')");
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-009','Evacuation','Coastal evacuation drill — Lasbela cyclone preparedness','2026-04-19','2026-04-26','Assigned','NGO-005','RZ-007')");
            stmt.executeUpdate("INSERT IGNORE INTO tasks VALUES ('TSK-010','Shelter','Winterized shelter kits distribution in Muzaffarabad AJK','2026-04-05','2026-04-30','Completed','NGO-002','RZ-006')");

            // ── Refugees (20) ──
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1001','42201-1234567-1','Gulbuddin Hekmat','1985-06-12','Male',4,'Verified','2026-01-10','CAMP-003')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1002','17301-9876543-2','Zarmina Bibi','1992-09-21','Female',2,'Pending_Verification','2026-03-22','CAMP-001')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1003','21103-5555555-5','Tariq Mehmood','1978-11-05','Male',6,'Verified','2025-12-05','CAMP-002')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1004','35202-4441111-3','Amina Khatoon','1990-03-18','Female',3,'Verified','2026-02-14','CAMP-005')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1005','42301-7778899-7','Mohammad Yousuf','1975-08-22','Male',5,'Verified','2026-01-28','CAMP-004')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1006','15602-3332211-9','Fatima Noor','1988-12-01','Female',4,'Verified','2026-03-05','CAMP-006')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1007','54400-6665544-1','Abdul Rasheed','1970-05-15','Male',7,'Verified','2025-11-20','CAMP-002')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1008','17201-8889977-4','Nazia Begum','1995-07-30','Female',2,'Pending_Verification','2026-04-01','CAMP-001')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1009','42101-2223344-6','Habibullah Khan','1982-01-09','Male',5,'Verified','2026-02-22','CAMP-007')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1010','35301-1112233-8','Rukhsana Perveen','1993-04-14','Female',3,'Verified','2026-03-18','CAMP-009')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1011','54301-9998877-2','Gul Sher Khan','1968-09-03','Male',8,'Verified','2025-10-15','CAMP-003')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1012','21201-4445566-5','Shahida Parveen','1987-11-25','Female',4,'Pending_Verification','2026-04-10','CAMP-008')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1013','35102-7776655-3','Syed Waqar Ali','1980-02-28','Male',6,'Verified','2026-01-05','CAMP-006')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1014','42501-3334455-1','Bibi Zainab','1998-06-20','Female',1,'Verified','2026-03-30','CAMP-010')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1015','15401-5556677-9','Mohammad Ilyas','1972-10-08','Male',5,'Verified','2025-12-20','CAMP-004')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1016','17101-8887766-4','Nasreen Akhtar','1991-01-17','Female',3,'Flagged','2026-02-08','CAMP-005')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1017','42401-2221100-7','Fazal Rahman','1965-04-12','Male',9,'Verified','2025-09-25','CAMP-007')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1018','35401-6667788-2','Zubaida Khatoon','1985-08-05','Female',4,'Verified','2026-04-05','CAMP-009')");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1019','21301-9990011-6','Khan Zaman','1977-12-30','Male',6,'Pending_Verification','2026-04-12',NULL)");
            stmt.executeUpdate("INSERT IGNORE INTO refugees VALUES ('REF-1020','54201-1110099-8','Samina Bibi','1996-03-22','Female',2,'Verified','2026-04-15','CAMP-010')");

            // ── Fund Allocations (6) ──
            stmt.executeUpdate("INSERT IGNORE INTO fund_allocations VALUES ('FA-001', 500000, '2026-04-10', 'FUND-001', 'Edhi Foundation', 'USR-001')");
            stmt.executeUpdate("INSERT IGNORE INTO fund_allocations VALUES ('FA-002', 120000, '2026-04-12', 'FUND-002', 'Alkhidmat Foundation', 'USR-001')");
            stmt.executeUpdate("INSERT IGNORE INTO fund_allocations VALUES ('FA-003', 2500000, '2026-04-14', 'FUND-003', 'CAMP-005 Emergency Ops', 'USR-005')");
            stmt.executeUpdate("INSERT IGNORE INTO fund_allocations VALUES ('FA-004', 800000, '2026-04-16', 'FUND-004', 'Pakistan Red Crescent', 'USR-001')");
            stmt.executeUpdate("INSERT IGNORE INTO fund_allocations VALUES ('FA-005', 1500000, '2026-04-18', 'FUND-003', 'Sukkur Flood Camp Logistics', 'USR-005')");
            stmt.executeUpdate("INSERT IGNORE INTO fund_allocations VALUES ('FA-006', 350000, '2026-04-19', 'FUND-001', 'JDC Foundation WASH Program', 'USR-001')");

            // ── Delivery Transactions (5) ──
            stmt.executeUpdate("INSERT IGNORE INTO delivery_transactions VALUES ('DEL-001','2026-04-15',5000,'WAT-441-A','CAMP-002','USR-003')");
            stmt.executeUpdate("INSERT IGNORE INTO delivery_transactions VALUES ('DEL-002','2026-04-18',2000,'MED-092-B','CAMP-001','USR-002')");
            stmt.executeUpdate("INSERT IGNORE INTO delivery_transactions VALUES ('DEL-003','2026-04-19',10000,'FOO-330-B','CAMP-006','USR-003')");
            stmt.executeUpdate("INSERT IGNORE INTO delivery_transactions VALUES ('DEL-004','2026-04-20',500,'SHL-220-A','CAMP-007','USR-004')");
            stmt.executeUpdate("INSERT IGNORE INTO delivery_transactions VALUES ('DEL-005','2026-04-20',15000,'MED-201-A','CAMP-005','USR-002')");

            // ── Distribution Transactions (4) ──
            stmt.executeUpdate("INSERT IGNORE INTO distribution_transactions VALUES ('DST-001','2026-04-19',2,'FOO-882-C','REF-1003','USR-002')");
            stmt.executeUpdate("INSERT IGNORE INTO distribution_transactions VALUES ('DST-002','2026-04-20',1,'SHL-112-D','REF-1001','USR-003')");
            stmt.executeUpdate("INSERT IGNORE INTO distribution_transactions VALUES ('DST-003','2026-04-20',5,'FOO-330-B','REF-1006','USR-003')");
            stmt.executeUpdate("INSERT IGNORE INTO distribution_transactions VALUES ('DST-004','2026-04-21',3,'WAT-502-C','REF-1005','USR-002')");

            // ── Reports (3) ──
            stmt.executeUpdate("INSERT IGNORE INTO reports VALUES ('RPT-001','Audit_Log','2026-03-01','2026-03-31','2026-04-01')");
            stmt.executeUpdate("INSERT IGNORE INTO reports VALUES ('RPT-002','Resource_Status','2026-04-01','2026-04-15','2026-04-16')");
            stmt.executeUpdate("INSERT IGNORE INTO reports VALUES ('RPT-003','Financial_Summary','2026-04-01','2026-04-21','2026-04-21')");

            stmt.close();
            System.out.println("[Parwana] Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("[Parwana] Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
