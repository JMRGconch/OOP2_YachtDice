import java.awt.*;
import java.awt.event.*;

import javax.swing.*;

public class ResultPanel extends JPanel{
	private MainFrame frame;
	private GameManager gm;  // 게임 매니저 객체
	private JLabel winnerLabel;		// 승자 출력 라벨
	private JLabel [] recordLabel = new JLabel[2];	// 전적 출력 라벨
	private JButton returnBtn;		// 타이틀 화면으로 돌아가는 버튼
	
	public ResultPanel(MainFrame frame, GameManager gm) {
		this.frame = frame;
		this.gm = gm;
		setLayout(null);

		// 'OO의 승리!' or '무승부!' 출력되는 곳
		winnerLabel = new JLabel("", SwingConstants.CENTER);
		winnerLabel.setFont(winnerLabel.getFont().deriveFont(Font.BOLD, 70f));
		winnerLabel.setBounds(0, 100, 1280, 100);
		add(winnerLabel);
		
		// 'OO님은 현재...' 출력되는 곳
		recordLabel[0] = new JLabel("테스트", SwingConstants.CENTER);
		recordLabel[0].setFont(recordLabel[0].getFont().deriveFont(Font.BOLD, 20f));
		recordLabel[0].setBounds(0, 300, 1280, 100);
		add(recordLabel[0]);

		// '0전 O승 O패 O무 (승률: OO%)' 출력되는 곳
		recordLabel[1] = new JLabel("테스트", SwingConstants.CENTER);
		recordLabel[1].setFont(recordLabel[1].getFont().deriveFont(Font.BOLD, 20f));
		recordLabel[1].setBounds(0, 340, 1280, 100);
		add(recordLabel[1]);

		// 타이틀 화면으로 돌아가는 버튼
		returnBtn = new JButton("확인");
		returnBtn.setFont(returnBtn.getFont().deriveFont(Font.BOLD, 20f));
		returnBtn.setBounds((1280 / 2) - 50, 500, 100, 50);
		add(returnBtn);

		// 버튼 이벤트 처리
		returnBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				frame.change("titlePanel");		// 타이틀 패널로 돌아감
			}
		});
	}
	
	// 결과 컴포넌트 출력
	public void showResult() {
		Player winner = gm.getWinner();		// 승자 player 객체

		if (winner == null)		// 무승부인 경우
			winnerLabel.setText("무승부!");
		else {
			winnerLabel.setText(winner.getName() + "의 승리!");
			recordLabel[0].setText(winner.getName() + "님은 현재...");
			recordLabel[1].setText("전적이 여기에 표시됨");
		}
	}

}
