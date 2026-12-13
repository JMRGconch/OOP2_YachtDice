// 게임 진행
// 화면(UI)은 Player를 직접 건드리지 않고 이 클래스의 메소드만 호출함
// 동작 메소드는 성공하면 true, 지금 할 수 없는 동작이면 아무것도 하지 않고 false를 반환함

public class GameManager {
	public static final int MAX_TURN = 12;  // 플레이어마다 12턴 (족보 12개)

	private Player player1;
	private Player player2;
	private Player currentPlayer;      // 지금 차례인 플레이어

	private int currentTurn;           // 현재 턴 (1 ~ 12, 두 사람이 한 번씩 하면 1 증가)
	private int selectedIndex;         // 방향키로 고른 족보의 인덱스
	private boolean changeMode;        // 주사위 변경 스킬로 눈을 바꾸는 중인지
	private int changeIndex;           // 변경 모드에서 고른 주사위 번호 (-1이면 아직 안 고름)
	private boolean skillUsedThisTurn; // 이번 턴에 스킬을 썼는지
	private boolean rolledThisTurn;    // 이번 턴에 한 번이라도 굴렸는지

	public GameManager() {
		player1 = new Player();
		player2 = new Player();
		reset();
		setPlayerNames("P1", "P2");
	}
	
	
	// 1. 게임 시작과 초기화
	// 플레이어 이름 설정 (SetupPanel에서 사용)
	public void setPlayerNames(String name1, String name2) {
		player1.setName(name1);
		player2.setName(name2);
	}

	// 새 게임 시작: 점수, 스킬, 턴을 모두 초기화 (이름은 유지)
	public void reset() {
		String name1 = player1.getName();
		String name2 = player2.getName();
		player1.resetPlayer();
		player2.resetPlayer();
		player1.setName(name1);
		player2.setName(name2);

		currentPlayer = player1;
		currentTurn = 1;
		resetTurnState();
	}

	// 턴마다 초기화하는 값
	private void resetTurnState() {
		currentPlayer.resetForNextTurn();
		changeMode = false;
		changeIndex = -1;
		skillUsedThisTurn = false;
		rolledThisTurn = false;
		selectedIndex = firstOpenIndex();
	}

	
	// 2. 주사위
	// 주사위 굴리기: 굴림 횟수가 남아 있고, 굴릴 주사위가 있고, 변경 모드가 아닐 때만
	public boolean rollDice() {
		if (isGameOver() || changeMode) return false;
		if (!currentPlayer.canRoll()) return false;
		if (currentPlayer.getCurrentDice().length == 0) return false;  // 전부 보관했으면 굴릴 게 없음

		currentPlayer.roll();
		rolledThisTurn = true;
		return true;
	}

	// 굴린 주사위 중 index번째를 보관
	public boolean keepDice(int index) {
		if (!rolledThisTurn || changeMode) return false;
		if (index < 0 || index >= currentPlayer.getCurrentDice().length) return false;

		currentPlayer.keep(index);
		return true;
	}

	// 보관된 주사위 중 index번째를 다시 굴릴 주사위로
	public boolean releaseDice(int index) {
		if (!rolledThisTurn || changeMode) return false;
		if (index < 0 || index >= currentPlayer.getKeptDice().length) return false;

		currentPlayer.release(index);
		return true;
	}

	
	// 3. 점수
	// 족보 미리보기 점수. 아직 안 굴렸거나 이미 채운 족보면 -1 (화면에서 빈 칸으로 표시)
	public int getPreview(Category c) {
		if (!rolledThisTurn || currentPlayer.isFilled(c)) return -1;
		return ScoreCalculator.calc(c, currentPlayer.getAllDice());
	}

	// 방향키로 족보 선택 이동 (direction: -1 위, +1 아래). 채운 족보는 건너뜀
	public void moveSelection(int direction) {
		int count = Category.values().length;
		int index = selectedIndex;
		for (int i = 0; i < count; i++) {
			index = (index + direction + count) % count;  // 끝에서 반대쪽 끝으로 돌아감
			if (!currentPlayer.isFilled(Category.values()[index])) {
				selectedIndex = index;
				return;
			}
		}
	}

	// 마우스로 족보 선택
	public void select(Category c) {
		if (!currentPlayer.isFilled(c)) selectedIndex = c.getIndex();
	}

	// 선택한 족보로 점수를 확정하고 턴을 넘김
	public boolean confirm() {
		if (isGameOver() || !rolledThisTurn || changeMode) return false;

		Category c = getSelectedCategory();
		if (currentPlayer.isFilled(c)) return false;

		currentPlayer.setScore(c, ScoreCalculator.calc(c, currentPlayer.getAllDice()));
		endTurn();
		return true;
	}

	// 플레이어 교체. 두 사람이 모두 끝나면 턴 수 증가
	public void endTurn() {
		if (currentPlayer == player1) {
			currentPlayer = player2;
		}
		else {
			currentPlayer = player1;
			currentTurn++;
		}
		resetTurnState();
	}

	
	// 4. 스킬
	// 지금 이 스킬을 쓸 수 있는지 (게임당 1번 + 턴당 1개 제한을 한 번에 검사)
	public boolean canUseSkillNow(Skill s) {
		if (isGameOver() || changeMode) return false;
		if (skillUsedThisTurn || !currentPlayer.canUseSkill(s)) return false;
		if (s == Skill.DICE_CHANGE && !rolledThisTurn) return false;  // 바꿀 주사위 눈이 있어야 함
		if (s == Skill.SIXTH_DIE && rolledThisTurn) return false;     // 턴 시작(굴리기 전)에만 사용
		return true;
	}

	// [주사위 변경] 변경 모드 시작. 이후 changeDiceValue()로 눈을 바꾸고 confirmDiceChange()로 끝냄
	public boolean useDiceChange() {
		if (!useSkill(Skill.DICE_CHANGE)) return false;
		changeMode = true;
		changeIndex = -1;  // 아직 바꿀 주사위를 고르지 않음
		return true;
	}

	// 변경 모드에서 굴린 주사위 index번째의 눈을 1 올림 (6 다음은 1)
	// 처음 누른 주사위만 바꿀 수 있고, 그 뒤에는 다른 주사위를 눌러도 바뀌지 않음
	public boolean changeDiceValue(int index) {
		if (!changeMode) return false;
		if (index < 0 || index >= currentPlayer.getCurrentDice().length) return false;
		if (changeIndex != -1 && index != changeIndex) return false;  // 이미 다른 주사위를 골랐음

		changeIndex = index;  // 처음 누른 주사위를 기억
		currentPlayer.setValue(index);
		return true;
	}

	// 변경 모드 끝내기
	public void confirmDiceChange() {
		changeMode = false;
		changeIndex = -1;
	}

	// [추가 굴림] 굴림 횟수 1 증가
	public boolean useExtraRoll() {
		if (!useSkill(Skill.EXTRA_ROLL)) return false;
		currentPlayer.addRoll();
		return true;
	}

	// [6번째 주사위] 이번 턴에만 주사위 1개 추가 (굴리기 전에만 사용, 다음 턴에는 다시 5개)
	public boolean useSixthDie() {
		if (!useSkill(Skill.SIXTH_DIE)) return false;
		currentPlayer.addSixthDie();
		return true;
	}

	// 스킬 사용 처리 공통 부분: 검사 → 게임에서 사용함 표시 → 이번 턴에 사용함 표시
	private boolean useSkill(Skill s) {
		if (!canUseSkillNow(s)) return false;
		currentPlayer.useSkill(s);
		skillUsedThisTurn = true;
		return true;
	}

	
	// 5. 게임 종료
	// 두 플레이어가 12턴을 모두 마쳤는지
	public boolean isGameOver() {
		return currentTurn > MAX_TURN;
	}

	// 승자 반환. 무승부면 null
	public Player getWinner() {
		int total1 = player1.getTotal();
		int total2 = player2.getTotal();
		if (total1 > total2) return player1;
		if (total2 > total1) return player2;
		return null;
	}

	
	// 6. 화면 표시용 getter
	public Player getPlayer1() { return player1; }
	public Player getPlayer2() { return player2; }
	public Player getCurrentPlayer() { return currentPlayer; }
	public int getCurrentTurn() { return currentTurn; }
	public int getSelectedIndex() { return selectedIndex; }
	public Category getSelectedCategory() { return Category.values()[selectedIndex]; }
	public boolean isChangeMode() { return changeMode; }
	public int getChangeIndex() { return changeIndex; }
	public boolean hasRolled() { return rolledThisTurn; }

	// 현재 플레이어가 아직 채우지 않은 첫 번째 족보의 인덱스
	private int firstOpenIndex() {
		for (Category c : Category.values()) {
			if (!currentPlayer.isFilled(c)) return c.getIndex();
		}
		return 0;
	}
}
