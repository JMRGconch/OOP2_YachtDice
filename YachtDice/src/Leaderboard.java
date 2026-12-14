// 리더보드 기록 관리 (Leaderboard.txt에 저장하고 불러옴)
// 순위 기준: 두 플레이어의 점수 차 (클수록 높은 순위), 상위 5개(01~05)까지만 저장
// 파일 한 줄 = 기록 하나: 플레이어1 이름, 플레이어1 점수, 플레이어2 이름, 플레이어2 점수 (탭으로 구분)

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Vector;

public class Leaderboard {
	public static final int MAX_RECORDS = 5;  // 저장하는 기록 수 (01~05)
	private static final String FILE_NAME = "Leaderboard.txt";

	// 게임 기록 하나
	public static class Record {
		private final String name1;
		private final int score1;
		private final String name2;
		private final int score2;

		public Record(String name1, int score1, String name2, int score2) {
			this.name1 = name1;
			this.score1 = score1;
			this.name2 = name2;
			this.score2 = score2;
		}

		public String getName1() { return name1; }
		public int getScore1() { return score1; }
		public String getName2() { return name2; }
		public int getScore2() { return score2; }

		// 두 플레이어의 점수 차 (순위 기준)
		public int getDiff() {
			return Math.abs(score1 - score2);
		}
	}

	private Vector<Record> records = new Vector<>();  // 점수 차가 큰 순서로 정렬된 기록 (최대 5개)

	// 만들 때 파일에서 기록을 불러옴
	public Leaderboard() {
		load();
	}

	// 기록 목록 반환 (화면 표시용, 복사본)
	public Vector<Record> getRecords() {
		return new Vector<>(records);
	}

	// 끝난 게임의 결과를 기록에 추가하고 파일에 저장
	public void addResult(GameManager gm) {
		Player p1 = gm.getPlayer1();
		Player p2 = gm.getPlayer2();
		Record record = new Record(p1.getName(), p1.getTotal(), p2.getName(), p2.getTotal());

		// 점수 차가 같으면 먼저 세운 기록이 위에 있도록, 점수 차가 크거나 같은 기록들 바로 뒤에 넣음
		int pos = 0;
		while (pos < records.size() && records.get(pos).getDiff() >= record.getDiff()) {
			pos++;
		}
		if (pos >= MAX_RECORDS) return;  // 5위 안에 들지 못하면 저장하지 않음

		records.add(pos, record);
		trim();
		save();
	}

	// Leaderboard.txt에서 기록을 읽어 옴 (파일이 없으면 빈 리더보드)
	private void load() {
		records.clear();
		File file = getFile();
		if (!file.exists()) return;

		try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				String[] parts = line.split("\t");
				if (parts.length != 4) continue;  // 형식이 맞지 않는 줄은 건너뜀
				try {
					int score1 = Integer.parseInt(parts[1].trim());
					int score2 = Integer.parseInt(parts[3].trim());
					records.add(new Record(parts[0], score1, parts[2], score2));
				} catch (NumberFormatException e) {
					// 점수가 숫자가 아닌 줄은 건너뜀
				}
			}
		} catch (IOException e) {
			System.err.println("리더보드 파일을 읽을 수 없음: " + file.getPath());
			e.printStackTrace();
		}

		// 파일을 직접 고쳤을 수도 있으므로 다시 정렬하고 5개로 자름 (sort는 같은 점수 차끼리 순서를 유지함)
		records.sort((a, b) -> b.getDiff() - a.getDiff());
		trim();
	}

	// 기록을 Leaderboard.txt에 저장 (파일 전체를 새로 씀)
	private void save() {
		File file = getFile();
		try (PrintWriter writer = new PrintWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
			for (Record r : records) {
				writer.println(clean(r.getName1()) + "\t" + r.getScore1() + "\t" + clean(r.getName2()) + "\t" + r.getScore2());
			}
		} catch (IOException e) {
			System.err.println("리더보드 파일을 저장할 수 없음: " + file.getPath());
			e.printStackTrace();
		}
	}

	// 5개를 넘는 기록은 버림
	private void trim() {
		while (records.size() > MAX_RECORDS) {
			records.remove(records.size() - 1);
		}
	}

	// 이름에 탭이나 줄바꿈이 있으면 파일 형식이 깨지므로 공백으로 바꿈
	private static String clean(String name) {
		return name.replaceAll("[\\t\\r\\n]", " ");
	}

	// 리더보드 파일 위치
	// Eclipse는 YachtDice 폴더에서, 터미널은 저장소 최상위 폴더에서 실행할 수 있으므로 images 폴더가 있는 곳(YachtDice 폴더)에 둠
	private static File getFile() {
		if (!new File("images").isDirectory() && new File("YachtDice/images").isDirectory()) {
			return new File("YachtDice/" + FILE_NAME);
		}
		return new File(FILE_NAME);
	}
}
