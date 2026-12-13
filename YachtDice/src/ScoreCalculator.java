// 점수 계산기
// 주사위 배열을 받아 족보별 점수를 계산

public class ScoreCalculator {
	private static final int SCORE_DICE = 5;  // 점수 계산에 쓰는 주사위 개수

	// 객체 생성 막기 (static 메소드만 사용)
	private ScoreCalculator() {
	}

	// 족보에 맞는 점수 계산
	// 주사위가 6개(6번째 주사위 스킬)면 6개 중 5개를 고르는 모든 경우를 계산해서 가장 높은 점수를 돌려줌 (Yacht만 예외)
	public static int calc(Category c, int[] dice) {
		if (dice.length <= SCORE_DICE) {
			return calcFive(c, dice);
		}

		// Yacht는 5개를 골라 계산하지 않고, 주사위 전체가 같은 눈일 때만 인정
		if (c == Category.YACHT) {
			return calcYacht(dice);
		}

		int best = 0;
		for (int skip = 0; skip < dice.length; skip++) {  // skip번째 주사위를 뺀 5개로 계산
			int[] five = new int[dice.length - 1];
			int k = 0;
			for (int i = 0; i < dice.length; i++) {
				if (i != skip) five[k++] = dice[i];
			}
			best = Math.max(best, calc(c, five));
		}
		return best;
	}

	// 주사위 5개로 족보 점수 계산 (switch로 각 족보 메소드에 분기)
	private static int calcFive(Category c, int[] dice) {
		switch (c) {
			case ACES:           return calcNumber(dice, 1);
			case TWOS:           return calcNumber(dice, 2);
			case THREES:         return calcNumber(dice, 3);
			case FOURS:          return calcNumber(dice, 4);
			case FIVES:          return calcNumber(dice, 5);
			case SIXES:          return calcNumber(dice, 6);
			case CHOICE:         return calcChoice(dice);
			case FOUR_DICE:      return calcFourDice(dice);
			case FULL_HOUSE:     return calcFullHouse(dice);
			case SMALL_STRAIGHT: return calcSmallStraight(dice);
			case LARGE_STRAIGHT: return calcLargeStraight(dice);
			case YACHT:          return calcYacht(dice);
			default:             return 0;
		}
	}

	// 눈별 개수 세기: counts[1] = 1이 나온 개수, ..., counts[6] = 6이 나온 개수 (counts[0]은 안 씀)
	public static int[] countFaces(int[] dice) {
		int[] counts = new int[7];
		for (int d : dice) {
			if (d >= 1 && d <= 6) counts[d]++;  // 굴리기 전 값(0)은 세지 않음
		}
		return counts;
	}

	// [Ones ~ Sixes] n이 나온 주사위 눈의 총합
	public static int calcNumber(int[] dice, int n) {
		return countFaces(dice)[n] * n;
	}

	// [Choice] 주사위 눈의 총합
	public static int calcChoice(int[] dice) {
		int sum = 0;
		for (int d : dice) sum += d;
		return sum;
	}

	// [4 of a Kind] 같은 눈이 4개 이상이면 주사위 눈 5개의 총합
	public static int calcFourDice(int[] dice) {
		int[] counts = countFaces(dice);
		for (int face = 1; face <= 6; face++) {
			if (counts[face] >= 4) return calcChoice(dice);
		}
		return 0;
	}

	// [Full House] 한 종류가 3개, 다른 종류가 2개면 주사위 눈의 총합
	public static int calcFullHouse(int[] dice) {
		int[] counts = countFaces(dice);
		boolean three = false;
		boolean two = false;
		for (int face = 1; face <= 6; face++) {
			if (counts[face] == 3) three = true;
			else if (counts[face] == 2) two = true;
		}
		if (three && two) return calcChoice(dice);
		return 0;
	}

	// [Small Straight] 이어지는 눈이 4개 이상이면 15점
	public static int calcSmallStraight(int[] dice) {
		if (longestRun(dice) >= 4) return 15;
		return 0;
	}

	// [Large Straight] 이어지는 눈이 5개면 30점
	public static int calcLargeStraight(int[] dice) {
		if (longestRun(dice) >= 5) return 30;
		return 0;
	}

	// [Yacht] 주사위 전체가 같은 눈이면 50점 (5개면 5개 모두, 6번째 주사위를 쓰면 6개 모두)
	public static int calcYacht(int[] dice) {
		int[] counts = countFaces(dice);
		for (int face = 1; face <= 6; face++) {
			if (counts[face] == dice.length) return 50;
		}
		return 0;
	}

	// 이어지는 눈이 가장 길게 몇 개인지 (예: 2, 3, 4, 5 → 4)
	private static int longestRun(int[] dice) {
		int[] counts = countFaces(dice);
		int longest = 0;
		int run = 0;
		for (int face = 1; face <= 6; face++) {
			if (counts[face] > 0) {
				run++;
				longest = Math.max(longest, run);
			}
			else {
				run = 0;
			}
		}
		return longest;
	}
}
