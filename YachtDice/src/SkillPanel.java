// GamePanel에 넣을 스킬 UI
// 스킬 버튼 3칸

import java.awt.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;

public class SkillPanel extends JPanel {
	private static final Skill[] SKILLS = Skill.values();  // 스킬 목록 (이름은 Skill.getName()에서 가져옴)

	private GameManager game;  // 게임 진행
	private GamePanel gamePanel;  // 버튼을 누른 뒤 화면 전체를 갱신하기 위해 사용

	private JButton[] skillButtons;  // 스킬 버튼 (0: 주사위 변경, 1: 추가 굴림, 2: 6번째 주사위)

	public SkillPanel(GameManager game, GamePanel gamePanel) {
		this.game = game;
		this.gamePanel = gamePanel;
		initUI();
		addListeners();
	}

	// UI 배치
	public void initUI() {
		setLayout(new GridLayout(1, SKILLS.length, 20, 0));  // 1줄 × 3칸, 칸 사이 간격 20
		setBorder(BorderFactory.createTitledBorder("스킬"));
		setPreferredSize(new Dimension(760, 170));  // 화면 아래쪽 영역의 크기

		skillButtons = new JButton[SKILLS.length];
		for (int i = 0; i < SKILLS.length; i++) {
			skillButtons[i] = skillButton(SKILLS[i].getName());
			add(skillButtons[i]);
		}
	}

	// 스킬 버튼을 누르면 game의 스킬 메소드를 호출하고 화면을 갱신
	private void addListeners() {
		skillButtons[Skill.DICE_CHANGE.getIndex()].addActionListener(e -> {
			game.useDiceChange();
			gamePanel.refresh();
		});
		skillButtons[Skill.EXTRA_ROLL.getIndex()].addActionListener(e -> {
			game.useExtraRoll();
			gamePanel.refresh();
		});
		skillButtons[Skill.SIXTH_DIE.getIndex()].addActionListener(e -> {
			game.useSixthDie();
			gamePanel.refresh();
		});
	}

	// 버튼마다 지금 쓸 수 있는지 확인해서 활성화
	// (게임당 1번, 턴당 1개, 주사위 변경은 굴린 뒤에만, 6번째 주사위는 굴리기 전에만)
	public void refresh() {
		for (int i = 0; i < SKILLS.length; i++) {
			skillButtons[i].setEnabled(!gamePanel.isInputBlocked() && game.canUseSkillNow(SKILLS[i]));  // 굴러가는 중에는 사용 불가
		}
	}

	// 스킬 버튼 하나를 같은 모양으로 만듦
	private JButton skillButton(String name) {
		JButton button = new JButton(name);
		button.setFont(button.getFont().deriveFont(Font.BOLD, 18f));  // 글씨를 조금 크게
		button.setFocusable(false);  // 나중에 키보드 조작(setupKeys)을 할 때 버튼이 포커스를 가져가지 않게 함
		return button;
	}
	
}
