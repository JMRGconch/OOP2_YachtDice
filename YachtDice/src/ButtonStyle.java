// 버튼 공통 디자인 (주사위 버튼을 제외한 모든 버튼에 사용)
// 흰색 배경 + 하늘색 두꺼운 테두리

import java.awt.*;
import javax.swing.*;

public class ButtonStyle {
	// 주사위 패널 테두리(TitledBorder)와 같은 하늘색
	public static final Color BORDER_COLOR = new Color(184, 207, 229);
	private static final int BORDER_THICKNESS = 3;  // 테두리 두께

	// 객체 생성 막기 (static 메소드만 사용)
	private ButtonStyle() {
	}

	// 버튼에 공통 디자인을 적용
	// 테두리 두께 3 + 안쪽 여백(2, 14)을 합치면 기본 버튼의 테두리 두께(위아래 5, 양옆 17)와 같아서 버튼 크기가 그대로 유지됨
	public static void apply(JButton button) {
		button.setBackground(Color.WHITE);  // 버튼 색: 흰색
		button.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, BORDER_THICKNESS),  // 바깥: 하늘색 테두리
				BorderFactory.createEmptyBorder(2, 14, 2, 14)));  // 안쪽: 글자 주변 여백
		button.setFocusPainted(false);  // 클릭했을 때 글자 주변에 생기는 점선 상자를 숨김
	}
}
