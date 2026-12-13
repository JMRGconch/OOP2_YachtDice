import javax.swing.*;

public class MainFrame extends JFrame {

	private GameManager gm;  // 게임 매니저 객체

	private TitlePanel titlePanel;  // 시작 패널
	private SetupFrame setupFrame;  // 이름 입력 창
	private GamePanel gamePanel;  // 인게임 패널
	private ResultPanel resultPanel;  // 결과 패널
	private LbPanel lbPanel;  // 리더보드 패널
	
	public MainFrame() {
		setTitle("Skill Yacht - 스킬 요트");  // 프레임 타이틀
		setSize(1280, 720);  // 프레임 크기 720p
		setLocationRelativeTo(null);  // 화면 가운데에 띄움
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // x를 누르면 전체 종료
		
		gm = new GameManager();  // 게임 매니저 객체 생성

		titlePanel = new TitlePanel(this);
		gamePanel = new GamePanel(this, gm);
		resultPanel = new ResultPanel(this, gm);
		lbPanel = new LbPanel(this, gm);
		
		change("titlePanel");  // titlePanel을 초기 화면으로
		//change("resultPanel");	// 테스트용
		setVisible(true);
	}
	
	void change(String panelName) {
		if (panelName.equals("titlePanel")) {
			getContentPane().removeAll();  // 기존 패널을 없앰
			getContentPane().add(titlePanel);  // titlePanel로 패널 변경
		}
		else if (panelName.equals("setupFrame")) {
			setupFrame = new SetupFrame(this, gm);  // 이름 입력 창 띄움
		}
		else if (panelName.equals("gamePanel")) {
			gamePanel.newGame();  // 게임 화면에 들어올 때마다 점수와 턴을 초기화
			getContentPane().removeAll();  // 기존 패널을 없앰
			gamePanel.refresh();			// 플레이어 이름 정보를 받은 상태에서 화면을 다시 그리기
			getContentPane().add(gamePanel);  // gamePanel로 패널 변경
		}
		else if (panelName.equals("resultPanel")) {
			getContentPane().removeAll();  // 기존 패널을 없앰
			resultPanel.showResult();			// 승자 정보를 받은 상태에서 화면을 다시 그리기
			getContentPane().add(resultPanel);  // resultPanel로 패널 변경
		}
		else {
			getContentPane().removeAll();  // 기존 패널을 없앰
			getContentPane().add(lbPanel);  // lbPanel로 패널 변경
		}
		// 패널을 변경한 뒤에 패널 정보를 갱신함
		revalidate();  // 기존 데이터가 최신 상태인지 확인하고 갱신
		repaint();  // 화면을 다시 그림
	}

	public static void main(String[] args) {
		// Swing 화면은 이벤트 디스패치 스레드(EDT)에서 만드는 것이 원칙
		SwingUtilities.invokeLater(() -> {
			new MainFrame();
		});
	}
}
