// 전적 리스트 개별 데이터에 대한 클래스

public class Record {
    
    private String name;        // 플레이어 이름
    private int wins = 0;       // 플레이어 승리 횟수
    private int losses = 0;     // 플레이어 패배 횟수
    private int draws = 0;      // 플레이어 비김 횟수

    // 생성자
    public Record(String name) {
        this.name = name;
    }

    // 플레이어 이름 반환
    public String getName() {
        return name;
    }

    // 플레이어 승리 횟수 반환
    public int getWins() {
        return wins;
    }

    // 플레이어 패배 횟수 반환
    public int getLosses() {
        return losses;
    }

    // 플레이어 비김 횟수 반환
    public int getDraws() {
        return draws;
    }

    // 플레이어 플레이 횟수 반환
    public int getGames() {
        return wins + losses + draws;
    }

    // 플레이어 승률 반환
    public double getWinRate() {
        return (wins / getGames()) * 100.0;
    }

    // 승리 횟수 추가
    public void addWin() {
        wins++;
    }

    // 패배 횟수 추가
    public void addLoss() {
        losses++;
    }

    // 비김 횟수 추가
    public void addDraws() {
        draws++;
    }
}
