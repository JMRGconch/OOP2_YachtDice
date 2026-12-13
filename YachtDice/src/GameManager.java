public class GameManager {

    // 플레이어 객체 생성
    Player player1 = new Player();          // 플레이어 1
    Player player2 = new Player();          // 플레이어 2
    Player currentPlayer = player1;         // 현재 플레이어 (player1부터 시작)

    private int currentTurn = 1;            // 현재 턴 수 (1~12)
    private int selectedIndex = -1;         // 선택된 주사위 인덱스 (방향키로 고른 족보) (-1: 미선택)
    private boolean changeMode = false;     // 주사위 변경 모드인지 여부
    private boolean skillUsedThisTurn = false;  // 이번 턴에 스킬을 사용했는지 여부

    // 주사위 굴리기 버튼 클릭 시 실행. 조건 검사 후 roll() 호출
    public void rollDice() {
        if (currentPlayer.canRoll() && !changeMode) {
            currentPlayer.roll();
        } else {
            System.out.println("더 이상 주사위를 굴릴 수 없습니다.");
        }
    }

    // 주사위 보관하기 버튼 클릭 시 실행. 조건 검사 후 keep() 호출
    public void keepDice(int index) {
        if (currentPlayer.canKeep() && !changeMode) {
            currentPlayer.keep(index);
        } else {
            System.out.println("더 이상 주사위를 보관할 수 없습니다.");
        }
    }

    // 주사위 클릭하여 보관 해제하려 할 시 실행, 조건 검사 후 release() 호출
    void releaseDice(int index) {
    }
}
