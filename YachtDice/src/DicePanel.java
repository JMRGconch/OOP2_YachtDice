// 주사위 굴리기 칸, 보관된 주사위 칸 (GamePanel)

import java.awt.*;
import javax.swing.*;

public class DicePanel extends JPanel {
	private static final int DICE_COUNT = 6;  // 6번째 주사위 스킬을 고려해 최대 6으로 설정
	private static final int ROLL_DELAY = 1000;  // 굴리는 애니메이션 시간 = 1초
	private final ImageIcon[] diceIcons = new ImageIcon[7];  // diceIcons[1] ~ [6]은 주사위 눈, [0]은 물음표
	private ImageIcon rollingIcon;  // 굴리는 동안 보여 줄 애니메이션 (주사위굴림.gif)

	private boolean rolling = false;  // 현재 주사위 굴림 상태 (true이면 주사위가 굴러가는 중이므로 주사위 굴리기 버튼을 비활성화)
	private Timer rollTimer;  // 1초 뒤에 결과를 보여 주는 타이머
	
	private GameManager game;  // 게임 진행
	private GamePanel gamePanel;  // 버튼을 누른 뒤 화면 전체를 갱신하기 위해 사용

	private JButton[] keptButtons;  // 보관된 주사위 칸
	private JButton[] rolledButtons;  // 굴린 주사위 칸
	private JButton rollButton;  // 굴리기 버튼
	private JButton confirmChangeButton;  // 주사위 변경 스킬의 확정 버튼
	
	public DicePanel(GameManager game, GamePanel gamePanel) {
		// 주사위 이미지를 읽어서 diceIcons에 저장
		for (int i = 1; i <= 6; i++) {
			diceIcons[i] = loadIcon(i + ".png");
		}
		diceIcons[0] = loadIcon("물음표.png");
		rollingIcon = loadIcon("주사위굴림.gif");

		// 1초 뒤에 굴림 상태를 끝내고 화면을 갱신해서 결과 이미지를 보여 줌
		rollTimer = new Timer(ROLL_DELAY, e -> {
			rolling = false;
			gamePanel.refresh();
		});
		rollTimer.setRepeats(false);
		
		this.game = game;
		this.gamePanel = gamePanel;

		setLayout(new BorderLayout(0, 10));  // 굴리기칸과 보관칸 두 영역 사이의 거리
		add(keptArea(), BorderLayout.NORTH);  // 보관된 주사위 칸의 위치: 위
		add(rolledArea(), BorderLayout.CENTER);  // 주사위 및 굴리기 칸의 위치: 중앙
		addListeners();
	}

	// 이미지 파일을 읽어 옴
	private ImageIcon loadIcon(String fileName) {
		return new ImageIcon("images/" + fileName);
	}

	// 버튼을 누르면 game의 메소드를 호출하고 화면을 갱신
	private void addListeners() {
		rollButton.addActionListener(e -> {
			if (rolling) return;
			// 주사위 값은 버튼을 누른 이 순간에 정해지고, 화면에는 1초 뒤에 보여 줌
			if (!game.rollDice()) return;
			rolling = true;
			SoundPlayer.play("주사위소리.mp3");  // 주사위 굴리는 소리
			if (rollingIcon.getImage() != null) rollingIcon.getImage().flush();  // GIF를 첫 장면부터 다시 재생
			gamePanel.refresh();  // 굴리는 주사위 칸에 GIF 표시, 버튼들 비활성화
			rollTimer.restart();
		});
		confirmChangeButton.addActionListener(e -> {
			if (rolling) return;
			game.confirmDiceChange();
			gamePanel.refresh();
		});

		for (int i = 0; i < DICE_COUNT; i++) {
			final int index = i;  // 람다 안에서 쓰려면 final 변수여야 함

			// 굴린 주사위 클릭: 변경 모드면 눈 +1, 아니면 보관
			rolledButtons[i].addActionListener(e -> {
				if (gamePanel.isInputBlocked()) return;  // 굴러가는 중이거나 게임이 끝났으면 누를 수 없음
				boolean done = game.isChangeMode() ? game.changeDiceValue(index) : game.keepDice(index);
				if (done) SoundPlayer.play("주사위클릭.mp3");  // 실제로 보관/변경되었을 때만 소리
				gamePanel.refresh();
			});

			// 보관된 주사위 클릭: 다시 굴릴 주사위로
			keptButtons[i].addActionListener(e -> {
				if (gamePanel.isInputBlocked()) return;  // 굴러가는 중이거나 게임이 끝났으면 누를 수 없음
				if (game.releaseDice(index)) SoundPlayer.play("주사위클릭.mp3");  // 실제로 보관 해제되었을 때만 소리
				gamePanel.refresh();
			});
		}
	}

	// 현재 플레이어의 주사위 상태에 맞게 다시 그림
	public void refresh() {
		Player p = game.getCurrentPlayer();
		int[] current = p.getCurrentDice();
		int[] kept = p.getKeptDice();
		int total = current.length + kept.length;  // 보통 5개, 6번째 주사위를 쓰면 6개

		for (int i = 0; i < DICE_COUNT; i++) {
			rolledButtons[i].setVisible(i < total);
			keptButtons[i].setVisible(i < total);

			// 이전 턴의 값이 배열에 남아 있으므로, 이번 턴에 굴리기 전에는 ?로 표시
			if (i < current.length) {
				if (rolling) rolledButtons[i].setIcon(rollingIcon);  // 굴러가는 중이면 GIF
				else setDie(rolledButtons[i], game.hasRolled() ? current[i] : -1);
			}
			else clearDie(rolledButtons[i]);

			if (i < kept.length) setDie(keptButtons[i], kept[i]);
			else clearDie(keptButtons[i]);

			// 주사위 변경 중에 이미 하나를 골랐으면, 나머지 굴린 주사위는 누를 수 없게 함
			int changeIndex = game.getChangeIndex();
			if (game.isChangeMode() && changeIndex != -1 && i != changeIndex) {
				rolledButtons[i].setEnabled(false);
			}
		}

		rollButton.setText("굴리기 (" + p.getRollsLeft() + ")");
		rollButton.setEnabled(!rolling && !game.isGameOver() && p.canRoll() && current.length > 0 && !game.isChangeMode());
		confirmChangeButton.setEnabled(!rolling && game.isChangeMode());
	}

	// 현재 주사위 굴림 상태 (GamePanel, SkillPanel, ScoreBoardPanel에서 조작을 막을 때 사용)
	public boolean isRolling() {
		return rolling;
	}

	// 주사위 칸에 주사위 눈 이미지를 넣음. 1~6이 아닌 값(굴리기 전 등)은 모두 물음표로 표시
	private void setDie(JButton button, int value) {
		if (value >= 1 && value <= 6)
			button.setIcon(diceIcons[value]);  // 주사위 1~6
		else
			button.setIcon(diceIcons[0]);  // 물음표
		button.setText("");
		button.setEnabled(true);
	}

	// 주사위가 없는 칸은 비워 두고 누를 수 없게 함
	private void clearDie(JButton button) {
		button.setIcon(null);
		button.setText("");
		button.setEnabled(false);
	}

	// 보관된 주사위 영역
	private JPanel keptArea() {
		JPanel area = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
		area.setBorder(BorderFactory.createTitledBorder("보관된 주사위"));

		keptButtons = new JButton[DICE_COUNT];
		for (int i = 0; i < DICE_COUNT; i++) {
			keptButtons[i] = diceButton("");  // 처음에는 빈 칸
			area.add(keptButtons[i]);
		}
		return area;
	}

	// 주사위 굴림 영역
	private JPanel rolledArea() {
		JPanel area = new JPanel(new BorderLayout());
		area.setBorder(BorderFactory.createTitledBorder("주사위"));

		// 주사위를 가로로 나열
		JPanel diceRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
		rolledButtons = new JButton[DICE_COUNT];
		for (int i = 0; i < DICE_COUNT; i++) {
			rolledButtons[i] = diceButton("?");  // 굴리기 전이라 ?로 표시
			diceRow.add(rolledButtons[i]);
		}

		// 주사위 줄을 가운데에 넣음
		JPanel diceCenter = new JPanel(new GridBagLayout());
		diceCenter.add(diceRow);
		area.add(diceCenter, BorderLayout.CENTER);

		// 아래쪽 버튼 줄
		JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
		rollButton = new JButton("굴리기 (3)");
		confirmChangeButton = new JButton("변경 확정");
		ButtonStyle.apply(rollButton);
		ButtonStyle.apply(confirmChangeButton);
		confirmChangeButton.setEnabled(false);  // 주사위 변경 스킬을 쓸 때만 활성화 (refresh에서 처리)
		buttonRow.add(rollButton);
		buttonRow.add(confirmChangeButton);
		area.add(buttonRow, BorderLayout.SOUTH);

		return area;
	}

	// 주사위 버튼 하나를 같은 모양으로 만듦
	private JButton diceButton(String text) {
		JButton button = new JButton(text);
		button.setPreferredSize(new Dimension(80, 80));
		button.setFont(button.getFont().deriveFont(Font.PLAIN, 56f));  // ? 표시용
		
		button.setMargin(new Insets(0, 0, 0, 0));  // 기본 여백 제거
		button.setBorderPainted(false);  // 버튼 테두리 숨김
		button.setContentAreaFilled(false);  // 버튼 배경 숨김 (이미지만 보이도록)
		button.setFocusable(false);  // 나중에 키보드 조작을 할 때 버튼이 포커스를 가져가지 않게 함
		return button;
	}
}
