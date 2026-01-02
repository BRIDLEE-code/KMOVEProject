import java.sql.*;
import java.util.ArrayList;

public class StudentDAO {

	public static boolean insertStudent(String name, int age, String job, String batch, String school) {

	    String checkSql =
	        "SELECT COUNT(*) FROM students "
	      + "WHERE name = ? AND batch = ? AND display_flag = 1";

	    String insertSql =
	        "INSERT INTO students(name, age, school, job_status, batch, display_flag) "
	      + "VALUES (?, ?, ?, ?, ?, 1)";

	    try (
	        Connection conn = DBUtil.getConnection();
	    ) {
	        // 1️⃣ 중복 체크
	        PreparedStatement checkPstmt = conn.prepareStatement(checkSql);
	        checkPstmt.setString(1, name);
	        checkPstmt.setString(2, batch);
	        ResultSet rs = checkPstmt.executeQuery();
	        rs.next();

	        if (rs.getInt(1) > 0) {
	            return false;   // 이미 같은 기수 + 같은 이름 존재
	        }

	        // 2️⃣ 없으면 INSERT
	        PreparedStatement insertPstmt = conn.prepareStatement(insertSql);
	        insertPstmt.setString(1, name);
	        insertPstmt.setInt(2, age);
	        insertPstmt.setString(3, school);
	        insertPstmt.setString(4, job);
	        insertPstmt.setString(5, batch);
	        insertPstmt.executeUpdate();

	        return true;

	    } catch (Exception e) {
	        e.printStackTrace();
	        return false;
	    }
	}


    // ⭐ DB에서 학생 목록 불러오기
    public static ArrayList<Student> getAllStudents() {
        ArrayList<Student> list = new ArrayList<>();

        String sql = "SELECT name, age, job_status, batch, school FROM students WHERE display_flag = 1 ORDER BY CAST(REPLACE(batch, '기', '') AS UNSIGNED)DESC, name ASC";

        try (
            Connection conn = DBUtil.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
        ) {
            while (rs.next()) {

                String name = rs.getString("name");
                int age = rs.getInt("age");
                String job = rs.getString("job_status");
                String batch = rs.getString("batch");
                String school = rs.getString("school");

                list.add(new Student(name, age, school, job, batch));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    
    // =========================
    // ⭐ 학생 정보 수정
    // =========================
    public static boolean updateStudent(String originalName, String name, int age, String school, String job, String batch) {
     	String sql = "UPDATE students SET name = ?, age = ?, school = ?, job_status = ?, batch = ? WHERE name = ?";

     	try (
    		 Connection conn = DBUtil.getConnection();
    		 PreparedStatement pstmt = conn.prepareStatement(sql)
    		 ) {
         	pstmt.setString(1, name);
         	pstmt.setInt(2, age);
         	pstmt.setString(3, school);
         	pstmt.setString(4, job);
         	pstmt.setString(5, batch);
         	pstmt.setString(6, originalName); // 원래 이름 기준으로 수정

         	int affectedRows = pstmt.executeUpdate();
         	return affectedRows > 0;

     	} catch (Exception e) {
         	e.printStackTrace();
         	return false;
     	}
 	}

    
    // =========================
    // ⭐ 특정 기수만 조회
    // =========================
    public static ArrayList<Student> getStudentsByBatch(String batch) {
        ArrayList<Student> list = new ArrayList<>();

        String sql =
            "SELECT name, age, job_status, batch, school " +
            "FROM students " +
            "WHERE display_flag = 1 AND batch = ? " +
            "ORDER BY name ASC";

        try (
            Connection conn = DBUtil.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, batch);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String job = rs.getString("job_status");
                String b = rs.getString("batch");
                String school = rs.getString("school");

                list.add(new Student(name, age, school, job, b));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    
    public static void hideStudent(String name) {
        String sql = "UPDATE students SET display_flag = 0 WHERE name = ?";
        try (
            Connection conn = DBUtil.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
