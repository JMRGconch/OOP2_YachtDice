import java.awt.*;
import javax.swing.*;

public class TitlePanel extends JPanel {
	private MainFrame frame;
	private JButton startBtn;
	private JButton helpBtn;
	private JButton lbBtn;
	private JButton exitBtn;
	
	public TitlePanel(MainFrame frame) {
		this.frame = frame;
		initTitleUI();
	}
	
	// 화면 구성 (제목, 버튼)
	private void initTitleUI() {
		setLayout(new BorderLayout(10, 0));  // 왼쪽 점수판과 오른쪽 영역 사이 간격 10
		add(TitleArea(), BorderLayout.NORTH);  // 제목 영역
		add(ButtonArea(), BorderLayout.CENTER);  // 버튼 영역
	}
	
	// 제목 라벨
	private JLabel TitleArea() {
		JLabel titleLabel = new JLabel("스킬 요트", SwingConstants.CENTER);
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 100f));
		titleLabel.setBorder(BorderFactory.createEmptyBorder(80, 0, 50, 0));  // 글자 위아래 여백
		return titleLabel;
	}

	// 버튼 하나를 같은 모양으로 만듦
	private JButton MyButton(String name) {
		JButton button = new JButton(name);
		button.setFont(button.getFont().deriveFont(Font.BOLD, 18f));  // 글씨를 조금 크게
		button.setFocusable(false);  // 나중에 키보드 조작(setupKeys)을 할 때 버튼이 포커스를 가져가지 않게 함
		return button;
	}
	
	// 버튼 영역
	private JPanel ButtonArea() {
		JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 0, 20));  // 버튼 4개를 세로로 배치, 버튼 사이 간격 20
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 550, 100, 550));  // 버튼 좌우 여백

		startBtn = MyButton("게임 시작");
		helpBtn = MyButton("도움말");
		lbBtn = MyButton("리더보드");
		exitBtn = MyButton("종료");
		
		buttonPanel.add(startBtn);
		buttonPanel.add(helpBtn);
		buttonPanel.add(lbBtn);
		buttonPanel.add(exitBtn);
		
		startBtn.addActionListener(e -> onStartSetup());
		helpBtn.addActionListener(e -> onHelp());
		lbBtn.addActionListener(e -> onLeaderboard());
		exitBtn.addActionListener(e -> onExit());
		
		return buttonPanel;
	}
	
	// 게임 시작 버튼 처리
	private void onStartSetup() {
		
	}
	
	// 도움말 버튼 처리
	private void onHelp() {
		
	}
	
	// 리더보드 버튼 처리
	private void onLeaderboard() {
		
	}
	
	// 종료 버튼 처리
	private void onExit() {
		
	}
}
