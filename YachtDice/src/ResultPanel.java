import javax.swing.*;

public class ResultPanel extends JPanel{
	private MainFrame frame;
	private GameManager gm;  // 게임 매니저 객체
	
	public ResultPanel(MainFrame frame, GameManager gm) {
		this.frame = frame;
		this.gm = gm;
	}
	
}
