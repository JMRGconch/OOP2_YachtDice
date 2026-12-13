// LbPanel.java
// 리더보드 화면

import javax.swing.JPanel;

public class LbPanel extends JPanel {
	private MainFrame frame;
	private GameManager gm;  // 게임 매니저 객체
	
	public LbPanel(MainFrame frame, GameManager gm) {
		this.frame = frame;
		this.gm = gm;
	}
}
