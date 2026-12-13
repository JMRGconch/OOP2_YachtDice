// 메인 게임 화면
// 왼쪽: 점수판, 가운데: 주사위, 오른쪽: 턴 수 + 규칙 요약, 아래: 스킬
// 버튼을 누르면 game의 메소드를 호출하고 refresh()로 화면 전체를 다시 그린다

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class GamePanel extends JPanel{
	private MainFrame frame;  // MainFrame의 정보를 받음
	private GameManager game;  // 게임 진행 (하위 패널들과 함께 사용)

	private DicePanel dicePanel;  // 주사위 칸
	private ScoreBoardPanel scoreBoardPanel;  // 점수판
	private SkillPanel skillPanel;  // 스킬 칸

	private JLabel turnLabel;  // 턴 수
	private RulePanel rulePanel;  // 규칙 설명

	// 생성자
	public GamePanel(MainFrame frame) {
		this.frame = frame;
		game = new GameManager();

		// 패널 사이의 간격을 10으로 설정
		setLayout(new BorderLayout(10, 10));
		// 화면 가장자리 여백
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// 하위 패널에 game과 GamePanel(this)을 넘겨서, 버튼을 누르면 game을 호출하고 refresh()를 부르게 함
		scoreBoardPanel = new ScoreBoardPanel(game, this);
		dicePanel = new DicePanel(game, this);
		skillPanel = new SkillPanel(game, this);
		turnLabel = new JLabel("", SwingConstants.CENTER);
		rulePanel = new RulePanel();

		// 턴 수 폰트 설정
		turnLabel.setFont(turnLabel.getFont().deriveFont(Font.BOLD, 28f));

		add(scoreBoardPanel, BorderLayout.WEST);  // 점수판 위치: 왼쪽

		// 중앙 화면을 따로 분리하여 추가
		JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
		centerPanel.add(dicePanel, BorderLayout.CENTER);  // 주사위 위치: 중앙
		centerPanel.add(skillPanel, BorderLayout.SOUTH);  // 스킬 위치: 아래
		add(centerPanel, BorderLayout.CENTER);  // centerPanel을 화면 가운데에 추가

		// 오른쪽 화면을 따로 분리하여 추가
		JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
		rightPanel.add(turnLabel, BorderLayout.NORTH);  // 턴 수 위치: 위
		rightPanel.add(rulePanel, BorderLayout.CENTER);  // 규칙 위치: 중앙
		rightPanel.setPreferredSize(new Dimension(240, 0));  // 오른쪽 열의 너비
		add(rightPanel, BorderLayout.EAST);  // rightPanel을 화면 오른쪽에 추가

		setupKeys();
		refresh();
	}

	// 새 게임 시작 (게임 화면으로 들어올 때 MainFrame에서 호출)
	public void newGame() {
		game.reset();
		refresh();
	}

	// 게임 정보 반환 (나중에 ResultPanel에서 승자를 표시할 때 사용)
	public GameManager getGame() {
		return game;
	}

	// 화면 전체를 게임 상태에 맞게 다시 그림
	public void refresh() {
		if (game.isGameOver()) {
			frame.change("resultPanel");  // 12턴이 끝나면 결과 화면으로
			return;
		}
		turnLabel.setText("턴  " + game.getCurrentTurn() + " / " + GameManager.MAX_TURN);
		dicePanel.refresh();
		scoreBoardPanel.refresh();
		skillPanel.refresh();
	}

	// 방향키(위, 아래)로 족보 선택, 엔터로 점수 확정
	private void setupKeys() {
		InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);  // 포커스가 어디 있든 동작
		ActionMap am = getActionMap();

		im.put(KeyStroke.getKeyStroke("UP"), "up");
		im.put(KeyStroke.getKeyStroke("DOWN"), "down");
		im.put(KeyStroke.getKeyStroke("ENTER"), "confirm");

		am.put("up", new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
				game.moveSelection(-1);
				refresh();
			}
		});
		am.put("down", new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
				game.moveSelection(1);
				refresh();
			}
		});
		am.put("confirm", new AbstractAction() {
			public void actionPerformed(ActionEvent e) {
				game.confirm();
				refresh();
			}
		});
	}
}
