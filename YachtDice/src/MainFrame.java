import javax.swing.*;

public class MainFrame extends JFrame {

	private GameManager gm;  // 게임 매니저 객체
	private Leaderboard leaderboard;  // 리더보드 기록 (Leaderboard.txt에 저장)

	private TitlePanel titlePanel;  // 시작 패널
	private SetupFrame setupFrame;  // 이름 입력 창
	private GamePanel gamePanel;  // 인게임 패널
	private ResultPanel resultPanel;  // 결과 패널
	private LbPanel lbPanel;  // 리더보드 패널

	// 배경음악: 화면이 바뀔 때 SoundPlayer.loop()를 부르면, 같은 곡이면 이어서 재생하고 다른 곡이면 바꿔서 재생
	private static final String TITLE_BGM = "1282. Summer Time.mp3";  // 타이틀 화면 (리더보드, 이름 입력에서도 유지)
	private static final String GAME_BGM = "1333. Tiny Break.mp3";  // 게임 화면
	private static final String RESULT_BGM = "946. 공놀이.mp3";  // 결과 화면
	
	public MainFrame() {
		setTitle("Skill Yacht - 스킬 요트");  // 프레임 타이틀
		setSize(1280, 720);  // 프레임 크기 720p
		setLocationRelativeTo(null);  // 화면 가운데에 띄움
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // x를 누르면 전체 종료
		
		gm = new GameManager();  // 게임 매니저 객체 생성
		leaderboard = new Leaderboard();  // Leaderboard.txt에서 기존 기록을 불러옴

		titlePanel = new TitlePanel(this);
		gamePanel = new GamePanel(this, gm);
		resultPanel = new ResultPanel(this, gm);
		lbPanel = new LbPanel(this, leaderboard);
		
		change("titlePanel");  // titlePanel을 초기 화면으로
		setVisible(true);
	}
	
	void change(String panelName) {
		if (panelName.equals("titlePanel")) {
			getContentPane().removeAll();  // 기존 패널을 없앰
			getContentPane().add(titlePanel);  // titlePanel로 패널 변경
			SoundPlayer.loop(TITLE_BGM);  // 타이틀 음악 (이미 재생 중이면 그대로 이어짐)
		}
		else if (panelName.equals("setupFrame")) {
			if (setupFrame == null)		// setup 창이 존재하지 않을 시 (중복해서 창을 여는 걸 막기 위함)
				setupFrame = new SetupFrame(this, gm);  // 이름 입력 창 띄움
		}
		else if (panelName.equals("gamePanel")) {
			gamePanel.newGame();  // 게임 화면에 들어올 때마다 점수와 턴을 초기화
			getContentPane().removeAll();  // 기존 패널을 없앰
			setupFrame = null;				// setupFrame을 null로 변경
			gamePanel.refresh();			// 플레이어 이름 정보를 받은 상태에서 화면을 다시 그리기
			getContentPane().add(gamePanel);  // gamePanel로 패널 변경
			SoundPlayer.loop(GAME_BGM);  // 기존 음악을 끄고 게임 음악으로 바꿈
		}
		else if (panelName.equals("resultPanel")) {
			leaderboard.addResult(gm);  // 끝난 게임을 리더보드에 기록 (5위 안에 들면 Leaderboard.txt에 저장)
			getContentPane().removeAll();  // 기존 패널을 없앰
			resultPanel.refresh();  // 끝난 게임의 점수와 승자로 결과 화면을 갱신
			getContentPane().add(resultPanel);  // resultPanel로 패널 변경
			SoundPlayer.loop(RESULT_BGM);  // 게임 음악을 끄고 결과 음악으로 바꿈
		}
		else {
			getContentPane().removeAll();  // 기존 패널을 없앰
			lbPanel.refresh();  // 최신 기록으로 순위표를 다시 채움
			getContentPane().add(lbPanel);  // lbPanel로 패널 변경
			// 리더보드는 자기 음악이 없으므로 음악을 바꾸지 않음 (타이틀에서 왔으면 타이틀 음악이 계속 재생됨)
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
