// GamePanel에 넣을 룰 설명 칸

import java.awt.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;

public class RulePanel extends JPanel {
	// 규칙 설명 칸 텍스트
	private static String RULE =
			"[Ones]\n1이 나온 주사위 눈의 총합\n"
			+ "[Twos]\n2가 나온 주사위 눈의 총합\n"
			+ "[Threes]\n3이 나온 주사위 눈의 총합\n"
			+ "[Fours]\n4가 나온 주사위 눈의 총합\n"
			+ "[Fives]\n5가 나온 주사위 눈의 총합\n"
			+ "[Sixes]\n6이 나온 주사위 눈의 총합\n\n"
			+ "Ones~Sixes의 합이 63 이상이면\n보너스 35점\n\n"
			+ "[Choice]\n주사위 눈 5개의 총합\n\n"
			+ "[4 of a Kind]\n동일한 주사위 눈이 4개 이상일 때\n주사위 눈 4개의 총합\n"
			+ "[Full House]\n동일한 주사위 눈 한 종류가 3개, 다른\n종류가 2개일 때 주사위 눈 5개의 총합\n"
			+ "[Small Straight]\n이어지는 주사위 눈이 4개 이상일 때\n고정 15점\n"
			+ "[Large Straight]\n이어지는 주사위 눈이 5개일 때 고정 30점\n"
			+ "[Yacht]\n동일한 주사위 눈이 5개일 때 고정 50점";

	private JTextArea ruleText;

	public RulePanel() {
		setLayout(new BorderLayout());
		setBorder(titledBorder("규칙"));
		ruleText = textSetting(RULE);
		add(ruleText, BorderLayout.CENTER);
	}

	// 설명 칸 내 텍스트 설정
	private JTextArea textSetting(String text) {
		JTextArea area = new JTextArea(text);
		area.setEditable(false);  // 글씨를 지우거나 고칠 수 없게 함
		area.setFocusable(false);  // 클릭해도 커서가 생기지 않게 함
		area.setOpaque(false);  // 배경을 패널과 같게 함
		area.setFont(area.getFont().deriveFont(12f));
		area.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));  // 안쪽 여백
		return area;
	}

	// 제목 테두리
	private TitledBorder titledBorder(String title) {
		TitledBorder border = BorderFactory.createTitledBorder(title);
		return border;
	}
}
