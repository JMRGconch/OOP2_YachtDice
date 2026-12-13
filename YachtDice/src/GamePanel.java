// 메인 게임 화면
// 왼쪽: 점수판, 가운데: 주사위, 오른쪽: 턴 수 + 규칙 요약, 아래: 스킬

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

public class GamePanel extends JPanel{
	private MainFrame frame;  // MainFrame의 정보를 받음
	private GameManager gm;  // 게임 매니저 객체
	
	private DicePanel dicePanel;  // 주사위 칸
	private ScoreBoardPanel scoreBoardPanel;  // 점수판
	private SkillPanel skillPanel;  // 스킬 칸
	
	private JLabel turnLabel;  // 턴 수
	private RulePanel rulePanel;  // 규칙 설명
	
	private int nowTurn = 1;  // 현재 턴
	
	// 생성자
	public GamePanel(MainFrame frame, GameManager gm) {
		this.frame = frame;
		this.gm = gm;
		
		// 패널 사이의 간격을 10으로 설정
		setLayout(new BorderLayout(10, 10));
		// 화면 가장자리 여백
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));  
		
		scoreBoardPanel = new ScoreBoardPanel(gm);
		dicePanel = new DicePanel();
		skillPanel = new SkillPanel();
		turnLabel = new JLabel("턴  " + nowTurn + " / 12", SwingConstants.CENTER);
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
	}

	// 화면 패널 초기화
	public void refresh() {
		scoreBoardPanel.refresh();  // 점수판 갱신
		//dicePanel.refresh();  // 주사위 갱신
		//skillPanel.refresh();  // 스킬 갱신
		turnLabel.setText("턴  " + nowTurn + " / 12");  // 턴 수 갱신
	}
}
