// 타이틀 화면에서 게임 시작 버튼 클릭 시 이름을 입력받는 창을 띄우는 클래스

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;

public class SetupFrame extends JFrame {

    private GameManager gm;  // 게임 매니저 객체
    private JTextField p1Field;
    private JTextField p2Field;

    public SetupFrame(MainFrame frame, GameManager gm) {
        this.gm = gm;

        setTitle("Setup");  // 프레임 타이틀
        setSize(640, 480);  // 프레임 크기
        setLocationRelativeTo(null);  // 화면 가운데에 띄움
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);  // x를 누르면 창만 닫음
        setLayout(new BorderLayout());

        // "닉네임 입력" 제목 라벨 추가
        JLabel titleLabel = new JLabel("닉네임 입력", SwingConstants.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 30f));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(80, 0, 50, 0));  // 글자 위아래 여백
        add(titleLabel, BorderLayout.NORTH);

        // 닉네임 입력 필드 추가
        add(nameInputPanel(), BorderLayout.CENTER);

        // 시작 버튼 추가
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 80, 0)); // 아래쪽 여백 추가

        JButton submitButton = new JButton("시작");
        submitButton.setFont(submitButton.getFont().deriveFont(Font.BOLD, 20f));

        // 시작 버튼 클릭 시 이벤트
        submitButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
                String p1Name = p1Field.getText().trim();
                String p2Name = p2Field.getText().trim();

                // 닉네임 필드가 비어져 있으면
                if (p1Name.isEmpty() || p2Name.isEmpty()) {
                    if (p1Name.isEmpty()) {
                        if (gm.getPlayer1().getName().isEmpty()) p1Name = "P1";     // 기존에 저장된 이름이 존재하지 않을 시 P1
                        else p1Name = gm.getPlayer1().getName();                    // 기존에 저장된 이름이 존재할 시 그 이름 사용
                    }
                    if (p2Name.isEmpty()) {
                        if (gm.getPlayer2().getName().isEmpty()) p2Name = "P2";
                        else p2Name = gm.getPlayer2().getName();
                    }
                    onStartInGame(frame, p1Name, p2Name);  // 인게임 화면으로 넘어감
                    dispose();  // SetupFrame 창 닫기
                }
                else if (p1Name.equals(p2Name)) {               // P1과 P2의 이름이 같은 경우
                    JOptionPane.showMessageDialog(SetupFrame.this, "두 플레이어의 이름이 같습니다.", "이름이 같음", JOptionPane.WARNING_MESSAGE);
                }
                else {
                    onStartInGame(frame, p1Name, p2Name);  // 인게임 화면으로 넘어감
                    dispose();  // SetupFrame 창 닫기
                }
            }
		});
        buttonPanel.add(submitButton);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel nameInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2, 1));  // 2행 1열

        // P1 줄
        JPanel namePanel1 = new JPanel(new FlowLayout());
        JLabel nameLabel1 = new JLabel("P1: ");
        nameLabel1.setFont(nameLabel1.getFont().deriveFont(Font.BOLD, 20f));
        p1Field = new JTextField(10);
        p1Field.setFont(p1Field.getFont().deriveFont(20f));
        namePanel1.add(nameLabel1);
        namePanel1.add(p1Field);

        // P2 줄
        JPanel namePanel2 = new JPanel(new FlowLayout());
        JLabel nameLabel2 = new JLabel("P2: ");
        nameLabel2.setFont(nameLabel2.getFont().deriveFont(Font.BOLD, 20f));
        p2Field = new JTextField(10);
        p2Field.setFont(p2Field.getFont().deriveFont(20f));
        namePanel2.add(nameLabel2);
        namePanel2.add(p2Field);

        panel.add(namePanel1);
        panel.add(namePanel2);
        return panel;
    }

    // 인게임 화면으로 넘어감
    public void onStartInGame(MainFrame frame, String p1Name, String p2Name) {
        gm.setPlayerNames(p1Name, p2Name);
        clearFields();
        frame.change("gamePanel");     // gamePanel로 패널 변경
    }

    // 필드 초기화
    public void clearFields() {
        p1Field.setText("");
        p2Field.setText("");
    }
}