import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class KMoveMain extends JFrame {

	private String currentRole;
	
    JLabel timeLabel;
    JButton registerBtn;
    JButton deleteBtn;
    JTextArea studentTextArea; 
    ArrayList<Student> studentList = new ArrayList<>();
    JLabel logoLabel;
    
    
    public KMoveMain() {
    	
    	openLoginWindow();
    }
    
    // =========================
    // ⭐ 로그인 창
    // =========================
    private void openLoginWindow() {
        JFrame loginFrame = new JFrame("로그인");
        loginFrame.setSize(300, 200);
        loginFrame.setLayout(null);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel userLabel = new JLabel("아이디:");
        userLabel.setBounds(30, 30, 60, 25);
        loginFrame.add(userLabel);

        JTextField userField = new JTextField();
        userField.setBounds(100, 30, 150, 25);
        loginFrame.add(userField);

        JLabel passLabel = new JLabel("비밀번호:");
        passLabel.setBounds(30, 70, 60, 25);
        loginFrame.add(passLabel);

        JPasswordField passField = new JPasswordField();
        passField.setBounds(100, 70, 150, 25);
        loginFrame.add(passField);

        JButton loginBtn = new JButton("로그인");
        loginBtn.setBounds(100, 110, 100, 30);
        loginFrame.add(loginBtn);
        // ⭐ 엔터키로 로그인 실행
        loginFrame.getRootPane().setDefaultButton(loginBtn);

        loginBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());

            String role = UserDAO.checkLogin(username, password); // DB에서 확인

            if (role != null) {
                currentRole = role; // 로그인 성공 시 역할 저장
                JOptionPane.showMessageDialog(loginFrame, username + "님 로그인 성공! (" + role + ")");
                loginFrame.dispose(); // 로그인 창 닫기
                initMainUI(); // 메인 화면 초기화
            } else {
                JOptionPane.showMessageDialog(loginFrame, "아이디 또는 비밀번호가 잘못되었습니다!");
            }
        });

        loginFrame.setVisible(true);
    }

    public void initMainUI() {
    	
        setTitle("K-MOVE 학생관리 프로그램");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout(10, 10));

        // 상단 패널
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(0, 100));

        ImageIcon icon = new ImageIcon(getClass().getResource("/kmove_image.png"));
        Image img = icon.getImage().getScaledInstance(300, 150, Image.SCALE_SMOOTH);
        logoLabel = new JLabel(new ImageIcon(img));
        logoLabel.setPreferredSize(new Dimension(300, 150));
        topPanel.add(logoLabel, BorderLayout.EAST);

        timeLabel = new JLabel();
        timeLabel.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        topPanel.add(timeLabel, BorderLayout.WEST);

        add(topPanel, BorderLayout.NORTH);

        // 왼쪽 버튼 패널
        registerBtn = new JButton("학생 등록");
        registerBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
        registerBtn.addActionListener(e -> openRegisterWindow());

        deleteBtn = new JButton("학생 삭제");   // ⭐ 삭제 버튼
        deleteBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
        deleteBtn.addActionListener(e -> openDeleteWindow());
        
        String[] batchOptions = {
        	    "전체", "1기","2기","3기","4기","5기","6기",
        	    "7기","8기","9기","10기","11기","12기",
        	    "13기","14기"
       	};

        JComboBox<String> batchFilter = new JComboBox<>(batchOptions);
        batchFilter.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
        ((JLabel)batchFilter.getRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        
        // 버튼 크기 기준으로 콤보박스 맞추기
        Dimension btnSize = deleteBtn.getPreferredSize();
        batchFilter.setPreferredSize(btnSize);
        batchFilter.setMaximumSize(btnSize);

        // ⭐ 여기다가 리스너 추가
        batchFilter.addActionListener(e -> {
            String selected = (String) batchFilter.getSelectedItem();

       	    if (selected.equals("전체")) {
       	        studentList = StudentDAO.getAllStudents();
       	    } else {
       	        studentList = StudentDAO.getStudentsByBatch(selected);
       	    }

       	    updateStudentList();
       	});

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.add(registerBtn);
        leftPanel.add(Box.createVerticalStrut(20)); 
        leftPanel.add(deleteBtn);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(batchFilter);
        leftPanel.add(Box.createVerticalGlue());
        add(leftPanel, BorderLayout.WEST);
        
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        deleteBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        batchFilter.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 권한에 따라 버튼 활성화/비활성화
        if (!"admin".equals(currentRole)) {
            registerBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
        }

        // 중앙 학생 목록
        studentTextArea = new JTextArea();
        studentTextArea.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        studentTextArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(studentTextArea);
        add(scrollPane, BorderLayout.CENTER);
        
        if ("admin".equals(currentRole)) { // 관리자 모드에서만
            studentTextArea.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    if (evt.getClickCount() == 2) { // 더블클릭 감지
                        int offset = studentTextArea.viewToModel(evt.getPoint());
                        try {
                            int start = javax.swing.text.Utilities.getRowStart(studentTextArea, offset);
                            int end = javax.swing.text.Utilities.getRowEnd(studentTextArea, offset);
                            String line = studentTextArea.getText().substring(start, end).trim();

                         // 예: "12기 | 이명휘 / 32세 / 명지대 / 미취업"
                         String[] parts = line.split("\\|");
                         if (parts.length < 2) return;

                         String right = parts[1].trim();          // "이명휘 / 32세 / 명지대 / 미취업"
                         String studentName = right.split("/")[0].trim();   // "이명휘"

                         openEditWindow(studentName);


                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            });
        }

        
        // 시간 업데이트
        Timer timer = new Timer(1000, e -> updateTime());
        timer.start();

        // ⭐ DB에서 학생 목록 불러오기
        studentList = StudentDAO.getAllStudents();
        updateStudentList();

        setVisible(true);
    }
    
    private void updateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        timeLabel.setText(sdf.format(new Date()));
    }
    
    private void openEditWindow(String studentName) {
        Student s = studentList.stream()
                               .filter(st -> st.getName().equals(studentName))
                               .findFirst().orElse(null);

        if (s == null) return; // 안전장치

        JFrame editFrame = new JFrame("학생 수정");
        editFrame.setSize(350, 350);
        editFrame.setLayout(null);
        editFrame.setLocationRelativeTo(this);

        JLabel nameLabel = new JLabel("이름:");
        nameLabel.setBounds(30, 50, 70, 25);
        editFrame.add(nameLabel);
        JTextField nameField = new JTextField(s.getName());
        nameField.setBounds(110, 50, 180, 25);
        editFrame.add(nameField);

        JLabel ageLabel = new JLabel("나이:");
        ageLabel.setBounds(30, 90, 70, 25);
        editFrame.add(ageLabel);
        JTextField ageField = new JTextField(String.valueOf(s.getAge()));
        ageField.setBounds(110, 90, 180, 25);
        editFrame.add(ageField);

        JLabel schoolLabel = new JLabel("학교:");
        schoolLabel.setBounds(30, 130, 70, 25);
        editFrame.add(schoolLabel);
        JTextField schoolField = new JTextField(s.getSchool());
        schoolField.setBounds(110, 130, 180, 25);
        editFrame.add(schoolField);

        JLabel jobLabel = new JLabel("취업여부:");
        jobLabel.setBounds(30, 170, 70, 25);
        editFrame.add(jobLabel);
        String[] jobOptions = {"미취업", "취업"};
        JComboBox<String> jobCombo = new JComboBox<>(jobOptions);
        jobCombo.setBounds(110, 170, 180, 25);
        jobCombo.setSelectedItem(s.getJobStatus());
        editFrame.add(jobCombo);

        JButton saveBtn = new JButton("저장");
        saveBtn.setBounds(120, 220, 100, 30);
        editFrame.add(saveBtn);

        saveBtn.addActionListener(e -> {
            String newName = nameField.getText();
            int age;
            try {
                age = Integer.parseInt(ageField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editFrame, "나이는 숫자로 입력해주세요!");
                return;
            }
            String school = schoolField.getText();
            String job = (String) jobCombo.getSelectedItem();
            String batch = s.getBatch();        // 원래 기수
            String originalName = s.getName();  // 원래 이름

            boolean success = StudentDAO.updateStudent(originalName, newName, age, school, job, batch);
            if (success) {
                studentList = StudentDAO.getAllStudents();
                updateStudentList();
                JOptionPane.showMessageDialog(editFrame, "학생 정보가 수정되었습니다!");
                editFrame.dispose();
            } else {
                JOptionPane.showMessageDialog(editFrame, "수정 실패!", "오류", JOptionPane.ERROR_MESSAGE);
            }
        });


        editFrame.setVisible(true);
    }

    
    // =========================
    // ⭐ 학생 등록 창
    // =========================
    private void openRegisterWindow() {
        JFrame registerFrame = new JFrame("학생 등록");
        registerFrame.setSize(350, 330);
        registerFrame.setLayout(null);
        registerFrame.setLocationRelativeTo(this);

        JLabel nameLabel = new JLabel("이름:");
        nameLabel.setBounds(30, 30, 70, 25);
        registerFrame.add(nameLabel);

        JTextField nameField = new JTextField();
        nameField.setBounds(110, 30, 180, 25);
        registerFrame.add(nameField);

        JLabel ageLabel = new JLabel("나이:");
        ageLabel.setBounds(30, 70, 70, 25);
        registerFrame.add(ageLabel);

        JTextField ageField = new JTextField();
        ageField.setBounds(110, 70, 180, 25);
        registerFrame.add(ageField);

        JLabel schoolLabel = new JLabel("학교:");
        schoolLabel.setBounds(30, 110, 70, 25);
        registerFrame.add(schoolLabel);

        JTextField schoolField = new JTextField();
        schoolField.setBounds(110, 110, 180, 25);
        registerFrame.add(schoolField);

        JLabel jobLabel = new JLabel("취업여부:");
        jobLabel.setBounds(30, 150, 70, 25);
        registerFrame.add(jobLabel);

        String[] jobOptions = {"미취업", "취업"};
        JComboBox<String> jobCombo = new JComboBox<>(jobOptions);
        jobCombo.setBounds(110, 150, 180, 25);
        registerFrame.add(jobCombo);

        JLabel batchLabel = new JLabel("기수:");
        batchLabel.setBounds(30, 190, 70, 25);
        registerFrame.add(batchLabel);

        String[] batchOptions = {
            "1기","2기","3기","4기","5기","6기",
            "7기","8기","9기","10기","11기","12기",
            "13기","14기"
        };
        JComboBox<String> batchCombo = new JComboBox<>(batchOptions);
        batchCombo.setBounds(110, 190, 180, 25);
        registerFrame.add(batchCombo);

        JButton confirmBtn = new JButton("등록");
        confirmBtn.setBounds(120, 230, 100, 30);
        registerFrame.add(confirmBtn);

        confirmBtn.addActionListener(e -> {
            String name = nameField.getText();
            String school = schoolField.getText();
            int age;

            try {
                age = Integer.parseInt(ageField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(registerFrame, "나이는 숫자로 입력해주세요!");
                return;
            }

            String job = (String) jobCombo.getSelectedItem();
            String batch = (String) batchCombo.getSelectedItem();

            boolean success = StudentDAO.insertStudent(name, age, job, batch, school);

            if (!success) {
                JOptionPane.showMessageDialog(registerFrame,
                    "❗ 같은 기수에 동일한 이름이 이미 존재합니다!",
                    "등록 실패",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            studentList.add(new Student(name, age, school, job, batch));
            updateStudentList();

            JOptionPane.showMessageDialog(registerFrame, "학생 등록 완료!");
            registerFrame.dispose();
        });

        registerFrame.setVisible(true);
    }


    // =========================
    // ⭐ 학생 삭제 창
    // =========================
    private void openDeleteWindow() {
        JFrame deleteFrame = new JFrame("학생 삭제");
        deleteFrame.setSize(300, 200);
        deleteFrame.setLayout(null);
        deleteFrame.setLocationRelativeTo(this);

        JLabel label = new JLabel("삭제할 학생 선택:");
        label.setBounds(30, 30, 200, 25);
        deleteFrame.add(label);

        JComboBox<String> nameCombo = new JComboBox<>();
        for (Student s : studentList) {
            nameCombo.addItem(s.getName());
        }

        nameCombo.setBounds(30, 70, 200, 25);
        deleteFrame.add(nameCombo);

        JButton deleteBtn = new JButton("삭제");
        deleteBtn.setBounds(80, 110, 120, 30);
        deleteFrame.add(deleteBtn);

        deleteBtn.addActionListener(e -> {
            String name = (String) nameCombo.getSelectedItem();
            if (name == null) {
                JOptionPane.showMessageDialog(deleteFrame, "삭제할 학생이 없습니다.");
                return;
            }

            int result = JOptionPane.showConfirmDialog(
                    deleteFrame,
                    name + " 학생을 숨기겠습니까?",
                    "확인",
                    JOptionPane.YES_NO_OPTION
            );

            if (result == JOptionPane.YES_OPTION) {
                StudentDAO.hideStudent(name);          // DB display_flag = 0
                studentList = StudentDAO.getAllStudents();  // DB 다시 로드
                updateStudentList();
                JOptionPane.showMessageDialog(deleteFrame, "삭제(숨김) 완료!");
                deleteFrame.dispose();
            }
        });

        deleteFrame.setVisible(true);
    }
    
    // =========================
    // ⭐ 화면 목록 갱신
    // =========================
    private void updateStudentList() {
        StringBuilder sb = new StringBuilder();
        for (Student s : studentList) {
            sb.append(s.toString()).append("\n");
        }
        studentTextArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        new KMoveMain();
    }
}
