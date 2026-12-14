// 결과 화면

import java.awt.*;

import javax.swing.*;

public class ResultPanel extends JPanel {
	private MainFrame frame;
	private GameManager gm;  // 게임 매니저 객체
	private JLabel winnerLabel;  // 승리 문구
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
		// 결과 화면의 점수판은 게임 화면과 다르게 누를 수 없음
		scoreBoardPanel = new ScoreBoardPanel(gm, null);
		Dimension boardSize = new Dimension(380, 500);
		scoreBoardPanel.setPreferredSize(boardSize);
		scoreBoardPanel.setMinimumSize(boardSize);
		JPanel center = new JPanel(new GridBagLayout());
		center.add(scoreBoardPanel);
		add(center, BorderLayout.CENTER);

		// 아래: 오른쪽 정렬로 리더보드 버튼
		lbButton = new JButton("리더보드");
		lbButton.setFont(lbButton.getFont().deriveFont(Font.BOLD, 18f));
		lbButton.setPreferredSize(new Dimension(160, 45));
		lbButton.setFocusable(false);
		ButtonStyle.apply(lbButton);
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
