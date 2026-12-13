// GamePanel에 넣을 점수판 UI
// 족보 이름 + 플레이어 2명의 점수 칸
// ResultPanel에서도 같은 점수판을 사용함 (gamePanel을 null로 넘기면 클릭할 수 없는 결과 화면용 점수판)

import java.awt.*;
import java.awt.event.*;
import java.util.EnumSet;
import javax.swing.*;

public class ScoreBoardPanel extends JPanel {
	private static final int PLAYER_COUNT = 2;  // 플레이어 수
	private static final int CATEGORY_COUNT = Category.values().length;		// 족보 개수
	private static final int ROW_COUNT = CATEGORY_COUNT + 3;  // 제목 1 + 윗족보 6 + 소계 1 + 아랫족보 6 + 총점 1

	private JLabel[] playerNameLabels;  // 맨 위 P1, P2 칸
	private JLabel[][] scoreLabels;  // 점수 칸 [플레이어][족보 12개]
	private JLabel[] subtotalLabels;  // Ones~Sixes 합 칸
	private JLabel[] totalLabels;  // 총점 칸

	private static final Color SELECTED_COLOR = new Color(255, 240, 180);  // 고른 족보 칸의 배경색

	private GameManager game;  // 게임 진행
	private GamePanel gamePanel;  // 칸을 누른 뒤 화면 전체를 갱신하기 위해 사용 (결과 화면용이면 null)

	public ScoreBoardPanel(GameManager game, GamePanel gamePanel) {
		this.game = game;  // addScoreRow()에서 쓰므로 맨 먼저 저장
		this.gamePanel = gamePanel;

		setLayout(new GridLayout(ROW_COUNT, PLAYER_COUNT + 1));  // 15줄 × 3칸 (족보, P1, P2)
		setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));  // 바깥 테두리
		setBackground(Color.WHITE);
		setPreferredSize(new Dimension(380, 680));  // 화면 왼쪽 열의 크기

		playerNameLabels = new JLabel[PLAYER_COUNT];
		scoreLabels = new JLabel[PLAYER_COUNT][CATEGORY_COUNT];
		subtotalLabels = new JLabel[PLAYER_COUNT];
		totalLabels = new JLabel[PLAYER_COUNT];

		// GridLayout은 왼쪽 → 오른쪽, 위 → 아래 순서로 채우므로 한 줄씩 족보, P1, P2 순서로 추가함

		// 제목 줄
		add(createCell("족보", 2, true));
		for (int p = 0; p < PLAYER_COUNT; p++) {
			playerNameLabels[p] = createCell("P" + (p + 1), 2, true);
			add(playerNameLabels[p]);
		}

		// 윗족보 (Ones ~ Sixes)
		for (Category c : EnumSet.range(Category.ACES, Category.SIXES)) {
			addScoreRow(c, 1);
		}

		// 소계 줄 (아래에 굵은 선)
		add(createCell("Ones~Sixes 합", 2, true));
		for (int p = 0; p < PLAYER_COUNT; p++) {
			subtotalLabels[p] = createCell("0 / 63", 2, false);
			add(subtotalLabels[p]);
		}

		// 아랫족보 (Choice ~ Yacht), Choice 아래에 굵은 선
		for (Category c : EnumSet.range(Category.CHOICE, Category.YACHT)) {
			int bottom = (c == Category.CHOICE) ? 2 : 1;
			addScoreRow(c, bottom);
		}

		// 총점 줄
		add(createCell("총점", 0, true));
		for (int p = 0; p < PLAYER_COUNT; p++) {
			totalLabels[p] = createCell("0", 0, false);
			add(totalLabels[p]);
		}
	}

	// 족보 한 줄 추가 (족보 이름 + 플레이어별 빈 점수 칸)
	private void addScoreRow(Category c, int bottom) {
		String name = c.getName();
		int index = c.getIndex();
		add(createCell(name, bottom, false));
		for (int p = 0; p < PLAYER_COUNT; p++) {
			scoreLabels[p][index] = createCell("", bottom, false);  // 처음에는 빈 칸
			scoreLabels[p][index].setBackground(SELECTED_COLOR);  // 선택했을 때만 보이도록 refresh에서 setOpaque로 조절
			add(scoreLabels[p][index]);

			// 칸 클릭: 한 번 클릭하면 선택, 더블클릭하면 점수 확정
			final int player = p;
			scoreLabels[p][index].addMouseListener(new MouseAdapter() {
				public void mouseClicked(MouseEvent e) {
					if (gamePanel == null) return;  // 결과 화면의 점수판은 클릭해도 아무 일도 없음
					Player clicked = (player == 0) ? game.getPlayer1() : game.getPlayer2();
					if (clicked != game.getCurrentPlayer()) return;  // 상대 플레이어 칸은 무시
					if (gamePanel.isInputBlocked()) return;  // 주사위가 굴러가는 중이거나 게임이 끝났으면 무시
					game.select(c);
					if (e.getClickCount() == 2) gamePanel.confirmScore();  // 점수 확정 + 족보 채우기 소리
					else gamePanel.refresh();
				}
			});
		}
	}

	// 점수판을 게임 상태에 맞게 다시 그림
	// 확정 점수는 검은 글씨, 현재 플레이어의 미리보기 점수는 회색 글씨, 고른 족보는 배경색으로 표시
	public void refresh() {
		Player[] players = { game.getPlayer1(), game.getPlayer2() };

		for (int p = 0; p < PLAYER_COUNT; p++) {
			Player player = players[p];
			boolean isCurrent = (player == game.getCurrentPlayer()) && !game.isGameOver();  // 게임이 끝나면 차례 표시와 선택 칸을 숨김

			playerNameLabels[p].setText(isCurrent ? "▶ " + player.getName() : player.getName());  // 차례인 플레이어 표시

			for (Category c : Category.values()) {
				JLabel label = scoreLabels[p][c.getIndex()];
				int preview = isCurrent ? game.getPreview(c) : -1;

				if (player.isFilled(c)) {
					label.setText(String.valueOf(player.getScore(c)));
					label.setForeground(Color.BLACK);
				}
				else if (preview >= 0) {
					label.setText(String.valueOf(preview));
					label.setForeground(Color.GRAY);
				}
				else {
					label.setText("");
				}

				label.setOpaque(isCurrent && c == game.getSelectedCategory());
				label.repaint();  // setOpaque만 바꾸면 다시 그려지지 않을 수 있음
			}

			subtotalLabels[p].setText(String.valueOf(player.getOnesToSixes()) + " / 63");
			totalLabels[p].setText(String.valueOf(player.getTotal()));  // 보너스 포함
		}
	}

	// 결과 화면에서만 사용함, 이긴 사람의 점수판을 강조
	public void highlightWinner(Player winner) {
		Player[] players = { game.getPlayer1(), game.getPlayer2() };

		for (int p = 0; p < PLAYER_COUNT; p++) {
			boolean win = (players[p] == winner);
			setHighlight(playerNameLabels[p], win);
			for (JLabel label : scoreLabels[p]) {
				setHighlight(label, win);
			}
			setHighlight(subtotalLabels[p], win);
			setHighlight(totalLabels[p], win);
		}
	}

	// 칸 하나의 강조 여부를 바꿈 (JLabel은 setOpaque(true)일 때만 배경색이 보임)
	private void setHighlight(JLabel label, boolean on) {
		label.setBackground(SELECTED_COLOR);
		label.setOpaque(on);
		label.repaint();
	}

	// 칸 하나를 같은 모양으로 만듦 (bottom: 아래 선 두께, bold: 굵은 글씨 여부)
	private JLabel createCell(String text, int bottom, boolean bold) {
		JLabel label = new JLabel(text, SwingConstants.CENTER);
		label.setBorder(BorderFactory.createMatteBorder(0, 0, bottom, 1, Color.GRAY));  // 아래, 오른쪽 선
		if (bold) {
			label.setFont(label.getFont().deriveFont(Font.BOLD));
		}
		return label;
	}

}
