// 결과 화면
// 위: "(이긴 플레이어 이름) 승리!", 가운데: 게임에서 쓴 것과 같은 점수판 (이긴 사람의 열을 노란색으로 강조)
// 오른쪽 아래: 리더보드 버튼

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;

public class ResultPanel extends JPanel {
	private MainFrame frame;
	private GameManager gm;  // 게임 매니저 객체
	private JLabel winnerLabel;  // "(이름) 승리!" 문구
	private ScoreBoardPanel scoreBoardPanel;  // 결과 점수판
	private JButton lbButton;  // 리더보드 버튼

	public ResultPanel(MainFrame frame, GameManager gm) {
		this.frame = frame;
		this.gm = gm;

		setLayout(new BorderLayout(0, 10));
		setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));  // 화면 가장자리 여백

		// 위: 승리 문구
		winnerLabel = new JLabel("", SwingConstants.CENTER);
		winnerLabel.setFont(winnerLabel.getFont().deriveFont(Font.BOLD, 40f));
		add(winnerLabel, BorderLayout.NORTH);

		// 가운데: 점수판
		// GamePanel의 점수판은 GamePanel에 붙어 있으므로(컴포넌트는 한 곳에만 붙일 수 있음) 같은 클래스로 하나 더 만듦
		// gamePanel 자리에 null을 넘기면 클릭해도 반응하지 않는 결과 화면용 점수판이 됨
		scoreBoardPanel = new ScoreBoardPanel(gm, null);
		// 위아래에 문구와 버튼이 들어가도록 게임 화면보다 조금 작게
		// GridBagLayout은 공간이 PreferredSize보다 조금이라도 좁으면 MinimumSize로 확 줄여 버리므로 둘 다 지정
		Dimension boardSize = new Dimension(380, 500);
		scoreBoardPanel.setPreferredSize(boardSize);
		scoreBoardPanel.setMinimumSize(boardSize);
		JPanel center = new JPanel(new GridBagLayout());  // GridBagLayout은 안에 넣은 컴포넌트를 가운데에 놓음
		center.add(scoreBoardPanel);
		add(center, BorderLayout.CENTER);

		// 아래: 오른쪽 정렬로 리더보드 버튼
		lbButton = new JButton("리더보드");
		lbButton.setFont(lbButton.getFont().deriveFont(Font.BOLD, 18f));
		lbButton.setPreferredSize(new Dimension(160, 45));
		lbButton.setFocusable(false);
		lbButton.addActionListener(e -> frame.change("lbPanel"));
		JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		bottom.add(lbButton);
		add(bottom, BorderLayout.SOUTH);
	}

	// 결과 화면에 들어올 때마다 끝난 게임의 점수와 승자로 다시 그림 (MainFrame에서 호출)
	public void refresh() {
		Player winner = gm.getWinner();  // 무승부면 null
		if (winner != null) winnerLabel.setText(winner.getName() + " 승리!");
		else winnerLabel.setText("무승부!");

		scoreBoardPanel.refresh();  // 점수 채우기
		scoreBoardPanel.highlightWinner(winner);  // 이긴 사람의 점수판 강조
	}
}
